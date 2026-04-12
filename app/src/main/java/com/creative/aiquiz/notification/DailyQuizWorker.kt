package com.creative.aiquiz.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.creative.aiquiz.LauncherActivity
import com.creative.aiquiz.core.R
import timber.log.Timber

class DailyQuizWorker(
    private val context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "DailyQuizWorker"
        const val NOTIFICATION_ID = 8888
    }

    override suspend fun doWork(): Result {
        Timber.tag(TAG).d("doWork() called")
        try {
            if (!hasNotificationPermission(context)) {
                Timber.tag(TAG).w("Notification permission not granted, skipping")
                return Result.success()
            }
            showDailyChallengeNotification()
            Timber.tag(TAG).d("doWork() completed - notification sent")
            return Result.success()
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "doWork() failed")
            return Result.retry()
        }
    }

    private fun showDailyChallengeNotification() {
        Timber.tag(TAG).d("showDailyChallengeNotification() called")

        val launchIntent = Intent(context, LauncherActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            NotificationChannelManager.DAILY_QUIZ_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.daily_challenge_notification_title))
            .setContentText(context.getString(R.string.daily_challenge_notification_body))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            Timber.tag(TAG).d("showDailyChallengeNotification() completed - posted notificationId=$NOTIFICATION_ID")
        } catch (e: SecurityException) {
            Timber.tag(TAG).e(e, "SecurityException posting notification - permission missing")
        }
    }
}
