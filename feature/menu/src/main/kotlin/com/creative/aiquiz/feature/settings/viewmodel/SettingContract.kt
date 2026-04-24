package com.creative.aiquiz.feature.settings.viewmodel

import com.creative.aiquiz.feature.settings.SettingType
import dev.drekt.core.DreAction
import dev.drekt.core.DreAsyncOp
import dev.drekt.core.DreEffect
import dev.drekt.core.DreState

data class SettingState(
    val soundEnabled: Boolean = false,
    val musicEnabled: Boolean = false,
    val hapticEnabled: Boolean = false,
    val notificationEnabled: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val notificationHour: Int = 20,
    val notificationMinute: Int = 0,
    val appVersion: String = "",
    val timePickerVisible: Boolean = false,
    val timePickerHour: Int = 20,
    val timePickerMinute: Int = 0,
) : DreState {
    val effectiveNotificationEnabled: Boolean
        get() = notificationEnabled && hasNotificationPermission
}

sealed interface SettingAction : DreAction {
    data class SettingsDataChanged(
        val soundEnabled: Boolean,
        val musicEnabled: Boolean,
        val hapticEnabled: Boolean,
        val notificationEnabled: Boolean,
        val hasNotificationPermission: Boolean,
        val notificationHour: Int,
        val notificationMinute: Int,
    ) : SettingAction

    data class AppVersionLoaded(val version: String) : SettingAction
    data class ToggleSetting(val settingType: SettingType, val currentEnabled: Boolean) : SettingAction
    data class ShowTimePicker(val hour: Int, val minute: Int) : SettingAction
    data object DismissTimePicker : SettingAction
    data class NotificationTimeSelected(val hour: Int, val minute: Int) : SettingAction
    data object SaveSettings : SettingAction
    data class NotificationPermissionResult(val granted: Boolean) : SettingAction
}

sealed interface SettingEffect : DreEffect {
    data class ShowSnackBar(val message: String) : SettingEffect
    data object NavigateBack : SettingEffect
    data object RequestNotificationPermission : SettingEffect
}

sealed interface SettingAsyncOp : DreAsyncOp {
    data class PersistSoundSetting(val enabled: Boolean) : SettingAsyncOp
    data class PersistMusicSetting(val enabled: Boolean) : SettingAsyncOp
    data class PersistHapticSetting(val enabled: Boolean) : SettingAsyncOp
    data class PersistNotificationSetting(val enabled: Boolean) : SettingAsyncOp
    data class ScheduleNotification(val hour: Int, val minute: Int) : SettingAsyncOp
    data object CancelNotification : SettingAsyncOp
    data class PersistNotificationTime(val hour: Int, val minute: Int) : SettingAsyncOp
}

sealed class SettingUiEvent {
    data object NavigateBack : SettingUiEvent()
    data object RequestNotificationPermission : SettingUiEvent()
    data class ShowSnackBar(val message: String) : SettingUiEvent()
}
