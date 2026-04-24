package com.creative.aiquiz.feature.leaderboard.viewmodel

import dev.drekt.core.SideEffectHandler
import kotlinx.coroutines.flow.MutableSharedFlow

class LeaderboardUiEffectHandler(
    private val uiEvents: MutableSharedFlow<LeaderboardUiEvent>,
) : SideEffectHandler<LeaderboardEffect> {

    override suspend fun handle(effect: LeaderboardEffect) {
        when (effect) {
            is LeaderboardEffect.RefreshSuccess -> uiEvents.emit(LeaderboardUiEvent.RefreshSuccess)
        }
    }
}
