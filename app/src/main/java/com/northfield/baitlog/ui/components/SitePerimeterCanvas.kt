package com.northfield.baitlog.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.baitlog.R
import com.northfield.baitlog.data.local.BaitStationEntity
import com.northfield.baitlog.data.local.ExclusionMarkerEntity
import com.northfield.baitlog.data.local.WallSegmentEntity
import com.northfield.baitlog.domain.CanvasEditMode
import com.northfield.baitlog.domain.StationStatus
import com.northfield.baitlog.ui.theme.BaitLogColors
import com.northfield.baitlog.ui.theme.RobotoMonoFontFamily
import kotlin.math.hypot

@Composable
fun SitePerimeterCanvas(
    stations: List<BaitStationEntity>,
    markers: List<ExclusionMarkerEntity>,
    walls: List<WallSegmentEntity>,
    selectedStationId: String?,
    selectedMarkerId: String?,
    pendingWallStart: Pair<Float, Float>?,
    editMode: CanvasEditMode,
    zoomResetTrigger: Int,
    onCanvasTap: (normX: Float, normY: Float) -> Unit,
    onStationTap: (BaitStationEntity) -> Unit,
    onMarkerTap: (ExclusionMarkerEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    var scale by remember(zoomResetTrigger) { mutableFloatStateOf(1f) }
    var panOffset by remember(zoomResetTrigger) { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val colorSurface = MaterialTheme.colorScheme.surface
    val colorGrid = MaterialTheme.colorScheme.outlineVariant
    val colorOutline = MaterialTheme.colorScheme.outline
    val colorOnSurface = MaterialTheme.colorScheme.onSurface
    val colorPrimary = MaterialTheme.colorScheme.primary
    val colorSecondary = MaterialTheme.colorScheme.secondary
    val colorError = MaterialTheme.colorScheme.error
    val colorWall = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .background(colorSurface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("tag_perimeter_canvas")
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val newScale = (scale * zoom).coerceIn(0.65f, 3.0f)
                        val scaleChange = newScale / scale
                        val newPan = (panOffset - centroid) * scaleChange + centroid + pan
                        val maxOffsetX = size.width * 0.6f * newScale
                        val maxOffsetY = size.height * 0.6f * newScale
                        scale = newScale
                        panOffset = Offset(
                            x = newPan.x.coerceIn(-maxOffsetX, maxOffsetX),
                            y = newPan.y.coerceIn(-maxOffsetY, maxOffsetY),
                        )
                    }
                }
                .pointerInput(stations, markers, editMode, scale, panOffset, canvasSize) {
                    detectTapGestures { tapOffset ->
                        handleCanvasTapGesture(
                            tapOffset = tapOffset,
                            canvasSize = canvasSize,
                            panOffset = panOffset,
                            scale = scale,
                            editMode = editMode,
                            stations = stations,
                            markers = markers,
                            onStationHit = { st ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStationTap(st)
                            },
                            onMarkerHit = { mk ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onMarkerTap(mk)
                            },
                            onEmptyHit = { nx, ny ->
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCanvasTap(nx, ny)
                            },
                        )
                    }
                },
        ) {
            withTransform({
                translate(left = panOffset.x, top = panOffset.y)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                drawSwissBlueprintGrid(colorGrid = colorGrid, colorOutline = colorOutline)
                drawBuildingPerimeterAndWalls(
                    walls = walls,
                    pendingWallStart = pendingWallStart,
                    colorWall = colorWall,
                    colorPrimary = colorPrimary,
                )
                markers.forEach { marker ->
                    drawExclusionMarker(
                        marker = marker,
                        isSelected = marker.id == selectedMarkerId,
                        colorPrimary = colorPrimary,
                        colorSecondary = colorSecondary,
                        colorError = colorError,
                        colorOnSurface = colorOnSurface,
                        textMeasurer = textMeasurer,
                    )
                }
                stations.forEach { station ->
                    drawBaitStationPin(
                        station = station,
                        isSelected = station.id == selectedStationId,
                        colorOnSurface = colorOnSurface,
                        colorSurface = colorSurface,
                        textMeasurer = textMeasurer,
                    )
                }
            }
        }

        CanvasOverlayBadges(
            scale = scale,
            editMode = editMode,
            hasStations = stations.isNotEmpty(),
        )
    }
}

