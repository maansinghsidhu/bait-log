package com.northfield.baitlog.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.baitlog.R
import com.northfield.baitlog.domain.ChemicalCatalog
import com.northfield.baitlog.domain.ChemicalPreset
import com.northfield.baitlog.domain.DilutionRateMode
import com.northfield.baitlog.domain.EpaComplianceStatus
import com.northfield.baitlog.domain.EquipmentRig
import com.northfield.baitlog.domain.TankMixCalculation
import com.northfield.baitlog.ui.DoseDraftState
import com.northfield.baitlog.ui.theme.MonoTabularStyle
import java.util.Locale

@Composable
fun StickyEpaDoseDrawer(
    expanded: Boolean,
    draft: DoseDraftState,
    calculation: TankMixCalculation,
    onToggleExpanded: () -> Unit,
    onSelectPreset: (ChemicalPreset) -> Unit,
    onSelectRig: (EquipmentRig) -> Unit,
    onSelectRateMode: (DilutionRateMode) -> Unit,
    onUpdateFields: (
        tankGallons: String?,
        rateValue: String?,
        linearFeet: String?,
        activePct: String?,
        epaReg: String?,
        lotBatch: String?,
        targetPest: String?,
    ) -> Unit,
    onLogTreatment: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Persistent Anchored Handle Bar
            Surface(
                onClick = onToggleExpanded,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("tag_dose_drawer_handle"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Science,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.drawer_handle_title),
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${draft.chemicalName} · ${String.format(Locale.US, "%.2f", calculation.concentrateFlOz)} fl oz",
                                style = MonoTabularStyle.copy(
                                    fontSize = MaterialTheme.typography.labelMedium.fontSize,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier.testTag("tag_drawer_toggle_btn"),
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                            contentDescription = stringResource(R.string.drawer_expand_desc),
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 430.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // 1. Live Calculation Telemetry Output Card
                    DoseTelemetryOutputCard(
                        calculation = calculation,
                        rateMode = draft.rateMode,
                    )

                    // 2. Formulation Presets
                    Text(
                        text = stringResource(R.string.preset_label),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ChemicalCatalog.presets.forEach { preset ->
                            FilterChip(
                                selected = draft.presetId == preset.id,
                                onClick = { onSelectPreset(preset) },
                                label = {
                                    Text(
                                        text = preset.productName,
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tag_preset_${preset.id}"),
                            )
                        }
                    }

                    // 3. Equipment Rig Selector
                    Text(
                        text = stringResource(R.string.rig_label),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        EquipmentRig.entries.forEach { rig ->
                            val labelRes = when (rig) {
                                EquipmentRig.BG_1GAL -> R.string.rig_bg_1gal
                                EquipmentRig.BACKPACK_4GAL -> R.string.rig_backpack_4gal
                                EquipmentRig.TRUCK_50GAL -> R.string.rig_truck_50gal
                                EquipmentRig.POWER_100GAL -> R.string.rig_power_100gal
                                EquipmentRig.TRENCH_LINEAR -> R.string.rig_trench_linear
                            }
                            FilterChip(
                                selected = draft.rig == rig,
                                onClick = { onSelectRig(rig) },
                                label = { Text(stringResource(labelRes), maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tag_rig_${rig.id}"),
                            )
                        }
                    }

                    // 4. Dilution Rate Mode Selector
                    Text(
                        text = stringResource(R.string.rate_mode_label),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DilutionRateMode.entries.forEach { mode ->
                            val modeRes = when (mode) {
                                DilutionRateMode.FL_OZ_PER_1000_SQ_FT -> R.string.rate_mode_fl_oz_1000
                                DilutionRateMode.FL_OZ_PER_GAL -> R.string.rate_mode_fl_oz_gal
                                DilutionRateMode.PERCENT_FINISHED_SPRAY -> R.string.rate_mode_pct_spray
                                DilutionRateMode.LINEAR_FT_TRENCH -> R.string.rate_mode_trench
                            }
                            FilterChip(
                                selected = draft.rateMode == mode,
                                onClick = { onSelectRateMode(mode) },
                                label = { Text(stringResource(modeRes), maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tag_rate_mode_${mode.name}"),
                            )
                        }
                    }

                    // 5. Numeric Inputs Row (Tank gal, Target Rate, AI %)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = draft.tankGallonsText,
                            onValueChange = { onUpdateFields(it, null, null, null, null, null, null) },
                            label = { Text(stringResource(R.string.input_tank_gallons)) },
                            singleLine = true,
                            textStyle = MonoTabularStyle,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tag_input_tank_gal"),
                        )
                        OutlinedTextField(
                            value = draft.rateValueText,
                            onValueChange = { onUpdateFields(null, it, null, null, null, null, null) },
                            label = { Text(stringResource(R.string.input_rate_value)) },
                            singleLine = true,
                            textStyle = MonoTabularStyle,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tag_input_rate"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (draft.rateMode == DilutionRateMode.LINEAR_FT_TRENCH) {
                            OutlinedTextField(
                                value = draft.linearFeetText,
                                onValueChange = { onUpdateFields(null, null, it, null, null, null, null) },
                                label = { Text(stringResource(R.string.input_linear_feet)) },
                                singleLine = true,
                                textStyle = MonoTabularStyle,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tag_input_linear_ft"),
                            )
                        }
                        OutlinedTextField(
                            value = draft.activeIngredientPctText,
                            onValueChange = { onUpdateFields(null, null, null, it, null, null, null) },
                            label = { Text(stringResource(R.string.input_active_pct)) },
                            singleLine = true,
                            textStyle = MonoTabularStyle,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tag_input_ai_pct"),
                        )
                    }

                    // 6. EPA Reg #, Lot/Batch, Target Pest
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = draft.epaRegNumber,
                            onValueChange = { onUpdateFields(null, null, null, null, it, null, null) },
                            label = { Text(stringResource(R.string.input_epa_reg)) },
                            singleLine = true,
                            textStyle = MonoTabularStyle,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tag_input_epa_reg"),
                        )
                        OutlinedTextField(
                            value = draft.lotBatchNumber,
                            onValueChange = { onUpdateFields(null, null, null, null, null, it, null) },
                            label = { Text(stringResource(R.string.input_lot_batch)) },
                            singleLine = true,
                            textStyle = MonoTabularStyle,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tag_input_lot_batch"),
                        )
                    }

                    OutlinedTextField(
                        value = draft.targetPest,
                        onValueChange = { onUpdateFields(null, null, null, null, null, null, it) },
                        label = { Text(stringResource(R.string.input_target_pest)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tag_input_target_pest"),
                    )

                    Button(
                        onClick = onLogTreatment,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("tag_btn_log_treatment"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.cta_log_epa_treatment),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DoseTelemetryOutputCard(
    calculation: TankMixCalculation,
    rateMode: DilutionRateMode,
) {
    val isCompliant = calculation.complianceStatus == EpaComplianceStatus.WITHIN_LABEL
    val badgeBg = if (isCompliant) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val badgeFg = if (isCompliant) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }
    val badgeRes = when (calculation.complianceStatus) {
        EpaComplianceStatus.WITHIN_LABEL -> R.string.compliance_within_label
        EpaComplianceStatus.BELOW_MIN_LABEL -> R.string.compliance_below_min
        EpaComplianceStatus.EXCEEDS_MAX_LABEL -> R.string.compliance_exceeds_max
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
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
                Surface(
                    color = badgeBg,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.testTag("tag_compliance_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (isCompliant) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.height(14.dp),
                        )
                        Text(
                            text = stringResource(badgeRes),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                        )
                    }
                }
                Text(
                    text = "${String.format(Locale.US, "%.2f", calculation.effectiveFlOzPerGal)} fl oz/gal",
                    style = MonoTabularStyle.copy(
                        fontSize = MaterialTheme.typography.labelMedium.fontSize,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MetricCell(
                    label = stringResource(R.string.result_concentrate_label),
                    value = "${String.format(Locale.US, "%.2f", calculation.concentrateFlOz)} fl oz",
                    subValue = "${String.format(Locale.US, "%.0f", calculation.concentrateMl)} mL",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tag_result_concentrate"),
                )
                Spacer(modifier = Modifier.width(8.dp))
                MetricCell(
                    label = stringResource(R.string.result_water_fill_label),
                    value = "${String.format(Locale.US, "%.2f", calculation.waterFillGallons)} gal",
                    subValue = "${calculation.tankBatchesNeeded}x tank",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tag_result_water"),
                )
                Spacer(modifier = Modifier.width(8.dp))
                MetricCell(
                    label = stringResource(R.string.result_finished_ai_label),
                    value = "${String.format(Locale.US, "%.3f", calculation.finishedPctAi)}%",
                    subValue = if (rateMode == DilutionRateMode.LINEAR_FT_TRENCH) {
                        "${calculation.coverageLinearFt.toInt()} lin ft"
                    } else {
                        "${calculation.coverageSqFt.toInt()} sq ft"
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tag_result_finished_ai"),
                )
            }
        }
    }
}

@Composable
private fun MetricCell(
    label: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        AnimatedContent(targetState = value, label = "doseRoll") { target ->
            Text(
                text = target,
                style = MonoTabularStyle.copy(
                    fontSize = MaterialTheme.typography.titleMedium.fontSize,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                maxLines = 1,
            )
        }
        Text(
            text = subValue,
            style = MonoTabularStyle.copy(
                fontSize = MaterialTheme.typography.labelSmall.fontSize,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            maxLines = 1,
        )
    }
}
