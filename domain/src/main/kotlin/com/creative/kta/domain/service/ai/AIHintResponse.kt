package com.creative.kta.domain.service.ai

data class AIHintResponse(
    val hint: String,
    val confidence: Int = (69..100).random(),
)
