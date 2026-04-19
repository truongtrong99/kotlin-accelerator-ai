package com.creative.aiquiz.feature.game.domain.manage.handler

import com.creative.aiquiz.data.service.analytics.AnalyticsEvent
import com.creative.aiquiz.data.service.analytics.AnalyticsManager
import com.creative.aiquiz.feature.game.domain.manage.GameSideEffect
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class AnalyticsSideEffectHandlerTest {

    private val analyticsManager: AnalyticsManager = mockk(relaxed = true)
    private lateinit var sut: AnalyticsSideEffectHandler

    @Before
    fun setup() {
        sut = AnalyticsSideEffectHandler(analyticsManager)
    }

    @Test
    fun `LogAnalytics calls analyticsManager logEvent`() = runTest {
        val params = mapOf("key" to "value")
        sut.handle(GameSideEffect.LogAnalytics(AnalyticsEvent.GAME_STARTED, params))

        verify { analyticsManager.logEvent(AnalyticsEvent.GAME_STARTED, params) }
    }

    @Test
    fun `ignores non-analytics effects`() = runTest {
        sut.handle(GameSideEffect.StopTimer)
        verify(exactly = 0) { analyticsManager.logEvent(any(), any()) }
    }
}
