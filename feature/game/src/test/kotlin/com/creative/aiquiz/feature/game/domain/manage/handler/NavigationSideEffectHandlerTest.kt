package com.creative.aiquiz.feature.game.domain.manage.handler

import com.creative.aiquiz.feature.game.domain.manage.GameSideEffect
import com.creative.aiquiz.feature.game.viewmodel.GameEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import app.cash.turbine.test
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class NavigationSideEffectHandlerTest {

    private val gameEvents = MutableSharedFlow<GameEvent>(extraBufferCapacity = 10)
    private lateinit var sut: NavigationSideEffectHandler

    @Before
    fun setup() {
        sut = NavigationSideEffectHandler(gameEvents)
    }

    @Test
    fun `NavigateToMenu emits NavigateToMenu event`() = runTest {
        gameEvents.test {
            sut.handle(GameSideEffect.NavigateToMenu)
            assertEquals(GameEvent.NavigateToMenu, awaitItem())
        }
    }

    @Test
    fun `ShareText emits ShareResult event`() = runTest {
        gameEvents.test {
            sut.handle(GameSideEffect.ShareText("I won!"))
            assertEquals(GameEvent.ShareResult("I won!"), awaitItem())
        }
    }

    @Test
    fun `ignores non-navigation effects`() = runTest {
        gameEvents.test {
            sut.handle(GameSideEffect.StopTimer)
            expectNoEvents()
        }
    }
}
