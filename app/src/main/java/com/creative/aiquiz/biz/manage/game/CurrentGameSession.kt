package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.repo.lifeline.LifelineState
import com.creative.aiquiz.biz.repo.lifeline.LifelineType
import com.creative.aiquiz.biz.repo.question.QuizData
import java.util.UUID

/**
 * Game session - composed from GamePhase + UIOverlay + SessionData.
 *
 * Created by dan on 11/10/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
data class CurrentGameSession(
    val sessionId: String = UUID.randomUUID().toString(),
    val questions: List<QuizData>,
    val currentQuestionIndex: Int,
    val availableLifelines: List<LifelineState>,
    val moneyEarned: Long,
    val guaranteedAmount: Long,

    // Core state
    val gamePhase: GamePhase = GamePhase.NotStarted,
    val uiOverlay: UIOverlay = UIOverlay.None,
    val watchAdCount: Int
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
                watchAdCount = 0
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
