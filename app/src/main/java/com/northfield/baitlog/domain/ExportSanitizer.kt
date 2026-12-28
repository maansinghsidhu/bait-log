package com.northfield.baitlog.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
data class BackupSiteRecord(
    val id: String,
    val name: String,
    val address: String,
    val perimeterWidthFt: Double,
    val perimeterDepthFt: Double,
)

@Serializable
data class BackupStationRecord(
    val id: String,
    val siteId: String,
    val code: String,
    val normX: Float,
    val normY: Float,
    val status: String,
    val notes: String,
)

@Serializable
data class BackupSprayLogRecord(
    val id: String,
    val siteId: String,
    val siteName: String,
    val chemicalName: String,
    val epaRegNumber: String,
    val activeIngredient: String,
    val activeIngredientPct: Double,
    val lotBatchNumber: String,
    val targetPest: String,
    val applicationMethod: String,
    val rigName: String,
    val tankGallons: Double,
    val concentrateFlOz: Double,
    val concentrateMl: Double,
    val finishedPctAi: Double,
    val coverageLabel: String,
    val compliantWithLabel: Boolean,
    val loggedAtEpochMs: Long,
)

@Serializable
data class BaitLogBackupBundle(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val sites: List<BackupSiteRecord>,
    val stations: List<BackupStationRecord>,
    val sprayLogs: List<BackupSprayLogRecord>,
)

sealed interface BackupImportResult {
    data class Success(val bundle: BaitLogBackupBundle) : BackupImportResult
    data class Error(val reason: String) : BackupImportResult
}

object ExportSanitizer {
    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_RECORDS = 500

    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private val dangerousPrefixChars = setOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCsvCell(raw: String): String {
        val cleaned = raw.replace("\n", " ").replace("\r", " ")
        val firstNonSpace = cleaned.trimStart().firstOrNull()
        val safe = if (firstNonSpace != null && firstNonSpace in dangerousPrefixChars) {
            "'$cleaned"
        } else {
            cleaned
        }
        val escaped = safe.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun buildLogsCsv(logs: List<BackupSprayLogRecord>): String {
        val header = listOf(
            "Timestamp",
            "Site",
            "Chemical",
            "EPA Reg #",
            "Active Ingredient",
            "AI %",
            "Lot/Batch #",
            "Target Pest",
            "Method",
            "Rig",
            "Tank (gal)",
            "Concentrate (fl oz)",
            "Concentrate (mL)",
            "Finished AI %",
            "Coverage",
            "Label Compliant",
        ).joinToString(",") { sanitizeCsvCell(it) }

        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val rows = logs.map { log ->
            listOf(
                formatter.format(Date(log.loggedAtEpochMs)),
                log.siteName,
                log.chemicalName,
                log.epaRegNumber,
                log.activeIngredient,
                String.format(Locale.US, "%.2f", log.activeIngredientPct),
                log.lotBatchNumber,
                log.targetPest,
                log.applicationMethod,
                log.rigName,
                String.format(Locale.US, "%.2f", log.tankGallons),
                String.format(Locale.US, "%.2f", log.concentrateFlOz),
                String.format(Locale.US, "%.1f", log.concentrateMl),
                String.format(Locale.US, "%.4f", log.finishedPctAi),
                log.coverageLabel,
                if (log.compliantWithLabel) "YES" else "WARNING",
            ).joinToString(",") { sanitizeCsvCell(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun buildSiteMapShareSummary(
        siteName: String,
        siteAddress: String,
        stations: List<BackupStationRecord>,
        entryCount: Int,
        latestLog: BackupSprayLogRecord?,
    ): String = buildString {
        appendLine("BaitLog Site Activity Map — $siteName")
        if (siteAddress.isNotBlank()) {
            appendLine("Address: $siteAddress")
        }
        val stats = PerimeterMapCalculator.summarize(
            statuses = stations.map { runCatching { StationStatus.valueOf(it.status) }.getOrDefault(StationStatus.INTACT) },
            openEntryPoints = entryCount,
        )
        appendLine(
            "Stations (${stats.totalStations}): " +
                "${stats.intactCount} Intact · ${stats.partialCount} Partial · " +
                "${stats.emptyCount} Empty · ${stats.damagedCount} Damaged | " +
                "Pressure ${stats.pressureIndexPct}% | Open Entry Points: $entryCount",
        )
        stations.sortedBy { it.code }.forEach { st ->
            val noteSuffix = if (st.notes.isNotBlank()) " — ${st.notes}" else ""
            appendLine("• ${st.code}: ${st.status} (${(st.normX * 100).toInt()}%, ${(st.normY * 100).toInt()}%)$noteSuffix")
        }
        if (latestLog != null) {
            appendLine()
            appendLine("Latest EPA Application:")
            appendLine(
                "• ${latestLog.chemicalName} (EPA Reg # ${latestLog.epaRegNumber}, Lot ${latestLog.lotBatchNumber}) — " +
                    "${String.format(Locale.US, "%.2f", latestLog.concentrateFlOz)} fl oz in " +
                    "${String.format(Locale.US, "%.1f", latestLog.tankGallons)} gal (${latestLog.targetPest})",
            )
        }
    }

    fun encodeBackupJson(bundle: BaitLogBackupBundle): String = jsonCodec.encodeToString(bundle)

    fun parseBackupJson(rawBytes: ByteArray): BackupImportResult {
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return BackupImportResult.Error("Backup file exceeds 2 MB safety limit.")
        }
        val text = rawBytes.toString(Charsets.UTF_8)
        val parsed = runCatching { jsonCodec.decodeFromString<BaitLogBackupBundle>(text) }
            .getOrElse { return BackupImportResult.Error("Invalid BaitLog JSON backup format.") }
        val totalRecords = parsed.sites.size + parsed.stations.size + parsed.sprayLogs.size
        if (totalRecords > MAX_IMPORT_RECORDS) {
            return BackupImportResult.Error("Backup exceeds $MAX_IMPORT_RECORDS record limit.")
        }
        return BackupImportResult.Success(parsed)
    }
}
