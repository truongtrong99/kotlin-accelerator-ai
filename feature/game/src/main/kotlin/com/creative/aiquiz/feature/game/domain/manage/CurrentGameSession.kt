package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.feature.game.domain.lifeline.LifelineState
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineType
import com.creative.aiquiz.data.repo.question.QuizData
import java.util.UUID

data class CurrentGameSession(
    val sessionId: String = UUID.randomUUID().toString(),
    val questions: List<QuizData>,
    val currentQuestionIndex: Int,
    val availableLifelines: List<LifelineState>,
    val moneyEarned: Long,
    val guaranteedAmount: Long,

    val gamePhase: GamePhase = GamePhase.NotStarted,
    val uiOverlay: UIOverlay = UIOverlay.None,
    val watchAdCount: Int,
    val isDailyChallenge: Boolean = false
) {
    companion object {
        fun empty(): CurrentGameSession {
            return CurrentGameSession(
                sessionId = "",
                questions = emptyList(),
                currentQuestionIndex = 0,
                availableLifelines = emptyList(),
                moneyEarned = 0L,
                guaranteedAmount = 0L,
                gamePhase = GamePhase.NotStarted,
                uiOverlay = UIOverlay.None,
                watchAdCount = 0,
                isDailyChallenge = false
            )
        }
    }

    fun isInitialized(): Boolean = questions.isNotEmpty()

    val currentQuestion: QuizData
        get() = questions[currentQuestionIndex]

    fun hasMoreQuestions(): Boolean = currentQuestionIndex < questions.size - 1

    fun canUseLifeline(type: LifelineType): Boolean {
        return availableLifelines.find { it.type == type }?.canBeUsed() == true
            && gamePhase == GamePhase.Playing
    }

    fun withLifelineUsed(type: LifelineType): CurrentGameSession {
        return copy(availableLifelines = availableLifelines.map { lifeline ->
            if (lifeline.type == type) lifeline.markAsUsed() else lifeline
        })
    }

    fun withNextQuestion(): CurrentGameSession {
        require(hasMoreQuestions()) { "No more questions available" }
        return copy(
            currentQuestionIndex = currentQuestionIndex + 1,
            gamePhase = GamePhase.Playing,
            uiOverlay = UIOverlay.None
        )
    }

    fun canWalkAway(): Boolean {
        return isInitialized() && guaranteedAmount > 0
    }
}
