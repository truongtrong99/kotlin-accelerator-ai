package com.creative.aiquiz.ui.launcher.setting

import com.creative.aiquiz.ui.viewmodel.SettingType

/**
 * Created by dan on 28/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

sealed class SettingItem(open val settingType: SettingType) {
    data class SettingItemSwitchUiState(
        val iconRes: Int,
        val text: String,
        val isEnabled: Boolean,
        override val settingType: SettingType
    ) : SettingItem(settingType)
}
