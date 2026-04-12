package com.creative.aiquiz.feature.menu.screen

import androidx.compose.runtime.Immutable

@Immutable
data class BadgeUiState(
    val id: String,
    val name: String,
    val description: String,
    val rarity: String, // "COMMON", "RARE", "EPIC"
    val isUnlocked: Boolean,
)
