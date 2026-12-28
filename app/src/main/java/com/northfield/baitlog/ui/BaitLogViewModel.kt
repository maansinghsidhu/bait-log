package com.northfield.baitlog.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.baitlog.BuildConfig
import com.northfield.baitlog.data.ai.EpaLabelExtractionResult
import com.northfield.baitlog.data.ai.FirebaseAiLabelRepository
import com.northfield.baitlog.data.ai.SampleScanMode
import com.northfield.baitlog.data.billing.AppTier
import com.northfield.baitlog.data.billing.BillingUiState
import com.northfield.baitlog.data.billing.PlayBillingRepository
import com.northfield.baitlog.data.local.BaitLogDatabase
import com.northfield.baitlog.data.local.BaitStationEntity
import com.northfield.baitlog.data.local.ChemicalInventoryEntity
import com.northfield.baitlog.data.local.EpaSprayLogEntity
import com.northfield.baitlog.data.local.ExclusionMarkerEntity
import com.northfield.baitlog.data.local.SitePropertyEntity
import com.northfield.baitlog.data.local.TechPreferences
import com.northfield.baitlog.data.local.TechPreferencesDataStore
import com.northfield.baitlog.data.local.WallSegmentEntity
import com.northfield.baitlog.data.sync.CloudSyncRepository
import com.northfield.baitlog.data.sync.CloudSyncState
import com.northfield.baitlog.domain.ApplicationMethod
import com.northfield.baitlog.domain.BaitLogBackupCoordinator
import com.northfield.baitlog.domain.CanvasEditMode
import com.northfield.baitlog.domain.ChemicalCatalog
import com.northfield.baitlog.domain.ChemicalPreset
import com.northfield.baitlog.domain.DilutionRateMode
import com.northfield.baitlog.domain.EntryPointType
import com.northfield.baitlog.domain.EpaComplianceStatus
import com.northfield.baitlog.domain.EquipmentRig
import com.northfield.baitlog.domain.PdfComplianceReportInput
import com.northfield.baitlog.domain.PerimeterMapCalculator
import com.northfield.baitlog.domain.SiteSummaryStats
import com.northfield.baitlog.domain.StationStatus
import com.northfield.baitlog.domain.TankMixCalculation
import com.northfield.baitlog.domain.TankMixCalculator
import com.northfield.baitlog.domain.TankMixInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class DoseDraftState(
    val presetId: String = ChemicalCatalog.presets.first().id,
    val chemicalName: String = ChemicalCatalog.presets.first().productName,
    val epaRegNumber: String = ChemicalCatalog.presets.first().epaRegNumber,
    val activeIngredient: String = ChemicalCatalog.presets.first().activeIngredient,
    val activeIngredientPctText: String = ChemicalCatalog.presets.first().activeIngredientPct.toString(),
    val lotBatchNumber: String = ChemicalCatalog.presets.first().defaultLotBatch,
    val targetPest: String = ChemicalCatalog.presets.first().defaultTargetPest,
    val applicationMethod: ApplicationMethod = ChemicalCatalog.presets.first().defaultMethod,
    val rig: EquipmentRig = ChemicalCatalog.presets.first().defaultRig,
    val rateMode: DilutionRateMode = ChemicalCatalog.presets.first().defaultRateMode,
    val tankGallonsText: String = ChemicalCatalog.presets.first().defaultRig.defaultGallons.toString(),
    val rateValueText: String = ChemicalCatalog.presets.first().defaultRateValue.toString(),
    val linearFeetText: String = "40",
    val labelMinFlOzPerGal: Double = ChemicalCatalog.presets.first().labelMinFlOzPerGal,
    val labelMaxFlOzPerGal: Double = ChemicalCatalog.presets.first().labelMaxFlOzPerGal,
) {
    fun calculate(): TankMixCalculation = TankMixCalculator.calculate(
        TankMixInput(
            tankGallons = tankGallonsText.toDoubleOrNull() ?: rig.defaultGallons,
            rateMode = rateMode,
            rateValue = rateValueText.toDoubleOrNull() ?: 0.0,
            activeIngredientPct = activeIngredientPctText.toDoubleOrNull() ?: 7.9,
            labelMinFlOzPerGal = labelMinFlOzPerGal,
            labelMaxFlOzPerGal = labelMaxFlOzPerGal,
            linearFeetTrench = linearFeetText.toDoubleOrNull() ?: 40.0,
        ),
    )
}

