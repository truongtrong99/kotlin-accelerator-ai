package com.creative.kta.domain.local

data class UserSettingLocal(
    val soundEnabled: Boolean,
    val musicEnabled: Boolean,
    val notificationEnabled: Boolean,
    val notificationHour: Int = DEFAULT_NOTIFICATION_HOUR,
    val notificationMinute: Int = DEFAULT_NOTIFICATION_MINUTE,
    val hapticEnabled: Boolean = true,
) {
    companion object {
        const val DEFAULT_NOTIFICATION_HOUR = 20
        const val DEFAULT_NOTIFICATION_MINUTE = 0
    }
}
