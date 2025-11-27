package com.rishabh.geotracking.vm


import com.rishabh.geotracking.data.LocationDao
import com.rishabh.geotracking.data.LocationEntity
import com.rishabh.geotracking.sync.SyncManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepository @Inject constructor(
    private val dao: LocationDao,
    private val syncManager: SyncManager
) {
    fun unsyncedFlow(): Flow<List<LocationEntity>> = dao.unsyncedFlow()
    fun unsyncedCountFlow(): Flow<Int> = dao.unsyncedCountFlow()

    private val _locationFlow = MutableSharedFlow<Pair<Double, Double>>(replay = 1)

    val locationFlow: SharedFlow<Pair<Double, Double>>
        get() = _locationFlow

    suspend fun emit(lat: Double, lng: Double) {
        _locationFlow.emit(lat to lng)
    }

    suspend fun saveLocation(entity: LocationEntity) = dao.insert(entity)

    suspend fun syncNow(): Boolean {
        val unsynced = dao.getUnsyncedNow()
        if (unsynced.isEmpty()) return true
        return syncManager.syncNow(
            daoProvider = { unsynced },
            markSynced = { ids -> dao.markSynced(ids) }
        )
    }

    suspend fun purgeOldSynced(olderThan: Long) = dao.purgeSyncedOlderThan(olderThan)
}
