package com.creative.kta.domain.service.ai

import com.creative.kta.domain.model.question.QuizData

interface AIHintService {
    suspend fun generateHint(quizData: QuizData): Result<AIHintResponse>
}
