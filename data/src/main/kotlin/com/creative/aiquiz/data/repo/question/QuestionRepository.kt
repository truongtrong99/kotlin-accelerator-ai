package com.creative.aiquiz.data.repo.question

interface QuestionRepository {
    suspend fun getQuestionsByDifficulty(
        difficulty: QuestionDifficulty,
        count: Int,
        excludeIds: List<Int> = emptyList()
    ): List<QuizData>
}
