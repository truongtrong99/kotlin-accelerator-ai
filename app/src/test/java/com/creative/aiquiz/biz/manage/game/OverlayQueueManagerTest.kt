package com.creative.aiquiz.biz.manage.game

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [OverlayQueueManager].
 * Tests FIFO queue behavior, dismissal, and StateFlow updates.
 */
class OverlayQueueManagerTest {

    private lateinit var queueManager: OverlayQueueManager

    @Before
    fun setup() {
        queueManager = OverlayQueueManager()
    }

    // ========== Enqueue Tests ==========

    @Test
    fun `enqueue single overlay updates currentOverlay`() = runTest {
        queueManager.enqueue(UIOverlay.MoneyLadder)

        assertEquals(UIOverlay.MoneyLadder, queueManager.currentOverlay.first())
        assertEquals(1, queueManager.size())
    }

    @Test
    fun `enqueue multiple overlays shows first in FIFO order`() = runTest {
        queueManager.enqueue(UIOverlay.MoneyLadder)
        queueManager.enqueue(UIOverlay.AudiencePollResults(mapOf("A" to 0.5f)))
        queueManager.enqueue(UIOverlay.AIAssistantHint("A", "Hint", 80))

        // First enqueued should be current
        assertEquals(UIOverlay.MoneyLadder, queueManager.currentOverlay.first())
        assertEquals(3, queueManager.size())
    }

    @Test
    fun `enqueue updates queue size`() {
        queueManager.enqueue(UIOverlay.MoneyLadder)
        assertEquals(1, queueManager.size())

        queueManager.enqueue(UIOverlay.AudiencePollResults(mapOf("A" to 0.5f)))
        assertEquals(2, queueManager.size())
    }


    // ========== DismissCurrent Tests ==========

    @Test
    fun `dismissCurrent removes front and advances queue`() = runTest {
        queueManager.enqueue(UIOverlay.MoneyLadder)
        queueManager.enqueue(UIOverlay.AudiencePollResults(mapOf("A" to 0.5f)))

        queueManager.dismissCurrent()

        assertEquals(1, queueManager.size())
        assertTrue(queueManager.currentOverlay.first() is UIOverlay.AudiencePollResults)
    }

    @Test
    fun `dismissCurrent when empty leaves queue empty`() = runTest {
        queueManager.dismissCurrent()

        assertTrue(queueManager.isEmpty())
        assertEquals(UIOverlay.None, queueManager.currentOverlay.first())
    }

    @Test
    fun `dismissCurrent on single item leaves queue empty`() = runTest {
        queueManager.enqueue(UIOverlay.MoneyLadder)

        queueManager.dismissCurrent()

        assertTrue(queueManager.isEmpty())
        assertEquals(UIOverlay.None, queueManager.currentOverlay.first())
    }

    // ========== Clear Tests ==========

    @Test
    fun `clear removes all overlays`() = runTest {
        queueManager.enqueue(UIOverlay.MoneyLadder)
        queueManager.enqueue(UIOverlay.AudiencePollResults(mapOf("A" to 0.5f)))
        queueManager.enqueue(UIOverlay.AIAssistantHint("A", "Hint", 80))

        queueManager.clear()

        assertTrue(queueManager.isEmpty())
        assertEquals(UIOverlay.None, queueManager.currentOverlay.first())
    }

    @Test
    fun `clear on empty queue is safe`() = runTest {
        queueManager.clear()

        assertTrue(queueManager.isEmpty())
        assertEquals(UIOverlay.None, queueManager.currentOverlay.first())
    }

    // ========== Peek Tests ==========

    @Test
    fun `peek returns front without removing`() {
        queueManager.enqueue(UIOverlay.MoneyLadder)
        queueManager.enqueue(UIOverlay.AudiencePollResults(mapOf("A" to 0.5f)))

        val peeked = queueManager.peek()

        assertNotNull(peeked)
        assertEquals(UIOverlay.MoneyLadder, peeked!!.overlay)
        assertEquals(2, queueManager.size())
    }

    @Test
    fun `peek returns null when empty`() {
        val peeked = queueManager.peek()

        assertNull(peeked)
    }

    // ========== isEmpty Tests ==========

    @Test
    fun `isEmpty returns true when queue empty`() {
        assertTrue(queueManager.isEmpty())
    }

    @Test
    fun `isEmpty returns false after enqueue`() {
        queueManager.enqueue(UIOverlay.MoneyLadder)

        assertFalse(queueManager.isEmpty())
    }

    @Test
    fun `isEmpty returns true after last item dismissed`() {
        queueManager.enqueue(UIOverlay.MoneyLadder)
        queueManager.dismissCurrent()

        assertTrue(queueManager.isEmpty())
    }

    // ========== FIFO Order Tests ==========

    @Test
    fun `overlays processed in FIFO order`() = runTest {
        queueManager.enqueue(UIOverlay.MoneyLadder)
        queueManager.enqueue(UIOverlay.AudiencePollResults(mapOf("A" to 0.5f)))
        queueManager.enqueue(UIOverlay.AIAssistantHint("A", "Hint", 80))

        assertEquals(UIOverlay.MoneyLadder, queueManager.currentOverlay.first())
        queueManager.dismissCurrent()
        assertTrue(queueManager.currentOverlay.first() is UIOverlay.AudiencePollResults)
        queueManager.dismissCurrent()
        assertTrue(queueManager.currentOverlay.first() is UIOverlay.AIAssistantHint)
        queueManager.dismissCurrent()
        assertEquals(UIOverlay.None, queueManager.currentOverlay.first())
    }

    @Test
    fun `same overlay type can be queued multiple times`() {
        queueManager.enqueue(UIOverlay.MoneyLadder)
        queueManager.enqueue(UIOverlay.MoneyLadder)

        assertEquals(2, queueManager.size())
    }

    // ========== Overlay with Data Tests ==========

    @Test
    fun `overlay with data is preserved`() = runTest {
        queueManager.enqueue(UIOverlay.ConfirmWalkAway(amount = 50000L))

        val current = queueManager.currentOverlay.first()
        assertTrue(current is UIOverlay.ConfirmWalkAway)
        assertEquals(50000L, (current as UIOverlay.ConfirmWalkAway).amount)
    }

    @Test
    fun `explanation overlay data preserved in queue`() = runTest {
        queueManager.enqueue(UIOverlay.Explanation(isCorrect = true))
        queueManager.enqueue(UIOverlay.Explanation(isCorrect = false, wrongAnswer = "Paris"))

        // First is correct answer
        var current = queueManager.currentOverlay.first()
        assertTrue((current as UIOverlay.Explanation).isCorrect)

        // Dismiss first, second should have wrong answer
        queueManager.dismissCurrent()
        current = queueManager.currentOverlay.first()
        assertFalse((current as UIOverlay.Explanation).isCorrect)
        assertEquals("Paris", current.wrongAnswer)
    }
}