private fun handleCanvasTapGesture(
    tapOffset: Offset,
    canvasSize: IntSize,
    panOffset: Offset,
    scale: Float,
    editMode: CanvasEditMode,
    stations: List<BaitStationEntity>,
    markers: List<ExclusionMarkerEntity>,
    onStationHit: (BaitStationEntity) -> Unit,
    onMarkerHit: (ExclusionMarkerEntity) -> Unit,
    onEmptyHit: (Float, Float) -> Unit,
) {
    if (canvasSize.width <= 0 || canvasSize.height <= 0) return
    val worldX = (tapOffset.x - panOffset.x) / scale
    val worldY = (tapOffset.y - panOffset.y) / scale
    val normX = worldX / canvasSize.width.toFloat()
    val normY = worldY / canvasSize.height.toFloat()

    val hitStation = stations.minByOrNull { st ->
        hypot(st.normX * canvasSize.width - worldX, st.normY * canvasSize.height - worldY)
    }?.takeIf { st ->
        hypot(st.normX * canvasSize.width - worldX, st.normY * canvasSize.height - worldY) < 42f / scale
    }
    if (hitStation != null && editMode != CanvasEditMode.DRAW_WALL) {
        onStationHit(hitStation)
        return
    }

    val hitMarker = markers.minByOrNull { mk ->
        hypot(mk.normX * canvasSize.width - worldX, mk.normY * canvasSize.height - worldY)
    }?.takeIf { mk ->
        hypot(mk.normX * canvasSize.width - worldX, mk.normY * canvasSize.height - worldY) < 38f / scale
    }
    if (hitMarker != null && editMode != CanvasEditMode.DRAW_WALL) {
        onMarkerHit(hitMarker)
        return
    }

    onEmptyHit(normX, normY)
}

