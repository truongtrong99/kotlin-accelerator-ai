package com.creative.kta.feature.settings.screen

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class SettingScreenUiState(
    val listSettingItems: ImmutableList<SettingItem>,
    val appVersion: String = "",
)
