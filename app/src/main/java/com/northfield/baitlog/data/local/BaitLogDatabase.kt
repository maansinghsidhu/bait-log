package com.northfield.baitlog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.northfield.baitlog.domain.ChemicalCatalog
import com.northfield.baitlog.domain.EntryPointType
import com.northfield.baitlog.domain.StationStatus

@Database(
    entities = [
        SitePropertyEntity::class,
        BaitStationEntity::class,
        ExclusionMarkerEntity::class,
        WallSegmentEntity::class,
        EpaSprayLogEntity::class,
        ChemicalInventoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class BaitLogDatabase : RoomDatabase() {
    abstract fun dao(): BaitLogDao

    companion object {
        @Volatile
        private var instance: BaitLogDatabase? = null

        fun getInstance(context: Context): BaitLogDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BaitLogDatabase::class.java,
                    "baitlog.db",
                ).build().also { instance = it }
            }

        suspend fun seedDefaultDataIfEmpty(dao: BaitLogDao) {
            if (dao.getAllSites().isEmpty()) {
                val now = System.currentTimeMillis()
                val defaultSiteId = "site-oakridge"
                dao.upsertSite(
                    SitePropertyEntity(
                        id = defaultSiteId,
                        name = "Oakridge Warehouse",
                        address = "412 Industrial Pkwy",
                        perimeterWidthFt = 180.0,
                        perimeterDepthFt = 120.0,
                        updatedAtEpochMs = now,
                    ),
                )
                dao.upsertStations(
                    listOf(
                        BaitStationEntity(
                            id = "st-01",
                            siteId = defaultSiteId,
                            code = "S-01",
                            normX = 0.16f,
                            normY = 0.18f,
                            status = StationStatus.INTACT.name,
                            notes = "North loading bay corner",
                            lastCheckedEpochMs = now,
                        ),
                        BaitStationEntity(
                            id = "st-02",
                            siteId = defaultSiteId,
                            code = "S-02",
                            normX = 0.84f,
                            normY = 0.18f,
                            status = StationStatus.PARTIAL_FEED.name,
                            notes = "East dumpster pad",
                            lastCheckedEpochMs = now,
                        ),
                        BaitStationEntity(
                            id = "st-03",
                            siteId = defaultSiteId,
                            code = "S-03",
                            normX = 0.84f,
                            normY = 0.82f,
                            status = StationStatus.EMPTY.name,
                            notes = "High activity near dry storage",
                            lastCheckedEpochMs = now,
                        ),
                        BaitStationEntity(
                            id = "st-04",
                            siteId = defaultSiteId,
                            code = "S-04",
                            normX = 0.16f,
                            normY = 0.82f,
                            status = StationStatus.INTACT.name,
                            notes = "West utility meter",
                            lastCheckedEpochMs = now,
                        ),
                    ),
                )
                dao.upsertMarker(
                    ExclusionMarkerEntity(
                        id = "ex-01",
                        siteId = defaultSiteId,
                        code = "E-01",
                        normX = 0.50f,
                        normY = 0.22f,
                        type = EntryPointType.DOOR_SWEEP.name,
                        repaired = false,
                        notes = "1/2-inch gap under bay door",
                    ),
                )
            }

            if (dao.getAllInventory().isEmpty()) {
                val inventory = ChemicalCatalog.presets.mapIndexed { index, preset ->
                    ChemicalInventoryEntity(
                        id = "inv-${preset.id}",
                        productName = preset.productName,
                        epaRegNumber = preset.epaRegNumber,
                        activeIngredient = preset.activeIngredient,
                        activeIngredientPct = preset.activeIngredientPct,
                        remainingFlOz = if (index == 1) 18.5 else 96.0,
                        lowThresholdFlOz = 24.0,
                        minRateFlOzPerGal = preset.labelMinFlOzPerGal,
                        maxRateFlOzPerGal = preset.labelMaxFlOzPerGal,
                    )
                }
                dao.upsertInventories(inventory)
            }
        }
    }
}
