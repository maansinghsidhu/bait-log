package com.northfield.baitlog.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.northfield.baitlog.domain.BackupImportResult
import com.northfield.baitlog.domain.BackupSiteRecord
import com.northfield.baitlog.domain.BackupSprayLogRecord
import com.northfield.baitlog.domain.BackupStationRecord
import com.northfield.baitlog.domain.BaitLogBackupBundle
import com.northfield.baitlog.domain.CanvasEditMode
import com.northfield.baitlog.domain.ChemicalCatalog
import com.northfield.baitlog.domain.ChemicalPreset
import com.northfield.baitlog.domain.DilutionRateMode
import com.northfield.baitlog.domain.EntryPointType
import com.northfield.baitlog.domain.EpaComplianceStatus
import com.northfield.baitlog.domain.EquipmentRig
import com.northfield.baitlog.domain.ExportSanitizer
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
class BaitLogViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val db = BaitLogDatabase.getInstance(application)
    private val dao = db.dao()
    private val prefsStore = TechPreferencesDataStore(application)
    val billingRepository = PlayBillingRepository(application)
    private val aiRepository = FirebaseAiLabelRepository(application)
    private val syncRepository = CloudSyncRepository(application)

    private val canvasModeFlow = MutableStateFlow(CanvasEditMode.PIN_BAIT)
    private val selectedStationIdFlow = MutableStateFlow<String?>(null)
    private val selectedMarkerIdFlow = MutableStateFlow<String?>(null)
    private val pendingWallStartFlow = MutableStateFlow<Pair<Float, Float>?>(null)
    private val drawerExpandedFlow = MutableStateFlow(false)
    private val debugProOverrideFlow = MutableStateFlow<Boolean?>(null)
    private val doseDraftFlow = MutableStateFlow(DoseDraftState())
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
        val isPro = billing.hasPlayProEntitlement || prefs.debugProPreview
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
        pendingWallStartFlow.value = null
    }

    fun selectStation(stationId: String?) {
        selectedStationIdFlow.value = stationId
        selectedMarkerIdFlow.value = null
    }

    fun selectMarker(markerId: String?) {
        selectedMarkerIdFlow.value = markerId
        selectedStationIdFlow.value = null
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
    }

    fun applyPreset(preset: ChemicalPreset) {
        doseDraftFlow.value = DoseDraftState(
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
    }

    fun applyShortcutPreset(presetId: String) {
        val preset = ChemicalCatalog.byIdOrDefault(presetId)
        applyPreset(preset)
        drawerExpandedFlow.value = true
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
            )
        }
    }

    fun selectRateMode(mode: DilutionRateMode) {
        doseDraftFlow.update { it.copy(rateMode = mode) }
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
            )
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
            )
        }
        drawerExpandedFlow.value = true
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

    fun syncNow() {
        viewModelScope.launch {
            val sites = withContext(Dispatchers.IO) { dao.getAllSites() }
            val logs = withContext(Dispatchers.IO) { dao.getAllSprayLogs() }
            val res = syncRepository.syncRecordsToCloud(sites, logs)
            res.onSuccess { syncedAt ->
                prefsStore.setLastSyncedEpochMs(syncedAt)
            }
        }
    }

    fun buildLogsCsvText(): String {
        val records = uiState.value.sprayLogs.map { it.toBackupRecord() }
        return ExportSanitizer.buildLogsCsv(records)
    }

    fun buildSiteMapShareText(): String {
        val snap = uiState.value
        val site = snap.activeSite
        return ExportSanitizer.buildSiteMapShareSummary(
            siteName = site?.name ?: "Service Site",
            siteAddress = site?.address.orEmpty(),
            stations = snap.stations.map { it.toBackupRecord() },
            entryCount = snap.markers.count { !it.repaired },
            latestLog = snap.sprayLogs.firstOrNull { it.siteId == site?.id }?.toBackupRecord(),
        )
    }

    suspend fun exportBackupJsonString(): String = withContext(Dispatchers.IO) {
        val bundle = BaitLogBackupBundle(
            exportedAtEpochMs = System.currentTimeMillis(),
            sites = dao.getAllSites().map {
                BackupSiteRecord(it.id, it.name, it.address, it.perimeterWidthFt, it.perimeterDepthFt)
            },
            stations = dao.getAllStations().map { it.toBackupRecord() },
            sprayLogs = dao.getAllSprayLogs().map { it.toBackupRecord() },
        )
        ExportSanitizer.encodeBackupJson(bundle)
    }

    fun importBackupJsonBytes(bytes: ByteArray) {
        viewModelScope.launch(Dispatchers.IO) {
            when (val res = ExportSanitizer.parseBackupJson(bytes)) {
                is BackupImportResult.Error -> {
                    snackbarFlow.value = res.reason
                }
                is BackupImportResult.Success -> {
                    val b = res.bundle
                    val now = System.currentTimeMillis()
                    dao.upsertSites(
                        b.sites.map {
                            SitePropertyEntity(it.id, it.name, it.address, it.perimeterWidthFt, it.perimeterDepthFt, now)
                        },
                    )
                    dao.upsertStations(
                        b.stations.map {
                            BaitStationEntity(it.id, it.siteId, it.code, it.normX, it.normY, it.status, it.notes, now)
                        },
                    )
                    dao.upsertSprayLogs(
                        b.sprayLogs.map {
                            EpaSprayLogEntity(
                                id = it.id,
                                siteId = it.siteId,
                                siteName = it.siteName,
                                chemicalName = it.chemicalName,
                                epaRegNumber = it.epaRegNumber,
                                activeIngredient = it.activeIngredient,
                                activeIngredientPct = it.activeIngredientPct,
                                lotBatchNumber = it.lotBatchNumber,
                                targetPest = it.targetPest,
                                applicationMethod = it.applicationMethod,
                                rigName = it.rigName,
                                tankGallons = it.tankGallons,
                                concentrateFlOz = it.concentrateFlOz,
                                concentrateMl = it.concentrateMl,
                                finishedPctAi = it.finishedPctAi,
                                coverageLabel = it.coverageLabel,
                                compliantWithLabel = it.compliantWithLabel,
                                loggedAtEpochMs = it.loggedAtEpochMs,
                            )
                        },
                    )
                    snackbarFlow.value = "Imported ${b.sites.size} site(s), ${b.stations.size} station(s)."
                }
            }
        }
    }

    fun buildPdfInput(): PdfComplianceReportInput {
        val snap = uiState.value
        val site = snap.activeSite
        return PdfComplianceReportInput(
            siteName = site?.name ?: "Service Account",
            siteAddress = site?.address.orEmpty(),
            techName = snap.preferences.techName,
            techLicense = snap.preferences.licenseNumber,
            companyName = snap.preferences.companyName,
            stations = snap.stations.map { it.toBackupRecord() },
            logs = snap.sprayLogs.map { it.toBackupRecord() },
            openEntryPoints = snap.markers.count { !it.repaired },
        )
    }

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

    private data class UiInteractionSnapshot(
        val mode: CanvasEditMode,
        val selectedStationId: String?,
        val selectedMarkerId: String?,
        val pendingWallStart: Pair<Float, Float>?,
        val drawerExpanded: Boolean,
    )
}

private fun BaitStationEntity.toBackupRecord() = BackupStationRecord(
    id = id,
    siteId = siteId,
    code = code,
    normX = normX,
    normY = normY,
    status = status,
    notes = notes,
)

private fun EpaSprayLogEntity.toBackupRecord() = BackupSprayLogRecord(
    id = id,
    siteId = siteId,
    siteName = siteName,
    chemicalName = chemicalName,
    epaRegNumber = epaRegNumber,
    activeIngredient = activeIngredient,
    activeIngredientPct = activeIngredientPct,
    lotBatchNumber = lotBatchNumber,
    targetPest = targetPest,
    applicationMethod = applicationMethod,
    rigName = rigName,
    tankGallons = tankGallons,
    concentrateFlOz = concentrateFlOz,
    concentrateMl = concentrateMl,
    finishedPctAi = finishedPctAi,
    coverageLabel = coverageLabel,
    compliantWithLabel = compliantWithLabel,
    loggedAtEpochMs = loggedAtEpochMs,
)
