package com.creative.kta.domain.model.question

import kotlinx.serialization.Serializable

@Serializable
data class QuestionExplanation(
    val explainForTrueAnswer: String,
    val explainForWrongAnswers: Map<String, String>,
    val aiHintMessage: String,
)