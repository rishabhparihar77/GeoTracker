package com.rishabh.geotracking.sync


import android.content.Context
import android.util.Log
import com.rishabh.geotracking.data.LocationEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManager @Inject constructor(
    private val api: ApiService
) {
    suspend fun syncNow(
        daoProvider: suspend () -> List<LocationEntity>,
        markSynced: suspend (List<String>) -> Unit
    ): Boolean {
        val unsynced = daoProvider()
        if (unsynced.isEmpty()) return true

        return try {
            val batches = unsynced.chunked(50)
            for (batch in batches) {

                val remote = batch.map {
                    RemoteLocation(
                        id = it.id,
                        lat = it.lat,
                        lng = it.lng,
                        timestamp = it.timestamp
                    )
                }

                val response = api.uploadLocations(remote)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        markSynced(body.record.map { it.id })
                    } else return false
                } else return false
            }
            true
        } catch (e: Exception) {
            Log.d("TAG-syncNow-Exception", "syncNow: $e")
            false
        }
    }
}

