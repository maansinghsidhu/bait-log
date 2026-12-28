package com.northfield.baitlog.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "site_properties")
data class SitePropertyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val perimeterWidthFt: Double,
    val perimeterDepthFt: Double,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "bait_stations",
    foreignKeys = [
        ForeignKey(
            entity = SitePropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("siteId")],
)
data class BaitStationEntity(
    @PrimaryKey val id: String,
    val siteId: String,
    val code: String,
    val normX: Float,
    val normY: Float,
    val status: String,
    val notes: String,
    val lastCheckedEpochMs: Long,
)

@Entity(
    tableName = "exclusion_markers",
    foreignKeys = [
        ForeignKey(
            entity = SitePropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("siteId")],
)
data class ExclusionMarkerEntity(
    @PrimaryKey val id: String,
    val siteId: String,
    val code: String,
    val normX: Float,
    val normY: Float,
    val type: String,
    val repaired: Boolean,
    val notes: String,
)

@Entity(
    tableName = "wall_segments",
    foreignKeys = [
        ForeignKey(
            entity = SitePropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["siteId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("siteId")],
)
data class WallSegmentEntity(
    @PrimaryKey val id: String,
    val siteId: String,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
)

@Entity(
    tableName = "epa_spray_logs",
    indices = [Index("siteId"), Index("loggedAtEpochMs")],
)
data class EpaSprayLogEntity(
    @PrimaryKey val id: String,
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

@Entity(tableName = "chemical_inventory")
data class ChemicalInventoryEntity(
    @PrimaryKey val id: String,
    val productName: String,
    val epaRegNumber: String,
    val activeIngredient: String,
    val activeIngredientPct: Double,
    val remainingFlOz: Double,
    val lowThresholdFlOz: Double,
    val minRateFlOzPerGal: Double,
    val maxRateFlOzPerGal: Double,
)
