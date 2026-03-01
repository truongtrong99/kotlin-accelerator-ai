package com.creative.aiquiz.sync

import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.creative.aiquiz.BuildConfig
import timber.log.Timber
import java.util.concurrent.TimeUnit

class ScheduleChargingSyncUseCase(
    private val workManager: WorkManager,
    private val isDebug: Boolean = BuildConfig.DEBUG,
) {

    operator fun invoke() {
        if (isDebug) {
            scheduleImmediate()
        } else {
            schedulePeriodic()
        }
    }

    private fun scheduleImmediate() {
        Timber.tag(TAG).d("DEBUG: Scheduling immediate one-time sync (no constraints)")
        try {
            workManager.enqueue(
                OneTimeWorkRequestBuilder<ChargingSyncWorker>().build()
            )
            Timber.tag(TAG).d("DEBUG: One-time sync enqueued successfully")
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "DEBUG: Failed to schedule immediate sync")
        }
    }

    private fun schedulePeriodic() {
        Timber.tag(TAG).d("Scheduling periodic charging sync (interval=%dh)", INTERVAL_HOURS)
        try {
            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<ChargingSyncWorker>(INTERVAL_HOURS, TimeUnit.HOURS)
                    .setConstraints(
                        Constraints.Builder()
                            .setRequiresCharging(true)
                            .setRequiredNetworkType(NetworkType.CONNECTED)
                            .build()
                    )
                    .build()
            )
            Timber.tag(TAG).d("Periodic charging sync scheduled successfully")
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "Failed to schedule charging sync")
        }
    }

    companion object {
        private const val TAG = "ScheduleChargingSync"
        private const val WORK_NAME = "charging_sync_user_profile"
        private const val INTERVAL_HOURS = 24L
    }
}
