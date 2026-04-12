package com.creative.aiquiz.feature.settings.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.core.config.PremiumGateConfig
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.haptic.HapticManager
import com.creative.aiquiz.domain.manage.subscription.SubscriptionManager
import com.creative.aiquiz.domain.notification.NotificationPermissionChecker
import com.creative.aiquiz.domain.notification.NotificationScheduler
import com.creative.aiquiz.domain.usecase.subscription.RestorePurchasesUseCase
import com.creative.aiquiz.core.R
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
    private val subscriptionManager: SubscriptionManager,
    private val restorePurchasesUseCase: RestorePurchasesUseCase,
    private val premiumGateConfig: PremiumGateConfig,
    private val context: Context
) : ViewModel(), ISettingViewModel {

    // ============================================================
    // State Flows
    // ============================================================

    private val _isRestoring = MutableStateFlow(false)

    override val settingUiState: StateFlow<SettingScreenUiState> = combine(
        localDataManager.userSetting,
        subscriptionManager.isPremium,
        _isRestoring
    ) { setting, isPremium, isRestoring ->
        val notificationsEnabled = setting.notificationEnabled && notificationPermissionChecker.hasPermission()
        buildList {
            add(
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_speaker,
                    context.getString(R.string.sound), setting.soundEnabled, SettingType.SOUND
                )
            )
            add(
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_music,
                    context.getString(R.string.music), setting.musicEnabled, SettingType.MUSIC
                )
            )
            add(
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_vibration,
                    context.getString(R.string.haptic), setting.hapticEnabled, SettingType.HAPTIC
                )
            )
            add(
                SettingItem.SettingItemSwitchUiState(
                    R.drawable.ic_bell_notification, context.getString(R.string.notifications),
                    notificationsEnabled,
                    SettingType.NOTIFICATIONS
                )
            )
            if (notificationsEnabled) {
                add(
                    SettingItem.SettingItemTimePickerUiState(
                        R.drawable.ic_filter, context.getString(R.string.notification_time),
                        setting.notificationHour, setting.notificationMinute,
                        SettingType.NOTIFICATIONS
                    )
                )
            }
            // Subscription section — hidden entirely when premium gate disabled
            if (premiumGateConfig.isEnabled) {
                val statusLabel = if (isPremium)
                    context.getString(R.string.premium_active)
                else
                    context.getString(R.string.free_plan)
                add(
                    SettingItem.SettingItemActionUiState(
                        R.drawable.ic_medal_gold, statusLabel,
                        settingType = SettingType.SUBSCRIPTION_STATUS
                    )
                )
                add(
                    SettingItem.SettingItemActionUiState(
                        R.drawable.ic_shopping,
                        context.getString(R.string.restore_purchases),
                        isLoading = isRestoring,
                        settingType = SettingType.RESTORE_PURCHASES
                    )
                )
            }
        }
    }.map { items ->
        val packageInfo = try {
            context.packageManager.getPackageInfo(context.packageName, 0)
        } catch (_: Exception) {
            null
        }
        val versionName = packageInfo?.versionName ?: "1.0"
        SettingScreenUiState(
            listSettingItems = items.toImmutableList(),
            appVersion = versionName
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        SettingScreenUiState(listSettingItems = persistentListOf())
    )

    private val _uiEvents = MutableSharedFlow<SettingUiEvent>()
    override val uiEvents: SharedFlow<SettingUiEvent> = _uiEvents.asSharedFlow()

    private val _timePickerDialogState = MutableStateFlow(TimePickerDialogUiState())
    override val timePickerDialogState: StateFlow<TimePickerDialogUiState> = _timePickerDialogState.asStateFlow()

    // ============================================================
    // Actions
    // ============================================================

    override fun toggleSetting(item: SettingItem.SettingItemSwitchUiState) {
        viewModelScope.launch {
            val newValue = !item.isEnabled
            updateSettingItem(item.settingType, newValue)
        }
    }

    override fun showTimePicker(hour: Int, minute: Int) {
        _timePickerDialogState.update { TimePickerDialogUiState(visible = true, hour = hour, minute = minute) }
    }

    override fun dismissTimePicker() {
        _timePickerDialogState.update { it.copy(visible = false) }
    }

    override fun onNotificationTimeSelected(hour: Int, minute: Int) {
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
            SettingType.SUBSCRIPTION_STATUS,
            SettingType.RESTORE_PURCHASES,
            SettingType.MANAGE_SUBSCRIPTION -> { /* Handled by action methods */
            }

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
                            _uiEvents.emit(SettingUiEvent.RequestNotificationPermission)
                        }
                        return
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

    override fun restorePurchases() {
        viewModelScope.launch {
            _isRestoring.value = true
            try {
                val isPremium = restorePurchasesUseCase(Unit)
                subscriptionManager.refresh()
                val msg = if (isPremium)
                    context.getString(R.string.restore_success)
                else
                    context.getString(R.string.restore_no_purchases)
                _uiEvents.emit(SettingUiEvent.ShowSnackBar(msg))
            } catch (e: Exception) {
                Timber.w(e, "Restore purchases failed")
                _uiEvents.emit(SettingUiEvent.ShowSnackBar(context.getString(R.string.restore_failed)))
            } finally {
                _isRestoring.value = false
            }
        }
    }

    override fun saveSettings() {
        viewModelScope.launch {
            _uiEvents.emit(SettingUiEvent.ShowSnackBar(context.getString(R.string.settings_saved)))
            _uiEvents.emit(SettingUiEvent.NavigateBack)
        }
    }

    override fun onNotificationPermissionResult(granted: Boolean) {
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
                _uiEvents.emit(SettingUiEvent.ShowSnackBar(context.getString(R.string.notification_permission_required)))
            }
            Timber.d("Notification permission denied")
        }
    }
}

sealed class SettingUiEvent {
    data object NavigateBack : SettingUiEvent()
    data object RequestNotificationPermission : SettingUiEvent()
    data class ShowSnackBar(val message: String) : SettingUiEvent()
}
