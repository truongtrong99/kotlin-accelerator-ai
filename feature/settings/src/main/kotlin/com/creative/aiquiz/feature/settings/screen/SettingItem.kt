package com.creative.aiquiz.feature.settings.screen

import com.creative.aiquiz.feature.settings.SettingType

sealed class SettingItem(open val settingType: SettingType) {
    data class SettingItemSwitchUiState(
        val iconRes: Int,
        val text: String,
        val isEnabled: Boolean,
        override val settingType: SettingType
    ) : SettingItem(settingType)
}
