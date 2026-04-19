package com.creative.aiquiz.data.repo.question

import kotlinx.serialization.Serializable

@Serializable
data class QuizData(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctOption: String,
    val category: String,
    val explanation: QuestionExplanation,
    val language: String,
    val difficulty: QuestionDifficulty
)

