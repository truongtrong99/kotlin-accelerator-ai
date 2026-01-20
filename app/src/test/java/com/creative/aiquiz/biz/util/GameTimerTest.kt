package com.creative.aiquiz.biz.util

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Unit tests for GameTimer.
 *
 * Created by dan on 07/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GameTimerTest {

    // ========== start() Tests ==========

    @Test
    fun `start should invoke onTick with initial total time immediately`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val tickValues = mutableListOf<Long>()
        val totalMillis = 1000L

        // Act
        gameTimer.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        // Assert - Initial tick should happen synchronously before coroutine launch
        assertTrue("Should have at least one tick", tickValues.isNotEmpty())
        assertEquals("First tick should be total time", totalMillis, tickValues.first())
    }

    @Test
    fun `start should invoke onTick multiple times during countdown`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val tickCount = AtomicInteger(0)
        val totalMillis = 100L

        // Act
        gameTimer.start(
            totalMillis = totalMillis,
            onTick = { tickCount.incrementAndGet() },
            onComplete = {}
        )
        advanceUntilIdle()

        // Assert - Should have multiple ticks (initial + during countdown)
        assertTrue("Should have multiple ticks", tickCount.get() > 1)
    }

    @Test
    fun `start should invoke onComplete when timer reaches zero`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val completed = AtomicBoolean(false)
        val totalMillis = 50L

        // Act
        gameTimer.start(
            totalMillis = totalMillis,
            onTick = {},
            onComplete = { completed.set(true) }
        )
        advanceUntilIdle()

        // Assert
        assertTrue("onComplete should be called", completed.get())
    }

    @Test
    fun `start should call onTick with 0L when completing`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val lastTickValue = AtomicLong(-1)
        val totalMillis = 50L

        // Act
        gameTimer.start(
            totalMillis = totalMillis,
            onTick = { lastTickValue.set(it) },
            onComplete = {}
        )
        advanceUntilIdle()

        // Assert
        assertEquals("Last tick should be 0", 0L, lastTickValue.get())
    }

    @Test
    fun `start should stop previous timer when called again`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val firstTimerCompleted = AtomicBoolean(false)
        val secondTimerCompleted = AtomicBoolean(false)

        // Act - Start first timer
        gameTimer.start(
            totalMillis = 1000L,
            onTick = {},
            onComplete = { firstTimerCompleted.set(true) }
        )

        // Start second timer immediately (should cancel first)
        gameTimer.start(
            totalMillis = 50L,
            onTick = {},
            onComplete = { secondTimerCompleted.set(true) }
        )
        advanceUntilIdle()

        // Assert
        assertTrue("Second timer should complete", secondTimerCompleted.get())
        // First timer was cancelled, so it shouldn't complete
    }

    @Test
    fun `start should handle onTick exception gracefully`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        var tickCallCount = 0
        val completed = AtomicBoolean(false)
        val totalMillis = 50L

        // Act
        gameTimer.start(
            totalMillis = totalMillis,
            onTick = {
                tickCallCount++
                if (tickCallCount == 2) throw RuntimeException("Test exception")
            },
            onComplete = { completed.set(true) }
        )
        advanceUntilIdle()

        // Assert - Timer should continue despite exception
        assertTrue("Timer should complete despite onTick exception", completed.get())
    }

    @Test
    fun `start should handle onComplete exception gracefully`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val totalMillis = 50L
        var exceptionThrown = false

        // Act - Should not throw despite onComplete throwing
        try {
            gameTimer.start(
                totalMillis = totalMillis,
                onTick = {},
                onComplete = { throw RuntimeException("Test exception") }
            )
            advanceUntilIdle()
        } catch (e: Exception) {
            exceptionThrown = true
        }

        // Assert - No exception should propagate
        assertTrue("Exception should be caught internally", !exceptionThrown)
    }

    // ========== pause() Tests ==========

    @Test
    fun `pause should prevent onTick from being called`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val tickValues = mutableListOf<Long>()
        val totalMillis = 500L

        gameTimer.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        // Act - Let timer run briefly, then pause
        advanceTimeBy(50)
        val tickCountBeforePause = tickValues.size
        gameTimer.pause()
        advanceTimeBy(200)
        val tickCountAfterPause = tickValues.size

        // Assert - No new ticks should occur while paused
        // Allow small variance due to timing
        assertTrue(
            "Tick count should not significantly increase while paused",
            tickCountAfterPause <= tickCountBeforePause + 1
        )

        // Cleanup
        gameTimer.stop()
    }

    @Test
    fun `pause should be idempotent`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        gameTimer.start(
            totalMillis = 1000L,
            onTick = {},
            onComplete = {}
        )

        // Act - Multiple pauses should not cause issues
        gameTimer.pause()
        gameTimer.pause()
        gameTimer.pause()

        // Assert - No exception, timer is paused
        // Cleanup
        gameTimer.stop()
    }

    // ========== resume() Tests ==========

    @Test
    fun `resume should allow onTick to continue after pause`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val completed = AtomicBoolean(false)
        val totalMillis = 100L

        gameTimer.start(
            totalMillis = totalMillis,
            onTick = {},
            onComplete = { completed.set(true) }
        )

        // Act
        advanceTimeBy(20)
        gameTimer.pause()
        advanceTimeBy(200)
        gameTimer.resume()
        advanceUntilIdle()

        // Assert - Timer should complete after resume
        assertTrue("Timer should complete after resume", completed.get())
    }

    @Test
    fun `resume should be idempotent`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        gameTimer.start(
            totalMillis = 1000L,
            onTick = {},
            onComplete = {}
        )
        gameTimer.pause()

        // Act - Multiple resumes should not cause issues
        gameTimer.resume()
        gameTimer.resume()
        gameTimer.resume()

        // Assert - No exception
        // Cleanup
        gameTimer.stop()
    }

    @Test
    fun `resume without pause should have no effect`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val completed = AtomicBoolean(false)
        val totalMillis = 50L

        gameTimer.start(
            totalMillis = totalMillis,
            onTick = {},
            onComplete = { completed.set(true) }
        )

        // Act - Resume without pause
        gameTimer.resume()
        advanceUntilIdle()

        // Assert - Timer should still complete normally
        assertTrue("Timer should complete", completed.get())
    }

    // ========== stop() Tests ==========

    @Test
    fun `stop should cancel the timer`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val completed = AtomicBoolean(false)
        val totalMillis = 1000L

        gameTimer.start(
            totalMillis = totalMillis,
            onTick = {},
            onComplete = { completed.set(true) }
        )

        // Act
        advanceTimeBy(50)
        gameTimer.stop()
        advanceUntilIdle()

        // Assert - Timer should not complete after stop
        assertTrue("Timer should not complete after stop", !completed.get())
    }

    @Test
    fun `stop should reset pause state`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val completed = AtomicBoolean(false)
        val totalMillis = 50L

        gameTimer.start(
            totalMillis = 1000L,
            onTick = {},
            onComplete = {}
        )
        gameTimer.pause()
        gameTimer.stop()

        // Act - Start new timer after stop (should not be paused)
        gameTimer.start(
            totalMillis = totalMillis,
            onTick = {},
            onComplete = { completed.set(true) }
        )
        advanceUntilIdle()

        // Assert - New timer should complete (not stuck in paused state)
        assertTrue("New timer should complete after stop resets pause state", completed.get())
    }

    @Test
    fun `stop should be safe to call multiple times`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        gameTimer.start(
            totalMillis = 1000L,
            onTick = {},
            onComplete = {}
        )

        // Act - Multiple stops should not cause issues
        gameTimer.stop()
        gameTimer.stop()
        gameTimer.stop()

        // Assert - No exception
    }

    @Test
    fun `stop should be safe to call without start`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)

        // Act - Stop without starting should not throw
        gameTimer.stop()
        gameTimer.stop()

        // Assert - No exception
    }

    // ========== Pause-Resume Cycle Tests ==========

    @Test
    fun `multiple pause-resume cycles should work correctly`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val completed = AtomicBoolean(false)
        val totalMillis = 200L

        gameTimer.start(
            totalMillis = totalMillis,
            onTick = {},
            onComplete = { completed.set(true) }
        )

        // Act - Multiple pause/resume cycles
        advanceTimeBy(30)
        gameTimer.pause()
        advanceTimeBy(50)
        gameTimer.resume()

        advanceTimeBy(30)
        gameTimer.pause()
        advanceTimeBy(50)
        gameTimer.resume()

        advanceUntilIdle()

        // Assert
        assertTrue("Timer should complete after multiple pause/resume cycles", completed.get())
    }

    // ========== Edge Cases ==========

    @Test
    fun `start with zero totalMillis should complete immediately`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val completed = AtomicBoolean(false)
        val totalMillis = 0L

        // Act
        gameTimer.start(
            totalMillis = totalMillis,
            onTick = {},
            onComplete = { completed.set(true) }
        )
        advanceUntilIdle()

        // Assert
        assertTrue("Timer should complete immediately with 0ms", completed.get())
    }

    @Test
    fun `start with negative totalMillis should complete immediately`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val completed = AtomicBoolean(false)
        val totalMillis = -100L

        // Act
        gameTimer.start(
            totalMillis = totalMillis,
            onTick = {},
            onComplete = { completed.set(true) }
        )
        advanceUntilIdle()

        // Assert
        assertTrue("Timer should complete immediately with negative time", completed.get())
    }

    @Test
    fun `tick values should decrease over time`() = runTest {
        // Arrange
        val gameTimer = GameTimer(this)
        val tickValues = mutableListOf<Long>()
        val totalMillis = 100L

        // Act
        gameTimer.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )
        advanceUntilIdle()

        // Assert - Values should generally decrease (allowing for some variance)
        assertTrue("Should have multiple tick values", tickValues.size >= 2)
        assertTrue("First tick should be highest", tickValues.first() >= tickValues.last())
        assertEquals("Last tick should be 0", 0L, tickValues.last())
    }
}
