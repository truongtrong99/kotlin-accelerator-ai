package com.creative.kta.feature.game.domain.lifeline

import com.creative.kta.feature.game.domain.manage.AIAssistantData
import com.creative.kta.domain.model.question.QuizData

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
