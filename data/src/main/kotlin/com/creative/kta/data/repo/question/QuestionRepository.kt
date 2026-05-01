package com.creative.kta.data.repo.question

interface QuestionRepository {
    suspend fun newGameQuestions(): List<QuizData>
}
