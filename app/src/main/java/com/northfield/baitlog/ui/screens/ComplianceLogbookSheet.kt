package com.northfield.baitlog.ui.screens

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.baitlog.R
import com.northfield.baitlog.data.billing.AppTier
import com.northfield.baitlog.data.local.EpaSprayLogEntity
import com.northfield.baitlog.domain.CompliancePdfExporter
import com.northfield.baitlog.ui.BaitLogUiState
import com.northfield.baitlog.ui.BaitLogViewModel
import com.northfield.baitlog.ui.theme.BaitLogStatusColors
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .testTag("tag_sheet_logbook")
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LogbookHeaderRow(onDismiss = onDismiss)

            LogbookExportActionsRow(
                onShareCsv = {
                    scope.launch {
                        val csvText = withContext(Dispatchers.Default) { viewModel.buildLogsCsvText() }
                        shareTextOrFile(
                            context = context,
                            subject = "BaitLog EPA Compliance CSV",
                            body = csvText,
                            fileName = "baitlog_epa_logs.csv",
                            mimeType = "text/csv",
                        )
                    }
                },
                onShareMap = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "BaitLog Site Activity Map")
                        putExtra(Intent.EXTRA_TEXT, viewModel.buildSiteMapShareText())
                    }
                    context.startActivity(Intent.createChooser(sendIntent, null))
                },
                onExportPdf = {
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
                            sharePdfFile(context, pdfFile)
                        }
                    }
                },
                onBackupJson = {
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
                onRestoreJson = { importLauncher.launch(arrayOf("application/json", "text/*")) },
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (uiState.sprayLogs.isEmpty()) {
                    item { EmptySprayLogsCard() }
                } else {
                    itemsIndexed(uiState.sprayLogs, key = { _, item -> item.id }) { idx, log ->
                        SprayLogCard(
                            log = log,
                            modifier = Modifier.testTag("tag_log_item_$idx"),
                        )
                    }
                }

                if (uiState.appTier == AppTier.PRO) {
                    item { BaitHeatmapCard(uiState = uiState) }
                    item { InventoryAlertsCard(uiState = uiState) }
                } else {
                    item { ProAnalyticsLockedCard(onUnlockPro = onOpenSettingsForPro) }
                }
            }
        }
    }
}

@Composable
private fun LogbookHeaderRow(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.logbook_title),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TextButton(
            onClick = onDismiss,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.close_cta))
        }
    }
}

@Composable
private fun LogbookExportActionsRow(
    onShareCsv: () -> Unit,
    onShareMap: () -> Unit,
    onExportPdf: () -> Unit,
    onBackupJson: () -> Unit,
    onRestoreJson: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onShareCsv,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("tag_btn_share_csv"),
        ) {
            Text(stringResource(R.string.logbook_share_csv))
        }
        OutlinedButton(
            onClick = onShareMap,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("tag_btn_share_map"),
        ) {
            Text(stringResource(R.string.logbook_share_map))
        }
        OutlinedButton(
            onClick = onExportPdf,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("tag_btn_export_pdf"),
        ) {
            Text(stringResource(R.string.logbook_export_pdf))
        }
        OutlinedButton(
            onClick = onBackupJson,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("tag_btn_backup_json"),
        ) {
            Text(stringResource(R.string.logbook_backup_json))
        }
        OutlinedButton(
            onClick = onRestoreJson,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("tag_btn_restore_json"),
        ) {
            Text(stringResource(R.string.logbook_restore_json))
        }
    }
}

@Composable
private fun EmptySprayLogsCard() {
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

@Composable
private fun ProAnalyticsLockedCard(onUnlockPro: () -> Unit) {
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
                text = "${stringResource(R.string.heatmap_title)} · ${stringResource(R.string.inventory_alerts_title)}",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(R.string.export_pro_locked_msg),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = onUnlockPro,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.pro_section_title))
            }
        }
    }
}

@Composable
private fun BaitHeatmapCard(uiState: BaitLogUiState) {
    val stats = uiState.siteStats
    val total = stats.totalStations.coerceAtLeast(1)
    val isDark = isSystemInDarkTheme()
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
                    modifier = Modifier.weight(1f),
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
                            .background(BaitLogStatusColors.intact(isDark)),
                    )
                }
                if (stats.partialCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(stats.partialCount.toFloat() / total)
                            .height(10.dp)
                            .background(BaitLogStatusColors.partialFeed(isDark)),
                    )
                }
                if (stats.emptyCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(stats.emptyCount.toFloat() / total)
                            .height(10.dp)
                            .background(BaitLogStatusColors.empty(isDark)),
                    )
                }
                if (stats.damagedCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(stats.damagedCount.toFloat() / total)
                            .height(10.dp)
                            .background(BaitLogStatusColors.damaged(isDark)),
                    )
                }
            }
            val summary = "Intact ${stats.intactCount} · Partial ${stats.partialCount} · " +
                "Empty ${stats.emptyCount} · Damaged ${stats.damagedCount}"
            Text(
                text = summary,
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
                Text(
                    text = log.chemicalName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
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

private fun sharePdfFile(
    context: Context,
    pdfFile: File,
) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri("Compliance PDF", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(sendIntent, null))
}

private suspend fun shareTextOrFile(
    context: Context,
    subject: String,
    body: String,
    fileName: String,
    mimeType: String,
) {
    val uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(dir, fileName)
        outFile.writeText(body)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri(subject, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(sendIntent, null))
}
