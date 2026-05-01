package com.creative.kta.data.service.ai

import kotlinx.serialization.Serializable

@Serializable
data class AIHintConfig(
    val model: String = "",
    val fallbackHint: String = ""
)
