package com.creative.aiquiz.data.service.ai.provider

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.data.service.ai.AIHintConfig
import com.creative.aiquiz.data.service.config.GeminiConfig
import com.creative.aiquiz.data.service.config.RemoteConfigManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GeminiHintProviderTest {

    private lateinit var mockRemoteConfig: RemoteConfigManager
    private val testApiKey = "test-api-key-123"
    private val testDispatcher = UnconfinedTestDispatcher()
    private val testDispatchers = object : QzDispatchers {
        override val io: CoroutineDispatcher = testDispatcher
        override val main: CoroutineDispatcher = testDispatcher
            override val mainImmediate: CoroutineDispatcher = testDispatcher
    }

    @Before
    fun setup() {
        mockRemoteConfig = mockk {
            coEvery { getGeminiConfig() } returns GeminiConfig(apiKey = testApiKey)
        }
    }

    private fun createMockClient(responseJson: String): HttpClient {
        return HttpClient(MockEngine) {
            engine {
                addHandler {
                    respond(
                        content = responseJson,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                    )
                }
            }
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
    }

    private fun createProvider(httpClient: HttpClient): GeminiHintProvider {
        return GeminiHintProvider(httpClient, mockRemoteConfig, testDispatchers)
    }

    @Test
    fun `isAvailable when API key configured then returns true`() = runTest {
        val client = createMockClient("{}")
        val sut = createProvider(client)

        assertTrue(sut.isAvailable())
    }

    @Test
    fun `isAvailable when API key blank then returns false`() = runTest {
        val mockNoKey = mockk<RemoteConfigManager> {
            coEvery { getGeminiConfig() } returns GeminiConfig(apiKey = "")
        }
        val client = createMockClient("{}")
        val sut = GeminiHintProvider(client, mockNoKey, testDispatchers)

        assertFalse(sut.isAvailable())
    }

    @Test
    fun `generateHint when API returns valid response then returns hint`() = runTest {
        val expectedHint = "Consider the historical context."
        val responseJson = """
            {
                "candidates": [{
                    "content": { "parts": [{"text": "$expectedHint"}] },
                    "finishReason": "STOP"
                }]
            }
        """.trimIndent()

        val client = createMockClient(responseJson)
        val sut = createProvider(client)

        val result = sut.generateHint("Test prompt", AIHintConfig())

        assertTrue(result.isSuccess)
        assertEquals(expectedHint, result.getOrNull()?.hint)
        val confidence = result.getOrNull()?.confidence ?: 0
        assertTrue("Confidence $confidence should be in 75..95", confidence in 75..95)
    }

    @Test
    fun `generateHint when API returns error then returns failure`() = runTest {
        val responseJson = """
            {
                "error": {
                    "code": 400,
                    "message": "Invalid request",
                    "status": "INVALID_ARGUMENT"
                }
            }
        """.trimIndent()

        val client = createMockClient(responseJson)
        val sut = createProvider(client)

        val result = sut.generateHint("Test prompt", AIHintConfig())

        assertTrue(result.isFailure)
    }

    @Test
    fun `generateHint when network fails then retries once`() = runTest {
        var callCount = 0
        val expectedHint = "Think differently."

        val mockEngine = MockEngine { _ ->
            callCount++
            if (callCount == 1) {
                throw Exception("Network error")
            } else {
                respond(
                    content = """{"candidates":[{"content":{"parts":[{"text":"$expectedHint"}]}}]}""",
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                )
            }
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
        val sut = createProvider(client)

        val result = sut.generateHint("Test prompt", AIHintConfig())

        assertEquals(2, callCount)
        assertTrue(result.isSuccess)
    }

    @Test
    fun `generateHint uses base URL from Remote Config`() = runTest {
        val customBaseUrl = "https://custom-endpoint.example.com/v1"
        val mockConfigWithCustomUrl = mockk<RemoteConfigManager> {
            coEvery { getGeminiConfig() } returns GeminiConfig(
                apiKey = testApiKey,
                baseUrl = customBaseUrl
            )
        }

        val responseJson = """
            {
                "candidates": [{
                    "content": { "parts": [{"text": "Test hint"}] }
                }]
            }
        """.trimIndent()

        var capturedUrl = ""
        val mockEngine = MockEngine { request ->
            capturedUrl = request.url.toString()
            respond(
                content = responseJson,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            )
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val sut = GeminiHintProvider(client, mockConfigWithCustomUrl, testDispatchers)
        val result = sut.generateHint("Test prompt", AIHintConfig())

        assertTrue(result.isSuccess)
        assertTrue(capturedUrl.startsWith(customBaseUrl))
    }

    @Test
    fun `generateHint retries according to Remote Config max retries`() = runTest {
        val customMaxRetries = 3
        val mockConfigWithCustomRetries = mockk<RemoteConfigManager> {
            coEvery { getGeminiConfig() } returns GeminiConfig(
                apiKey = testApiKey,
                maxRetries = customMaxRetries
            )
        }

        var callCount = 0
        val mockEngine = MockEngine { _ ->
            callCount++
            throw Exception("Network error")
        }

        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val sut = GeminiHintProvider(client, mockConfigWithCustomRetries, testDispatchers)
        val result = sut.generateHint("Test prompt", AIHintConfig())

        assertTrue(result.isFailure)
        assertEquals(customMaxRetries + 1, callCount)
    }
}
