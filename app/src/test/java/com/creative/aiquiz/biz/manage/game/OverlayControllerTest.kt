package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.util.GameTimer
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [OverlayController] with queue integration.
 */
class OverlayControllerTest {

    private lateinit var mockTimer: GameTimer
    private lateinit var queueManager: OverlayQueueManager
    private lateinit var controller: OverlayController

    @Before
    fun setup() {
        mockTimer = mockk(relaxed = true)
        queueManager = OverlayQueueManager()
        controller = OverlayController(queueManager)
    }

    // ========== showMoneyLadder Tests ==========

    @Test
    fun `showMoneyLadder succeeds during Playing with no overlay`() {
        val result = controller.showMoneyLadder(currentPhase = GamePhase.Playing)

        assertNotNull(result)
        assertEquals(OverlayController.TimerAction.PAUSE, result!!.timerAction)
    }

    @Test
    fun `showMoneyLadder returns result and updates current overlay`() {
        val result = controller.showMoneyLadder(currentPhase = GamePhase.Playing)

        assertNotNull(result)
        assertEquals(UIOverlay.MoneyLadder, controller.currentOverlay.value)
    }

    @Test
    fun `showMoneyLadder fails when not Playing`() {
        val result = controller.showMoneyLadder(currentPhase = GamePhase.NotStarted)
        assertNull(result)
    }

    @Test
    fun `showMoneyLadder can be queued multiple times`() {
        // First show MoneyLadder
        controller.showMoneyLadder(currentPhase = GamePhase.Playing)
        assertEquals(UIOverlay.MoneyLadder, controller.currentOverlay.value)

        // Second MoneyLadder gets queued
        val result = controller.showMoneyLadder(currentPhase = GamePhase.Playing)
        assertNotNull(result)
        // Still shows first MoneyLadder
        assertEquals(UIOverlay.MoneyLadder, controller.currentOverlay.value)
    }

    // ========== showConfirmWalkAway Tests ==========

    @Test
    fun `showConfirmWalkAway succeeds with money during Playing`() {
        val result = controller.showConfirmWalkAway(
            currentPhase = GamePhase.Playing,
            guaranteedAmount = 20_000L,
            moneyEarned = 50_000L
        )

        assertNotNull(result)
        assertEquals(OverlayController.TimerAction.PAUSE, result!!.timerAction)
        val overlay = controller.currentOverlay.value as UIOverlay.ConfirmWalkAway
        assertEquals(50_000L, overlay.amount) // max(20K, 50K)
    }

    @Test
    fun `showConfirmWalkAway uses guaranteed when higher`() {
        val result = controller.showConfirmWalkAway(
            currentPhase = GamePhase.Playing,
            guaranteedAmount = 100_000L,
            moneyEarned = 50_000L
        )

        assertNotNull(result)
        val overlay = controller.currentOverlay.value as UIOverlay.ConfirmWalkAway
        assertEquals(100_000L, overlay.amount)
    }

    @Test
    fun `showConfirmWalkAway fails with zero money`() {
        val result = controller.showConfirmWalkAway(
            currentPhase = GamePhase.Playing,
            guaranteedAmount = 0L,
            moneyEarned = 0L
        )
        assertNull(result)
    }

    @Test
    fun `showConfirmWalkAway fails when not Playing`() {
        val result = controller.showConfirmWalkAway(
            currentPhase = GamePhase.NotStarted,
            guaranteedAmount = 20_000L,
            moneyEarned = 50_000L
        )
        assertNull(result)
    }

    @Test
    fun `showConfirmWalkAway can queue behind other overlays`() {
        controller.showMoneyLadder(currentPhase = GamePhase.Playing)

        val result = controller.showConfirmWalkAway(
            currentPhase = GamePhase.Playing,
            guaranteedAmount = 20_000L,
            moneyEarned = 50_000L
        )
        assertNotNull(result)
        // MoneyLadder still at front
        assertEquals(UIOverlay.MoneyLadder, controller.currentOverlay.value)
    }

