package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.repo.lifeline.LifelineState
import com.creative.aiquiz.biz.repo.lifeline.LifelineType
import com.creative.aiquiz.biz.repo.question.QuizData

/**
 * Session data - questions, lifelines, money (slow-changing data).
 * Separated from timer data for performance (timer updates 60fps).
 *
 * ## Lifecycle
 * - Created at game load via [empty] then populated
 * - Updated on answer, lifeline use, or next question
 * - Cleared on game end/reset
 */
data class SessionData(
    val sessionId: String,
    val questions: List<QuizData>,
    val currentQuestionIndex: Int,
    val availableLifelines: List<LifelineState>,
    val moneyEarned: Long,
    val guaranteedAmount: Long,
    val watchAdCount: Int
) {
    companion object {
        fun empty() = SessionData(
            sessionId = "",
            questions = emptyList(),
            currentQuestionIndex = 0,
            availableLifelines = emptyList(),
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0
        )
    }

    /**
     * Check if session has been populated with questions.
     */
    fun isInitialized() = questions.isNotEmpty()

    /**
     * Get current question. Throws if not initialized.
     */
    val currentQuestion: QuizData
        get() = questions[currentQuestionIndex]

    /**
     * Check if lifeline can be used (available and not used).
     */
    fun canUseLifeline(type: LifelineType): Boolean =
        availableLifelines.find { it.type == type }?.canBeUsed() == true

    /**
     * Return copy with lifeline marked as used.
     */
    fun withLifelineUsed(type: LifelineType) = copy(
        availableLifelines = availableLifelines.map { lifeline ->
            if (lifeline.type == type) lifeline.markAsUsed() else lifeline
        }
    )
}
