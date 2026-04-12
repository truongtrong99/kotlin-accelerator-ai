package com.creative.aiquiz.feature.leaderboard.viewmodel

import androidx.compose.runtime.Stable
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

@Stable
interface ILeaderboardViewModel {
    val uiState: StateFlow<LeaderboardUiState>
    val uiEvents: SharedFlow<LeaderboardUiEvent>
    fun loadLeaderboard()
}
