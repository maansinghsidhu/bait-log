package com.northfield.baitlog

import com.northfield.baitlog.domain.BackupImportResult
import com.northfield.baitlog.domain.BackupSiteRecord
import com.northfield.baitlog.domain.BackupSprayLogRecord
import com.northfield.baitlog.domain.BaitLogBackupBundle
import com.northfield.baitlog.domain.ExportSanitizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportSanitizerTest {

    @Test
    fun escapesFormulaInjectionPrefixesInCsv() {
        assertEquals("\"'=CMD('calc')\"", ExportSanitizer.sanitizeCsvCell("=CMD('calc')"))
        assertEquals("\"'+1+2\"", ExportSanitizer.sanitizeCsvCell("+1+2"))
        assertEquals("\"'-2+3\"", ExportSanitizer.sanitizeCsvCell("-2+3"))
        assertEquals("\"'@SUM(A1:A2)\"", ExportSanitizer.sanitizeCsvCell("@SUM(A1:A2)"))
        assertEquals("\"'  =1+1\"", ExportSanitizer.sanitizeCsvCell("  =1+1"))
        assertEquals("\"Oakridge Warehouse\"", ExportSanitizer.sanitizeCsvCell("Oakridge Warehouse"))
    }

    @Test
    fun rejectsOversizedAndOverLimitBackups() {
        val huge = ByteArray(ExportSanitizer.MAX_IMPORT_BYTES + 10)
        val sizeResult = ExportSanitizer.parseBackupJson(huge)
        assertTrue(sizeResult is BackupImportResult.Error)

        val tooManySites = (1..505).map { idx ->
            BackupSiteRecord("id-$idx", "Site $idx", "Addr", 100.0, 100.0)
        }
        val oversizedJson = ExportSanitizer.encodeBackupJson(
            BaitLogBackupBundle(
                exportedAtEpochMs = 1L,
                sites = tooManySites,
                stations = emptyList(),
                sprayLogs = emptyList(),
            ),
        )
        val countResult = ExportSanitizer.parseBackupJson(oversizedJson.toByteArray())
        assertTrue(countResult is BackupImportResult.Error)
    }

    @Test
    fun roundTripsValidBackupBundle() {
        val bundle = BaitLogBackupBundle(
            exportedAtEpochMs = 123456L,
            sites = listOf(BackupSiteRecord("s1", "North Plant", "100 Main", 120.0, 80.0)),
            stations = emptyList(),
            sprayLogs = listOf(
                BackupSprayLogRecord(
                    id = "l1",
                    siteId = "s1",
                    siteName = "North Plant",
                    chemicalName = "Bifenthrin 7.9%",
                    epaRegNumber = "279-3206",
                    activeIngredient = "Bifenthrin",
                    activeIngredientPct = 7.9,
                    lotBatchNumber = "LOT-9",
                    targetPest = "Ants",
                    applicationMethod = "Perimeter Band",
                    rigName = "BACKPACK_4GAL",
                    tankGallons = 4.0,
                    concentrateFlOz = 2.0,
                    concentrateMl = 59.1,
                    finishedPctAi = 0.0309,
                    coverageLabel = "4000 sq ft",
                    compliantWithLabel = true,
                    loggedAtEpochMs = 123456L,
                ),
            ),
        )
        val json = ExportSanitizer.encodeBackupJson(bundle)
        val res = ExportSanitizer.parseBackupJson(json.toByteArray())
        assertTrue(res is BackupImportResult.Success)
        val decoded = (res as BackupImportResult.Success).bundle
        assertEquals("North Plant", decoded.sites.first().name)
        assertEquals("279-3206", decoded.sprayLogs.first().epaRegNumber)
    }
}
