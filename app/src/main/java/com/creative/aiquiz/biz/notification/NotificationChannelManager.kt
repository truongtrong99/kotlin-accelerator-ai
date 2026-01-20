package com.creative.aiquiz.biz.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import timber.log.Timber

/**
 * Manages Android notification channels for the app.
 *
 * Android 8.0+ (API 26) requires notification channels. This singleton creates
 * all required channels on app startup.
 *
 * ## Channels
 * - **Daily Quiz** ([DAILY_QUIZ_CHANNEL_ID]): High importance, vibration enabled,
 *   default notification sound. Used for daily 8 PM quiz reminders.
 *
 * ## Usage
 * Call [createChannels] once in [Application.onCreate]:
 * ```kotlin
 * class App : Application() {
 *     override fun onCreate() {
 *         super.onCreate()
 *         NotificationChannelManager.createChannels(this)
 *     }
 * }
 * ```
 *
 * @see DailyQuizWorker
 * @see DailyNotificationScheduler
 *
 * @author dan
 * @since 1.0.0
 */
object NotificationChannelManager {

    /** Channel ID for daily quiz notifications. Reference in [NotificationCompat.Builder]. */
    const val DAILY_QUIZ_CHANNEL_ID = "daily_quiz_channel"

    /** User-visible channel name in system settings */
    private const val CHANNEL_NAME = "Daily Quiz Reminder"

    /** User-visible channel description in system settings */
    private const val CHANNEL_DESCRIPTION = "Daily quiz notification at 8 PM"

    /**
     * Creates all notification channels for the app.
     *
     * Safe to call multiple times - Android ignores duplicate channel creation.
     * Should be called once during [Application.onCreate].
     *
     * @param context Application context
     */
    fun createChannels(context: Context) {
        val channel = NotificationChannel(
            DAILY_QUIZ_CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
            enableVibration(true)
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()
            )
        }

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager?.createNotificationChannel(channel)
        Timber.d("Created notification channel: $DAILY_QUIZ_CHANNEL_ID")
    }
}
