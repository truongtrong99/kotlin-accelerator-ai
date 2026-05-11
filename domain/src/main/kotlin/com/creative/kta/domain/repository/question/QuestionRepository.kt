package com.creative.kta.domain.repository.question

import com.creative.kta.domain.model.question.QuizData

interface QuestionRepository {
    suspend fun newGameQuestions(): List<QuizData>
}
