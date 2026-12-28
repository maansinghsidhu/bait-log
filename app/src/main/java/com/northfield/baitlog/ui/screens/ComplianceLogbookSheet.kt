package com.northfield.baitlog.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.baitlog.R
import com.northfield.baitlog.data.billing.AppTier
import com.northfield.baitlog.data.local.EpaSprayLogEntity
import com.northfield.baitlog.domain.CompliancePdfExporter
import com.northfield.baitlog.ui.BaitLogUiState
import com.northfield.baitlog.ui.BaitLogViewModel
import com.northfield.baitlog.ui.theme.BaitLogColors
import com.northfield.baitlog.ui.theme.MonoTabularStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplianceLogbookSheet(
    uiState: BaitLogUiState,
    viewModel: BaitLogViewModel,
    onOpenSettingsForPro: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val proLockedMsg = stringResource(R.string.export_pro_locked_msg)

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    viewModel.importBackupJsonBytes(bytes)
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("tag_sheet_logbook")
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.logbook_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.close_cta))
                }
            }

            // Export Actions Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        val csv = viewModel.buildLogsCsvText()
                        shareTextOrFile(
                            context = context,
                            subject = "BaitLog EPA Compliance CSV",
                            body = csv,
                            fileName = "baitlog_epa_logs.csv",
                            mimeType = "text/csv",
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_share_csv"),
                ) {
                    Text(stringResource(R.string.logbook_share_csv))
                }
                OutlinedButton(
                    onClick = {
                        val mapText = viewModel.buildSiteMapShareText()
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "BaitLog Site Activity Map")
                            putExtra(Intent.EXTRA_TEXT, mapText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, null))
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_share_map"),
                ) {
                    Text(stringResource(R.string.logbook_share_map))
                }
                OutlinedButton(
                    onClick = {
                        if (uiState.appTier != AppTier.PRO) {
                            viewModel.showMessage(proLockedMsg)
                            onOpenSettingsForPro()
                        } else {
                            scope.launch {
                                val pdfFile = withContext(Dispatchers.IO) {
                                    CompliancePdfExporter.generateCompliancePdf(
                                        context = context,
                                        input = viewModel.buildPdfInput(),
                                    )
                                }
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    pdfFile,
                                )
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, null))
                            }
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_export_pdf"),
                ) {
                    Text(stringResource(R.string.logbook_export_pdf))
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val jsonText = viewModel.exportBackupJsonString()
                            shareTextOrFile(
                                context = context,
                                subject = "BaitLog Backup JSON",
                                body = jsonText,
                                fileName = "baitlog_backup.json",
                                mimeType = "application/json",
                            )
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_backup_json"),
                ) {
                    Text(stringResource(R.string.logbook_backup_json))
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_btn_restore_json"),
                ) {
                    Text(stringResource(R.string.logbook_restore_json))
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Commercial Bait-Consumption Heatmap Card
                item {
                    BaitHeatmapCard(uiState = uiState)
                }

                // Chemical Inventory Depletion Alerts Card
                item {
                    InventoryAlertsCard(uiState = uiState)
                }

                if (uiState.sprayLogs.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.logbook_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = stringResource(R.string.logbook_empty_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(uiState.sprayLogs, key = { _, item -> item.id }) { idx, log ->
                        SprayLogCard(
                            log = log,
                            modifier = Modifier.testTag("tag_log_item_$idx"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BaitHeatmapCard(uiState: BaitLogUiState) {
    val stats = uiState.siteStats
    val total = stats.totalStations.coerceAtLeast(1)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.heatmap_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "${stats.pressureIndexPct}%",
                    style = MonoTabularStyle.copy(fontWeight = FontWeight.Bold),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (stats.intactCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(stats.intactCount.toFloat() / total)
                            .height(10.dp)
                            .background(BaitLogColors.BrandFieldGreen),
                    )
                }
                if (stats.partialCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(stats.partialCount.toFloat() / total)
                            .height(10.dp)
                            .background(BaitLogColors.BrandAmber),
                    )
                }
                if (stats.emptyCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(stats.emptyCount.toFloat() / total)
                            .height(10.dp)
                            .background(BaitLogColors.AlertCrimsonLight),
                    )
                }
                if (stats.damagedCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(stats.damagedCount.toFloat() / total)
                            .height(10.dp)
                            .background(BaitLogColors.DamagedSlate),
                    )
                }
            }
            Text(
                text = "Intact ${stats.intactCount} · Partial ${stats.partialCount} · Empty ${stats.emptyCount} · Damaged ${stats.damagedCount}",
                style = MonoTabularStyle.copy(
                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun InventoryAlertsCard(uiState: BaitLogUiState) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.inventory_alerts_title),
                style = MaterialTheme.typography.titleSmall,
            )
            uiState.inventory.forEach { item ->
                val isLow = item.remainingFlOz <= item.lowThresholdFlOz
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.productName,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    if (isLow) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.extraSmall,
                        ) {
                            Text(
                                text = stringResource(R.string.inventory_low_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = "${String.format(Locale.US, "%.1f", item.remainingFlOz)} fl oz",
                        style = MonoTabularStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                    )
                }
            }
        }
    }
}

@Composable
private fun SprayLogCard(
    log: EpaSprayLogEntity,
    modifier: Modifier = Modifier,
) {
    val dateStr = SimpleDateFormat("MMM dd, HH:mm", Locale.US).format(Date(log.loggedAtEpochMs))
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(log.chemicalName, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = dateStr,
                    style = MonoTabularStyle.copy(
                        fontSize = MaterialTheme.typography.labelSmall.fontSize,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
            Text(
                text = "EPA ${log.epaRegNumber} · Lot ${log.lotBatchNumber} · ${log.siteName}",
                style = MonoTabularStyle.copy(
                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "${String.format(Locale.US, "%.2f", log.concentrateFlOz)} fl oz " +
                    "(${String.format(Locale.US, "%.0f", log.concentrateMl)} mL) in " +
                    "${String.format(Locale.US, "%.1f", log.tankGallons)} gal · ${log.coverageLabel}",
                style = MonoTabularStyle.copy(
                    fontSize = MaterialTheme.typography.labelMedium.fontSize,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            Text(
                text = "${log.applicationMethod} · ${log.targetPest}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun shareTextOrFile(
    context: android.content.Context,
    subject: String,
    body: String,
    fileName: String,
    mimeType: String,
) {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    val outFile = File(dir, fileName)
    outFile.writeText(body)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(sendIntent, null))
}
