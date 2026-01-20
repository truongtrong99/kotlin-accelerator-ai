package com.creative.aiquiz.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.R
import com.creative.aiquiz.biz.manage.local.LocalDataManager
import com.creative.aiquiz.biz.notification.DailyNotificationScheduler
import com.creative.aiquiz.biz.notification.hasNotificationPermission
import com.creative.aiquiz.biz.repo.audio.AudioManager
import com.creative.aiquiz.ui.launcher.setting.SettingItem
import com.creative.aiquiz.ui.launcher.setting.SettingScreenUiState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

/**
 * ViewModel for the Settings Screen
 * 
 * Manages settings state and user preferences.
 * Handles toggle switches for sound, music, and notifications.
 * 
 * Key Responsibilities:
 * - Manage setting items state (sound, music, notifications)
 * - Handle setting toggle actions
 * - Sync with AudioManager for sound/music control
 * - Save settings to DataStore (future integration)
 * - Emit navigation gameEvents for back action
 */

enum class SettingType {
    SOUND,
    MUSIC,
    NOTIFICATIONS
}

class SettingViewModel(
    private val application: Application,
    private val audioManager: AudioManager,
    private val localDataManager: LocalDataManager,
    private val notificationScheduler: DailyNotificationScheduler
) : ViewModel() {

    // ============================================================
    // State Flows
    // ============================================================

    /**
     * Public UI state derived from setting items
     * Uses declarative composition following project patterns
     */
    val settingUiState: StateFlow<SettingScreenUiState> = localDataManager.userSetting.map { setting ->
        listOf(
            SettingItem.SettingItemSwitchUiState(R.drawable.ic_speaker, "Sound", setting.soundEnabled, SettingType.SOUND),
            SettingItem.SettingItemSwitchUiState(R.drawable.ic_music, "Music", setting.musicEnabled, SettingType.MUSIC),
            SettingItem.SettingItemSwitchUiState(
                R.drawable.ic_bell_notification, "Notifications",
                setting.notificationEnabled && hasNotificationPermission(application),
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

    /**
     * One-time navigation gameEvents
     */
    private val _navigationEvents = MutableSharedFlow<SettingNavigationEvent>()
    val navigationEvents: SharedFlow<SettingNavigationEvent> = _navigationEvents.asSharedFlow()

    /**
     * Snackbar messages for displaying notifications
     */
    private val _snackBarMessage = MutableSharedFlow<String>()
    val snackBarMessage: SharedFlow<String> = _snackBarMessage.asSharedFlow()

    /**
     * Event to request notification permission from UI
     */
    private val _requestPermissionEvent = MutableSharedFlow<Unit>()
    val requestPermissionEvent: SharedFlow<Unit> = _requestPermissionEvent.asSharedFlow()

    // ============================================================
    // Actions
    // ============================================================

    /**
     * Toggles a setting switch item
     * Updates the state by finding and toggling the matching item
     * Syncs with AudioManager for sound/music control
     *
     * @param item The setting item to toggle
     */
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
                    if (hasNotificationPermission(application)) {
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

    /** Persists notification setting to DataStore */
    private fun persistNotificationSetting(enabled: Boolean) {
        viewModelScope.launch {
            val current = localDataManager.userSetting.first()
            localDataManager.saveUserSetting(current.copy(notificationEnabled = enabled))
        }
    }

    /**
     * Navigates back to previous screen.
     * Settings are auto-saved when toggled (no explicit save needed).
     */
    fun saveSettings() {
        viewModelScope.launch {
            _snackBarMessage.emit("Settings saved")
            _navigationEvents.emit(SettingNavigationEvent.NavigateBack)
        }
    }

    /**
     * Called when notification permission request completes.
     * Persists setting and schedules notification if granted.
     *
     * @param granted true if permission was granted
     */
    fun onNotificationPermissionResult(granted: Boolean) {
        if (granted) {
            // Permission granted - enable notifications and schedule
            notificationScheduler.scheduleDaily()
            persistNotificationSetting(true)
            Timber.d("Notification permission granted - scheduled daily notification")
        } else {
            // Permission denied - keep toggle OFF and show message
            persistNotificationSetting(false)
            viewModelScope.launch {
                _snackBarMessage.emit("Notification permission required")
            }
            Timber.d("Notification permission denied")
        }
    }
}

/**
 * Navigation gameEvents from Settings Screen
 */
sealed class SettingNavigationEvent {
    data object NavigateBack : SettingNavigationEvent()
}
