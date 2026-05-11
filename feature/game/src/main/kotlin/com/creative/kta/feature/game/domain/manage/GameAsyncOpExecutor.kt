package com.creative.kta.feature.game.domain.manage

import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.domain.config.QuizGameConfig
import com.creative.kta.domain.model.LifelineState
import com.creative.kta.domain.repository.question.QuestionRepository
import com.creative.kta.feature.game.domain.lifeline.LifelineHelper
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.UUID

/**
 * Pure async I/O executor. Each method do I/O and returns data.
 * Never dispatches actions or mutates state — ViewModel orchestrates results.
 * Session is passed as parameter to avoid stale-state reads from async contexts.
 */
class GameAsyncOpExecutor(
    private val questionRepository: QuestionRepository,
    private val lifelineHelper: LifelineHelper,
    private val answerProcessor: AnswerProcessor,
    private val dispatchers: QzDispatchers,
) {

    companion object {
        private const val TAG = "AsyncOpExecutor"
    }

    suspend fun loadGame(): Pair<CurrentGameSession, Long> = withContext(dispatchers.io) {
        val session = CurrentGameSession(
            sessionId = UUID.randomUUID().toString(),
            questions = questionRepository.newGameQuestions().toImmutableList(),
            currentQuestionIndex = 0,
            availableLifelines = QuizGameConfig.ENABLED_LIFE_LINES.map { type ->
                LifelineState(type = type, isUsed = false, isAvailable = true)
            }.toPersistentList(),
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )

        Timber.tag(TAG).d("Game loaded: %s", session.toString())
        session to QuizGameConfig.TIME_PER_QUESTION
    }

    suspend fun processAnswer(answer: String, session: CurrentGameSession): AnswerProcessor.AnswerResult =
        withContext(dispatchers.io) {
            answerProcessor.processAnswer(
                answer = answer,
                question = session.currentQuestion,
                questionIndex = session.currentQuestionIndex,
                currentGuaranteed = session.guaranteedAmount,
            )
        }

    suspend fun requestFiftyFifty(session: CurrentGameSession): CurrentGameSession = withContext(dispatchers.io) {
        val newOptions = lifelineHelper.applyFiftyFifty(session.currentQuestion)
        val updatedQuestions = session.questions.mapIndexed { idx, q ->
            if (idx == session.currentQuestionIndex) q.copy(options = newOptions) else q
        }
        // Lifeline already marked used in reducer — only update question options here
        session.copy(questions = updatedQuestions.toPersistentList())
    }

    suspend fun requestAudiencePoll(session: CurrentGameSession): Map<String, Float> = withContext(dispatchers.io) {
        // Lifeline guard already handled in reducer
        lifelineHelper.generateAudiencePoll(session.currentQuestion)
    }

    suspend fun requestAIAssistant(session: CurrentGameSession): AIAssistantData = withContext(dispatchers.io) {
        // Lifeline guard already handled in reducer
        lifelineHelper.generateAIAssistant(session.currentQuestion)
    }
}
