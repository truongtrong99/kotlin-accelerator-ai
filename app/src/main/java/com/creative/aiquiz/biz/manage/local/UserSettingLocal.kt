package com.creative.aiquiz.biz.manage.local

import androidx.datastore.preferences.core.booleanPreferencesKey

data class UserSettingLocal(
    val soundEnabled: Boolean,
    val musicEnabled: Boolean,
    val notificationEnabled: Boolean,
) {
    companion object {
        val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val KEY_MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val KEY_NOTIFICATION_ENABLED = booleanPreferencesKey("notification_enabled")
    }
}
