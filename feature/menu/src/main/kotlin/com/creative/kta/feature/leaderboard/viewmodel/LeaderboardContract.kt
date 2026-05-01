package com.creative.kta.feature.leaderboard.viewmodel

import com.creative.kta.feature.leaderboard.screen.LeaderBoardListUiState
import dev.drekt.core.DreAction
import dev.drekt.core.DreAsyncOp
import dev.drekt.core.DreEffect
import dev.drekt.core.DreState

data class LeaderboardState(
    val leaderboard: LeaderBoardListUiState? = null,
    val isRefreshing: Boolean = true,
    val errorMessage: String? = null,
) : DreState

sealed interface LeaderboardAction : DreAction {
    data object LoadLeaderboard : LeaderboardAction
    data class CacheLoaded(val leaderboard: LeaderBoardListUiState) : LeaderboardAction
    data class FetchSuccess(val leaderboard: LeaderBoardListUiState) : LeaderboardAction
    data object FetchEmpty : LeaderboardAction
    data class FetchFailed(val message: String, val hasCachedData: Boolean) : LeaderboardAction
}

sealed interface LeaderboardEffect : DreEffect {
    data object RefreshSuccess : LeaderboardEffect
}

sealed interface LeaderboardAsyncOp : DreAsyncOp {
    data object FetchLeaderboard : LeaderboardAsyncOp
}

sealed class LeaderboardUiEvent {
    data object RefreshSuccess : LeaderboardUiEvent()
}
