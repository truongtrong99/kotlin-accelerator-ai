package com.creative.aiquiz.data.service.config

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FirebaseRemoteConfigManagerTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val remoteConfig: FirebaseRemoteConfig = mockk(relaxed = true)
    private val dispatchers = object : QzDispatchers {
        override val io: CoroutineDispatcher = testDispatcher
        override val main: CoroutineDispatcher = testDispatcher
            override val mainImmediate: CoroutineDispatcher = testDispatcher
    }
    private val json = Json { ignoreUnknownKeys = true }
    private val testScope = CoroutineScope(SupervisorJob() + testDispatcher)
    private val sut = FirebaseRemoteConfigManager(remoteConfig, dispatchers, json, testScope)

    @Test
    fun `getGameConfig parses JSON and converts seconds to milliseconds`() = runTest {
        every { remoteConfig.getString("game_config") } returns
            """{"timer_duration_seconds":30,"max_questions_per_game":15,"watch_ad_count":1}"""
        val config = sut.getGameConfig()
        assertEquals(30_000L, config.timerDurationMs)
        assertEquals(15, config.maxQuestionsPerGame)
        assertEquals(1, config.watchAdCount)
    }

    @Test
    fun `isFeatureEnabled delegates to getBoolean`() = runTest {
        every { remoteConfig.getBoolean("feature_ai_hints") } returns true
        assertTrue(sut.isFeatureEnabled("feature_ai_hints"))
    }

    @Test
    fun `isFeatureEnabled returns false when disabled`() = runTest {
        every { remoteConfig.getBoolean("feature_audio") } returns false
        assertFalse(sut.isFeatureEnabled("feature_audio"))
    }

    @Test
    fun `getGameConfig falls back to defaults when JSON is blank`() = runTest {
        every { remoteConfig.getString("game_config") } returns ""
        val defaults = GameConfig()
        val config = sut.getGameConfig()
        assertEquals(defaults.timerDurationMs, config.timerDurationMs)
        assertEquals(defaults.maxQuestionsPerGame, config.maxQuestionsPerGame)
        assertEquals(defaults.watchAdCount, config.watchAdCount)
    }

    @Test
    fun `getGameConfig falls back to defaults when JSON is invalid`() = runTest {
        every { remoteConfig.getString("game_config") } returns "not-json"
        val defaults = GameConfig()
        val config = sut.getGameConfig()
        assertEquals(defaults.timerDurationMs, config.timerDurationMs)
        assertEquals(defaults.maxQuestionsPerGame, config.maxQuestionsPerGame)
        assertEquals(defaults.watchAdCount, config.watchAdCount)
    }
}
