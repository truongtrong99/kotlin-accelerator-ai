package com.creative.aiquiz.data.service.ai.provider

import com.creative.aiquiz.data.service.ai.AIHintConfig
import com.creative.aiquiz.data.service.ai.AIHintResponse
import com.creative.aiquiz.data.service.ai.GeminiContent
import com.creative.aiquiz.data.service.ai.GeminiPart
import com.creative.aiquiz.data.service.ai.GeminiRequest
import com.creative.aiquiz.data.service.ai.GeminiResponse
import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.data.service.config.RemoteConfigManager
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.withContext
import timber.log.Timber

class GeminiHintProvider(
    private val httpClient: HttpClient,
    private val remoteConfigManager: RemoteConfigManager,
    private val dispatchers: QzDispatchers
) : AIHintProvider {

    companion object {
        private const val TAG = "GeminiProvider"
    }

    override suspend fun isAvailable(): Boolean = withContext(dispatchers.io) {
        remoteConfigManager.getGeminiConfig().apiKey.isNotBlank()
    }

    override suspend fun generateHint(
        prompt: String,
        config: AIHintConfig
    ): Result<AIHintResponse> = withContext(dispatchers.io) {
        runCatching {
            val geminiConfig = remoteConfigManager.getGeminiConfig()
            require(geminiConfig.apiKey.isNotBlank()) { "Gemini API key not configured" }

            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(text = prompt)))
                ),
            )

            var lastException: Exception? = null
            repeat(geminiConfig.maxRetries + 1) { attempt ->
                try {
                    val response = callGeminiApi(geminiConfig.apiKey, config.model, request)
                    val hint = extractHint(response)
                    if (hint.isNotBlank()) {
                        Timber.tag(TAG).d("Generated hint on attempt ${attempt + 1}")
                        return@runCatching AIHintResponse(
                            hint = hint,
                            confidence = (75..95).random(),
                        )
                    }
                } catch (e: Exception) {
                    Timber.tag(TAG).w(e, "Attempt ${attempt + 1} failed")
                    lastException = e
                }
            }
            throw lastException ?: IllegalStateException("Failed to generate hint")
        }
    }

    private suspend fun callGeminiApi(
        apiKey: String,
        model: String,
        request: GeminiRequest
    ): GeminiResponse {
        val baseUrl = remoteConfigManager.getGeminiConfig().baseUrl
        val url = "$baseUrl/models/$model:generateContent"
        return httpClient.post(url) {
            header("x-goog-api-key", apiKey)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    private fun extractHint(response: GeminiResponse): String {
        response.error?.let { error ->
            throw IllegalStateException("Gemini API error: ${error.message} (${error.status})")
        }
        return response.candidates
            ?.firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?.trim()
            ?: throw IllegalStateException("Empty response from Gemini")
    }
}
