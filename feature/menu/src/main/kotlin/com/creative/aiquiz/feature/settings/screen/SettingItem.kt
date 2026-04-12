package com.creative.aiquiz.feature.settings.screen

import android.annotation.SuppressLint
import com.creative.aiquiz.feature.settings.SettingType

sealed class SettingItem(open val settingType: SettingType) {
    data class SettingItemSwitchUiState(
        val iconRes: Int,
        val text: String,
        val isEnabled: Boolean,
        override val settingType: SettingType
    ) : SettingItem(settingType)

    data class SettingItemTimePickerUiState(
        val iconRes: Int,
        val text: String,
        val hour: Int,
        val minute: Int,
        override val settingType: SettingType
    ) : SettingItem(settingType) {
        val formattedTime: String
            @SuppressLint("DefaultLocale")
            get() = String.format("%02d:%02d", hour, minute)
    }

    data class SettingItemActionUiState(
        val iconRes: Int,
        val label: String,
        val subtitle: String? = null,
        val isLoading: Boolean = false,
        override val settingType: SettingType
    ) : SettingItem(settingType)
}
