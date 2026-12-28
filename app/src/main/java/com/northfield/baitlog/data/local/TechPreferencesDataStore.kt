package com.northfield.baitlog.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.baitLogDataStore: DataStore<Preferences> by preferencesDataStore(name = "baitlog_prefs")

data class TechPreferences(
    val techName: String = "",
    val licenseNumber: String = "",
    val companyName: String = "",
    val useDynamicColor: Boolean = false,
    val debugProPreview: Boolean = false,
    val selectedSiteId: String = "site-oakridge",
    val lastSyncedEpochMs: Long = 0L,
)

class TechPreferencesDataStore(context: Context) {
    private val dataStore = context.applicationContext.baitLogDataStore

    val preferencesFlow: Flow<TechPreferences> = dataStore.data.map { prefs ->
        TechPreferences(
            techName = prefs[KEY_TECH_NAME] ?: "",
            licenseNumber = prefs[KEY_LICENSE_NUMBER] ?: "",
            companyName = prefs[KEY_COMPANY_NAME] ?: "",
            useDynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: false,
            debugProPreview = prefs[KEY_DEBUG_PRO_PREVIEW] ?: false,
            selectedSiteId = prefs[KEY_SELECTED_SITE_ID] ?: "site-oakridge",
            lastSyncedEpochMs = prefs[KEY_LAST_SYNCED_MS] ?: 0L,
        )
    }

    suspend fun getSnapshot(): TechPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun updateProfile(
        techName: String,
        licenseNumber: String,
        companyName: String,
    ) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[KEY_TECH_NAME] = techName.trim()
            prefs[KEY_LICENSE_NUMBER] = licenseNumber.trim()
            prefs[KEY_COMPANY_NAME] = companyName.trim()
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[KEY_DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[KEY_DEBUG_PRO_PREVIEW] = enabled
        }
    }

    suspend fun setSelectedSiteId(siteId: String) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[KEY_SELECTED_SITE_ID] = siteId
        }
    }

    suspend fun setLastSyncedEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[KEY_LAST_SYNCED_MS] = epochMs
        }
    }

    private companion object {
        val KEY_TECH_NAME = stringPreferencesKey("tech_name")
        val KEY_LICENSE_NUMBER = stringPreferencesKey("license_number")
        val KEY_COMPANY_NAME = stringPreferencesKey("company_name")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val KEY_DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val KEY_SELECTED_SITE_ID = stringPreferencesKey("selected_site_id")
        val KEY_LAST_SYNCED_MS = longPreferencesKey("last_synced_ms")
    }
}
