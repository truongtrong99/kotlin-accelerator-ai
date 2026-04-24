package com.creative.aiquiz.feature.settings.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.core.R
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.haptic.HapticManager
import com.creative.aiquiz.domain.notification.NotificationPermissionChecker
import com.creative.aiquiz.domain.notification.NotificationScheduler
import com.creative.aiquiz.feature.settings.SettingType
import com.creative.aiquiz.feature.settings.dialog.TimePickerDialogUiState
import com.creative.aiquiz.feature.settings.screen.SettingItem
import com.creative.aiquiz.feature.settings.screen.SettingScreenUiState
import dev.drekt.android.DreStoreViewModel
import dev.drekt.core.SideEffectHandler
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

@SuppressLint("StaticFieldLeak")
class SettingViewModel(
    reducer: SettingReducer,
    private val audioManager: AudioManager,
    private val hapticManager: HapticManager,
    private val localDataManager: LocalDataManager,
    private val notificationScheduler: NotificationScheduler,
    private val notificationPermissionChecker: NotificationPermissionChecker,
    private val context: Context,
) : DreStoreViewModel<SettingState, SettingAction, SettingEffect, SettingAsyncOp>(
    reducer = reducer,
), ISettingViewModel {

    // region ViewModel-owned state (not part of DRE state)

    private val _uiEvents = MutableSharedFlow<SettingUiEvent>()
    override val uiEvents: SharedFlow<SettingUiEvent> = _uiEvents.asSharedFlow()

    // endregion

    // region DreStoreViewModel overrides

    override val initialState: SettingState = SettingState()

    override val sideEffectHandlers: List<SideEffectHandler<SettingEffect>> = listOf(
        SettingUiEffectHandler(_uiEvents),
    )

    // endregion

    // region External flow observation

    init {
        viewModelScope.launch {
            localDataManager.userSetting.collect { setting ->
                dispatch(
                    SettingAction.SettingsDataChanged(
                        soundEnabled = setting.soundEnabled,
                        musicEnabled = setting.musicEnabled,
                        hapticEnabled = setting.hapticEnabled,
                        notificationEnabled = setting.notificationEnabled,
                        hasNotificationPermission = notificationPermissionChecker.hasPermission(),
                        notificationHour = setting.notificationHour,
                        notificationMinute = setting.notificationMinute,
                    )
                )
            }
        }
        loadAppVersion()
    }

    private fun loadAppVersion() {
        val version = try {
            context.packageManager.getPackageInfo(context.packageName, 0)?.versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }
        dispatch(SettingAction.AppVersionLoaded(version))
    }

    // endregion

    // region Derived UI states

    override val settingUiState: StateFlow<SettingScreenUiState> = state.map { s ->
        val items = buildList {
            add(
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_speaker, context.getString(R.string.sound),
                    s.soundEnabled, SettingType.SOUND
                )
            )
            add(
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_music, context.getString(R.string.music),
                    s.musicEnabled, SettingType.MUSIC
                )
            )
            add(
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_vibration, context.getString(R.string.haptic),
                    s.hapticEnabled, SettingType.HAPTIC
                )
            )
            add(
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_bell_notification, context.getString(R.string.notifications),
                    s.effectiveNotificationEnabled, SettingType.NOTIFICATIONS
                )
            )
            if (s.effectiveNotificationEnabled) {
                add(
                    SettingItem.SettingItemTimePickerUiState(
                        R.drawable.ic_filter, context.getString(R.string.notification_time),
                        s.notificationHour, s.notificationMinute, SettingType.NOTIFICATIONS
                    )
                )
            }
        }
        SettingScreenUiState(
            listSettingItems = items.toImmutableList(),
            appVersion = s.appVersion,
        )
    }.distinctUntilChanged().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000),
        SettingScreenUiState(listSettingItems = persistentListOf())
    )

    override val timePickerDialogState: StateFlow<TimePickerDialogUiState> = state.map { s ->
        TimePickerDialogUiState(visible = s.timePickerVisible, hour = s.timePickerHour, minute = s.timePickerMinute)
    }.distinctUntilChanged().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000),
        TimePickerDialogUiState()
    )

    // endregion

    // region Async operations

    override suspend fun executeAsyncOp(op: SettingAsyncOp, stateSnapshot: SettingState) {
        Timber.d("executeAsyncOp: %s", op::class.simpleName)
        when (op) {
            is SettingAsyncOp.PersistSoundSetting -> audioManager.setSoundEnabled(op.enabled)
            is SettingAsyncOp.PersistMusicSetting -> audioManager.setMusicEnabled(op.enabled)
            is SettingAsyncOp.PersistHapticSetting -> hapticManager.setHapticEnabled(op.enabled)
            is SettingAsyncOp.PersistNotificationSetting -> persistNotification(op.enabled)
            is SettingAsyncOp.ScheduleNotification -> {
                notificationScheduler.scheduleDaily(op.hour, op.minute)
                persistNotification(true)
                Timber.d("Notification scheduled at %02d:%02d", op.hour, op.minute)
            }
            is SettingAsyncOp.CancelNotification -> {
                notificationScheduler.cancel()
                persistNotification(false)
            }
            is SettingAsyncOp.PersistNotificationTime -> {
                val current = localDataManager.userSetting.first()
                localDataManager.saveUserSetting(
                    current.copy(notificationHour = op.hour, notificationMinute = op.minute)
                )
                if (current.notificationEnabled && notificationPermissionChecker.hasPermission()) {
                    notificationScheduler.scheduleDaily(op.hour, op.minute)
                }
                Timber.d("Notification time updated to %02d:%02d", op.hour, op.minute)
            }
        }
    }

    private suspend fun persistNotification(enabled: Boolean) {
        val current = localDataManager.userSetting.first()
        localDataManager.saveUserSetting(current.copy(notificationEnabled = enabled))
    }

    // endregion

    // region Public dispatch methods

    override fun toggleSetting(item: SettingItem.SettingItemSwitchUiState) {
        dispatch(SettingAction.ToggleSetting(item.settingType, item.isEnabled))
    }

    override fun showTimePicker(hour: Int, minute: Int) {
        dispatch(SettingAction.ShowTimePicker(hour, minute))
    }

    override fun dismissTimePicker() {
        dispatch(SettingAction.DismissTimePicker)
    }

    override fun onNotificationTimeSelected(hour: Int, minute: Int) {
        dispatch(SettingAction.NotificationTimeSelected(hour, minute))
    }

    override fun saveSettings() {
        dispatch(SettingAction.SaveSettings)
    }

    override fun onNotificationPermissionResult(granted: Boolean) {
        dispatch(SettingAction.NotificationPermissionResult(granted))
    }

    // endregion
}
