package com.creative.aiquiz.feature.settings.viewmodel

import com.creative.aiquiz.feature.settings.dialog.TimePickerDialogUiState
import com.creative.aiquiz.feature.settings.screen.SettingItem
import com.creative.aiquiz.feature.settings.screen.SettingScreenUiState
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface ISettingViewModel {
    val settingUiState: StateFlow<SettingScreenUiState>
    val uiEvents: SharedFlow<SettingUiEvent>
    val timePickerDialogState: StateFlow<TimePickerDialogUiState>

    fun toggleSetting(item: SettingItem.SettingItemSwitchUiState)
    fun showTimePicker(hour: Int, minute: Int)
    fun dismissTimePicker()
    fun onNotificationTimeSelected(hour: Int, minute: Int)
    fun restorePurchases()
    fun saveSettings()
    fun onNotificationPermissionResult(granted: Boolean)
}
