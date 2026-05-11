package com.creative.kta.data.service.ai.provider

import com.creative.kta.data.service.ai.AIHintConfig
import com.creative.kta.domain.service.ai.AIHintResponse

class LocalHintProvider : AIHintProvider {

    companion object {
        private const val DEFAULT_HINT = "Consider the context of the question carefully."
    }

    override suspend fun isAvailable(): Boolean = true

    override suspend fun generateHint(
        prompt: String,
        config: AIHintConfig
    ): Result<AIHintResponse> = Result.success(
        AIHintResponse(
            hint = config.fallbackHint.ifBlank { DEFAULT_HINT },
            confidence = (50..70).random(),
        )
    )
}
