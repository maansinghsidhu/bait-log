package com.northfield.baitlog.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.baitlog.BuildConfig
import com.northfield.baitlog.R
import com.northfield.baitlog.data.billing.AppTier
import com.northfield.baitlog.data.billing.ProProductIds
import com.northfield.baitlog.ui.BaitLogUiState
import com.northfield.baitlog.ui.BaitLogViewModel
import com.northfield.baitlog.ui.theme.MonoTabularStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAndProSheet(
    uiState: BaitLogUiState,
    viewModel: BaitLogViewModel,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showDeleteAccountDialog by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("tag_sheet_settings")
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_close_settings"),
                ) {
                    Text(stringResource(R.string.close_cta))
                }
            }

            ProBillingCard(
                uiState = uiState,
                onBuyProduct = { productId ->
                    activity?.let { viewModel.billingRepository.launchPurchase(it, productId) }
                },
                onRestore = { viewModel.billingRepository.refreshPurchases() },
                onTogglePreview = viewModel::toggleDebugProPreview,
            )

            TechProfileCard(
                initialName = uiState.preferences.techName,
                initialLicense = uiState.preferences.licenseNumber,
                initialCompany = uiState.preferences.companyName,
                onSave = viewModel::saveTechProfile,
            )

            CloudSyncCard(
                uiState = uiState,
                onSignIn = { viewModel.signInWithGoogle(context) },
                onSyncNow = viewModel::syncNow,
                onSignOut = viewModel::signOut,
                onRequestDeleteAccount = { showDeleteAccountDialog = true },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.dynamic_color_toggle),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Switch(
                    checked = uiState.preferences.useDynamicColor,
                    onCheckedChange = viewModel::toggleDynamicColor,
                )
            }

            TextButton(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(
                            "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log",
                        ),
                    )
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.privacy_policy_link))
            }
        }
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Delete Cloud Account & Data") },
            text = {
                Text(
                    "Permanently delete your synced cloud records in database bait-log and remove your " +
                        "authentication account? Local records on this device will remain intact.",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        viewModel.deleteAccountAndCloudData()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { testTagsAsResourceId = true }
                        .testTag("tag_btn_confirm_delete_account"),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteAccountDialog = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { testTagsAsResourceId = true },
                ) {
                    Text(stringResource(R.string.cancel_cta))
                }
            },
        )
    }
}

@Composable
private fun TechProfileCard(
    initialName: String,
    initialLicense: String,
    initialCompany: String,
    onSave: (String, String, String) -> Unit,
) {
    var techName by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var licenseNum by rememberSaveable(initialLicense) { mutableStateOf(initialLicense) }
    var companyName by rememberSaveable(initialCompany) { mutableStateOf(initialCompany) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.tech_profile_section),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedTextField(
                value = techName,
                onValueChange = { techName = it },
                label = { Text(stringResource(R.string.tech_name_label)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tag_input_tech_name"),
            )
            OutlinedTextField(
                value = licenseNum,
                onValueChange = { licenseNum = it },
                label = { Text(stringResource(R.string.tech_license_label)) },
                singleLine = true,
                textStyle = MonoTabularStyle,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tag_input_tech_license"),
            )
            OutlinedTextField(
                value = companyName,
                onValueChange = { companyName = it },
                label = { Text(stringResource(R.string.tech_company_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { onSave(techName, licenseNum, companyName) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("tag_btn_save_profile"),
            ) {
                Text(stringResource(R.string.save_profile_cta))
            }
        }
    }
}

@Composable
private fun ProBillingCard(
    uiState: BaitLogUiState,
    onBuyProduct: (String) -> Unit,
    onRestore: () -> Unit,
    onTogglePreview: (Boolean) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.pro_section_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (uiState.appTier == AppTier.PRO) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.testTag("tag_pro_active_badge"),
                    ) {
                        Text(
                            text = stringResource(R.string.pro_active_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (BuildConfig.DEBUG) {
                Surface(
                    onClick = { onTogglePreview(!uiState.preferences.debugProPreview) },
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("tag_switch_pro_preview"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.pro_preview_toggle),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = stringResource(R.string.pro_preview_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = uiState.preferences.debugProPreview,
                            onCheckedChange = null,
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            uiState.billingState.statusMessage?.let { status ->
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }

            uiState.billingState.offers.forEach { offer ->
                val baseTitle = when (offer.productId) {
                    ProProductIds.MONTHLY -> stringResource(R.string.pro_plan_monthly)
                    ProProductIds.YEARLY -> stringResource(R.string.pro_plan_yearly)
                    else -> stringResource(R.string.pro_plan_lifetime)
                }
                val titleText = if (offer.productDetails != null) {
                    "${baseTitle.substringBefore(" · ")} · ${offer.formattedPrice}"
                } else {
                    baseTitle
                }
                val testTagName = when (offer.productId) {
                    ProProductIds.MONTHLY -> "tag_btn_buy_monthly"
                    ProProductIds.YEARLY -> "tag_btn_buy_yearly"
                    else -> "tag_btn_buy_lifetime"
                }
                if (offer.isBestValue) {
                    Button(
                        onClick = { onBuyProduct(offer.productId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag(testTagName),
                    ) {
                        Text(titleText)
                    }
                } else {
                    OutlinedButton(
                        onClick = { onBuyProduct(offer.productId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag(testTagName),
                    ) {
                        Text(titleText)
                    }
                }
            }

            Text(
                text = "Subscriptions auto-renew via Google Play unless canceled at least 24 hours before renewal.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            TextButton(
                onClick = onRestore,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("tag_btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.pro_restore_cta))
            }
        }
    }
}

@Composable
private fun CloudSyncCard(
    uiState: BaitLogUiState,
    onSignIn: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.cloud_sync_section),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = uiState.syncState.signedInEmail
                    ?: uiState.syncState.statusMessage
                    ?: stringResource(R.string.cloud_offline_status),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (uiState.appTier != AppTier.PRO) {
                Text(
                    text = stringResource(R.string.ai_pro_gate_body),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (uiState.syncState.uid == null) {
                OutlinedButton(
                    onClick = onSignIn,
                    enabled = uiState.appTier == AppTier.PRO,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_google_signin"),
                ) {
                    Text(stringResource(R.string.cloud_sign_in_google))
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onSyncNow,
                        enabled = uiState.appTier == AppTier.PRO,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.cloud_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.cloud_sign_out))
                    }
                }
                TextButton(
                    onClick = onRequestDeleteAccount,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_delete_account"),
                ) {
                    Text(
                        text = "Delete Cloud Account & Data",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
