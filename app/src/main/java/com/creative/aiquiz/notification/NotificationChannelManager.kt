package com.creative.aiquiz.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import timber.log.Timber

object NotificationChannelManager {

    const val DAILY_QUIZ_CHANNEL_ID = "daily_quiz_channel"

    private const val CHANNEL_NAME = "Daily Quiz Reminder"

    private const val CHANNEL_DESCRIPTION = "Daily quiz notification at 8 PM"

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
