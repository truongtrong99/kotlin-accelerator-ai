package com.creative.aiquiz.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.creative.aiquiz.data.service.sync.SyncManager
import timber.log.Timber

class ChargingSyncWorker(
    private val syncManager: SyncManager,
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "ChargingSyncWorker"
    }

    override suspend fun doWork(): Result {
        Timber.tag(TAG).d("doWork() called - starting user profile sync on charging")
        return try {
            syncManager.syncUserProfile()
            Timber.tag(TAG).d("doWork() completed - user profile sync finished")
            Result.success()
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "doWork() failed - user profile sync error")
            Result.retry()
        }
    }
}
