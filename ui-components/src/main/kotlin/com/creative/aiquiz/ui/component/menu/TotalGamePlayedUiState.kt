package com.creative.aiquiz.ui.component.menu

import androidx.compose.runtime.Immutable

@Immutable
data class TotalGamePlayedUiState(
    val gamesPlayed: Int,
    val questionCount: Int,
    val bestScore: String = "",
    val currentStreak: Int = 0
)