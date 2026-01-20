package com.creative.aiquiz.biz.manage.game

/**
 * UI overlay states - modal/dialog presentation on top of game.
 * Independent from game phase progression (see [GamePhase]).
 *
 * ## Lifecycle
 * - Overlays are mutually exclusive: only one overlay can be active at a time
 * - When an overlay is dismissed, state returns to [None]
 * - Overlays do NOT stack; showing a new overlay replaces the current one
 *
 * ## Phase Independence
 * Overlays can be shown during [GamePhase.Playing] without affecting game state:
 * - [MoneyLadder], [ConfirmWalkAway], [ConfirmExitGame] pause timer
 * - [AudiencePollResults], [AIAssistantHint] don't pause timer
 *
 * Some overlays appear after phase transitions:
 * - [WatchAdPrompt] appears after wrong answer if ads available
 * - [Explanation] appears after answer reveal
 */
sealed class UIOverlay {
    /** No overlay visible */
    data object None : UIOverlay()

    /** Money ladder dialog shown */
    data object MoneyLadder : UIOverlay()

    /**
     * Walk away confirmation dialog.
     * @param amount The amount player will receive if they walk away
     */
    data class ConfirmWalkAway(val amount: Long) : UIOverlay()

    /**
     * Exit game confirmation dialog.
     * @param guaranteedAmount The guaranteed amount player keeps
     */
    data class ConfirmExitGame(val guaranteedAmount: Long) : UIOverlay()

    /** Watch ad to continue prompt after wrong answer */
    data object WatchAdPrompt : UIOverlay()

    /**
     * AI explanation dialog (correct or wrong answer).
     * @param isCorrect Whether the previous answer was correct
     * @param wrongAnswer The wrong answer text (null if correct)
     */
    data class Explanation(
        val isCorrect: Boolean,
        val wrongAnswer: String? = null
    ) : UIOverlay()

    /**
     * Audience poll results overlay.
     * @param results Map of option text to vote percentage (0.0-1.0)
     */
    data class AudiencePollResults(val results: Map<String, Float>) : UIOverlay()

    /**
     * AI Assistant hint overlay.
     * @param selectedAnswer The answer the AI recommends
     * @param hint Explanation for the recommendation
     * @param confidence Confidence level 0-100
     */
    data class AIAssistantHint(
        val selectedAnswer: String,
        val hint: String,
        val confidence: Int
    ) : UIOverlay()
}
