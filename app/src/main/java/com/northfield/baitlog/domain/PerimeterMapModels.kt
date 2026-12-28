package com.northfield.baitlog.domain

enum class StationStatus {
    INTACT,
    PARTIAL_FEED,
    EMPTY,
    DAMAGED,
    ;

    fun nextStatus(): StationStatus = when (this) {
        INTACT -> PARTIAL_FEED
        PARTIAL_FEED -> EMPTY
        EMPTY -> DAMAGED
        DAMAGED -> INTACT
    }

    fun activityWeight(): Int = when (this) {
        INTACT -> 0
        PARTIAL_FEED -> 50
        EMPTY -> 100
        DAMAGED -> 75
    }
}

enum class EntryPointType {
    FOUNDATION_GAP,
    UTILITY_CONDUIT,
    DOOR_SWEEP,
    ROOF_VENT,
    ;

    fun nextType(): EntryPointType = when (this) {
        FOUNDATION_GAP -> UTILITY_CONDUIT
        UTILITY_CONDUIT -> DOOR_SWEEP
        DOOR_SWEEP -> ROOF_VENT
        ROOF_VENT -> FOUNDATION_GAP
    }
}

enum class CanvasEditMode {
    PIN_BAIT,
    CYCLE_STATUS,
    MARK_ENTRY,
    DRAW_WALL,
}

data class SiteSummaryStats(
    val totalStations: Int,
    val intactCount: Int,
    val partialCount: Int,
    val emptyCount: Int,
    val damagedCount: Int,
    val openEntryPoints: Int,
    val pressureIndexPct: Int,
)

object PerimeterMapCalculator {
    fun summarize(
        statuses: List<StationStatus>,
        openEntryPoints: Int,
    ): SiteSummaryStats {
        val intact = statuses.count { it == StationStatus.INTACT }
        val partial = statuses.count { it == StationStatus.PARTIAL_FEED }
        val empty = statuses.count { it == StationStatus.EMPTY }
        val damaged = statuses.count { it == StationStatus.DAMAGED }
        val pressure = if (statuses.isEmpty()) {
            0
        } else {
            statuses.sumOf { it.activityWeight() } / statuses.size
        }
        return SiteSummaryStats(
            totalStations = statuses.size,
            intactCount = intact,
            partialCount = partial,
            emptyCount = empty,
            damagedCount = damaged,
            openEntryPoints = openEntryPoints,
            pressureIndexPct = pressure.coerceIn(0, 100),
        )
    }

    fun nextStationCode(existingCodes: List<String>): String {
        val maxNum = existingCodes.mapNotNull { code ->
            code.removePrefix("S-").toIntOrNull()
        }.maxOrNull() ?: 0
        return "S-${(maxNum + 1).toString().padStart(2, '0')}"
    }

    fun nextEntryCode(existingCodes: List<String>): String {
        val maxNum = existingCodes.mapNotNull { code ->
            code.removePrefix("E-").toIntOrNull()
        }.maxOrNull() ?: 0
        return "E-${(maxNum + 1).toString().padStart(2, '0')}"
    }
}
