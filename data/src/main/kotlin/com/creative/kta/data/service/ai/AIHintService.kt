package com.creative.kta.data.service.ai

import com.creative.kta.data.repo.question.QuizData

interface AIHintService {
    suspend fun generateHint(quizData: QuizData): Result<AIHintResponse>
}
