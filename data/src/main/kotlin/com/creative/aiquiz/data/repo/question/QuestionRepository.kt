package com.creative.aiquiz.data.repo.question

interface QuestionRepository {
    suspend fun getQuestionsByDifficulty(
        difficulty: QuestionDifficulty,
        count: Int,
        excludeIds: List<Int> = emptyList(),
        category: String? = null
    ): List<QuizData>

    suspend fun getQuestionsBySeed(
        seed: Int,
        questionsPerDifficulty: Map<QuestionDifficulty, Int>
    ): List<QuizData>

    suspend fun getAvailableCategories(): List<String>
}
