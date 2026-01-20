package com.creative.aiquiz.biz.manage.game

/**
 * Core game progression states - represents actual game logic flow.
 * Separate from UI overlay states (see [UIOverlay]).
 *
 * State machine transitions are validated by [GamePhaseTransitions].
 */
sealed class GamePhase {
    /** Game not yet initialized */
    data object NotStarted : GamePhase()

    /** Questions loaded, ready to start */
    data object Loaded : GamePhase()

    /** Actively answering questions */
    data object Playing : GamePhase()

    /**
     * User submitted answer, awaiting reveal/result.
     * @param selectedAnswer The answer text selected by user
     * @param isCorrect Whether the answer is correct
     * @param revealState Current reveal animation state
     */
    data class Answered(
        val selectedAnswer: String,
        val isCorrect: Boolean,
        val revealState: AnswerRevealState
    ) : GamePhase()

    /**
     * Game ended - wrong answer or exit.
     * @param finalAmount The guaranteed amount player receives
     */
    data class GameOver(val finalAmount: Long) : GamePhase()

    /**
     * All questions answered correctly OR walked away with money.
     * @param totalAmount The total winnings
     */
    data class Victory(val totalAmount: Long) : GamePhase()
}
