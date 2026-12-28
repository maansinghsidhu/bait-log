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

    private class PdfPaints {
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141712")
            textSize = 18f
            isFakeBoldText = true
        }
        val section = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141712")
            textSize = 12f
            isFakeBoldText = true
        }
        val subtitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#454A41")
            textSize = 10.5f
        }
        val headerBand = Paint().apply {
            color = Color.parseColor("#D97706")
        }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141712")
            textSize = 9.5f
        }
        val line = Paint().apply {
            color = Color.parseColor("#737A6E")
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val mapBg = Paint().apply {
            color = Color.parseColor("#F6F7F4")
            style = Paint.Style.FILL
        }
        val pin = Paint(Paint.ANTI_ALIAS_FLAG)
        val pinLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141712")
            textSize = 8f
            isFakeBoldText = true
        }
    }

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
            val paints = PdfPaints()
            var y = drawHeader(page.canvas, input, paints)
            y = drawPerimeterSchematic(page.canvas, input, paints, y)
            drawLogsAndSignature(page.canvas, input, paints, y)
        } finally {
            doc.finishPage(page)
        }

        outFile.outputStream().use { stream ->
            doc.writeTo(stream)
        }
        doc.close()
        return outFile
    }

    private fun drawHeader(
        canvas: Canvas,
        input: PdfComplianceReportInput,
        paints: PdfPaints,
    ): Float {
        var y = MARGIN
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 6f, paints.headerBand)
        y += 24f
        canvas.drawText("BAITLOG — STATE EPA COMPLIANCE & STATION MAP REPORT", MARGIN, y, paints.title)
        y += 16f
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val company = input.companyName.ifBlank { "Northfield Field Services" }
        canvas.drawText("Generated: $dateStr | Company: $company", MARGIN, y, paints.subtitle)
        y += 14f
        val tech = input.techName.ifBlank { "Licensed Technician" }
        val lic = input.techLicense.ifBlank { "Pending Entry" }
        canvas.drawText("Applicator: $tech | State License #: $lic", MARGIN, y, paints.subtitle)
        y += 14f
        val addr = input.siteAddress.ifBlank { "Perimeter Service Account" }
        canvas.drawText("Site: ${input.siteName} ($addr)", MARGIN, y, paints.body)
        return y + 16f
    }

    private fun drawPerimeterSchematic(
        canvas: Canvas,
        input: PdfComplianceReportInput,
        paints: PdfPaints,
        startY: Float,
    ): Float {
        val mapRect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + 210f)
        canvas.drawRect(mapRect, paints.mapBg)
        canvas.drawRect(mapRect, paints.line)

        val structRect = RectF(
            mapRect.left + mapRect.width() * 0.2f,
            mapRect.top + mapRect.height() * 0.2f,
            mapRect.left + mapRect.width() * 0.8f,
            mapRect.top + mapRect.height() * 0.8f,
        )
        canvas.drawRect(structRect, paints.line)

        input.stations.forEach { station ->
            val cx = mapRect.left + station.normX.coerceIn(0.05f, 0.95f) * mapRect.width()
            val cy = mapRect.top + station.normY.coerceIn(0.05f, 0.95f) * mapRect.height()
            paints.pin.color = when (station.status) {
                StationStatus.INTACT.name -> Color.parseColor("#15803D")
                StationStatus.PARTIAL_FEED.name -> Color.parseColor("#D97706")
                StationStatus.EMPTY.name -> Color.parseColor("#B91C1C")
                else -> Color.parseColor("#475569")
            }
            canvas.drawCircle(cx, cy, 6.5f, paints.pin)
            canvas.drawText(station.code, cx + 9f, cy + 3f, paints.pinLabel)
        }

        val y = mapRect.bottom + 18f
        val stats = PerimeterMapCalculator.summarize(
            statuses = input.stations.map {
                runCatching { StationStatus.valueOf(it.status) }.getOrDefault(StationStatus.INTACT)
            },
            openEntryPoints = input.openEntryPoints,
        )
        val summary = "Perimeter Summary: ${stats.totalStations} Stations " +
            "(Intact: ${stats.intactCount}, Partial: ${stats.partialCount}, " +
            "Empty: ${stats.emptyCount}, Damaged: ${stats.damagedCount}) | " +
            "Pressure: ${stats.pressureIndexPct}% | Open Entry Points: ${stats.openEntryPoints}"
        canvas.drawText(summary, MARGIN, y, paints.body)
        return y + 20f
    }

    private fun drawLogsAndSignature(
        canvas: Canvas,
        input: PdfComplianceReportInput,
        paints: PdfPaints,
        startY: Float,
    ) {
        var y = startY
        canvas.drawText("EPA APPLICATION LOGS", MARGIN, y, paints.section)
        y += 14f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, paints.line)
        y += 14f

        val logDateFmt = SimpleDateFormat("MM/dd HH:mm", Locale.US)
        if (input.logs.isEmpty()) {
            canvas.drawText("No EPA chemical applications recorded for this service visit.", MARGIN, y, paints.subtitle)
        } else {
            input.logs.take(14).forEach { log ->
                val line = "${logDateFmt.format(Date(log.loggedAtEpochMs))} | ${log.chemicalName} " +
                    "(EPA ${log.epaRegNumber}, Lot ${log.lotBatchNumber}) | " +
                    "${String.format(Locale.US, "%.2f", log.concentrateFlOz)} fl oz / " +
                    "${String.format(Locale.US, "%.1f", log.tankGallons)} gal | ${log.targetPest}"
                canvas.drawText(line.take(98), MARGIN, y, paints.body)
                y += 14f
            }
        }

        val sigY = PAGE_HEIGHT - 56f
        canvas.drawLine(MARGIN, sigY, 270f, sigY, paints.line)
        canvas.drawText("Applicator Signature / Date", MARGIN, sigY + 12f, paints.subtitle)
        canvas.drawLine(310f, sigY, PAGE_WIDTH - MARGIN, sigY, paints.line)
        canvas.drawText("Site Contact Verification", 310f, sigY + 12f, paints.subtitle)
    }
}
