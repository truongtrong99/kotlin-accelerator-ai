package com.creative.aiquiz.feature.game.domain.manage

sealed class GamePhase {

    data object NotStarted : GamePhase()

    data object Loaded : GamePhase()

    data object Playing : GamePhase()

    data class Answered(
        val selectedAnswer: String,
        val isCorrect: Boolean,
        val revealState: AnswerRevealState
    ) : GamePhase()

    data class GameOver(val finalAmount: Long) : GamePhase()

    data class Victory(val totalAmount: Long) : GamePhase()
}
