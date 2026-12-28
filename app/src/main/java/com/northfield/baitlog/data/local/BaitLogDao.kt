package com.northfield.baitlog.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BaitLogDao {
    @Query("SELECT * FROM site_properties ORDER BY updatedAtEpochMs DESC")
    fun observeSites(): Flow<List<SitePropertyEntity>>

    @Query("SELECT * FROM site_properties ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllSites(): List<SitePropertyEntity>

    @Upsert
    suspend fun upsertSite(site: SitePropertyEntity)

    @Upsert
    suspend fun upsertSites(sites: List<SitePropertyEntity>)

    @Query("SELECT * FROM bait_stations WHERE siteId = :siteId ORDER BY code ASC")
    fun observeStationsForSite(siteId: String): Flow<List<BaitStationEntity>>

    @Query("SELECT * FROM bait_stations ORDER BY siteId, code ASC")
    suspend fun getAllStations(): List<BaitStationEntity>

    @Upsert
    suspend fun upsertStation(station: BaitStationEntity)

    @Upsert
    suspend fun upsertStations(stations: List<BaitStationEntity>)

    @Query("DELETE FROM bait_stations WHERE id = :stationId")
    suspend fun deleteStation(stationId: String)

    @Query("SELECT * FROM exclusion_markers WHERE siteId = :siteId ORDER BY code ASC")
    fun observeMarkersForSite(siteId: String): Flow<List<ExclusionMarkerEntity>>

    @Upsert
    suspend fun upsertMarker(marker: ExclusionMarkerEntity)

    @Query("DELETE FROM exclusion_markers WHERE id = :markerId")
    suspend fun deleteMarker(markerId: String)

    @Query("SELECT * FROM wall_segments WHERE siteId = :siteId")
    fun observeWallsForSite(siteId: String): Flow<List<WallSegmentEntity>>

    @Upsert
    suspend fun upsertWall(wall: WallSegmentEntity)

    @Query("DELETE FROM wall_segments WHERE siteId = :siteId")
    suspend fun clearWallsForSite(siteId: String)

    @Query("SELECT * FROM epa_spray_logs ORDER BY loggedAtEpochMs DESC")
    fun observeAllSprayLogs(): Flow<List<EpaSprayLogEntity>>

    @Query("SELECT * FROM epa_spray_logs ORDER BY loggedAtEpochMs DESC")
    suspend fun getAllSprayLogs(): List<EpaSprayLogEntity>

    @Upsert
    suspend fun upsertSprayLog(log: EpaSprayLogEntity)

    @Upsert
    suspend fun upsertSprayLogs(logs: List<EpaSprayLogEntity>)

    @Query("SELECT * FROM chemical_inventory ORDER BY productName ASC")
    fun observeInventory(): Flow<List<ChemicalInventoryEntity>>

    @Query("SELECT * FROM chemical_inventory ORDER BY productName ASC")
    suspend fun getAllInventory(): List<ChemicalInventoryEntity>

    @Upsert
    suspend fun upsertInventory(item: ChemicalInventoryEntity)

    @Upsert
    suspend fun upsertInventories(items: List<ChemicalInventoryEntity>)
}
