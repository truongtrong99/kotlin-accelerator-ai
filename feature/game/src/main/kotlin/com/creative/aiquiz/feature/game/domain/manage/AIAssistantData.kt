package com.creative.aiquiz.feature.game.domain.manage

data class AIAssistantData(
    val selectedAnswer: String,
    val hint: String,
    val confidence: Int
)
