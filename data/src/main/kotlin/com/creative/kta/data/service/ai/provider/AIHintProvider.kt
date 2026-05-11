package com.creative.kta.data.service.ai.provider

import com.creative.kta.data.service.ai.AIHintConfig
import com.creative.kta.domain.service.ai.AIHintResponse

interface AIHintProvider {

    suspend fun isAvailable(): Boolean

    suspend fun generateHint(
        prompt: String,
        config: AIHintConfig
    ): Result<AIHintResponse>
}