data class AiScanUiState(
    val isAnalyzing: Boolean = false,
    val result: EpaLabelExtractionResult? = null,
    val error: String? = null,
)

data class BaitLogUiState(
    val sites: List<SitePropertyEntity> = emptyList(),
    val activeSite: SitePropertyEntity? = null,
    val stations: List<BaitStationEntity> = emptyList(),
    val markers: List<ExclusionMarkerEntity> = emptyList(),
    val walls: List<WallSegmentEntity> = emptyList(),
    val sprayLogs: List<EpaSprayLogEntity> = emptyList(),
    val inventory: List<ChemicalInventoryEntity> = emptyList(),
    val siteStats: SiteSummaryStats = PerimeterMapCalculator.summarize(emptyList(), 0),
    val preferences: TechPreferences = TechPreferences(),
    val billingState: BillingUiState = BillingUiState(),
    val syncState: CloudSyncState = CloudSyncState(),
    val appTier: AppTier = AppTier.FREE,
    val canvasMode: CanvasEditMode = CanvasEditMode.PIN_BAIT,
    val selectedStationId: String? = null,
    val selectedMarkerId: String? = null,
    val pendingWallStart: Pair<Float, Float>? = null,
    val doseDrawerExpanded: Boolean = false,
    val doseDraft: DoseDraftState = DoseDraftState(),
    val calculation: TankMixCalculation = DoseDraftState().calculate(),
    val aiState: AiScanUiState = AiScanUiState(),
    val snackbarMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class BaitLogViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    private val db = BaitLogDatabase.getInstance(application)
    private val dao = db.dao()
    private val prefsStore = TechPreferencesDataStore(application)
    val billingRepository = PlayBillingRepository(application)
    private val aiRepository = FirebaseAiLabelRepository(application)
    private val syncRepository = CloudSyncRepository(application)
    private val backupCoordinator = BaitLogBackupCoordinator(dao)

    private val canvasModeFlow = MutableStateFlow(
        savedStateHandle.get<String>(KEY_CANVAS_MODE)?.let {
            runCatching { CanvasEditMode.valueOf(it) }.getOrNull()
        } ?: CanvasEditMode.PIN_BAIT,
    )
    private val selectedStationIdFlow = MutableStateFlow(savedStateHandle.get<String>(KEY_SELECTED_STATION))
    private val selectedMarkerIdFlow = MutableStateFlow(savedStateHandle.get<String>(KEY_SELECTED_MARKER))
    private val pendingWallStartFlow = MutableStateFlow<Pair<Float, Float>?>(null)
    private val drawerExpandedFlow = MutableStateFlow(savedStateHandle[KEY_DRAWER_EXPANDED] ?: false)
    private val debugProOverrideFlow = MutableStateFlow<Boolean?>(null)
    private val doseDraftFlow = MutableStateFlow(restoreDoseDraft())
    private val aiStateFlow = MutableStateFlow(AiScanUiState())
    private val snackbarFlow = MutableStateFlow<String?>(null)

    private val activeSiteIdFlow = combine(
        dao.observeSites(),
        prefsStore.preferencesFlow,
    ) { sites, prefs ->
        sites.firstOrNull { it.id == prefs.selectedSiteId }?.id ?: sites.firstOrNull()?.id.orEmpty()
    }

    private val activeSiteSpatialFlow = activeSiteIdFlow.flatMapLatest { siteId ->
        if (siteId.isBlank()) {
            flowOf(Triple(emptyList<BaitStationEntity>(), emptyList<ExclusionMarkerEntity>(), emptyList<WallSegmentEntity>()))
        } else {
            combine(
                dao.observeStationsForSite(siteId),
                dao.observeMarkersForSite(siteId),
                dao.observeWallsForSite(siteId),
            ) { stations, markers, walls ->
                Triple(stations, markers, walls)
            }
        }
    }

    private val coreDataFlow = combine(
        dao.observeSites(),
        activeSiteIdFlow,
        activeSiteSpatialFlow,
        dao.observeAllSprayLogs(),
        dao.observeInventory(),
    ) { sites, activeId, spatial, logs, inventory ->
        CoreDbSnapshot(
            sites = sites,
            activeSite = sites.firstOrNull { it.id == activeId },
            stations = spatial.first,
            markers = spatial.second,
            walls = spatial.third,
            sprayLogs = logs,
            inventory = inventory,
        )
    }

    private val externalInfraFlow = combine(
        prefsStore.preferencesFlow,
        debugProOverrideFlow,
        billingRepository.state,
        syncRepository.state,
    ) { prefs, debugOverride, billing, sync ->
        val effectivePrefs = if (debugOverride != null) {
            prefs.copy(debugProPreview = debugOverride)
        } else {
            prefs
        }
        Triple(effectivePrefs, billing, sync)
    }

    private val uiInteractionFlow = combine(
        canvasModeFlow,
        selectedStationIdFlow,
        selectedMarkerIdFlow,
        pendingWallStartFlow,
        drawerExpandedFlow,
    ) { mode, stId, mkId, wallStart, drawerExpanded ->
        UiInteractionSnapshot(mode, stId, mkId, wallStart, drawerExpanded)
    }

    val uiState: StateFlow<BaitLogUiState> = combine(
        coreDataFlow,
        externalInfraFlow,
        uiInteractionFlow,
        doseDraftFlow,
        combine(aiStateFlow, snackbarFlow) { ai, msg -> ai to msg },
    ) { core, infra, ui, draft, aiAndMsg ->
        val (prefs, billing, sync) = infra
        val isPro = billing.hasPlayProEntitlement || (BuildConfig.DEBUG && prefs.debugProPreview)
        val stats = PerimeterMapCalculator.summarize(
            statuses = core.stations.map {
                runCatching { StationStatus.valueOf(it.status) }.getOrDefault(StationStatus.INTACT)
            },
            openEntryPoints = core.markers.count { !it.repaired },
        )
        BaitLogUiState(
            sites = core.sites,
            activeSite = core.activeSite,
            stations = core.stations,
            markers = core.markers,
            walls = core.walls,
            sprayLogs = core.sprayLogs,
            inventory = core.inventory,
            siteStats = stats,
            preferences = prefs,
            billingState = billing,
            syncState = sync,
            appTier = if (isPro) AppTier.PRO else AppTier.FREE,
            canvasMode = ui.mode,
            selectedStationId = ui.selectedStationId,
            selectedMarkerId = ui.selectedMarkerId,
            pendingWallStart = ui.pendingWallStart,
            doseDrawerExpanded = ui.drawerExpanded,
            doseDraft = draft,
            calculation = draft.calculate(),
            aiState = aiAndMsg.first,
            snackbarMessage = aiAndMsg.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BaitLogUiState(),
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            BaitLogDatabase.seedDefaultDataIfEmpty(dao)
        }
        billingRepository.connectAndRefresh()
        syncRepository.refreshAuthState()
    }

    fun onResumeRefresh() {
        billingRepository.refreshPurchases()
        syncRepository.refreshAuthState()
    }

    fun setCanvasMode(mode: CanvasEditMode) {
        canvasModeFlow.value = mode
        savedStateHandle[KEY_CANVAS_MODE] = mode.name
        pendingWallStartFlow.value = null
    }

    fun selectStation(stationId: String?) {
        selectedStationIdFlow.value = stationId
        savedStateHandle[KEY_SELECTED_STATION] = stationId
        selectedMarkerIdFlow.value = null
        savedStateHandle[KEY_SELECTED_MARKER] = null
    }

    fun selectMarker(markerId: String?) {
        selectedMarkerIdFlow.value = markerId
        savedStateHandle[KEY_SELECTED_MARKER] = markerId
        selectedStationIdFlow.value = null
        savedStateHandle[KEY_SELECTED_STATION] = null
    }

    fun onCanvasTapped(
        normX: Float,
        normY: Float,
    ) {
        val activeSite = uiState.value.activeSite ?: return
        val clampedX = normX.coerceIn(0.04f, 0.96f)
        val clampedY = normY.coerceIn(0.04f, 0.96f)

        when (canvasModeFlow.value) {
            CanvasEditMode.PIN_BAIT -> dropBaitStationAt(activeSite.id, clampedX, clampedY)
            CanvasEditMode.CYCLE_STATUS -> {
                val nearest = findNearestStation(clampedX, clampedY)
                if (nearest != null) {
                    cycleStationStatus(nearest)
                }
            }
            CanvasEditMode.MARK_ENTRY -> dropEntryMarkerAt(activeSite.id, clampedX, clampedY)
            CanvasEditMode.DRAW_WALL -> {
                val start = pendingWallStartFlow.value
                if (start == null) {
                    pendingWallStartFlow.value = clampedX to clampedY
                } else {
                    pendingWallStartFlow.value = null
                    viewModelScope.launch(Dispatchers.IO) {
                        dao.upsertWall(
                            WallSegmentEntity(
                                id = "wall-${UUID.randomUUID()}",
                                siteId = activeSite.id,
                                startX = start.first,
                                startY = start.second,
                                endX = clampedX,
                                endY = clampedY,
                            ),
                        )
                    }
                }
            }
        }
    }

    fun dropStationQuickButton() {
        val activeSite = uiState.value.activeSite ?: return
        val count = uiState.value.stations.size
        val angleIdx = count % 8
        val normX = (0.22f + (angleIdx % 4) * 0.18f).coerceIn(0.1f, 0.9f)
        val normY = (0.30f + (angleIdx / 4) * 0.36f).coerceIn(0.1f, 0.9f)
        dropBaitStationAt(activeSite.id, normX, normY)
    }

    private fun dropBaitStationAt(
        siteId: String,
        normX: Float,
        normY: Float,
    ) {
        val code = PerimeterMapCalculator.nextStationCode(uiState.value.stations.map { it.code })
        val newStation = BaitStationEntity(
            id = "st-${UUID.randomUUID()}",
            siteId = siteId,
            code = code,
            normX = normX,
            normY = normY,
            status = StationStatus.INTACT.name,
            notes = "",
            lastCheckedEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertStation(newStation)
            selectedStationIdFlow.value = newStation.id
        }
    }

    private fun dropEntryMarkerAt(
        siteId: String,
        normX: Float,
        normY: Float,
    ) {
        val code = PerimeterMapCalculator.nextEntryCode(uiState.value.markers.map { it.code })
        val marker = ExclusionMarkerEntity(
            id = "ex-${UUID.randomUUID()}",
            siteId = siteId,
            code = code,
            normX = normX,
            normY = normY,
            type = EntryPointType.FOUNDATION_GAP.name,
            repaired = false,
            notes = "",
        )
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertMarker(marker)
            selectedMarkerIdFlow.value = marker.id
        }
    }

    fun cycleStationStatus(station: BaitStationEntity) {
        val current = runCatching { StationStatus.valueOf(station.status) }.getOrDefault(StationStatus.INTACT)
        val next = current.nextStatus()
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertStation(
                station.copy(
                    status = next.name,
                    lastCheckedEpochMs = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun updateStationNotes(
        station: BaitStationEntity,
        notes: String,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertStation(station.copy(notes = notes))
        }
    }

    fun deleteStation(stationId: String) {
        selectedStationIdFlow.value = null
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteStation(stationId)
        }
    }

    fun toggleMarkerRepaired(marker: ExclusionMarkerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertMarker(marker.copy(repaired = !marker.repaired))
        }
    }

    fun cycleMarkerType(marker: ExclusionMarkerEntity) {
        val curr = runCatching { EntryPointType.valueOf(marker.type) }.getOrDefault(EntryPointType.FOUNDATION_GAP)
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertMarker(marker.copy(type = curr.nextType().name))
        }
    }

    fun deleteMarker(markerId: String) {
        selectedMarkerIdFlow.value = null
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteMarker(markerId)
        }
    }

    fun clearWallsForActiveSite() {
        val siteId = uiState.value.activeSite?.id ?: return
        viewModelScope.launch(Dispatchers.IO) {
            dao.clearWallsForSite(siteId)
        }
    }

    fun selectSite(siteId: String) {
        selectedStationIdFlow.value = null
        selectedMarkerIdFlow.value = null
        viewModelScope.launch {
            prefsStore.setSelectedSiteId(siteId)
        }
    }

    fun createSite(
        name: String,
        address: String,
    ) {
        if (name.isBlank()) return
        val newId = "site-${UUID.randomUUID()}"
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertSite(
                SitePropertyEntity(
                    id = newId,
                    name = name.trim(),
                    address = address.trim(),
                    perimeterWidthFt = 140.0,
                    perimeterDepthFt = 95.0,
                    updatedAtEpochMs = System.currentTimeMillis(),
                ),
            )
            prefsStore.setSelectedSiteId(newId)
        }
    }

    fun setDoseDrawerExpanded(expanded: Boolean) {
        drawerExpandedFlow.value = expanded
        savedStateHandle[KEY_DRAWER_EXPANDED] = expanded
    }

    fun applyPreset(preset: ChemicalPreset) {
        val next = DoseDraftState(
            presetId = preset.id,
            chemicalName = preset.productName,
            epaRegNumber = preset.epaRegNumber,
            activeIngredient = preset.activeIngredient,
            activeIngredientPctText = preset.activeIngredientPct.toString(),
            lotBatchNumber = preset.defaultLotBatch,
            targetPest = preset.defaultTargetPest,
            applicationMethod = preset.defaultMethod,
            rig = preset.defaultRig,
            rateMode = preset.defaultRateMode,
            tankGallonsText = preset.defaultRig.defaultGallons.toString(),
            rateValueText = preset.defaultRateValue.toString(),
            linearFeetText = "40",
            labelMinFlOzPerGal = preset.labelMinFlOzPerGal,
            labelMaxFlOzPerGal = preset.labelMaxFlOzPerGal,
        )
        doseDraftFlow.value = next
        persistDoseDraft(next)
    }

    fun applyShortcutPreset(presetId: String) {
        val preset = ChemicalCatalog.byIdOrDefault(presetId)
        applyPreset(preset)
        setDoseDrawerExpanded(true)
    }

    fun selectRig(rig: EquipmentRig) {
        doseDraftFlow.update {
            val nextMode = if (rig == EquipmentRig.TRENCH_LINEAR) {
                DilutionRateMode.LINEAR_FT_TRENCH
            } else if (it.rateMode == DilutionRateMode.LINEAR_FT_TRENCH) {
                DilutionRateMode.FL_OZ_PER_GAL
            } else {
                it.rateMode
            }
            it.copy(
                rig = rig,
                rateMode = nextMode,
                tankGallonsText = rig.defaultGallons.toString(),
            ).also(::persistDoseDraft)
        }
    }

    fun selectRateMode(mode: DilutionRateMode) {
        doseDraftFlow.update { it.copy(rateMode = mode).also(::persistDoseDraft) }
    }

    fun updateDoseFields(
        tankGallons: String? = null,
        rateValue: String? = null,
        linearFeet: String? = null,
        activePct: String? = null,
        epaReg: String? = null,
        lotBatch: String? = null,
        targetPest: String? = null,
    ) {
        doseDraftFlow.update { cur ->
            cur.copy(
                tankGallonsText = tankGallons ?: cur.tankGallonsText,
                rateValueText = rateValue ?: cur.rateValueText,
                linearFeetText = linearFeet ?: cur.linearFeetText,
                activeIngredientPctText = activePct ?: cur.activeIngredientPctText,
                epaRegNumber = epaReg ?: cur.epaRegNumber,
                lotBatchNumber = lotBatch ?: cur.lotBatchNumber,
                targetPest = targetPest ?: cur.targetPest,
            ).also(::persistDoseDraft)
        }
    }

    fun logCurrentTreatment(toastText: String) {
        val snapshot = uiState.value
        val site = snapshot.activeSite ?: return
        val draft = snapshot.doseDraft
        val calc = snapshot.calculation

        val coverage = if (draft.rateMode == DilutionRateMode.LINEAR_FT_TRENCH) {
            "${calc.coverageLinearFt.toInt()} linear ft"
        } else {
            "${calc.coverageSqFt.toInt()} sq ft"
        }

        val entry = EpaSprayLogEntity(
            id = "log-${UUID.randomUUID()}",
            siteId = site.id,
            siteName = site.name,
            chemicalName = draft.chemicalName.ifBlank { "Custom EPA Formulation" },
            epaRegNumber = draft.epaRegNumber.ifBlank { "UNSPECIFIED" },
            activeIngredient = draft.activeIngredient.ifBlank { "Active Ingredient" },
            activeIngredientPct = draft.activeIngredientPctText.toDoubleOrNull() ?: 0.0,
            lotBatchNumber = draft.lotBatchNumber.ifBlank { "N/A" },
            targetPest = draft.targetPest.ifBlank { "General Perimeter Pests" },
            applicationMethod = draft.applicationMethod.displayLabel,
            rigName = draft.rig.name,
            tankGallons = calc.totalSolutionGallons,
            concentrateFlOz = calc.concentrateFlOz,
            concentrateMl = calc.concentrateMl,
            finishedPctAi = calc.finishedPctAi,
            coverageLabel = coverage,
            compliantWithLabel = calc.complianceStatus == EpaComplianceStatus.WITHIN_LABEL,
            loggedAtEpochMs = System.currentTimeMillis(),
        )

        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertSprayLog(entry)
            val invItem = snapshot.inventory.firstOrNull {
                it.epaRegNumber == entry.epaRegNumber || it.productName == entry.chemicalName
            }
            if (invItem != null) {
                dao.upsertInventory(
                    invItem.copy(
                        remainingFlOz = (invItem.remainingFlOz - entry.concentrateFlOz).coerceAtLeast(0.0),
                    ),
                )
            }
        }
        snackbarFlow.value = toastText
    }

    fun analyzeWithAi(
        bitmap: Bitmap?,
        sampleMode: SampleScanMode,
    ) {
        aiStateFlow.value = AiScanUiState(isAnalyzing = true)
        viewModelScope.launch {
            val result = runCatching {
                aiRepository.analyzeLabelOrEvidence(bitmap, sampleMode)
            }
            result.onSuccess { extraction ->
                aiStateFlow.value = AiScanUiState(isAnalyzing = false, result = extraction)
            }.onFailure { err ->
                aiStateFlow.value = AiScanUiState(
                    isAnalyzing = false,
                    error = err.localizedMessage ?: "Extraction failed",
                )
            }
        }
    }

    fun applyAiExtractionToDrawer() {
        val ext = aiStateFlow.value.result ?: return
        doseDraftFlow.update { cur ->
            cur.copy(
                chemicalName = ext.productName,
                epaRegNumber = ext.epaRegNumber,
                activeIngredient = ext.activeIngredient,
                activeIngredientPctText = ext.activeIngredientPct.toString(),
                targetPest = ext.targetPests,
                rateValueText = ext.minRateFlOzPerGal.toString(),
                rateMode = DilutionRateMode.FL_OZ_PER_GAL,
                labelMinFlOzPerGal = ext.minRateFlOzPerGal,
                labelMaxFlOzPerGal = ext.maxRateFlOzPerGal.coerceAtLeast(ext.minRateFlOzPerGal),
            ).also(::persistDoseDraft)
        }
        setDoseDrawerExpanded(true)
        snackbarFlow.value = "Applied ${ext.productName} (EPA ${ext.epaRegNumber}) to Dose Drawer."
    }

    fun saveTechProfile(
        name: String,
        license: String,
        company: String,
    ) {
        viewModelScope.launch {
            prefsStore.updateProfile(name, license, company)
            snackbarFlow.value = "Applicator credentials saved."
        }
    }

    fun toggleDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setDynamicColor(enabled) }
    }

    fun toggleDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        debugProOverrideFlow.value = enabled
        viewModelScope.launch { prefsStore.setDebugProPreview(enabled) }
    }

    fun signInWithGoogle(activityContext: android.content.Context) {
        viewModelScope.launch {
            syncRepository.signInWithGoogle(activityContext)
        }
    }

    fun signOut() {
        syncRepository.signOut()
    }

    fun deleteAccountAndCloudData() {
        viewModelScope.launch {
            val res = syncRepository.deleteAccountAndCloudData()
            res.onSuccess {
                prefsStore.setLastSyncedEpochMs(0L)
                snackbarFlow.value = "Cloud account & synced records deleted."
            }.onFailure { err ->
                snackbarFlow.value = err.localizedMessage ?: "Unable to delete cloud account offline."
            }
        }
    }

    fun syncNow() {
        if (uiState.value.appTier != AppTier.PRO) {
            snackbarFlow.value = "BaitLog Pro required for Cloud Sync."
            return
        }
        viewModelScope.launch {
            val sites = withContext(Dispatchers.IO) { dao.getAllSites() }
            val logs = withContext(Dispatchers.IO) { dao.getAllSprayLogs() }
            val res = syncRepository.syncRecordsToCloud(sites, logs)
            res.onSuccess { syncedAt ->
                prefsStore.setLastSyncedEpochMs(syncedAt)
            }
        }
    }

    fun buildLogsCsvText(): String = backupCoordinator.buildLogsCsvText(uiState.value.sprayLogs)

    fun buildSiteMapShareText(): String = backupCoordinator.buildSiteMapShareText(uiState.value)

    suspend fun exportBackupJsonString(): String = backupCoordinator.exportBackupJsonString()

    fun importBackupJsonBytes(bytes: ByteArray) {
        viewModelScope.launch {
            snackbarFlow.value = backupCoordinator.importBackupJsonBytes(bytes)
        }
    }

    fun buildPdfInput(): PdfComplianceReportInput = backupCoordinator.buildPdfInput(uiState.value)

    fun showMessage(msg: String) {
        snackbarFlow.value = msg
    }

    fun clearSnackbar() {
        snackbarFlow.value = null
    }

    private fun findNearestStation(
        normX: Float,
        normY: Float,
    ): BaitStationEntity? = uiState.value.stations.minByOrNull { st ->
        val dx = st.normX - normX
        val dy = st.normY - normY
        dx * dx + dy * dy
    }?.takeIf { st ->
        val dx = st.normX - normX
        val dy = st.normY - normY
        dx * dx + dy * dy < 0.015f
    }

    override fun onCleared() {
        super.onCleared()
        billingRepository.close()
    }

    private data class CoreDbSnapshot(
        val sites: List<SitePropertyEntity>,
        val activeSite: SitePropertyEntity?,
        val stations: List<BaitStationEntity>,
        val markers: List<ExclusionMarkerEntity>,
        val walls: List<WallSegmentEntity>,
        val sprayLogs: List<EpaSprayLogEntity>,
        val inventory: List<ChemicalInventoryEntity>,
    )

    private fun restoreDoseDraft(): DoseDraftState {
        val base = DoseDraftState()
        val presetId = savedStateHandle.get<String>(KEY_DRAFT_PRESET) ?: return base
        return base.copy(
            presetId = presetId,
            chemicalName = savedStateHandle[KEY_DRAFT_CHEM] ?: base.chemicalName,
            epaRegNumber = savedStateHandle[KEY_DRAFT_EPA] ?: base.epaRegNumber,
            tankGallonsText = savedStateHandle[KEY_DRAFT_TANK] ?: base.tankGallonsText,
            rateValueText = savedStateHandle[KEY_DRAFT_RATE] ?: base.rateValueText,
            linearFeetText = savedStateHandle[KEY_DRAFT_LINEAR] ?: base.linearFeetText,
            lotBatchNumber = savedStateHandle[KEY_DRAFT_LOT] ?: base.lotBatchNumber,
            targetPest = savedStateHandle[KEY_DRAFT_PEST] ?: base.targetPest,
        )
    }

    private fun persistDoseDraft(draft: DoseDraftState) {
        savedStateHandle[KEY_DRAFT_PRESET] = draft.presetId
        savedStateHandle[KEY_DRAFT_CHEM] = draft.chemicalName
        savedStateHandle[KEY_DRAFT_EPA] = draft.epaRegNumber
        savedStateHandle[KEY_DRAFT_TANK] = draft.tankGallonsText
        savedStateHandle[KEY_DRAFT_RATE] = draft.rateValueText
        savedStateHandle[KEY_DRAFT_LINEAR] = draft.linearFeetText
        savedStateHandle[KEY_DRAFT_LOT] = draft.lotBatchNumber
        savedStateHandle[KEY_DRAFT_PEST] = draft.targetPest
    }

    private data class UiInteractionSnapshot(
        val mode: CanvasEditMode,
        val selectedStationId: String?,
        val selectedMarkerId: String?,
        val pendingWallStart: Pair<Float, Float>?,
        val drawerExpanded: Boolean,
    )

    private companion object {
        const val KEY_CANVAS_MODE = "canvas_mode"
        const val KEY_SELECTED_STATION = "selected_station"
        const val KEY_SELECTED_MARKER = "selected_marker"
        const val KEY_DRAWER_EXPANDED = "drawer_expanded"
        const val KEY_DRAFT_PRESET = "draft_preset"
        const val KEY_DRAFT_CHEM = "draft_chem"
        const val KEY_DRAFT_EPA = "draft_epa"
        const val KEY_DRAFT_TANK = "draft_tank"
        const val KEY_DRAFT_RATE = "draft_rate"
        const val KEY_DRAFT_LINEAR = "draft_linear"
        const val KEY_DRAFT_LOT = "draft_lot"
        const val KEY_DRAFT_PEST = "draft_pest"
    }
}
