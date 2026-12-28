package com.northfield.baitlog.domain

import com.northfield.baitlog.data.local.BaitLogDao
import com.northfield.baitlog.data.local.BaitStationEntity
import com.northfield.baitlog.data.local.EpaSprayLogEntity
import com.northfield.baitlog.data.local.SitePropertyEntity
import com.northfield.baitlog.ui.BaitLogUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BaitLogBackupCoordinator(
    private val dao: BaitLogDao,
) {
    fun buildLogsCsvText(logs: List<EpaSprayLogEntity>): String =
        ExportSanitizer.buildLogsCsv(logs.map { it.toBackupRecord() })

    fun buildSiteMapShareText(state: BaitLogUiState): String {
        val site = state.activeSite
        return ExportSanitizer.buildSiteMapShareSummary(
            siteName = site?.name ?: "Service Site",
            siteAddress = site?.address.orEmpty(),
            stations = state.stations.map { it.toBackupRecord() },
            entryCount = state.markers.count { !it.repaired },
            latestLog = state.sprayLogs.firstOrNull { it.siteId == site?.id }?.toBackupRecord(),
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

    suspend fun importBackupJsonBytes(bytes: ByteArray): String = withContext(Dispatchers.IO) {
        when (val res = ExportSanitizer.parseBackupJson(bytes)) {
            is BackupImportResult.Error -> res.reason
            is BackupImportResult.Success -> {
                val bundle = res.bundle
                val now = System.currentTimeMillis()
                dao.upsertSites(
                    bundle.sites.map {
                        SitePropertyEntity(it.id, it.name, it.address, it.perimeterWidthFt, it.perimeterDepthFt, now)
                    },
                )
                dao.upsertStations(
                    bundle.stations.map {
                        BaitStationEntity(it.id, it.siteId, it.code, it.normX, it.normY, it.status, it.notes, now)
                    },
                )
                dao.upsertSprayLogs(
                    bundle.sprayLogs.map {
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
                "Imported ${bundle.sites.size} site(s), ${bundle.stations.size} station(s)."
            }
        }
    }

    fun buildPdfInput(state: BaitLogUiState): PdfComplianceReportInput {
        val site = state.activeSite
        return PdfComplianceReportInput(
            siteName = site?.name ?: "Service Account",
            siteAddress = site?.address.orEmpty(),
            techName = state.preferences.techName,
            techLicense = state.preferences.licenseNumber,
            companyName = state.preferences.companyName,
            stations = state.stations.map { it.toBackupRecord() },
            logs = state.sprayLogs.map { it.toBackupRecord() },
            openEntryPoints = state.markers.count { !it.repaired },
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
}
