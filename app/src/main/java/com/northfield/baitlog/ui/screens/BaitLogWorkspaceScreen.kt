package com.northfield.baitlog.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.baitlog.R
import com.northfield.baitlog.data.billing.AppTier
import com.northfield.baitlog.data.local.BaitStationEntity
import com.northfield.baitlog.data.local.ExclusionMarkerEntity
import com.northfield.baitlog.domain.CanvasEditMode
import com.northfield.baitlog.domain.EntryPointType
import com.northfield.baitlog.domain.StationStatus
import com.northfield.baitlog.ui.BaitLogUiState
import com.northfield.baitlog.ui.BaitLogViewModel
import com.northfield.baitlog.ui.components.SitePerimeterCanvas
import com.northfield.baitlog.ui.components.StickyEpaDoseDrawer
import com.northfield.baitlog.ui.theme.BaitLogStatusColors
import com.northfield.baitlog.ui.theme.MonoTabularStyle

@Composable
fun BaitLogWorkspaceScreen(
    uiState: BaitLogUiState,
    viewModel: BaitLogViewModel,
    onOpenLogbook: () -> Unit,
    onOpenAiScanner: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSiteDialog: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var zoomResetTrigger by rememberSaveable { mutableIntStateOf(0) }
    val treatmentLoggedMsg = stringResource(R.string.toast_treatment_logged)

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            PrecisionHeaderBar(
                siteName = uiState.activeSite?.name ?: "BaitLog",
                totalStations = uiState.siteStats.totalStations,
                partialCount = uiState.siteStats.partialCount,
                emptyCount = uiState.siteStats.emptyCount,
                isPro = uiState.appTier == AppTier.PRO,
                onOpenSiteDialog = onOpenSiteDialog,
                onOpenAiScanner = onOpenAiScanner,
                onOpenLogbook = onOpenLogbook,
                onOpenSettings = onOpenSettings,
            )
        },
        bottomBar = {
            StickyEpaDoseDrawer(
                expanded = uiState.doseDrawerExpanded,
                draft = uiState.doseDraft,
                calculation = uiState.calculation,
                onToggleExpanded = { viewModel.setDoseDrawerExpanded(!uiState.doseDrawerExpanded) },
                onSelectPreset = viewModel::applyPreset,
                onSelectRig = viewModel::selectRig,
                onSelectRateMode = viewModel::selectRateMode,
                onUpdateFields = viewModel::updateDoseFields,
                onLogTreatment = { viewModel.logCurrentTreatment(treatmentLoggedMsg) },
            )
        },
    ) { innerPadding ->
        WorkspaceBody(
            innerPadding = innerPadding,
            uiState = uiState,
            viewModel = viewModel,
            zoomResetTrigger = zoomResetTrigger,
            onResetZoom = { zoomResetTrigger++ },
        )
    }
}

@Composable
private fun WorkspaceBody(
    innerPadding: PaddingValues,
    uiState: BaitLogUiState,
    viewModel: BaitLogViewModel,
    zoomResetTrigger: Int,
    onResetZoom: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
    ) {
        CanvasModeToolbar(
            currentMode = uiState.canvasMode,
            onSelectMode = viewModel::setCanvasMode,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp),
        ) {
            SitePerimeterCanvas(
                stations = uiState.stations,
                markers = uiState.markers,
                walls = uiState.walls,
                selectedStationId = uiState.selectedStationId,
                selectedMarkerId = uiState.selectedMarkerId,
                pendingWallStart = uiState.pendingWallStart,
                editMode = uiState.canvasMode,
                zoomResetTrigger = zoomResetTrigger,
                onCanvasTap = viewModel::onCanvasTapped,
                onStationTap = { station ->
                    if (uiState.canvasMode == CanvasEditMode.CYCLE_STATUS) {
                        viewModel.cycleStationStatus(station)
                    } else {
                        viewModel.selectStation(station.id)
                    }
                },
                onMarkerTap = { marker -> viewModel.selectMarker(marker.id) },
                modifier = Modifier.fillMaxSize(),
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = viewModel::dropStationQuickButton,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tag_btn_drop_pin"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddLocationAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = stringResource(R.string.canvas_drop_station_btn), maxLines = 1)
                        }
                        IconButton(
                            onClick = onResetZoom,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tag_btn_reset_zoom"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CenterFocusStrong,
                                contentDescription = stringResource(R.string.canvas_reset_zoom),
                            )
                        }
                    }
                }
            }
        }

        val selectedStation = uiState.stations.firstOrNull { it.id == uiState.selectedStationId }
        val selectedMarker = uiState.markers.firstOrNull { it.id == uiState.selectedMarkerId }

        if (selectedStation != null) {
            SelectedStationBar(
                station = selectedStation,
                onCycleStatus = { viewModel.cycleStationStatus(selectedStation) },
                onUpdateNotes = { notes -> viewModel.updateStationNotes(selectedStation, notes) },
                onDelete = { viewModel.deleteStation(selectedStation.id) },
            )
        } else if (selectedMarker != null) {
            SelectedMarkerBar(
                marker = selectedMarker,
                onCycleType = { viewModel.cycleMarkerType(selectedMarker) },
                onToggleRepaired = { viewModel.toggleMarkerRepaired(selectedMarker) },
                onDelete = { viewModel.deleteMarker(selectedMarker.id) },
            )
        }

        StationQuickPillStrip(
            stations = uiState.stations,
            selectedStationId = uiState.selectedStationId,
            onSelectOrCycle = { station ->
                if (uiState.selectedStationId == station.id) {
                    viewModel.cycleStationStatus(station)
                } else {
                    viewModel.selectStation(station.id)
                }
            },
        )
    }
}