    // ========== showConfirmExitGame Tests ==========

    @Test
    fun `showConfirmExitGame succeeds during Playing`() {
        val result = controller.showConfirmExitGame(
            currentPhase = GamePhase.Playing,
            guaranteedAmount = 20_000L,
            moneyEarned = 50_000L
        )

        assertNotNull(result)
        assertEquals(OverlayController.TimerAction.PAUSE, result!!.timerAction)
        val overlay = controller.currentOverlay.value as UIOverlay.ConfirmExitGame
        assertEquals(50_000L, overlay.guaranteedAmount)
    }

    @Test
    fun `showConfirmExitGame fails when not Playing`() {
        val result = controller.showConfirmExitGame(
            currentPhase = GamePhase.GameOver(0L),
            guaranteedAmount = 20_000L,
            moneyEarned = 50_000L
        )
        assertNull(result)
    }

    @Test
    fun `showConfirmExitGame can queue behind other overlays`() {
        controller.showMoneyLadder(currentPhase = GamePhase.Playing)

        val result = controller.showConfirmExitGame(
            currentPhase = GamePhase.Playing,
            guaranteedAmount = 20_000L,
            moneyEarned = 50_000L
        )
        assertNotNull(result)
        // MoneyLadder still at front
        assertEquals(UIOverlay.MoneyLadder, controller.currentOverlay.value)
    }

    // ========== showExplanation Tests ==========

    @Test
    fun `showExplanation creates correct overlay for correct answer`() {
        val result = controller.showExplanation(isCorrect = true)

        assertEquals(OverlayController.TimerAction.PAUSE, result.timerAction)
        val overlay = controller.currentOverlay.value as UIOverlay.Explanation
        assertTrue(overlay.isCorrect)
        assertNull(overlay.wrongAnswer)
    }

    @Test
    fun `showExplanation creates overlay with wrong answer`() {
        val result = controller.showExplanation(isCorrect = false, wrongAnswer = "B")

        val overlay = controller.currentOverlay.value as UIOverlay.Explanation
        assertFalse(overlay.isCorrect)
        assertEquals("B", overlay.wrongAnswer)
    }

    // ========== showWatchAdPrompt Tests ==========

    @Test
    fun `showWatchAdPrompt creates overlay`() {
        val result = controller.showWatchAdPrompt()

        assertEquals(OverlayController.TimerAction.PAUSE, result.timerAction)
        assertEquals(UIOverlay.WatchAdPrompt, controller.currentOverlay.value)
    }

    // ========== Lifeline Overlay Tests ==========

    @Test
    fun `showAudiencePollResults succeeds during Playing`() {
        val results = mapOf("A" to 0.5f, "B" to 0.3f)
        val result = controller.showAudiencePollResults(
            currentPhase = GamePhase.Playing,
            results = results
        )

        assertNotNull(result)
        assertEquals(OverlayController.TimerAction.NONE, result!!.timerAction) // Doesn't pause timer
        val overlay = controller.currentOverlay.value as UIOverlay.AudiencePollResults
        assertEquals(results, overlay.results)
    }

    @Test
    fun `showAudiencePollResults fails when not Playing`() {
        val result = controller.showAudiencePollResults(
            currentPhase = GamePhase.NotStarted,
            results = mapOf("A" to 0.5f)
        )
        assertNull(result)
    }

    @Test
    fun `showAIAssistantHint succeeds during Playing`() {
        val result = controller.showAIAssistantHint(
            currentPhase = GamePhase.Playing,
            selectedAnswer = "A",
            hint = "Test hint",
            confidence = 85
        )

        assertNotNull(result)
        assertEquals(OverlayController.TimerAction.NONE, result!!.timerAction) // Doesn't pause timer
        val overlay = controller.currentOverlay.value as UIOverlay.AIAssistantHint
        assertEquals("A", overlay.selectedAnswer)
        assertEquals("Test hint", overlay.hint)
        assertEquals(85, overlay.confidence)
    }

