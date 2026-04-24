package com.creative.aiquiz.feature.settings.viewmodel

import com.creative.aiquiz.feature.settings.SettingType
import dev.drekt.core.ReduceResult
import dev.drekt.core.Reducer

class SettingReducer : Reducer<SettingState, SettingAction, SettingEffect, SettingAsyncOp> {

    override fun reduce(state: SettingState, action: SettingAction): ReduceResult<SettingState, SettingEffect, SettingAsyncOp> {
        return when (action) {
            is SettingAction.SettingsDataChanged -> ReduceResult(
                state = state.copy(
                    soundEnabled = action.soundEnabled,
                    musicEnabled = action.musicEnabled,
                    hapticEnabled = action.hapticEnabled,
                    notificationEnabled = action.notificationEnabled,
                    hasNotificationPermission = action.hasNotificationPermission,
                    notificationHour = action.notificationHour,
                    notificationMinute = action.notificationMinute,
                )
            )

            is SettingAction.AppVersionLoaded -> ReduceResult(
                state = state.copy(appVersion = action.version)
            )

            is SettingAction.ToggleSetting -> handleToggleSetting(state, action)

            is SettingAction.ShowTimePicker -> ReduceResult(
                state = state.copy(
                    timePickerVisible = true,
                    timePickerHour = action.hour,
                    timePickerMinute = action.minute,
                )
            )

            is SettingAction.DismissTimePicker -> ReduceResult(
                state = state.copy(timePickerVisible = false)
            )

            is SettingAction.NotificationTimeSelected -> ReduceResult(
                state = state.copy(timePickerVisible = false),
                asyncOp = SettingAsyncOp.PersistNotificationTime(action.hour, action.minute),
            )

            is SettingAction.SaveSettings -> ReduceResult(
                state = state,
                sideEffects = listOf(SettingEffect.NavigateBack),
            )

            is SettingAction.NotificationPermissionResult -> handlePermissionResult(state, action)
        }
    }

    private fun handleToggleSetting(
        state: SettingState,
        action: SettingAction.ToggleSetting,
    ): ReduceResult<SettingState, SettingEffect, SettingAsyncOp> {
        val newValue = !action.currentEnabled
        return when (action.settingType) {
            SettingType.SOUND -> ReduceResult(
                state = state,
                asyncOp = SettingAsyncOp.PersistSoundSetting(newValue),
            )

            SettingType.MUSIC -> ReduceResult(
                state = state,
                asyncOp = SettingAsyncOp.PersistMusicSetting(newValue),
            )

            SettingType.HAPTIC -> ReduceResult(
                state = state,
                asyncOp = SettingAsyncOp.PersistHapticSetting(newValue),
            )

            SettingType.NOTIFICATIONS -> {
                if (newValue) {
                    if (state.hasNotificationPermission) {
                        ReduceResult(
                            state = state,
                            asyncOp = SettingAsyncOp.ScheduleNotification(
                                state.notificationHour, state.notificationMinute
                            ),
                        )
                    } else {
                        ReduceResult(
                            state = state,
                            sideEffects = listOf(SettingEffect.RequestNotificationPermission),
                        )
                    }
                } else {
                    ReduceResult(
                        state = state,
                        asyncOp = SettingAsyncOp.CancelNotification,
                    )
                }
            }
        }
    }

    private fun handlePermissionResult(
        state: SettingState,
        action: SettingAction.NotificationPermissionResult,
    ): ReduceResult<SettingState, SettingEffect, SettingAsyncOp> {
        return if (action.granted) {
            ReduceResult(
                state = state.copy(hasNotificationPermission = true),
                asyncOp = SettingAsyncOp.ScheduleNotification(
                    state.notificationHour, state.notificationMinute
                ),
            )
        } else {
            ReduceResult(
                state = state.copy(hasNotificationPermission = false),
                asyncOp = SettingAsyncOp.PersistNotificationSetting(false),
            )
        }
    }
}
