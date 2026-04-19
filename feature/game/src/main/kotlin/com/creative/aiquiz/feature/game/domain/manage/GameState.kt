package com.creative.aiquiz.feature.game.domain.manage

import dev.drekt.core.DreState

/**
 * Single source of truth for game state.
 * Held in ViewModel's MutableStateFlow, updated only by [GameStateMachine.reduce].
 */
data class GameState(
    val phase: GamePhase,
    val session: CurrentGameSession,
    val timePerQuestion: Long = 0L,
) : DreState {
    companion object {
        val initial = GameState(
            phase = GamePhase.NotStarted,
            session = CurrentGameSession.empty(),
        )
    }
}
