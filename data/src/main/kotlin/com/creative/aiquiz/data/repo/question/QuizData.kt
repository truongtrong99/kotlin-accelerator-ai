package com.creative.aiquiz.data.repo.question

import kotlinx.serialization.Serializable

enum class QuestionDifficulty(val value: String) {
    EASY("easy"),
    MEDIUM("medium"),
    HARD("hard")
}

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

@Serializable
data class QuestionExplanation(
    val explainForTrueAnswer: String,
    val explainForWrongAnswers: Map<String, String>,
    val aiHintMessage: String,
)
