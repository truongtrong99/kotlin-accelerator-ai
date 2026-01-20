package com.creative.aiquiz.biz.repo.lifeline

import com.creative.aiquiz.biz.dispatchers.QzDispatchers
import com.creative.aiquiz.biz.manage.game.AIAssistantData
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import com.creative.aiquiz.biz.repo.question.QuizData
import kotlinx.coroutines.withContext
import kotlin.random.Random

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

class DefaultLifelineHelper(
    private val dispatchers: QzDispatchers
) : LifelineHelper {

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

        // Build result map with pre-calculated values
        val result = currentQuestion.options.associateWith { option ->
            if (option == correctAnswer) correctAnswerPercentage
            else wrongAnswerPercentages[option] ?: 0.0f
        }

        // Normalize to ensure sum equals 1.0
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
        AIAssistantData(
            selectedAnswer = currentQuestion.correctOption,
            hint = currentQuestion.explanation.aiHintMessage,
            confidence = Random.nextInt(69, 100)
        )
    }
}
