package com.creative.aiquiz.ui.launcher.setting

import kotlinx.collections.immutable.ImmutableList

/**
 * Premium Settings Screen with glassmorphic floating card design.
 * Features centered floating settings panel matching app's dialog design language.
 *
 * Created by dan on 28/9/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

data class SettingScreenUiState(
    val listSettingItems: ImmutableList<SettingItem>
)