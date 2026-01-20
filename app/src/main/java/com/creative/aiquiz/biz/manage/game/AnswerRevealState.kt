package com.creative.aiquiz.biz.manage.game

/**
 * Tracks answer reveal animation state during [GamePhase.Answered].
 *
 * Used to control the two-phase reveal:
 * 1. PENDING - Answer selected, highlight shown, waiting for reveal
 * 2. REVEALED - Correct/wrong answer revealed with color feedback
 */

enum class AnswerRevealState {
    /** Answer selected, waiting to reveal correct/wrong */
    PENDING,

    /** Correct/wrong revealed with visual feedback */
    REVEALED
}
