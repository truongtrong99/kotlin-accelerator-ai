package com.creative.aiquiz.feature.leaderboard.viewmodel

import dev.drekt.core.ReduceResult
import dev.drekt.core.Reducer

class LeaderboardReducer : Reducer<LeaderboardState, LeaderboardAction, LeaderboardEffect, LeaderboardAsyncOp> {

    override fun reduce(
        state: LeaderboardState,
        action: LeaderboardAction,
    ): ReduceResult<LeaderboardState, LeaderboardEffect, LeaderboardAsyncOp> {
        return when (action) {
            is LeaderboardAction.LoadLeaderboard -> ReduceResult(
                state = state.copy(isRefreshing = true, errorMessage = null),
                asyncOp = LeaderboardAsyncOp.FetchLeaderboard,
            )

            is LeaderboardAction.CacheLoaded -> ReduceResult(
                state = state.copy(
                    leaderboard = action.leaderboard,
                    isRefreshing = true,
                ),
            )

            is LeaderboardAction.FetchSuccess -> ReduceResult(
                state = state.copy(
                    leaderboard = action.leaderboard,
                    isRefreshing = false,
                    errorMessage = null,
                ),
                sideEffects = listOf(LeaderboardEffect.RefreshSuccess),
            )

            is LeaderboardAction.FetchEmpty -> ReduceResult(
                state = state.copy(
                    leaderboard = null,
                    isRefreshing = false,
                    errorMessage = null,
                ),
            )

            is LeaderboardAction.FetchFailed -> {
                if (action.hasCachedData) {
                    ReduceResult(state = state.copy(isRefreshing = false))
                } else {
                    ReduceResult(
                        state = state.copy(
                            isRefreshing = false,
                            errorMessage = action.message,
                        ),
                    )
                }
            }
        }
    }
}
