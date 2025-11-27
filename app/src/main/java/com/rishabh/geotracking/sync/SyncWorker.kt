package com.rishabh.geotracking.sync


import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rishabh.geotracking.data.LocationDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted private val params: WorkerParameters,
    private val dao: LocationDao,
    private val syncManager: SyncManager
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return try {
            Log.d("TAG-doWork-Workmanager", "doWork: Enter")
            val unsynced = dao.getUnsyncedNow()
            if (unsynced.isEmpty()) return Result.success()
            Log.d("TAG-doWork-Workmanager", "doWork: Enter 2")

            val success = syncManager.syncNow(
                daoProvider = { unsynced },
                markSynced = { ids -> dao.markSynced(ids) }
            )
            if (success) Result.success() else Result.retry()
        } catch (t: Throwable) {
            Log.d("TAG-doWork-Workmanager", "doWork: Enter")

            Result.retry()
        }
    }
}