@Composable
private fun CanvasModeToolbar(
    currentMode: CanvasEditMode,
    onSelectMode: (CanvasEditMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CanvasModeChip(
            selected = currentMode == CanvasEditMode.PIN_BAIT,
            label = stringResource(R.string.canvas_mode_pin),
            tag = "tag_mode_pin",
            onClick = { onSelectMode(CanvasEditMode.PIN_BAIT) },
        )
        CanvasModeChip(
            selected = currentMode == CanvasEditMode.CYCLE_STATUS,
            label = stringResource(R.string.canvas_mode_cycle),
            tag = "tag_mode_cycle",
            onClick = { onSelectMode(CanvasEditMode.CYCLE_STATUS) },
        )
        CanvasModeChip(
            selected = currentMode == CanvasEditMode.MARK_ENTRY,
            label = stringResource(R.string.canvas_mode_entry),
            tag = "tag_mode_entry",
            onClick = { onSelectMode(CanvasEditMode.MARK_ENTRY) },
        )
        CanvasModeChip(
            selected = currentMode == CanvasEditMode.DRAW_WALL,
            label = stringResource(R.string.canvas_mode_wall),
            tag = "tag_mode_wall",
            onClick = { onSelectMode(CanvasEditMode.DRAW_WALL) },
        )
    }
}

