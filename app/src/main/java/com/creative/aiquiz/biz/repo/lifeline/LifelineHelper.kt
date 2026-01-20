package com.creative.aiquiz.biz.repo.lifeline

import com.creative.aiquiz.biz.manage.game.AIAssistantData
import com.creative.aiquiz.biz.repo.question.QuizData

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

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
