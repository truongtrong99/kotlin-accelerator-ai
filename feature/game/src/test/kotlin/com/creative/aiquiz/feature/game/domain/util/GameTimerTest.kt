package com.creative.aiquiz.feature.game.domain.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class GameTimerTest {

    // region Setup
    // GameTimer uses System.currentTimeMillis() so tests require real time delays
    // Using SupervisorJob so timer failures don't affect test scope
    private fun createTimer(): GameTimer {
        return GameTimer(CoroutineScope(SupervisorJob() + Dispatchers.Default))
    }
    // endregion

    // region start() Tests
    @Test
    fun `start when called then invokes onTick with initial totalMillis immediately`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 5000L
        val tickValues = mutableListOf<Long>()

        // When
        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        // Then
        assertEquals(totalMillis, tickValues.first())

        sut.stop()
    }

    @Test
    fun `start when timer runs then ticks down progressively`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 100L
        val tickValues = mutableListOf<Long>()

        // When
        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(50L) // Wait for real time to pass

        // Then
        assertTrue("Expected at least 2 ticks, got ${tickValues.size}", tickValues.size >= 2)
        assertTrue("Expected last tick < total, got ${tickValues.last()}", tickValues.last() < totalMillis)

        sut.stop()
    }

    @Test
    fun `start when timer completes then calls onTick with 0 and onComplete`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 80L
        val tickValues = mutableListOf<Long>()
        var completeCalled = false

        // When
        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = { completeCalled = true }
        )

        delay(totalMillis + 100L) // Wait for timer to complete

        // Then
        assertEquals("Expected final tick to be 0", 0L, tickValues.last())
        assertTrue("Expected onComplete to be called", completeCalled)
    }

    @Test
    fun `start when called again then cancels previous timer`() = runBlocking {
        // Given
        val sut = createTimer()
        val firstTimerTicks = mutableListOf<Long>()
        val secondTimerTicks = mutableListOf<Long>()

        // When
        sut.start(
            totalMillis = 1000L,
            onTick = { firstTimerTicks.add(it) },
            onComplete = {}
        )

        delay(50L) // Let first timer tick

        sut.start(
            totalMillis = 500L,
            onTick = { secondTimerTicks.add(it) },
            onComplete = {}
        )

        delay(50L) // Let second timer tick

        // Then
        // Second timer should start fresh with 500L
        assertEquals(500L, secondTimerTicks.first())
        assertTrue("Expected second timer to have multiple ticks", secondTimerTicks.size > 1)

        sut.stop()
    }

    @Test
    fun `start when onTick throws exception then continues after error`() = runBlocking {
        // Given
        val sut = createTimer()
        var tickCount = 0
        val totalMillis = 200L

        // When
        sut.start(
            totalMillis = totalMillis,
            onTick = {
                tickCount++
                if (tickCount == 2) throw RuntimeException("Test error")
            },
            onComplete = {}
        )

        delay(80L) // Wait for several ticks

        // Then - Timer should continue despite single exception
        assertTrue("Expected timer to continue after error, got $tickCount ticks", tickCount > 3)

        sut.stop()
    }

    @Test
    fun `start when onTick throws MAX_CONSECUTIVE_ERRORS then stops timer`() = runBlocking {
        // Given
        val sut = createTimer()
        var tickCount = 0
        val totalMillis = 500L

        // When
        // Note: Initial tick happens synchronously before timer starts.
        // If it throws, timer coroutine never launches.
        // To test MAX_CONSECUTIVE_ERRORS, we skip first tick
        sut.start(
            totalMillis = totalMillis,
            onTick = {
                tickCount++
                // Skip throwing on first (initial) tick
                if (tickCount > 1) {
                    throw RuntimeException("Persistent error")
                }
            },
            onComplete = {}
        )

        delay(150L) // Wait for timer to hit max errors

        // Then - Initial tick (1) + 3 consecutive error ticks = 4 total
        // Timer stops after MAX_CONSECUTIVE_ERRORS (3) errors in the loop
        assertEquals("Expected exactly 4 ticks (1 initial + 3 errors)", 4, tickCount)

        sut.stop()
    }

    @Test
    fun `start when onTick error recovers then resets error count`() = runBlocking {
        // Given
        val sut = createTimer()
        var tickCount = 0
        val totalMillis = 500L

        // When
        sut.start(
            totalMillis = totalMillis,
            onTick = {
                tickCount++
                // Throw error on ticks 2 and 3, but not 4
                if (tickCount == 2 || tickCount == 3) {
                    throw RuntimeException("Temporary error")
                }
            },
            onComplete = {}
        )

        delay(150L) // Wait for recovery

        // Then - Timer should continue beyond 4 ticks since error recovered
        assertTrue("Expected timer to continue after recovery, got $tickCount ticks", tickCount > 5)

        sut.stop()
    }

    @Test
    fun `start when onComplete throws exception then handles gracefully`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 80L
        var onCompleteCalled = false

        // When
        sut.start(
            totalMillis = totalMillis,
            onTick = {},
            onComplete = {
                onCompleteCalled = true
                throw RuntimeException("Complete error")
            }
        )

        delay(totalMillis + 100L)

        // Then - Should not crash, onComplete was called
        assertTrue("Expected onComplete to be called", onCompleteCalled)
    }
    // endregion

    // region pause() Tests
    @Test
    fun `pause when called then timer stops ticking`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 500L
        val tickValues = mutableListOf<Long>()

        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(50L) // Let it tick
        val ticksBeforePause = tickValues.size

        // When
        sut.pause()
        delay(100L) // Wait while paused

        // Then - No new ticks should be added (or very minimal due to timing)
        val ticksAfterPause = tickValues.size
        assertTrue("Expected ticks to stop or minimal change when paused", ticksAfterPause - ticksBeforePause <= 1)

        sut.stop()
    }

    @Test
    fun `pause when called multiple times then remains paused`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 500L
        val tickValues = mutableListOf<Long>()

        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(30L)
        val ticksBeforePause = tickValues.size

        // When
        sut.pause()
        sut.pause()
        sut.pause()
        delay(100L)

        // Then
        val ticksAfterPause = tickValues.size
        assertTrue("Expected minimal ticks after pause", ticksAfterPause - ticksBeforePause <= 1)

        sut.stop()
    }
    // endregion

    // region resume() Tests
    @Test
    fun `resume when called after pause then timer continues ticking`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 500L
        val tickValues = mutableListOf<Long>()

        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(50L)
        sut.pause()
        delay(100L)
        val ticksWhilePaused = tickValues.size

        // When
        sut.resume()
        delay(50L) // Wait for resume to take effect

        // Then - New ticks should be added
        assertTrue("Expected new ticks after resume", tickValues.size > ticksWhilePaused)

        sut.stop()
    }

    @Test
    fun `resume when called after pause then adjusts endTime for pause duration`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 300L
        val tickValues = mutableListOf<Long>()

        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(80L) // Let timer run
        val remainingBeforePause = tickValues.last()

        sut.pause()
        delay(150L) // Pause for 150ms

        // When
        sut.resume()
        delay(100L) // Wait for resume and some ticks

        // Then - Remaining time should be approximately preserved
        // The timer should still have similar time left as before pause
        val remainingAfterResume = tickValues.last()
        val expectedRemaining = remainingBeforePause - 100L // Minus the delay after resume
        val timeDifference = kotlin.math.abs(expectedRemaining - remainingAfterResume)
        assertTrue("Time should be preserved across pause/resume, diff: $timeDifference", timeDifference < 80L)

        sut.stop()
    }

    @Test
    fun `resume when called without pause then has no effect`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 500L
        val tickValues = mutableListOf<Long>()

        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(50L)

        // When
        sut.resume() // Resume without pause
        delay(50L)

        // Then - Timer should continue normally
        assertTrue("Expected multiple ticks", tickValues.size > 2)

        sut.stop()
    }
    // endregion

    // region stop() Tests
    @Test
    fun `stop when called then cancels timer job`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 500L
        val tickValues = mutableListOf<Long>()

        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(50L)
        val ticksBeforeStop = tickValues.size

        // When
        sut.stop()
        delay(100L)

        // Then - No new ticks after stop (or very minimal due to timing)
        assertTrue("Expected minimal or no ticks after stop", tickValues.size - ticksBeforeStop <= 1)
    }

    @Test
    fun `stop when called then resets isPaused flag`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 500L

        sut.start(
            totalMillis = totalMillis,
            onTick = {},
            onComplete = {}
        )

        sut.pause()

        // When
        sut.stop()

        // Start new timer and verify it's not paused
        val tickValues = mutableListOf<Long>()
        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(50L)

        // Then - New timer should tick normally (not paused)
        assertTrue("Expected new timer to tick normally", tickValues.size > 1)

        sut.stop()
    }

    @Test
    fun `stop when called multiple times then remains stopped`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 500L
        val tickValues = mutableListOf<Long>()

        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(50L)
        val ticksBeforeStop = tickValues.size

        // When
        sut.stop()
        sut.stop()
        sut.stop()
        delay(100L)

        // Then
        assertTrue("Expected minimal or no ticks after stop", tickValues.size - ticksBeforeStop <= 1)
    }

    @Test
    fun `stop when timer not started then has no effect`() = runBlocking {
        // Given
        val sut = createTimer()

        // When
        sut.stop()

        // Then - Should not crash
        // No assertion needed, just verify no exception thrown
    }
    // endregion

    // region Pause/Resume Integration Tests
    @Test
    fun `pause and resume when called in sequence then timer behaves correctly`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 400L
        val tickValues = mutableListOf<Long>()
        var completeCalled = false

        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = { completeCalled = true }
        )

        // When
        delay(50L)
        sut.pause()
        delay(100L) // Paused for 100ms
        sut.resume()
        delay(50L)
        sut.pause()
        delay(80L) // Paused for 80ms
        sut.resume()
        delay(totalMillis) // Wait for completion

        // Then - Timer should complete eventually
        assertTrue("Expected onComplete to be called", completeCalled)
        assertEquals("Expected final tick to be 0", 0L, tickValues.last())
    }

    @Test
    fun `pause and stop when paused then stop clears pause state`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 500L
        val tickValues = mutableListOf<Long>()

        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        sut.pause()

        // When
        sut.stop()

        // Start new timer
        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(50L)

        // Then - New timer should work normally
        assertTrue("Expected new timer to tick normally", tickValues.size > 1)

        sut.stop()
    }
    // endregion

    // region Edge Cases
    @Test
    fun `start when totalMillis is zero then completes immediately`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 0L
        val tickValues = mutableListOf<Long>()
        var completeCalled = false

        // When
        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = { completeCalled = true }
        )

        delay(50L) // Give time for completion

        // Then
        assertEquals("Expected initial tick with 0", 0L, tickValues.first())
        assertTrue("Expected onComplete to be called", completeCalled)
    }

    @Test
    fun `start when totalMillis is very small then completes quickly`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 30L
        val tickValues = mutableListOf<Long>()
        var completeCalled = false

        // When
        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = { completeCalled = true }
        )

        delay(100L)

        // Then
        assertTrue("Expected onComplete to be called", completeCalled)
        assertEquals("Expected final tick to be 0", 0L, tickValues.last())
    }

    @Test
    fun `start when totalMillis is very large then ticks normally`() = runBlocking {
        // Given
        val sut = createTimer()
        val totalMillis = 1000000L
        val tickValues = mutableListOf<Long>()

        // When
        sut.start(
            totalMillis = totalMillis,
            onTick = { tickValues.add(it) },
            onComplete = {}
        )

        delay(100L)

        // Then - Should have multiple ticks
        assertTrue("Expected multiple ticks", tickValues.size > 1)
        assertTrue("Expected remaining time < total", tickValues.last() < totalMillis)

        sut.stop()
    }
    // endregion
}
