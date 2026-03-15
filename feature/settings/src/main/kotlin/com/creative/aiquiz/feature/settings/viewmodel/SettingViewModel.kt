package com.creative.aiquiz.feature.settings.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.haptic.HapticManager
import com.creative.aiquiz.domain.notification.NotificationPermissionChecker
import com.creative.aiquiz.domain.notification.NotificationScheduler
import com.creative.aiquiz.R
import com.creative.aiquiz.feature.settings.SettingType
import com.creative.aiquiz.feature.settings.dialog.TimePickerDialogUiState
import com.creative.aiquiz.feature.settings.screen.SettingItem
import com.creative.aiquiz.feature.settings.screen.SettingScreenUiState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber

@SuppressLint("StaticFieldLeak")
class SettingViewModel(
    private val audioManager: AudioManager,
    private val hapticManager: HapticManager,
    private val localDataManager: LocalDataManager,
    private val notificationScheduler: NotificationScheduler,
    private val notificationPermissionChecker: NotificationPermissionChecker,
    private val context: Context
) : ViewModel() {

    // ============================================================
    // State Flows
    // ============================================================

    val settingUiState: StateFlow<SettingScreenUiState> = localDataManager.userSetting.map { setting ->
        val notificationsEnabled = setting.notificationEnabled && notificationPermissionChecker.hasPermission()
        buildList {
            add(SettingItem.SettingItemSwitchUiState(R.drawable.ic_speaker,
                context.getString(com.creative.aiquiz.feature.settings.R.string.sound), setting.soundEnabled, SettingType.SOUND))
            add(SettingItem.SettingItemSwitchUiState(R.drawable.ic_music,
                context.getString(com.creative.aiquiz.feature.settings.R.string.music), setting.musicEnabled, SettingType.MUSIC))
            add(SettingItem.SettingItemSwitchUiState(R.drawable.ic_vibration,
                context.getString(com.creative.aiquiz.feature.settings.R.string.haptic), setting.hapticEnabled, SettingType.HAPTIC))
            add(SettingItem.SettingItemSwitchUiState(
                R.drawable.ic_bell_notification, context.getString(com.creative.aiquiz.feature.settings.R.string.notifications),
                notificationsEnabled,
                SettingType.NOTIFICATIONS
            ))
            if (notificationsEnabled) {
                add(SettingItem.SettingItemTimePickerUiState(
                    R.drawable.ic_filter, context.getString(com.creative.aiquiz.feature.settings.R.string.notification_time),
                    setting.notificationHour, setting.notificationMinute,
                    SettingType.NOTIFICATIONS
                ))
            }
        }
    }.map { items ->
        SettingScreenUiState(listSettingItems = items.toImmutableList())
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        SettingScreenUiState(listSettingItems = persistentListOf())
    )

    private val _navigationEvents = MutableSharedFlow<SettingNavigationEvent>()
    val navigationEvents: SharedFlow<SettingNavigationEvent> = _navigationEvents.asSharedFlow()

    private val _snackBarMessage = MutableSharedFlow<String>()
    val snackBarMessage: SharedFlow<String> = _snackBarMessage.asSharedFlow()

    private val _requestPermissionEvent = MutableSharedFlow<Unit>()
    val requestPermissionEvent: SharedFlow<Unit> = _requestPermissionEvent.asSharedFlow()

    private val _timePickerDialogState = MutableStateFlow(TimePickerDialogUiState())
    val timePickerDialogState: StateFlow<TimePickerDialogUiState> = _timePickerDialogState.asStateFlow()

    // ============================================================
    // Actions
    // ============================================================

    fun toggleSetting(item: SettingItem.SettingItemSwitchUiState) {
        viewModelScope.launch {
            val newValue = !item.isEnabled
            updateSettingItem(item.settingType, newValue)
        }
    }

    fun showTimePicker(hour: Int, minute: Int) {
        _timePickerDialogState.update { TimePickerDialogUiState(visible = true, hour = hour, minute = minute) }
    }

    fun dismissTimePicker() {
        _timePickerDialogState.update { it.copy(visible = false) }
    }

    fun onNotificationTimeSelected(hour: Int, minute: Int) {
        dismissTimePicker()
        viewModelScope.launch {
            val current = localDataManager.userSetting.first()
            localDataManager.saveUserSetting(
                current.copy(notificationHour = hour, notificationMinute = minute)
            )
            if (current.notificationEnabled && notificationPermissionChecker.hasPermission()) {
                notificationScheduler.scheduleDaily(hour, minute)
            }
            Timber.d("Notification time updated to %02d:%02d", hour, minute)
        }
    }

    private suspend fun updateSettingItem(type: SettingType, isEnabled: Boolean) {
        when (type) {
            SettingType.SOUND -> audioManager.setSoundEnabled(isEnabled)
            SettingType.MUSIC -> audioManager.setMusicEnabled(isEnabled)
            SettingType.HAPTIC -> hapticManager.setHapticEnabled(isEnabled)
            SettingType.NOTIFICATIONS -> {
                if (isEnabled) {
                    // Check permission before enabling notifications
                    if (notificationPermissionChecker.hasPermission()) {
                        val current = localDataManager.userSetting.first()
                        notificationScheduler.scheduleDaily(current.notificationHour, current.notificationMinute)
                        persistNotificationSetting(true)
                        Timber.d("Notification scheduled - permission already granted")
                    } else {
                        viewModelScope.launch {
                            _requestPermissionEvent.emit(Unit)
                        }
                        return // Don't update toggle state until permission granted
                    }
                } else {
                    notificationScheduler.cancel()
                    persistNotificationSetting(false)
                }
            }
        }
    }

    private fun persistNotificationSetting(enabled: Boolean) {
        viewModelScope.launch {
            val current = localDataManager.userSetting.first()
            localDataManager.saveUserSetting(current.copy(notificationEnabled = enabled))
        }
    }

    fun saveSettings() {
        viewModelScope.launch {
            _snackBarMessage.emit("Settings saved")
            _navigationEvents.emit(SettingNavigationEvent.NavigateBack)
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        if (granted) {
            viewModelScope.launch {
                val current = localDataManager.userSetting.first()
                notificationScheduler.scheduleDaily(current.notificationHour, current.notificationMinute)
            }
            persistNotificationSetting(true)
            Timber.d("Notification permission granted - scheduled daily notification")
        } else {

            persistNotificationSetting(false)
            viewModelScope.launch {
                _snackBarMessage.emit("Notification permission required")
            }
            Timber.d("Notification permission denied")
        }
    }
}

sealed class SettingNavigationEvent {
    data object NavigateBack : SettingNavigationEvent()
}
