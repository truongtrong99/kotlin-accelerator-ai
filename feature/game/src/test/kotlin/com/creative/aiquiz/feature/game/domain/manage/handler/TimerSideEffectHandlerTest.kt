package com.creative.aiquiz.feature.game.domain.manage.handler

import com.creative.aiquiz.feature.game.domain.manage.GameSideEffect
import com.creative.aiquiz.feature.game.domain.util.GameTimer
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class TimerSideEffectHandlerTest {

    private val gameTimer: GameTimer = mockk(relaxed = true)
    private val onTimerStart: (Long) -> Unit = mockk(relaxed = true)
    private val onTick: (Long) -> Unit = mockk(relaxed = true)
    private val onTimerComplete: () -> Unit = mockk(relaxed = true)
    private lateinit var sut: TimerSideEffectHandler

    @Before
    fun setup() {
        sut = TimerSideEffectHandler(gameTimer, onTimerStart, onTick, onTimerComplete)
    }

    @Test
    fun `StartTimer calls onTimerStart and gameTimer start`() = runTest {
        sut.handle(GameSideEffect.StartTimer(30_000L))

        verify { onTimerStart(30_000L) }
        verify {
            gameTimer.start(
                totalMillis = 30_000L,
                onTick = onTick,
                onComplete = any(),
            )
        }
    }

    @Test
    fun `PauseTimer calls gameTimer pause`() = runTest {
        sut.handle(GameSideEffect.PauseTimer)
        verify { gameTimer.pause() }
    }

    @Test
    fun `ResumeTimer calls gameTimer resume`() = runTest {
        sut.handle(GameSideEffect.ResumeTimer)
        verify { gameTimer.resume() }
    }

    @Test
    fun `StopTimer calls gameTimer stop`() = runTest {
        sut.handle(GameSideEffect.StopTimer)
        verify { gameTimer.stop() }
    }

    @Test
    fun `ignores non-timer effects`() = runTest {
        sut.handle(GameSideEffect.NavigateToMenu)
        verify(exactly = 0) { gameTimer.start(any(), any(), any()) }
        verify(exactly = 0) { gameTimer.pause() }
        verify(exactly = 0) { gameTimer.resume() }
        verify(exactly = 0) { gameTimer.stop() }
    }
}
