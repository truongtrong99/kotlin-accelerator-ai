package com.creative.aiquiz.feature.game.domain.manage

import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(JUnit4::class)
class OverlayQueueManagerTest {

    private lateinit var sut: OverlayQueueManager

    @Before
    fun setUp() {
        sut = OverlayQueueManager()
    }

    // region Initial State Tests
    @Test
    fun `currentOverlay when initialized then emits None`() = runTest {
        sut.currentOverlay.test {
            assertEquals(UIOverlay.None, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `isEmpty when initialized then returns true`() {
        assertTrue(sut.isEmpty())
    }

    @Test
    fun `size when initialized then returns zero`() {
        assertEquals(0, sut.size())
    }
    // endregion

    // region enqueue Tests
    @Test
    fun `enqueue when single item then updates currentOverlay`() = runTest {
        val overlay = UIOverlay.MoneyLadder

        sut.currentOverlay.test {
            skipItems(1) // Skip initial None

            sut.enqueue(overlay)

            assertEquals(UIOverlay.MoneyLadder, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `enqueue when single item then isEmpty returns false`() {
        sut.enqueue(UIOverlay.MoneyLadder)

        assertFalse(sut.isEmpty())
    }

    @Test
    fun `enqueue when single item then size returns one`() {
        sut.enqueue(UIOverlay.MoneyLadder)

        assertEquals(1, sut.size())
    }

    @Test
    fun `enqueue when multiple items then first one is current`() = runTest {
        val firstOverlay = UIOverlay.MoneyLadder
        val secondOverlay = UIOverlay.ConfirmWalkAway(5000L)

        sut.currentOverlay.test {
            skipItems(1) // Skip initial None

            sut.enqueue(firstOverlay)
            assertEquals(UIOverlay.MoneyLadder, awaitItem())

            sut.enqueue(secondOverlay)
            expectNoEvents() // Current should NOT change

            // Verify first is still current
            assertEquals(UIOverlay.MoneyLadder, sut.currentOverlay.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `enqueue when multiple items then size reflects count`() {
        sut.enqueue(UIOverlay.MoneyLadder)
        sut.enqueue(UIOverlay.ConfirmWalkAway(5000L))
        sut.enqueue(UIOverlay.WatchAdPrompt)

        assertEquals(3, sut.size())
    }
    // endregion

    // region dismissCurrent Tests
    @Test
    fun `dismissCurrent when has items then removes first and shows second`() = runTest {
        val firstOverlay = UIOverlay.MoneyLadder
        val secondOverlay = UIOverlay.ConfirmWalkAway(5000L)

        sut.enqueue(firstOverlay)
        sut.enqueue(secondOverlay)

        sut.currentOverlay.test {
            skipItems(1) // Skip current state (MoneyLadder)

            sut.dismissCurrent()

            assertEquals(UIOverlay.ConfirmWalkAway(5000L), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissCurrent when has items then decreases size`() {
        sut.enqueue(UIOverlay.MoneyLadder)
        sut.enqueue(UIOverlay.ConfirmWalkAway(5000L))

        assertEquals(2, sut.size())

        sut.dismissCurrent()

        assertEquals(1, sut.size())
    }

    @Test
    fun `dismissCurrent when empty queue then remains None`() = runTest {
        sut.currentOverlay.test {
            assertEquals(UIOverlay.None, awaitItem())

            sut.dismissCurrent()

            expectNoEvents() // Should stay None
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissCurrent when last item then returns to None`() = runTest {
        sut.enqueue(UIOverlay.MoneyLadder)

        sut.currentOverlay.test {
            skipItems(1) // Skip MoneyLadder

            sut.dismissCurrent()

            assertEquals(UIOverlay.None, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissCurrent when last item then isEmpty returns true`() {
        sut.enqueue(UIOverlay.MoneyLadder)

        sut.dismissCurrent()

        assertTrue(sut.isEmpty())
    }
    // endregion

    // region clear Tests
    @Test
    fun `clear when has items then empties queue`() {
        sut.enqueue(UIOverlay.MoneyLadder)
        sut.enqueue(UIOverlay.ConfirmWalkAway(5000L))
        sut.enqueue(UIOverlay.WatchAdPrompt)

        sut.clear()

        assertTrue(sut.isEmpty())
        assertEquals(0, sut.size())
    }

    @Test
    fun `clear when has items then returns to None`() = runTest {
        sut.enqueue(UIOverlay.MoneyLadder)
        sut.enqueue(UIOverlay.ConfirmWalkAway(5000L))

        sut.currentOverlay.test {
            skipItems(1) // Skip current state

            sut.clear()

            assertEquals(UIOverlay.None, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clear when already empty then does not throw`() {
        sut.clear()

        assertTrue(sut.isEmpty())
        assertEquals(UIOverlay.None, sut.currentOverlay.value)
    }
    // endregion

    // region peek Tests
    @Test
    fun `peek when has items then returns first without removing`() {
        val firstOverlay = UIOverlay.MoneyLadder
        val secondOverlay = UIOverlay.ConfirmWalkAway(5000L)

        sut.enqueue(firstOverlay)
        sut.enqueue(secondOverlay)

        val peeked = sut.peek()

        assertNotNull(peeked)
        assertEquals(UIOverlay.MoneyLadder, peeked?.overlay)
        assertEquals(2, sut.size()) // Size unchanged
    }

    @Test
    fun `peek when empty then returns null`() {
        val peeked = sut.peek()

        assertNull(peeked)
    }
    // endregion

    // region FIFO Order Tests
    @Test
    fun `enqueue and dismissCurrent when multiple items then preserves FIFO order`() = runTest {
        val overlay1 = UIOverlay.MoneyLadder
        val overlay2 = UIOverlay.ConfirmWalkAway(1000L)
        val overlay3 = UIOverlay.WatchAdPrompt
        val overlay4 = UIOverlay.Explanation(isCorrect = true, wrongAnswer = null)

        sut.currentOverlay.test {
            skipItems(1) // Skip initial None

            // Enqueue in order: 1, 2, 3, 4
            sut.enqueue(overlay1)
            assertEquals(overlay1, awaitItem())

            sut.enqueue(overlay2)
            sut.enqueue(overlay3)
            sut.enqueue(overlay4)

            // Dismiss and verify order: 2, 3, 4, None
            sut.dismissCurrent()
            assertEquals(overlay2, awaitItem())

            sut.dismissCurrent()
            assertEquals(overlay3, awaitItem())

            sut.dismissCurrent()
            assertEquals(overlay4, awaitItem())

            sut.dismissCurrent()
            assertEquals(UIOverlay.None, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `enqueue and dismissCurrent when interleaved operations then maintains correct order`() = runTest {
        sut.currentOverlay.test {
            skipItems(1) // Skip initial None

            // Add 1, 2
            sut.enqueue(UIOverlay.MoneyLadder)
            assertEquals(UIOverlay.MoneyLadder, awaitItem())
            sut.enqueue(UIOverlay.ConfirmWalkAway(1000L))

            // Remove 1 -> current is 2
            sut.dismissCurrent()
            assertEquals(UIOverlay.ConfirmWalkAway(1000L), awaitItem())

            // Add 3
            sut.enqueue(UIOverlay.WatchAdPrompt)

            // Remove 2 -> current is 3
            sut.dismissCurrent()
            assertEquals(UIOverlay.WatchAdPrompt, awaitItem())

            // Add 4, 5
            sut.enqueue(UIOverlay.Explanation(isCorrect = false, wrongAnswer = "A"))
            sut.enqueue(UIOverlay.ConfirmExitGame(guaranteedAmount = 2000L))

            // Remove 3 -> current is 4
            sut.dismissCurrent()
            assertEquals(UIOverlay.Explanation(isCorrect = false, wrongAnswer = "A"), awaitItem())

            // Remove 4 -> current is 5
            sut.dismissCurrent()
            assertEquals(UIOverlay.ConfirmExitGame(guaranteedAmount = 2000L), awaitItem())

            // Remove 5 -> None
            sut.dismissCurrent()
            assertEquals(UIOverlay.None, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }
    // endregion

    // region Edge Cases
    @Test
    fun `enqueue when same overlay type multiple times then all are queued`() {
        sut.enqueue(UIOverlay.MoneyLadder)
        sut.enqueue(UIOverlay.MoneyLadder)
        sut.enqueue(UIOverlay.MoneyLadder)

        assertEquals(3, sut.size())
    }

    @Test
    fun `dismissCurrent when called multiple times on empty queue then remains empty`() {
        sut.dismissCurrent()
        sut.dismissCurrent()
        sut.dismissCurrent()

        assertTrue(sut.isEmpty())
        assertEquals(UIOverlay.None, sut.currentOverlay.value)
    }

    @Test
    fun `clear when called multiple times then remains empty`() {
        sut.enqueue(UIOverlay.MoneyLadder)
        sut.clear()
        sut.clear()
        sut.clear()

        assertTrue(sut.isEmpty())
        assertEquals(UIOverlay.None, sut.currentOverlay.value)
    }
    // endregion
}
