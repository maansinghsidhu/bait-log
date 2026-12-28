package com.northfield.baitlog.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.core.content.ContextCompat
import com.northfield.baitlog.R
import com.northfield.baitlog.data.ai.EpaLabelExtractionResult
import com.northfield.baitlog.data.ai.SampleScanMode
import com.northfield.baitlog.data.billing.AppTier
import com.northfield.baitlog.ui.BaitLogUiState
import com.northfield.baitlog.ui.BaitLogViewModel
import com.northfield.baitlog.ui.theme.MonoTabularStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiLabelScannerSheet(
    uiState: BaitLogUiState,
    viewModel: BaitLogViewModel,
    onOpenSettingsForPro: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            viewModel.analyzeWithAi(bitmap, SampleScanMode.JUG_LABEL)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            viewModel.showMessage("Camera permission denied. Use Choose Photo or Scan Sample instead.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    decodeDownsampledBitmap(context, uri, maxDim = 1280)
                }
                if (bmp != null) {
                    viewModel.analyzeWithAi(bmp, SampleScanMode.JUG_LABEL)
                } else {
                    viewModel.showMessage("Could not decode selected image.")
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
                .testTag("tag_sheet_ai_scanner")
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.ai_scanner_title),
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

            Text(
                text = stringResource(R.string.ai_scanner_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (uiState.appTier != AppTier.PRO) {
                AiProGateCard(onOpenSettingsForPro = onOpenSettingsForPro)
            } else {
                AiScannerActionButtons(
                    onTakePhoto = {
                        val hasCam = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA,
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasCam) {
                            cameraLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    onPickPhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onScanSampleLabel = { viewModel.analyzeWithAi(null, SampleScanMode.JUG_LABEL) },
                    onScanSampleEvidence = { viewModel.analyzeWithAi(null, SampleScanMode.PEST_EVIDENCE) },
                )
            }

            if (uiState.aiState.isAnalyzing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.ai_analyzing))
                }
            }

            uiState.aiState.error?.let { errMsg ->
                AiErrorCard(
                    errMsg = errMsg,
                    onRetry = { viewModel.analyzeWithAi(null, SampleScanMode.JUG_LABEL) },
                )
            }

            uiState.aiState.result?.let { res ->
                AiResultCard(
                    res = res,
                    onApply = {
                        viewModel.applyAiExtractionToDrawer()
                        onDismiss()
                    },
                )
            }
        }
    }
}

@Composable
private fun AiProGateCard(onOpenSettingsForPro: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.ai_pro_gate_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = stringResource(R.string.ai_pro_gate_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Button(
                onClick = onOpenSettingsForPro,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.pro_section_title))
            }
        }
    }
}

@Composable
private fun AiScannerActionButtons(
    onTakePhoto: () -> Unit,
    onPickPhoto: () -> Unit,
    onScanSampleLabel: () -> Unit,
    onScanSampleEvidence: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onTakePhoto,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.ai_take_photo))
        }
        OutlinedButton(
            onClick = onPickPhoto,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.ai_pick_image))
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onScanSampleLabel,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("tag_btn_sample_label"),
        ) {
            Text(stringResource(R.string.ai_sample_label))
        }
        OutlinedButton(
            onClick = onScanSampleEvidence,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("tag_btn_sample_evidence"),
        ) {
            Text(stringResource(R.string.ai_sample_evidence))
        }
    }
}

@Composable
private fun AiErrorCard(
    errMsg: String,
    onRetry: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = errMsg,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onRetry,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.retry_cta))
            }
        }
    }
}

@Composable
private fun AiResultCard(
    res: EpaLabelExtractionResult,
    onApply: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "${res.productName} · ${res.sourceMode}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "EPA Reg # ${res.epaRegNumber} · ${res.activeIngredient} ${res.activeIngredientPct}%",
                style = MonoTabularStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
            )
            val rateLine = "Label Rate: ${res.minRateFlOzPerGal}–${res.maxRateFlOzPerGal} " +
                "fl oz/gal · ${res.applicationMethod}"
            Text(
                text = rateLine,
                style = MonoTabularStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
            )
            Text(
                text = res.treatmentNotes,
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = onApply,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("tag_btn_apply_ai"),
            ) {
                Text(stringResource(R.string.ai_apply_to_drawer))
            }
        }
    }
}

private fun decodeDownsampledBitmap(
    context: Context,
    uri: Uri,
    maxDim: Int,
): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
    } ?: return null
    val largest = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
    var sample = 1
    while (largest / (sample * 2) >= maxDim) {
        sample *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    return context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, opts)
    }
}