@Composable
private fun PrecisionHeaderBar(
    siteName: String,
    totalStations: Int,
    partialCount: Int,
    emptyCount: Int,
    isPro: Boolean,
    onOpenSiteDialog: () -> Unit,
    onOpenAiScanner: () -> Unit,
    onOpenLogbook: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    onClick = onOpenSiteDialog,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tag_site_chip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = siteName,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (isPro) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = MaterialTheme.shapes.extraSmall,
                                    ) {
                                        Text(
                                            text = "PRO",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = stringResource(
                                    R.string.site_summary_counts,
                                    totalStations,
                                    partialCount,
                                    emptyCount,
                                ),
                                style = MonoTabularStyle.copy(
                                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = onOpenAiScanner,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tag_btn_ai_scan"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DocumentScanner,
                        contentDescription = stringResource(R.string.header_ai_scan_desc),
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                }
                IconButton(
                    onClick = onOpenLogbook,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tag_btn_logbook"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Assignment,
                        contentDescription = stringResource(R.string.header_logbook_desc),
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tag_btn_settings"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.header_settings_desc),
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun CanvasModeChip(
    selected: Boolean,
    label: String,
    tag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(tag),
    )
}

@Composable
private fun StationQuickPillStrip(
    stations: List<BaitStationEntity>,
    selectedStationId: String?,
    onSelectOrCycle: (BaitStationEntity) -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        stations.forEach { station ->
            val status = runCatching { StationStatus.valueOf(station.status) }.getOrDefault(StationStatus.INTACT)
            val dotColor = when (status) {
                StationStatus.INTACT -> BaitLogStatusColors.intact(isDark)
                StationStatus.PARTIAL_FEED -> BaitLogStatusColors.partialFeed(isDark)
                StationStatus.EMPTY -> BaitLogStatusColors.empty(isDark)
                StationStatus.DAMAGED -> BaitLogStatusColors.damaged(isDark)
            }
            val selected = station.id == selectedStationId
            Surface(
                onClick = { onSelectOrCycle(station) },
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                border = BorderStroke(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant,
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tag_station_pill_${station.code}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                    Text(
                        text = station.code,
                        style = MonoTabularStyle.copy(
                            fontSize = MaterialTheme.typography.labelMedium.fontSize,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedStationBar(
    station: BaitStationEntity,
    onCycleStatus: () -> Unit,
    onUpdateNotes: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val status = runCatching { StationStatus.valueOf(station.status) }.getOrDefault(StationStatus.INTACT)
    val statusLabel = when (status) {
        StationStatus.INTACT -> stringResource(R.string.station_status_intact)
        StationStatus.PARTIAL_FEED -> stringResource(R.string.station_status_partial)
        StationStatus.EMPTY -> stringResource(R.string.station_status_empty)
        StationStatus.DAMAGED -> stringResource(R.string.station_status_damaged)
    }
    var notesDraft by remember(station.id, station.notes) { mutableStateOf(station.notes) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${stringResource(R.string.station_inspector_title, station.code)} · $statusLabel",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tag_selected_station_status"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(
                        onClick = onCycleStatus,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tag_btn_cycle_selected_station"),
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.station_cycle_cta))
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tag_btn_delete_station"),
                    ) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.station_delete_cta),
                        )
                    }
                }
            }
            OutlinedTextField(
                value = notesDraft,
                onValueChange = {
                    notesDraft = it
                    onUpdateNotes(it)
                },
                label = { Text(stringResource(R.string.station_notes_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SelectedMarkerBar(
    marker: ExclusionMarkerEntity,
    onCycleType: () -> Unit,
    onToggleRepaired: () -> Unit,
    onDelete: () -> Unit,
) {
    val typeEnum = runCatching { EntryPointType.valueOf(marker.type) }.getOrDefault(EntryPointType.FOUNDATION_GAP)
    val typeRes = when (typeEnum) {
        EntryPointType.FOUNDATION_GAP -> R.string.entry_type_foundation_gap
        EntryPointType.UTILITY_CONDUIT -> R.string.entry_type_utility_conduit
        EntryPointType.DOOR_SWEEP -> R.string.entry_type_door_sweep
        EntryPointType.ROOF_VENT -> R.string.entry_type_roof_vent
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${marker.code} · ${stringResource(typeRes)}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = stringResource(R.string.station_delete_cta))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(
                    onClick = onCycleType,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.station_cycle_cta))
                }
                OutlinedButton(
                    onClick = onToggleRepaired,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.entry_repaired_label))
                }
            }
        }
    }
}

@Composable
fun SiteSwitcherDialog(
    uiState: BaitLogUiState,
    onSelectSite: (String) -> Unit,
    onCreateSite: (name: String, address: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var nameDraft by rememberSaveable { mutableStateOf("") }
    var addressDraft by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.site_switcher_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.sites.forEach { site ->
                    val selected = site.id == uiState.activeSite?.id
                    Surface(
                        onClick = {
                            onSelectSite(site.id)
                            onDismiss()
                        },
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(site.name, style = MaterialTheme.typography.titleSmall)
                            if (site.address.isNotBlank()) {
                                Text(
                                    site.address,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text(stringResource(R.string.site_name_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_input_new_site_name"),
                )
                OutlinedTextField(
                    value = addressDraft,
                    onValueChange = { addressDraft = it },
                    label = { Text(stringResource(R.string.site_address_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_input_new_site_address"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameDraft.isNotBlank()) {
                        onCreateSite(nameDraft, addressDraft)
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { testTagsAsResourceId = true }
                    .testTag("tag_btn_create_site"),
            ) {
                Text(stringResource(R.string.site_create_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { testTagsAsResourceId = true },
            ) {
                Text(stringResource(R.string.close_cta))
            }
        },
    )
}
