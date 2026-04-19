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
class GameOverlayQueueManagerTest {

    private lateinit var sut: GameOverlayQueueManager

    @Before
    fun setUp() {
        sut = GameOverlayQueueManager()
    }

    // region Initial State Tests
    @Test
    fun `currentOverlay when initialized then emits None`() = runTest {
        sut.currentOverlay.test {
            assertEquals(GameUiOverlay.None, awaitItem())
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
        val overlay = GameUiOverlay.MoneyLadder

        sut.currentOverlay.test {
            skipItems(1) // Skip initial None

            sut.enqueue(overlay)

            assertEquals(GameUiOverlay.MoneyLadder, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `enqueue when single item then isEmpty returns false`() {
        sut.enqueue(GameUiOverlay.MoneyLadder)

        assertFalse(sut.isEmpty())
    }

    @Test
    fun `enqueue when single item then size returns one`() {
        sut.enqueue(GameUiOverlay.MoneyLadder)

        assertEquals(1, sut.size())
    }

    @Test
    fun `enqueue when multiple items then first one is current`() = runTest {
        val firstOverlay = GameUiOverlay.MoneyLadder
        val secondOverlay = GameUiOverlay.ConfirmWalkAway(5000L)

        sut.currentOverlay.test {
            skipItems(1) // Skip initial None

            sut.enqueue(firstOverlay)
            assertEquals(GameUiOverlay.MoneyLadder, awaitItem())

            sut.enqueue(secondOverlay)
            expectNoEvents() // Current should NOT change

            // Verify first is still current
            assertEquals(GameUiOverlay.MoneyLadder, sut.currentOverlay.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `enqueue when multiple items then size reflects count`() {
        sut.enqueue(GameUiOverlay.MoneyLadder)
        sut.enqueue(GameUiOverlay.ConfirmWalkAway(5000L))
        sut.enqueue(GameUiOverlay.ConfirmExitGame(guaranteedAmount = 0L))

        assertEquals(3, sut.size())
    }
    // endregion

    // region dismissCurrent Tests
    @Test
    fun `dismissCurrent when has items then removes first and shows second`() = runTest {
        val firstOverlay = GameUiOverlay.MoneyLadder
        val secondOverlay = GameUiOverlay.ConfirmWalkAway(5000L)

        sut.enqueue(firstOverlay)
        sut.enqueue(secondOverlay)

        sut.currentOverlay.test {
            skipItems(1) // Skip current state (MoneyLadder)

            sut.dismissCurrent()

            assertEquals(GameUiOverlay.ConfirmWalkAway(5000L), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissCurrent when has items then decreases size`() {
        sut.enqueue(GameUiOverlay.MoneyLadder)
        sut.enqueue(GameUiOverlay.ConfirmWalkAway(5000L))

        assertEquals(2, sut.size())

        sut.dismissCurrent()

        assertEquals(1, sut.size())
    }

    @Test
    fun `dismissCurrent when empty queue then remains None`() = runTest {
        sut.currentOverlay.test {
            assertEquals(GameUiOverlay.None, awaitItem())

            sut.dismissCurrent()

            expectNoEvents() // Should stay None
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissCurrent when last item then returns to None`() = runTest {
        sut.enqueue(GameUiOverlay.MoneyLadder)

        sut.currentOverlay.test {
            skipItems(1) // Skip MoneyLadder

            sut.dismissCurrent()

            assertEquals(GameUiOverlay.None, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissCurrent when last item then isEmpty returns true`() {
        sut.enqueue(GameUiOverlay.MoneyLadder)

        sut.dismissCurrent()

        assertTrue(sut.isEmpty())
    }
    // endregion

    // region clear Tests
    @Test
    fun `clear when has items then empties queue`() {
        sut.enqueue(GameUiOverlay.MoneyLadder)
        sut.enqueue(GameUiOverlay.ConfirmWalkAway(5000L))
        sut.enqueue(GameUiOverlay.ConfirmExitGame(guaranteedAmount = 0L))

        sut.clear()

        assertTrue(sut.isEmpty())
        assertEquals(0, sut.size())
    }

    @Test
    fun `clear when has items then returns to None`() = runTest {
        sut.enqueue(GameUiOverlay.MoneyLadder)
        sut.enqueue(GameUiOverlay.ConfirmWalkAway(5000L))

        sut.currentOverlay.test {
            skipItems(1) // Skip current state

            sut.clear()

            assertEquals(GameUiOverlay.None, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clear when already empty then does not throw`() {
        sut.clear()

        assertTrue(sut.isEmpty())
        assertEquals(GameUiOverlay.None, sut.currentOverlay.value)
    }
    // endregion

    // region peek Tests
    @Test
    fun `peek when has items then returns first without removing`() {
        val firstOverlay = GameUiOverlay.MoneyLadder
        val secondOverlay = GameUiOverlay.ConfirmWalkAway(5000L)

        sut.enqueue(firstOverlay)
        sut.enqueue(secondOverlay)

        val peeked = sut.peek()

        assertNotNull(peeked)
        assertEquals(GameUiOverlay.MoneyLadder, peeked?.overlay)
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
        val overlay1 = GameUiOverlay.MoneyLadder
        val overlay2 = GameUiOverlay.ConfirmWalkAway(1000L)
        val overlay3 = GameUiOverlay.ConfirmExitGame(guaranteedAmount = 0L)
        val overlay4 = GameUiOverlay.Explanation(isCorrect = true, wrongAnswer = null)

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
            assertEquals(GameUiOverlay.None, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `enqueue and dismissCurrent when interleaved operations then maintains correct order`() = runTest {
        sut.currentOverlay.test {
            skipItems(1) // Skip initial None

            // Add 1, 2
            sut.enqueue(GameUiOverlay.MoneyLadder)
            assertEquals(GameUiOverlay.MoneyLadder, awaitItem())
            sut.enqueue(GameUiOverlay.ConfirmWalkAway(1000L))

            // Remove 1 -> current is 2
            sut.dismissCurrent()
            assertEquals(GameUiOverlay.ConfirmWalkAway(1000L), awaitItem())

            // Add 3
            sut.enqueue(GameUiOverlay.ConfirmExitGame(guaranteedAmount = 0L))

            // Remove 2 -> current is 3
            sut.dismissCurrent()
            assertEquals(GameUiOverlay.ConfirmExitGame(guaranteedAmount = 0L), awaitItem())

            // Add 4, 5
            sut.enqueue(GameUiOverlay.Explanation(isCorrect = false, wrongAnswer = "A"))
            sut.enqueue(GameUiOverlay.ConfirmExitGame(guaranteedAmount = 2000L))

            // Remove 3 -> current is 4
            sut.dismissCurrent()
            assertEquals(GameUiOverlay.Explanation(isCorrect = false, wrongAnswer = "A"), awaitItem())

            // Remove 4 -> current is 5
            sut.dismissCurrent()
            assertEquals(GameUiOverlay.ConfirmExitGame(guaranteedAmount = 2000L), awaitItem())

            // Remove 5 -> None
            sut.dismissCurrent()
            assertEquals(GameUiOverlay.None, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }
    // endregion

    // region Edge Cases
    @Test
    fun `enqueue when same overlay type multiple times then all are queued`() {
        sut.enqueue(GameUiOverlay.MoneyLadder)
        sut.enqueue(GameUiOverlay.MoneyLadder)
        sut.enqueue(GameUiOverlay.MoneyLadder)

        assertEquals(3, sut.size())
    }

    @Test
    fun `dismissCurrent when called multiple times on empty queue then remains empty`() {
        sut.dismissCurrent()
        sut.dismissCurrent()
        sut.dismissCurrent()

        assertTrue(sut.isEmpty())
        assertEquals(GameUiOverlay.None, sut.currentOverlay.value)
    }

    @Test
    fun `clear when called multiple times then remains empty`() {
        sut.enqueue(GameUiOverlay.MoneyLadder)
        sut.clear()
        sut.clear()
        sut.clear()

        assertTrue(sut.isEmpty())
        assertEquals(GameUiOverlay.None, sut.currentOverlay.value)
    }
    // endregion

    // region replaceCurrentIfLoading Tests
    @Test
    fun `replaceCurrentIfLoading when current is loading hint then replaces and emits new overlay`() = runTest {
        val loadingHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "A",
            hint = "",
            confidence = 0,
            isLoading = true
        )
        val newHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "A",
            hint = "This answer makes sense because...",
            confidence = 85,
            isLoading = false
        )

        sut.enqueue(loadingHint)

        sut.currentOverlay.test {
            skipItems(1) // Skip initial loading hint

            sut.replaceCurrentIfLoading(newHint)

            assertEquals(newHint, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `replaceCurrentIfLoading when current is loading hint then replaces peek`() {
        val loadingHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "B",
            hint = "",
            confidence = 0,
            isLoading = true
        )
        val newHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "B",
            hint = "Consider the context...",
            confidence = 90,
            isLoading = false
        )

        sut.enqueue(loadingHint)
        sut.replaceCurrentIfLoading(newHint)

        val peeked = sut.peek()
        assertNotNull(peeked)
        assertEquals(newHint, peeked?.overlay)
    }

    @Test
    fun `replaceCurrentIfLoading when current is non-loading hint then does not replace`() = runTest {
        val nonLoadingHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "C",
            hint = "Already loaded hint",
            confidence = 75,
            isLoading = false
        )
        val newHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "C",
            hint = "Should not replace",
            confidence = 80,
            isLoading = false
        )

        sut.enqueue(nonLoadingHint)

        sut.currentOverlay.test {
            skipItems(1) // Skip current state

            sut.replaceCurrentIfLoading(newHint)

            expectNoEvents() // Should NOT emit
            assertEquals(nonLoadingHint, sut.currentOverlay.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `replaceCurrentIfLoading when current is non-AIAssistantHint then does not replace`() = runTest {
        val moneyLadder = GameUiOverlay.MoneyLadder
        val newHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "D",
            hint = "Should not replace",
            confidence = 70,
            isLoading = false
        )

        sut.enqueue(moneyLadder)

        sut.currentOverlay.test {
            skipItems(1) // Skip MoneyLadder

            sut.replaceCurrentIfLoading(newHint)

            expectNoEvents() // Should NOT emit
            assertEquals(GameUiOverlay.MoneyLadder, sut.currentOverlay.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `replaceCurrentIfLoading when queue empty then does nothing`() = runTest {
        val newHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "A",
            hint = "Should not add",
            confidence = 60,
            isLoading = false
        )

        sut.currentOverlay.test {
            skipItems(1) // Skip initial None

            sut.replaceCurrentIfLoading(newHint)

            expectNoEvents()
            assertEquals(GameUiOverlay.None, sut.currentOverlay.value)
            assertTrue(sut.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `replaceCurrentIfLoading when loading hint with items behind then replaces only first`() = runTest {
        val loadingHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "A",
            hint = "",
            confidence = 0,
            isLoading = true
        )
        val secondOverlay = GameUiOverlay.MoneyLadder
        val thirdOverlay = GameUiOverlay.ConfirmWalkAway(5000L)
        val newHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "A",
            hint = "Final hint",
            confidence = 95,
            isLoading = false
        )

        sut.enqueue(loadingHint)
        sut.enqueue(secondOverlay)
        sut.enqueue(thirdOverlay)

        sut.currentOverlay.test {
            skipItems(1) // Skip loading hint

            sut.replaceCurrentIfLoading(newHint)

            assertEquals(newHint, awaitItem())

            // Verify queue preserved behind replacement
            sut.dismissCurrent()
            assertEquals(GameUiOverlay.MoneyLadder, awaitItem())

            sut.dismissCurrent()
            assertEquals(GameUiOverlay.ConfirmWalkAway(5000L), awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `replaceCurrentIfLoading when loading hint with items behind then size unchanged`() {
        val loadingHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "B",
            hint = "",
            confidence = 0,
            isLoading = true
        )
        val secondOverlay = GameUiOverlay.ConfirmExitGame(guaranteedAmount = 0L)
        val newHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "B",
            hint = "Replacement hint",
            confidence = 88,
            isLoading = false
        )

        sut.enqueue(loadingHint)
        sut.enqueue(secondOverlay)

        assertEquals(2, sut.size())

        sut.replaceCurrentIfLoading(newHint)

        assertEquals(2, sut.size())
    }

    @Test
    fun `replaceCurrentIfLoading when replaces multiple times then last replacement wins`() = runTest {
        val loadingHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "C",
            hint = "",
            confidence = 0,
            isLoading = true
        )
        val firstReplacement = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "C",
            hint = "First hint",
            confidence = 70,
            isLoading = false
        )
        val secondReplacement = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "C",
            hint = "Second hint",
            confidence = 85,
            isLoading = false
        )

        sut.enqueue(loadingHint)

        sut.currentOverlay.test {
            skipItems(1) // Skip loading hint

            // First replacement should work
            sut.replaceCurrentIfLoading(firstReplacement)
            assertEquals(firstReplacement, awaitItem())

            // Second replacement should NOT work (first is not loading)
            sut.replaceCurrentIfLoading(secondReplacement)
            expectNoEvents()

            assertEquals(firstReplacement, sut.currentOverlay.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `replaceCurrentIfLoading when non-loading hint then queue remains unchanged`() {
        val nonLoadingHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "D",
            hint = "Existing hint",
            confidence = 65,
            isLoading = false
        )
        val secondOverlay = GameUiOverlay.MoneyLadder
        val newHint = GameUiOverlay.AIAssistantHint(
            selectedAnswer = "D",
            hint = "Should not replace",
            confidence = 75,
            isLoading = false
        )

        sut.enqueue(nonLoadingHint)
        sut.enqueue(secondOverlay)

        sut.replaceCurrentIfLoading(newHint)

        // Verify queue unchanged
        assertEquals(nonLoadingHint, sut.peek()?.overlay)
        assertEquals(2, sut.size())
    }
    // endregion

}