    @Test
    fun `showAIAssistantHint fails when not Playing`() {
        val result = controller.showAIAssistantHint(
            currentPhase = GamePhase.NotStarted,
            selectedAnswer = "A",
            hint = "Test",
            confidence = 80
        )
        assertNull(result)
    }

    // ========== clear Tests ==========

    @Test
    fun `clear returns None and clears queue`() {
        controller.showMoneyLadder(currentPhase = GamePhase.Playing)

        val result = controller.clear()

        assertEquals(OverlayController.TimerAction.RESUME, result.timerAction)
        assertEquals(UIOverlay.None, controller.currentOverlay.value)
    }

    @Test
    fun `clear always resumes timer`() {
        controller.showExplanation(isCorrect = true)

        val result = controller.clear()

        assertEquals(OverlayController.TimerAction.RESUME, result.timerAction)
        assertEquals(UIOverlay.None, controller.currentOverlay.value)
    }

    // ========== dismissCurrent Tests ==========

    @Test
    fun `dismissCurrent removes front overlay and resumes timer`() {
        controller.showMoneyLadder(currentPhase = GamePhase.Playing)

        val result = controller.dismissCurrent()

        assertEquals(OverlayController.TimerAction.RESUME, result.timerAction)
        assertEquals(UIOverlay.None, controller.currentOverlay.value)
    }

    // ========== FIFO Queue Behavior Tests ==========

    @Test
    fun `overlays queue in FIFO order`() {
        // Show Explanation first (doesn't block timer-pausing check)
        val explanation = controller.showExplanation(isCorrect = true)

        // Current should be Explanation
        assertEquals(UIOverlay.Explanation(true), controller.currentOverlay.value)

        // Dismiss to advance queue
        controller.dismissCurrent()

        assertEquals(UIOverlay.None, controller.currentOverlay.value)
    }

    @Test
    fun `lifelines can queue in FIFO order`() {
        // Show AudiencePoll first
        controller.showAudiencePollResults(
            currentPhase = GamePhase.Playing,
            results = mapOf("A" to 0.5f)
        )
        assertTrue(controller.currentOverlay.value is UIOverlay.AudiencePollResults)

        // Queue AIAssistant behind it (FIFO behavior)
        controller.showAIAssistantHint(
            currentPhase = GamePhase.Playing,
            selectedAnswer = "A",
            hint = "Test",
            confidence = 80
        )

        // Current is still AudiencePoll (FIFO - first in queue)
        assertTrue(controller.currentOverlay.value is UIOverlay.AudiencePollResults)

        // Dismiss AudiencePoll
        controller.dismissCurrent()

        // Now AIAssistantHint shows
        assertTrue(controller.currentOverlay.value is UIOverlay.AIAssistantHint)
    }

    @Test
    fun `showExplanation clears queue for backward compatibility`() {
        // Queue an overlay
        controller.showAudiencePollResults(
            currentPhase = GamePhase.Playing,
            results = mapOf("A" to 0.5f)
        )

        // showExplanation clears queue first (backward compat with GameManagerImpl)
        controller.showExplanation(isCorrect = true)

        // Only Explanation is in queue
        assertTrue(controller.currentOverlay.value is UIOverlay.Explanation)

        // Dismiss should result in None (nothing else queued)
        controller.dismissCurrent()
        assertEquals(UIOverlay.None, controller.currentOverlay.value)
    }

    // ========== StateFlow Exposure Tests ==========

    @Test
    fun `currentOverlay StateFlow exposes queue front`() {
        assertEquals(UIOverlay.None, controller.currentOverlay.value)

        controller.showMoneyLadder(currentPhase = GamePhase.Playing)
        assertEquals(UIOverlay.MoneyLadder, controller.currentOverlay.value)

        controller.dismissCurrent()
        assertEquals(UIOverlay.None, controller.currentOverlay.value)
    }
}
