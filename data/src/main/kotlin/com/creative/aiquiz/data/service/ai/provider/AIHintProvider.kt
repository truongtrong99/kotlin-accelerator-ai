package com.creative.aiquiz.data.service.ai.provider

import com.creative.aiquiz.data.service.ai.AIHintConfig
import com.creative.aiquiz.data.service.ai.AIHintResponse

interface AIHintProvider {

    suspend fun isAvailable(): Boolean

    suspend fun generateHint(
        prompt: String,
        config: AIHintConfig
    ): Result<AIHintResponse>
}
