package com.northfield.baitlog.data.sync

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.baitlog.BuildConfig
import com.northfield.baitlog.data.local.EpaSprayLogEntity
import com.northfield.baitlog.data.local.SitePropertyEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val uid: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

class CloudSyncRepository(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    fun refreshAuthState() {
        val configured = isFirebaseReady()
        if (!configured) {
            _state.update {
                it.copy(
                    isFirebaseConfigured = false,
                    signedInEmail = null,
                    uid = null,
                )
            }
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        _state.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInEmail = user?.email ?: user?.displayName,
                uid = user?.uid,
            )
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): Boolean = withContext(Dispatchers.Main) {
        if (!isFirebaseReady()) {
            _state.update {
                it.copy(statusMessage = "Firebase configuration not bundled in this build; continuing in offline mode.")
            }
            return@withContext false
        }
        val webClientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        val webClientId = if (webClientIdRes != 0) appContext.getString(webClientIdRes) else ""
        if (webClientId.isBlank()) {
            _state.update {
                it.copy(statusMessage = "Google OAuth Web Client ID not configured; offline mode active.")
            }
            return@withContext false
        }

        runCatching {
            val credentialManager = CredentialManager.create(activityContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activityContext, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val authCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val auth = getTenantAuth() ?: error("FirebaseAuth unavailable")
            auth.signInWithCredential(authCred).await()
            val user = auth.currentUser
            _state.update {
                it.copy(
                    isFirebaseConfigured = true,
                    signedInEmail = user?.email ?: user?.displayName,
                    uid = user?.uid,
                    statusMessage = "Signed in as ${user?.email ?: "Technician"}.",
                )
            }
            true
        }.getOrElse { err ->
            _state.update {
                it.copy(statusMessage = err.localizedMessage ?: "Google sign-in unavailable offline.")
            }
            false
        }
    }

    fun signOut() {
        runCatching { getTenantAuth()?.signOut() }
        _state.update {
            it.copy(
                signedInEmail = null,
                uid = null,
                statusMessage = "Signed out. Local offline database remains active.",
            )
        }
    }

    suspend fun syncRecordsToCloud(
        sites: List<SitePropertyEntity>,
        logs: List<EpaSprayLogEntity>,
    ): Result<Long> = withContext(Dispatchers.IO) {
        if (!isFirebaseReady()) {
            return@withContext Result.failure(IllegalStateException("Firebase not initialized"))
        }
        val uid = getTenantAuth()?.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Sign in to sync records"))

        _state.update { it.copy(isSyncing = true, statusMessage = null) }
        return@withContext runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val userRoot = db.collection("users").document(uid)

            sites.forEach { site ->
                userRoot.collection("records")
                    .document("pest_accounts")
                    .collection("items")
                    .document(site.id)
                    .set(
                        mapOf(
                            "id" to site.id,
                            "name" to site.name,
                            "address" to site.address,
                            "perimeterWidthFt" to site.perimeterWidthFt,
                            "perimeterDepthFt" to site.perimeterDepthFt,
                            "updatedAtEpochMs" to site.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            logs.take(50).forEach { log ->
                userRoot.collection("records")
                    .document("epa_spray_logs")
                    .collection("items")
                    .document(log.id)
                    .set(
                        mapOf(
                            "id" to log.id,
                            "siteId" to log.siteId,
                            "siteName" to log.siteName,
                            "chemicalName" to log.chemicalName,
                            "epaRegNumber" to log.epaRegNumber,
                            "lotBatchNumber" to log.lotBatchNumber,
                            "targetPest" to log.targetPest,
                            "concentrateFlOz" to log.concentrateFlOz,
                            "tankGallons" to log.tankGallons,
                            "loggedAtEpochMs" to log.loggedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            val syncedAt = System.currentTimeMillis()
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = "Synced ${sites.size} site(s) and ${logs.size} EPA log(s) to tenant DB.",
                )
            }
            syncedAt
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = err.localizedMessage ?: "Cloud sync failed; records remain safe locally.",
                )
            }
        }
    }

    suspend fun deleteAccountAndCloudData(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isFirebaseReady()) {
            return@withContext Result.failure(IllegalStateException("Firebase not initialized"))
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
            ?: return@withContext Result.failure(IllegalStateException("No signed-in cloud account"))

        _state.update { it.copy(isSyncing = true, statusMessage = null) }
        return@withContext runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val userRoot = db.collection("users").document(user.uid)
            listOf("pest_accounts", "epa_spray_logs").forEach { recordGroup ->
                val docs = userRoot.collection("records").document(recordGroup).collection("items").get().await()
                docs.documents.forEach { doc -> doc.reference.delete().await() }
                runCatching { userRoot.collection("records").document(recordGroup).delete().await() }
            }
            runCatching { userRoot.delete().await() }
            user.delete().await()
            _state.update {
                it.copy(
                    isSyncing = false,
                    signedInEmail = null,
                    uid = null,
                    statusMessage = "Cloud account & synced records deleted. Local device DB preserved.",
                )
            }
            Unit
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = err.localizedMessage ?: "Re-sign in recently required before deleting account.",
                )
            }
        }
    }

    private fun isFirebaseReady(): Boolean =
        runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth? =
        runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
}
