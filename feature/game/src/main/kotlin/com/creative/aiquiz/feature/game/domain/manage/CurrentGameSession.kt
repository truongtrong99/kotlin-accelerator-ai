package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.data.model.LifelineState
import com.creative.aiquiz.data.model.LifelineType
import com.creative.aiquiz.data.repo.question.QuizData
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import java.util.UUID

data class CurrentGameSession(
    val sessionId: String = UUID.randomUUID().toString(),
    val questions: ImmutableList<QuizData>,
    val currentQuestionIndex: Int,
    val availableLifelines: ImmutableList<LifelineState>,
    val moneyEarned: Long,
    val guaranteedAmount: Long,
    val audiencePollResults: ImmutableMap<String, Float>? = null,
) {
    companion object {
        fun empty(): CurrentGameSession {
            return CurrentGameSession(
                sessionId = "",
                questions = persistentListOf(),
                currentQuestionIndex = 0,
                availableLifelines = persistentListOf(),
                moneyEarned = 0L,
                guaranteedAmount = 0L,
            )
        }
    }

    fun isInitialized(): Boolean = questions.isNotEmpty()

    val currentQuestion: QuizData
        get() = questions[currentQuestionIndex]

    fun hasMoreQuestions(): Boolean = currentQuestionIndex < questions.size - 1

    fun canUseLifeline(type: LifelineType): Boolean =
        availableLifelines.find { it.type == type }?.canBeUsed() == true

    fun withLifelineUsed(type: LifelineType): CurrentGameSession {
        return copy(availableLifelines = availableLifelines.map { lifeline ->
            if (lifeline.type == type) lifeline.markAsUsed() else lifeline
        }.toPersistentList())
    }
}
