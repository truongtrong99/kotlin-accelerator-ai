package com.creative.aiquiz.biz.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.creative.aiquiz.BuildConfig
import timber.log.Timber
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Schedules daily quiz reminder notifications using WorkManager at 8 PM.
 *
 * @see DailyQuizWorker
 */
class DailyNotificationScheduler(private val context: Context) {

    companion object {
        private const val TAG = "DailyNotificationScheduler"
        private const val WORK_NAME = "daily_quiz_notification"
        private const val TARGET_HOUR = 20
        private const val TARGET_MINUTE = 0
    }

    /** Schedules daily notification at 8 PM, call from Activity.onPause(). */
    fun scheduleDaily() {
        Timber.tag(TAG).d("scheduleDaily() called")
        val initialDelay = calculateDelayToTargetTime()
        Timber.tag(TAG).d("Calculated initial delay: $initialDelay ms (${initialDelay / 1000 / 60} minutes)")

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            PeriodicWorkRequestBuilder<DailyQuizWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .addTag(WORK_NAME).build()
        )

        Timber.tag(TAG).d("scheduleDaily() completed - work enqueued with REPLACE policy")
    }

    /** Cancels scheduled daily notification, safe to call if none scheduled. */
    fun cancel() {
        Timber.tag(TAG).d("cancel() called")
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        Timber.tag(TAG).d("cancel() completed - work '$WORK_NAME' cancelled")
    }

    private fun calculateDelayToTargetTime(): Long {
        // Use BuildConfig delay for debug testing (30s), 0 means use production logic
        if (BuildConfig.NOTIFICATION_INITIAL_DELAY_MS > 0) {
            Timber.tag(TAG).d("Using debug delay: ${BuildConfig.NOTIFICATION_INITIAL_DELAY_MS} ms")
            return BuildConfig.NOTIFICATION_INITIAL_DELAY_MS
        }

        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, TARGET_HOUR)
            set(Calendar.MINUTE, TARGET_MINUTE)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // If target time already passed today, schedule for tomorrow
        if (target.before(now)) {
            Timber.tag(TAG).d("Target time ($TARGET_HOUR:$TARGET_MINUTE) passed, scheduling for tomorrow")
            target.add(Calendar.DAY_OF_MONTH, 1)
        }

        val delay = target.timeInMillis - now.timeInMillis
        Timber.tag(TAG).d("Production delay calculated: $delay ms (target: $TARGET_HOUR:$TARGET_MINUTE)")
        return delay
    }
}

