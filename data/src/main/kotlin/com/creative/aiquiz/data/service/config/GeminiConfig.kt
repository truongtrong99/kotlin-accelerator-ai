package com.creative.aiquiz.data.service.config

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeminiConfig(
    @SerialName("api_key")
    val apiKey: String = "",
    @SerialName("base_url")
    val baseUrl: String = "https://generativelanguage.googleapis.com/v1beta",
    @SerialName("max_retries")
    val maxRetries: Int = 1,
    @SerialName("model_name")
    val modelName: String = "gemini-2.0-flash",
    @SerialName("hint_prompt")
    val hintPrompt: String = "You are a quiz hint generator. Generate a SHORT (1 sentence, max 15 words) hint that guides thinking without revealing the answer. Question: {question} Options: {options}"
)
