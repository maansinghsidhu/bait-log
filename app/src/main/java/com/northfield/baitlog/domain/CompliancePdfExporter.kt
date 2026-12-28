package com.northfield.baitlog.domain

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfComplianceReportInput(
    val siteName: String,
    val siteAddress: String,
    val techName: String,
    val techLicense: String,
    val companyName: String,
    val stations: List<BackupStationRecord>,
    val logs: List<BackupSprayLogRecord>,
    val openEntryPoints: Int,
)

object CompliancePdfExporter {
    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792
    private const val MARGIN = 36f

    fun generateCompliancePdf(
        context: Context,
        input: PdfComplianceReportInput,
    ): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, "baitlog_compliance_${System.currentTimeMillis()}.pdf")

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        try {
            drawReportPage(page.canvas, input)
        } finally {
            doc.finishPage(page)
        }

        outFile.outputStream().use { stream ->
            doc.writeTo(stream)
        }
        doc.close()
        return outFile
    }

    private fun drawReportPage(
        canvas: Canvas,
        input: PdfComplianceReportInput,
    ) {
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141712")
            textSize = 18f
            isFakeBoldText = true
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#454A41")
            textSize = 10.5f
        }
        val headerBandPaint = Paint().apply {
            color = Color.parseColor("#D97706")
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141712")
            textSize = 9.5f
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#737A6E")
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }

        var y = MARGIN
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 6f, headerBandPaint)
        y += 24f
        canvas.drawText("BAITLOG — STATE EPA COMPLIANCE & STATION MAP REPORT", MARGIN, y, titlePaint)
        y += 16f
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText(
            "Generated: $dateStr | Company: ${input.companyName.ifBlank { "Northfield Field Services" }}",
            MARGIN,
            y,
            subtitlePaint,
        )
        y += 14f
        canvas.drawText(
            "Applicator: ${input.techName.ifBlank { "Licensed Technician" }} | " +
                "State License #: ${input.techLicense.ifBlank { "Pending Entry" }}",
            MARGIN,
            y,
            subtitlePaint,
        )
        y += 14f
        canvas.drawText(
            "Site: ${input.siteName} (${input.siteAddress.ifBlank { "Perimeter Service Account" }})",
            MARGIN,
            y,
            bodyPaint,
        )
        y += 16f

        // 2D Site Perimeter Map Schematic Box
        val mapRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 210f)
        val mapBgPaint = Paint().apply {
            color = Color.parseColor("#F6F7F4")
            style = Paint.Style.FILL
        }
        canvas.drawRect(mapRect, mapBgPaint)
        canvas.drawRect(mapRect, linePaint)

        // Inner structure box
        val structRect = RectF(
            mapRect.left + mapRect.width() * 0.2f,
            mapRect.top + mapRect.height() * 0.2f,
            mapRect.left + mapRect.width() * 0.8f,
            mapRect.top + mapRect.height() * 0.8f,
        )
        canvas.drawRect(structRect, linePaint)

        val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val pinLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141712")
            textSize = 8f
            isFakeBoldText = true
        }
        input.stations.forEach { station ->
            val cx = mapRect.left + station.normX.coerceIn(0.05f, 0.95f) * mapRect.width()
            val cy = mapRect.top + station.normY.coerceIn(0.05f, 0.95f) * mapRect.height()
            pinPaint.color = when (station.status) {
                StationStatus.INTACT.name -> Color.parseColor("#15803D")
                StationStatus.PARTIAL_FEED.name -> Color.parseColor("#D97706")
                StationStatus.EMPTY.name -> Color.parseColor("#B91C1C")
                else -> Color.parseColor("#475569")
            }
            canvas.drawCircle(cx, cy, 6.5f, pinPaint)
            canvas.drawText(station.code, cx + 9f, cy + 3f, pinLabelPaint)
        }

        y = mapRect.bottom + 18f
        val stats = PerimeterMapCalculator.summarize(
            statuses = input.stations.map {
                runCatching { StationStatus.valueOf(it.status) }.getOrDefault(StationStatus.INTACT)
            },
            openEntryPoints = input.openEntryPoints,
        )
        canvas.drawText(
            "Perimeter Summary: ${stats.totalStations} Stations " +
                "(Intact: ${stats.intactCount}, Partial: ${stats.partialCount}, " +
                "Empty: ${stats.emptyCount}, Damaged: ${stats.damagedCount}) | " +
                "Rodent Pressure: ${stats.pressureIndexPct}% | Open Entry Points: ${stats.openEntryPoints}",
            MARGIN,
            y,
            bodyPaint,
        )
        y += 20f

        canvas.drawText("EPA APPLICATION LOGS", MARGIN, y, titlePaint.apply { textSize = 12f })
        y += 14f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
        y += 14f

        val logDateFmt = SimpleDateFormat("MM/dd HH:mm", Locale.US)
        if (input.logs.isEmpty()) {
            canvas.drawText("No EPA chemical applications recorded for this service visit.", MARGIN, y, subtitlePaint)
            y += 18f
        } else {
            input.logs.take(14).forEach { log ->
                val line = "${logDateFmt.format(Date(log.loggedAtEpochMs))} | ${log.chemicalName} " +
                    "(EPA ${log.epaRegNumber}, Lot ${log.lotBatchNumber}) | " +
                    "${String.format(Locale.US, "%.2f", log.concentrateFlOz)} fl oz / " +
                    "${String.format(Locale.US, "%.1f", log.tankGallons)} gal | ${log.targetPest}"
                canvas.drawText(line.take(98), MARGIN, y, bodyPaint)
                y += 14f
            }
        }

        val sigY = PAGE_HEIGHT - 56f
        canvas.drawLine(MARGIN, sigY, 270f, sigY, linePaint)
        canvas.drawText("Applicator Signature / Date", MARGIN, sigY + 12f, subtitlePaint)
        canvas.drawLine(310f, sigY, PAGE_WIDTH - MARGIN, sigY, linePaint)
        canvas.drawText("Site Contact Verification", 310f, sigY + 12f, subtitlePaint)
    }
}
