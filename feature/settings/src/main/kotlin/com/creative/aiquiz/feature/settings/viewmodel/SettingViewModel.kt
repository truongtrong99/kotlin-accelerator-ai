package com.creative.aiquiz.feature.settings.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.domain.notification.NotificationPermissionChecker
import com.creative.aiquiz.domain.notification.NotificationScheduler
import com.creative.aiquiz.R
import com.creative.aiquiz.feature.settings.SettingType
import com.creative.aiquiz.feature.settings.screen.SettingItem
import com.creative.aiquiz.feature.settings.screen.SettingScreenUiState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber

class SettingViewModel(
    private val audioManager: AudioManager,
    private val localDataManager: LocalDataManager,
    private val notificationScheduler: NotificationScheduler,
    private val notificationPermissionChecker: NotificationPermissionChecker
) : ViewModel() {

    // ============================================================
    // State Flows
    // ============================================================

    val settingUiState: StateFlow<SettingScreenUiState> = localDataManager.userSetting.map { setting ->
        listOf(
            SettingItem.SettingItemSwitchUiState(R.drawable.ic_speaker, "Sound", setting.soundEnabled, SettingType.SOUND),
            SettingItem.SettingItemSwitchUiState(R.drawable.ic_music, "Music", setting.musicEnabled, SettingType.MUSIC),
            SettingItem.SettingItemSwitchUiState(
                R.drawable.ic_bell_notification, "Notifications",
                setting.notificationEnabled && notificationPermissionChecker.hasPermission(),
                SettingType.NOTIFICATIONS
            ),
        )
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

    // ============================================================
    // Actions
    // ============================================================

    fun toggleSetting(item: SettingItem.SettingItemSwitchUiState) {
        viewModelScope.launch {
            val newValue = !item.isEnabled
            updateSettingItem(item.settingType, newValue)
        }
    }

    private suspend fun updateSettingItem(type: SettingType, isEnabled: Boolean) {
        when (type) {
            SettingType.SOUND -> audioManager.setSoundEnabled(isEnabled)
            SettingType.MUSIC -> audioManager.setMusicEnabled(isEnabled)
            SettingType.NOTIFICATIONS -> {
                if (isEnabled) {
                    // Check permission before enabling notifications
                    if (notificationPermissionChecker.hasPermission()) {
                        notificationScheduler.scheduleDaily()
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
            // Permission granted - enable notifications and schedule
            notificationScheduler.scheduleDaily()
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
