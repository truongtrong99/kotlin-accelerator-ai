package com.creative.kta.feature.leaderboard.viewmodel

import com.creative.kta.feature.leaderboard.screen.LeaderBoardListUiState

sealed class LeaderboardUiState {
    data object Empty : LeaderboardUiState()
    data class Success(
        val leaderboard: LeaderBoardListUiState,
        val isRefreshing: Boolean = false,
    ) : LeaderboardUiState()
    data class Error(val message: String) : LeaderboardUiState()
}