@Composable
private fun BoxScope.CanvasOverlayBadges(
    scale: Float,
    editMode: CanvasEditMode,
    hasStations: Boolean,
) {
    Surface(
        modifier = Modifier
            .align(Alignment.TopStart)
            .padding(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
        shape = MaterialTheme.shapes.small,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${(scale * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (editMode == CanvasEditMode.DRAW_WALL) {
                Text(
                    text = stringResource(R.string.canvas_clear_wall_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            } else if (!hasStations) {
                Text(
                    text = stringResource(R.string.canvas_empty_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp)
            .background(
                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
                MaterialTheme.shapes.small,
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        LegendItem(color = BaitLogColors.BrandFieldGreen, label = stringResource(R.string.station_status_intact))
        LegendItem(color = BaitLogColors.BrandAmber, label = stringResource(R.string.station_status_partial))
        LegendItem(color = BaitLogColors.AlertCrimsonLight, label = stringResource(R.string.station_status_empty))
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Canvas(modifier = Modifier.padding(end = 2.dp)) {
            drawCircle(color = color, radius = 4.dp.toPx(), center = Offset(0f, 0f))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun DrawScope.drawSwissBlueprintGrid(
    colorGrid: Color,
    colorOutline: Color,
) {
    val step = 36.dp.toPx()
    var x = step
    while (x < size.width) {
        drawLine(
            color = colorGrid.copy(alpha = 0.45f),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1f,
        )
        x += step
    }
    var y = step
    while (y < size.height) {
        drawLine(
            color = colorGrid.copy(alpha = 0.45f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f,
        )
        y += step
    }

    val lotMarginX = size.width * 0.08f
    val lotMarginY = size.height * 0.08f
    drawRoundRect(
        color = colorOutline.copy(alpha = 0.55f),
        topLeft = Offset(lotMarginX, lotMarginY),
        size = Size(size.width - lotMarginX * 2f, size.height - lotMarginY * 2f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
        ),
    )
}

private fun DrawScope.drawBuildingPerimeterAndWalls(
    walls: List<WallSegmentEntity>,
    pendingWallStart: Pair<Float, Float>?,
    colorWall: Color,
    colorPrimary: Color,
) {
    val rectLeft = size.width * 0.24f
    val rectTop = size.height * 0.24f
    val rectWidth = size.width * 0.52f
    val rectHeight = size.height * 0.52f

    drawRect(
        color = colorWall.copy(alpha = 0.08f),
        topLeft = Offset(rectLeft, rectTop),
        size = Size(rectWidth, rectHeight),
    )
    drawRect(
        color = colorWall.copy(alpha = 0.7f),
        topLeft = Offset(rectLeft, rectTop),
        size = Size(rectWidth, rectHeight),
        style = Stroke(width = 2.5.dp.toPx()),
    )

    walls.forEach { w ->
        drawLine(
            color = colorWall,
            start = Offset(w.startX * size.width, w.startY * size.height),
            end = Offset(w.endX * size.width, w.endY * size.height),
            strokeWidth = 3.dp.toPx(),
        )
    }

    if (pendingWallStart != null) {
        drawCircle(
            color = colorPrimary,
            radius = 7.dp.toPx(),
            center = Offset(pendingWallStart.first * size.width, pendingWallStart.second * size.height),
        )
    }
}

private fun DrawScope.drawExclusionMarker(
    marker: ExclusionMarkerEntity,
    isSelected: Boolean,
    colorPrimary: Color,
    colorSecondary: Color,
    colorError: Color,
    colorOnSurface: Color,
    textMeasurer: TextMeasurer,
) {
    val center = Offset(marker.normX * size.width, marker.normY * size.height)
    val markerColor = if (marker.repaired) colorSecondary else colorError
    val r = 11.dp.toPx()

    if (isSelected) {
        drawCircle(color = colorPrimary.copy(alpha = 0.28f), radius = r + 7.dp.toPx(), center = center)
    }
    drawRect(
        color = markerColor,
        topLeft = Offset(center.x - r, center.y - r),
        size = Size(r * 2f, r * 2f),
        style = Stroke(width = 2.2.dp.toPx()),
    )
    if (!marker.repaired) {
        drawLine(
            color = markerColor,
            start = Offset(center.x - r * 0.6f, center.y - r * 0.6f),
            end = Offset(center.x + r * 0.6f, center.y + r * 0.6f),
            strokeWidth = 2.dp.toPx(),
        )
        drawLine(
            color = markerColor,
            start = Offset(center.x + r * 0.6f, center.y - r * 0.6f),
            end = Offset(center.x - r * 0.6f, center.y + r * 0.6f),
            strokeWidth = 2.dp.toPx(),
        )
    }
    val textResult = textMeasurer.measure(
        text = marker.code,
        style = TextStyle(
            fontFamily = RobotoMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = colorOnSurface,
        ),
    )
    drawText(
        textLayoutResult = textResult,
        topLeft = Offset(center.x + r + 4.dp.toPx(), center.y - textResult.size.height / 2f),
    )
}

private fun DrawScope.drawBaitStationPin(
    station: BaitStationEntity,
    isSelected: Boolean,
    colorOnSurface: Color,
    colorSurface: Color,
    textMeasurer: TextMeasurer,
) {
    val status = runCatching { StationStatus.valueOf(station.status) }.getOrDefault(StationStatus.INTACT)
    val pinColor = when (status) {
        StationStatus.INTACT -> BaitLogColors.BrandFieldGreen
        StationStatus.PARTIAL_FEED -> BaitLogColors.BrandAmber
        StationStatus.EMPTY -> BaitLogColors.AlertCrimsonLight
        StationStatus.DAMAGED -> BaitLogColors.DamagedSlate
    }

    val center = Offset(station.normX * size.width, station.normY * size.height)
    val radius = 14.dp.toPx()

    if (isSelected) {
        drawCircle(
            color = pinColor.copy(alpha = 0.25f),
            radius = radius + 8.dp.toPx(),
            center = center,
        )
    }

    drawCircle(color = colorSurface, radius = radius, center = center)

    when (status) {
        StationStatus.INTACT -> drawCircle(color = pinColor, radius = radius * 0.72f, center = center)
        StationStatus.PARTIAL_FEED -> {
            drawArc(
                color = pinColor,
                startAngle = -90f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(center.x - radius * 0.75f, center.y - radius * 0.75f),
                size = Size(radius * 1.5f, radius * 1.5f),
            )
            drawCircle(color = pinColor, radius = radius, center = center, style = Stroke(2.5.dp.toPx()))
        }
        StationStatus.EMPTY -> drawCircle(
            color = pinColor,
            radius = radius,
            center = center,
            style = Stroke(
                width = 2.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
            ),
        )
        StationStatus.DAMAGED -> {
            drawCircle(color = pinColor, radius = radius, center = center, style = Stroke(2.5.dp.toPx()))
            drawLine(
                color = pinColor,
                start = Offset(center.x - radius * 0.65f, center.y + radius * 0.65f),
                end = Offset(center.x + radius * 0.65f, center.y - radius * 0.65f),
                strokeWidth = 2.5.dp.toPx(),
            )
        }
    }

    val badgeResult = textMeasurer.measure(
        text = station.code,
        style = TextStyle(
            fontFamily = RobotoMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = colorOnSurface,
        ),
    )
    drawText(
        textLayoutResult = badgeResult,
        topLeft = Offset(center.x - badgeResult.size.width / 2f, center.y + radius + 3.dp.toPx()),
    )
}
