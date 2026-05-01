package com.creative.kta.feature.game.domain.lifeline

import com.creative.kta.feature.game.domain.manage.AIAssistantData
import com.creative.kta.data.repo.question.QuizData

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
