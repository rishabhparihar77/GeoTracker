package com.rishabh.geotracking.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(location: LocationEntity)

    @Query("SELECT * FROM locations WHERE synced = 0 ORDER BY timestamp ASC")
    fun unsyncedFlow(): Flow<List<LocationEntity>>

    @Query("SELECT COUNT(*) FROM locations WHERE synced = 0")
    fun unsyncedCountFlow(): Flow<Int>

    @Query("UPDATE locations SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)

    @Query("DELETE FROM locations WHERE synced = 1 AND timestamp < :olderThan")
    suspend fun purgeSyncedOlderThan(olderThan: Long)

    // snapshot query used by WorkManager / SyncManager
    @Query("SELECT * FROM locations WHERE synced = 0 ORDER BY timestamp ASC")
    suspend fun getUnsyncedNow(): List<LocationEntity>
}
