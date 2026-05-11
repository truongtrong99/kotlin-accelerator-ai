package com.creative.kta.data.service.ai

import com.creative.kta.data.service.ai.provider.AIHintProvider
import com.creative.kta.data.service.config.RemoteConfigManager
import com.creative.kta.domain.model.question.QuizData
import com.creative.kta.domain.service.ai.AIHintResponse
import com.creative.kta.domain.service.ai.AIHintService
import timber.log.Timber

class AIHintServiceImpl(
    private val remoteConfigManager: RemoteConfigManager,
    private val primaryProvider: AIHintProvider,
    private val fallbackProvider: AIHintProvider
) : AIHintService {

    companion object {
        private const val TAG = "AIHintServiceImpl"
    }

    internal fun hasValidTemplate(prompt: String): Boolean =
        prompt.contains("{question}") && prompt.contains("{options}")

    override suspend fun generateHint(quizData: QuizData): Result<AIHintResponse> {
        val geminiConfig = remoteConfigManager.getGeminiConfig()

        val config = AIHintConfig(
            model = geminiConfig.modelName,
            fallbackHint = quizData.explanation.aiHintMessage
        )

        if (!hasValidTemplate(geminiConfig.hintPrompt)) {
            Timber.tag(TAG).w("Invalid hint prompt template, using fallback provider")
            return fallbackProvider.generateHint("", config)
        }

        val prompt = geminiConfig.hintPrompt
            .replace("{question}", quizData.question)
            .replace("{options}", quizData.options.joinToString(", "))

        if (primaryProvider.isAvailable()) {
            val result = primaryProvider.generateHint(prompt, config)
            if (result.isSuccess) {
                Timber.tag(TAG).d("Primary provider succeeded: ${primaryProvider::class}")
                return result
            }
            Timber.tag(TAG).w("Primary provider failed, trying fallback")
        }

        Timber.tag(TAG).d("Using fallback provider: ${fallbackProvider::class}")
        return fallbackProvider.generateHint(prompt, config)
    }
}
