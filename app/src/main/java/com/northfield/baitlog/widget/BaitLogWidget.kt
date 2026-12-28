package com.northfield.baitlog.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.baitlog.MainActivity
import com.northfield.baitlog.data.local.BaitLogDatabase
import com.northfield.baitlog.data.local.TechPreferencesDataStore
import com.northfield.baitlog.domain.PerimeterMapCalculator
import com.northfield.baitlog.domain.StationStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BaitLogWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val snapshot = withContext(Dispatchers.IO) {
            val db = BaitLogDatabase.getInstance(context)
            BaitLogDatabase.seedDefaultDataIfEmpty(db.dao())
            val prefs = TechPreferencesDataStore(context).getSnapshot()
            val sites = db.dao().getAllSites()
            val activeSite = sites.firstOrNull { it.id == prefs.selectedSiteId } ?: sites.firstOrNull()
            val stations = db.dao().getAllStations().filter { it.siteId == activeSite?.id }
            val stats = PerimeterMapCalculator.summarize(
                statuses = stations.map {
                    runCatching { StationStatus.valueOf(it.status) }.getOrDefault(StationStatus.INTACT)
                },
                openEntryPoints = 0,
            )
            WidgetSnapshot(
                siteName = activeSite?.name ?: "BaitLog Field",
                intact = stats.intactCount,
                partial = stats.partialCount,
                empty = stats.emptyCount,
                damaged = stats.damagedCount,
                pressurePct = stats.pressureIndexPct,
            )
        }

        provideContent {
            GlanceTheme {
                WidgetCard(snapshot)
            }
        }
    }

    private data class WidgetSnapshot(
        val siteName: String,
        val intact: Int,
        val partial: Int,
        val empty: Int,
        val damaged: Int,
        val pressurePct: Int,
    )

    @Composable
    private fun WidgetCard(snapshot: WidgetSnapshot) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(androidx.compose.ui.graphics.Color(0xFF121410)))
                .clickable(actionStartActivity<MainActivity>())
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "BAITLOG",
                    style = TextStyle(
                        color = ColorProvider(androidx.compose.ui.graphics.Color(0xFFD97706)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = snapshot.siteName,
                    style = TextStyle(
                        color = ColorProvider(androidx.compose.ui.graphics.Color(0xFFF6F7F4)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                StatChip("INTACT", snapshot.intact, 0xFF4ADE80, GlanceModifier.defaultWeight())
                Spacer(modifier = GlanceModifier.width(6.dp))
                StatChip("PARTIAL", snapshot.partial, 0xFFF59E0B, GlanceModifier.defaultWeight())
                Spacer(modifier = GlanceModifier.width(6.dp))
                StatChip("EMPTY", snapshot.empty, 0xFFFCA5A5, GlanceModifier.defaultWeight())
                Spacer(modifier = GlanceModifier.width(6.dp))
                StatChip("DMG", snapshot.damaged, 0xFF94A3B8, GlanceModifier.defaultWeight())
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = "Rodent Pressure: ${snapshot.pressurePct}% · Tap to open mix drawer",
                style = TextStyle(
                    color = ColorProvider(androidx.compose.ui.graphics.Color(0xFFB8BEB2)),
                    fontSize = 11.sp,
                ),
            )
        }
    }

    @Composable
    private fun StatChip(
        label: String,
        count: Int,
        colorHex: Long,
        modifier: GlanceModifier = GlanceModifier,
    ) {
        Column(
            modifier = modifier
                .background(ColorProvider(androidx.compose.ui.graphics.Color(0xFF1C1F19)))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = count.toString(),
                style = TextStyle(
                    color = ColorProvider(androidx.compose.ui.graphics.Color(colorHex)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Text(
                text = label,
                style = TextStyle(
                    color = ColorProvider(androidx.compose.ui.graphics.Color(0xFFB8BEB2)),
                    fontSize = 9.sp,
                ),
            )
        }
    }
}

class BaitLogWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BaitLogWidget()
}
