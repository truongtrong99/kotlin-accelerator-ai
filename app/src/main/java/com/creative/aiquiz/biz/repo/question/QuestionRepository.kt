package com.creative.aiquiz.biz.repo.question

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

interface QuestionRepository {
    suspend fun getQuestionsByDifficulty(
        difficulty: QuestionDifficulty,
        count: Int,
        excludeIds: List<Int> = emptyList()
    ): List<QuizData>
}
