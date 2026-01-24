package com.creative.aiquiz.feature.game.domain.lifeline

import com.creative.aiquiz.feature.game.domain.manage.AIAssistantData
import com.creative.aiquiz.data.repo.question.QuizData

interface LifelineHelper {

    suspend fun applyFiftyFifty(
        currentQuestion: QuizData,
    ): List<String>

    suspend fun generateAudiencePoll(
        currentQuestion: QuizData,
    ): Map<String, Float>

    suspend fun generateAIAssistant(
        currentQuestion: QuizData
    ): AIAssistantData
}
