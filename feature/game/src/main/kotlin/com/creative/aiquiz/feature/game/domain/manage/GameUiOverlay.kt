package com.creative.aiquiz.feature.game.domain.manage

import kotlinx.collections.immutable.ImmutableMap

sealed class GameUiOverlay {

    data object None : GameUiOverlay()

    data object MoneyLadder : GameUiOverlay()

    data class ConfirmWalkAway(val amount: Long) : GameUiOverlay()

    data class ConfirmExitGame(val guaranteedAmount: Long) : GameUiOverlay()

    data class Explanation(
        val isCorrect: Boolean,
        val wrongAnswer: String? = null
    ) : GameUiOverlay()

    data class AudiencePollResults(val results: ImmutableMap<String, Float>) : GameUiOverlay()

    data class AIAssistantHint(
        val selectedAnswer: String,
        val hint: String,
        val confidence: Int,
        val isLoading: Boolean = false
    ) : GameUiOverlay()

    data class GameEnded(val finalAmount: Long) : GameUiOverlay()

    data class GameVictory(val totalAmount: Long) : GameUiOverlay()
}
