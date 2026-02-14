package com.creative.aiquiz.feature.game.domain.lifeline

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.data.service.ai.AIHintResponse
import com.creative.aiquiz.data.service.ai.AIHintService
import com.creative.aiquiz.feature.game.domain.manage.AIAssistantData
import com.creative.aiquiz.data.repo.question.QuestionDifficulty
import com.creative.aiquiz.data.repo.question.QuizData
import kotlinx.coroutines.withContext
import timber.log.Timber
import kotlin.random.Random

class DefaultLifelineHelper(
    private val dispatchers: QzDispatchers,
    private val aiHintService: AIHintService
) : LifelineHelper {

    companion object {
        private const val TAG = "DefaultLifelineHelper"
        private const val DEFAULT_CONFIDENCE = 85
    }

    override suspend fun applyFiftyFifty(
        currentQuestion: QuizData,
    ): List<String> = withContext(dispatchers.io) {
        val correctAnswer = currentQuestion.correctOption
        val wrongAnswers = currentQuestion.options.filter { it != correctAnswer }
        require(wrongAnswers.isNotEmpty()) { "Question must have at least one wrong answer" }
        val randomWrongAnswer = wrongAnswers.random()

        currentQuestion.options.map {
            if (it == correctAnswer || it == randomWrongAnswer) it else ""
        }
    }

    override suspend fun generateAudiencePoll(currentQuestion: QuizData): Map<String, Float> = withContext(dispatchers.io) {
        val correctAnswer = currentQuestion.correctOption
        val wrongAnswers = currentQuestion.options.filter { it != correctAnswer }

        // Edge case: no wrong answers, correct answer gets 100%
        if (wrongAnswers.isEmpty()) {
            return@withContext currentQuestion.options.associateWith { option ->
                if (option == correctAnswer) 1.0f else 0.0f
            }
        }

        // Pre-calculate correct answer percentage based on difficulty
        val correctAnswerPercentage = when (currentQuestion.difficulty) {
            QuestionDifficulty.EASY -> Random.nextFloat() * 0.2f + 0.6f      // 60-80%
            QuestionDifficulty.MEDIUM -> Random.nextFloat() * 0.25f + 0.4f   // 40-65%
            QuestionDifficulty.HARD -> Random.nextFloat() * 0.3f + 0.25f     // 25-55%
        }

        // Pre-calculate wrong answer percentages
        val wrongAnswerPercentages = calculateWrongAnswerPercentages(
            wrongAnswers = wrongAnswers,
            remainingPercentage = 1.0f - correctAnswerPercentage
        )

        val result = currentQuestion.options.associateWith { option ->
            if (option == correctAnswer) correctAnswerPercentage
            else wrongAnswerPercentages[option] ?: 0.0f
        }

        val total = result.values.sum()
        result.mapValues { (_, value) -> value / total }
    }

    private fun calculateWrongAnswerPercentages(
        wrongAnswers: List<String>,
        remainingPercentage: Float
    ): Map<String, Float> {
        var remaining = remainingPercentage
        return buildMap {
            wrongAnswers.forEachIndexed { index, option ->
                val isLast = index == wrongAnswers.lastIndex
                val percentage = if (isLast) {
                    remaining
                } else {
                    val randomPortion = Random.nextFloat() * remaining * 0.7f
                    remaining -= randomPortion
                    randomPortion
                }
                put(option, percentage)
            }
        }
    }

    override suspend fun generateAIAssistant(currentQuestion: QuizData): AIAssistantData = withContext(dispatchers.io) {
        aiHintService.generateHint(currentQuestion).fold(
            onSuccess = { aiHintResponse ->
                Timber.tag(TAG).d("AI hint generated successfully")
                AIAssistantData(
                    selectedAnswer = currentQuestion.correctOption,
                    hint = aiHintResponse.hint,
                    confidence = aiHintResponse.confidence
                )
            },
            onFailure = { error ->
                Timber.tag(TAG).w(error, "AI hint failed, using local fallback")
                AIAssistantData(
                    selectedAnswer = currentQuestion.correctOption,
                    hint = currentQuestion.explanation.aiHintMessage,
                    confidence = DEFAULT_CONFIDENCE
                )
            }
        )
    }
}
