package com.creative.aiquiz.data.service.ai

import com.creative.aiquiz.data.repo.question.QuizData

interface AIHintService {
    suspend fun generateHint(quizData: QuizData): Result<AIHintResponse>
}
