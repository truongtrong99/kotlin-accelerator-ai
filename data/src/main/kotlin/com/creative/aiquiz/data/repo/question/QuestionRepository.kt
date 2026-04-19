package com.creative.aiquiz.data.repo.question

interface QuestionRepository {
    suspend fun newGameQuestions(): List<QuizData>
}
