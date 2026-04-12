package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.feature.game.domain.lifeline.LifelineState
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineType
import com.creative.aiquiz.data.repo.question.QuizData

data class SessionData(
    val sessionId: String,
    val questions: List<QuizData>,
    val currentQuestionIndex: Int,
    val availableLifelines: List<LifelineState>,
    val moneyEarned: Long,
    val guaranteedAmount: Long,
    val watchAdCount: Int,
    val isDailyChallenge: Boolean = false
) {
    companion object {
        fun empty() = SessionData(
            sessionId = "",
            questions = emptyList(),
            currentQuestionIndex = 0,
            availableLifelines = emptyList(),
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            watchAdCount = 0,
            isDailyChallenge = false
        )
    }

    fun isInitialized() = questions.isNotEmpty()

    val currentQuestion: QuizData
        get() = questions[currentQuestionIndex]

    fun canUseLifeline(type: LifelineType): Boolean =
        availableLifelines.find { it.type == type }?.canBeUsed() == true

    fun withLifelineUsed(type: LifelineType) = copy(
        availableLifelines = availableLifelines.map { lifeline ->
            if (lifeline.type == type) lifeline.markAsUsed() else lifeline
        }
    )
}
