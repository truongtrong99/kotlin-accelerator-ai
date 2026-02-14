package com.creative.aiquiz.feature.game.domain.manage

sealed class UIOverlay {

    data object None : UIOverlay()

    data object MoneyLadder : UIOverlay()

    data class ConfirmWalkAway(val amount: Long) : UIOverlay()

    data class ConfirmExitGame(val guaranteedAmount: Long) : UIOverlay()

    data object WatchAdPrompt : UIOverlay()

    data class Explanation(
        val isCorrect: Boolean,
        val wrongAnswer: String? = null
    ) : UIOverlay()

    data class AudiencePollResults(val results: Map<String, Float>) : UIOverlay()

    data class AIAssistantHint(
        val selectedAnswer: String,
        val hint: String,
        val confidence: Int,
        val isLoading: Boolean = false
    ) : UIOverlay()
}
