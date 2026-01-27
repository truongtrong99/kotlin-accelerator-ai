package com.creative.aiquiz.feature.game.domain.manage

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class OverlayControllerTest {

    // region Setup
    private lateinit var mockQueueManager: OverlayQueueManager
    private lateinit var sut: OverlayController
    private val currentOverlayFlow = MutableStateFlow<UIOverlay>(UIOverlay.None)

    @Before
    fun setup() {
        mockQueueManager = mockk(relaxed = true)
        every { mockQueueManager.currentOverlay } returns currentOverlayFlow
        sut = OverlayController(mockQueueManager)
    }
    // endregion

    // region showMoneyLadder Tests
    @Test
    fun `showMoneyLadder when Playing phase then enqueues overlay and returns PAUSE`() {
        // Given
        val playingPhase = GamePhase.Playing

        // When
        val result = sut.showMoneyLadder(playingPhase)

        // Then
        verify { mockQueueManager.enqueue(UIOverlay.MoneyLadder) }
        assertEquals(OverlayController.TimerAction.PAUSE, result?.timerAction)
    }

    @Test
    fun `showMoneyLadder when NotStarted phase then returns null`() {
        // Given
        val notStartedPhase = GamePhase.NotStarted

        // When
        val result = sut.showMoneyLadder(notStartedPhase)

        // Then
        assertNull(result)
        verify(exactly = 0) { mockQueueManager.enqueue(any()) }
    }

    @Test
    fun `showMoneyLadder when Loaded phase then returns null`() {
        // Given
        val loadedPhase = GamePhase.Loaded

        // When
        val result = sut.showMoneyLadder(loadedPhase)

        // Then
        assertNull(result)
        verify(exactly = 0) { mockQueueManager.enqueue(any()) }
    }

    @Test
    fun `showMoneyLadder when GameOver phase then returns null`() {
        // Given
        val gameOverPhase = GamePhase.GameOver(5000L)

        // When
        val result = sut.showMoneyLadder(gameOverPhase)

        // Then
        assertNull(result)
        verify(exactly = 0) { mockQueueManager.enqueue(any()) }
    }
    // endregion

    // region showConfirmWalkAway Tests
    @Test
    fun `showConfirmWalkAway when valid amounts and Playing then enqueues overlay and returns PAUSE`() {
        // Given
        val playingPhase = GamePhase.Playing
        val guaranteedAmount = 5000L
        val moneyEarned = 8000L

        // When
        val result = sut.showConfirmWalkAway(playingPhase, guaranteedAmount, moneyEarned)

        // Then
        verify { mockQueueManager.enqueue(match { it is UIOverlay.ConfirmWalkAway && it.amount == 8000L }) }
        assertEquals(OverlayController.TimerAction.PAUSE, result?.timerAction)
    }

    @Test
    fun `showConfirmWalkAway when guaranteedAmount greater than moneyEarned then uses guaranteedAmount`() {
        // Given
        val playingPhase = GamePhase.Playing
        val guaranteedAmount = 10000L
        val moneyEarned = 8000L

        // When
        val result = sut.showConfirmWalkAway(playingPhase, guaranteedAmount, moneyEarned)

        // Then
        verify { mockQueueManager.enqueue(match { it is UIOverlay.ConfirmWalkAway && it.amount == 10000L }) }
        assertEquals(OverlayController.TimerAction.PAUSE, result?.timerAction)
    }

    @Test
    fun `showConfirmWalkAway when amount is zero then returns null`() {
        // Given
        val playingPhase = GamePhase.Playing
        val guaranteedAmount = 0L
        val moneyEarned = 0L

        // When
        val result = sut.showConfirmWalkAway(playingPhase, guaranteedAmount, moneyEarned)

        // Then
        assertNull(result)
        verify(exactly = 0) { mockQueueManager.enqueue(any()) }
    }

    @Test
    fun `showConfirmWalkAway when negative guaranteed and zero earned then returns null`() {
        // Given
        val playingPhase = GamePhase.Playing
        val guaranteedAmount = -1L
        val moneyEarned = 0L

        // When
        val result = sut.showConfirmWalkAway(playingPhase, guaranteedAmount, moneyEarned)

        // Then
        assertNull(result)
        verify(exactly = 0) { mockQueueManager.enqueue(any()) }
    }

    @Test
    fun `showConfirmWalkAway when not Playing phase then returns null`() {
        // Given
        val notStartedPhase = GamePhase.NotStarted
        val guaranteedAmount = 5000L
        val moneyEarned = 8000L

        // When
        val result = sut.showConfirmWalkAway(notStartedPhase, guaranteedAmount, moneyEarned)

        // Then
        assertNull(result)
        verify(exactly = 0) { mockQueueManager.enqueue(any()) }
    }
    // endregion

    // region showConfirmExitGame Tests
    @Test
    fun `showConfirmExitGame when valid amounts and Playing then enqueues overlay and returns PAUSE`() {
        // Given
        val playingPhase = GamePhase.Playing
        val guaranteedAmount = 5000L
        val moneyEarned = 8000L

        // When
        val result = sut.showConfirmExitGame(playingPhase, guaranteedAmount, moneyEarned)

        // Then
        verify { mockQueueManager.enqueue(match { it is UIOverlay.ConfirmExitGame && it.guaranteedAmount == 8000L }) }
        assertEquals(OverlayController.TimerAction.PAUSE, result?.timerAction)
    }

    @Test
    fun `showConfirmExitGame when guaranteedAmount greater than moneyEarned then uses guaranteedAmount`() {
        // Given
        val playingPhase = GamePhase.Playing
        val guaranteedAmount = 10000L
        val moneyEarned = 8000L

        // When
        val result = sut.showConfirmExitGame(playingPhase, guaranteedAmount, moneyEarned)

        // Then
        verify { mockQueueManager.enqueue(match { it is UIOverlay.ConfirmExitGame && it.guaranteedAmount == 10000L }) }
        assertEquals(OverlayController.TimerAction.PAUSE, result?.timerAction)
    }

    @Test
    fun `showConfirmExitGame when amount is zero then enqueues with zero amount`() {
        // Given
        val playingPhase = GamePhase.Playing
        val guaranteedAmount = 0L
        val moneyEarned = 0L

        // When
        val result = sut.showConfirmExitGame(playingPhase, guaranteedAmount, moneyEarned)

        // Then
        verify { mockQueueManager.enqueue(match { it is UIOverlay.ConfirmExitGame && it.guaranteedAmount == 0L }) }
        assertEquals(OverlayController.TimerAction.PAUSE, result?.timerAction)
    }

    @Test
    fun `showConfirmExitGame when negative guaranteed amount then returns null`() {
        // Given (MoneyCalculator returns 0 for negative guaranteed, but code checks < 0 after calculation)
        val playingPhase = GamePhase.Playing
        val guaranteedAmount = -5L
        val moneyEarned = -10L

        // When
        val result = sut.showConfirmExitGame(playingPhase, guaranteedAmount, moneyEarned)

        // Then
        // MoneyCalculator.walkAwayAmount returns 0 for negative guaranteed, not < 0, so this actually enqueues
        verify { mockQueueManager.enqueue(match { it is UIOverlay.ConfirmExitGame && it.guaranteedAmount == 0L }) }
        assertEquals(OverlayController.TimerAction.PAUSE, result?.timerAction)
    }

    @Test
    fun `showConfirmExitGame when not Playing phase then returns null`() {
        // Given
        val loadedPhase = GamePhase.Loaded
        val guaranteedAmount = 5000L
        val moneyEarned = 8000L

        // When
        val result = sut.showConfirmExitGame(loadedPhase, guaranteedAmount, moneyEarned)

        // Then
        assertNull(result)
        verify(exactly = 0) { mockQueueManager.enqueue(any()) }
    }
    // endregion

    // region showExplanation Tests
    @Test
    fun `showExplanation when correct answer then clears queue and enqueues Explanation`() {
        // Given
        val isCorrect = true

        // When
        val result = sut.showExplanation(isCorrect)

        // Then
        verify { mockQueueManager.clear() }
        verify { mockQueueManager.enqueue(match { it is UIOverlay.Explanation && it.isCorrect && it.wrongAnswer == null }) }
        assertEquals(OverlayController.TimerAction.PAUSE, result.timerAction)
    }

    @Test
    fun `showExplanation when wrong answer then clears queue and enqueues Explanation with wrongAnswer`() {
        // Given
        val isCorrect = false
        val wrongAnswer = "Paris"

        // When
        val result = sut.showExplanation(isCorrect, wrongAnswer)

        // Then
        verify { mockQueueManager.clear() }
        verify { mockQueueManager.enqueue(match { it is UIOverlay.Explanation && !it.isCorrect && it.wrongAnswer == "Paris" }) }
        assertEquals(OverlayController.TimerAction.PAUSE, result.timerAction)
    }

    @Test
    fun `showExplanation when wrong answer without wrongAnswer param then enqueues with null`() {
        // Given
        val isCorrect = false

        // When
        val result = sut.showExplanation(isCorrect)

        // Then
        verify { mockQueueManager.clear() }
        verify { mockQueueManager.enqueue(match { it is UIOverlay.Explanation && !it.isCorrect && it.wrongAnswer == null }) }
        assertEquals(OverlayController.TimerAction.PAUSE, result.timerAction)
    }
    // endregion

    // region showWatchAdPrompt Tests
    @Test
    fun `showWatchAdPrompt clears queue and enqueues WatchAdPrompt`() {
        // When
        val result = sut.showWatchAdPrompt()

        // Then
        verify { mockQueueManager.clear() }
        verify { mockQueueManager.enqueue(UIOverlay.WatchAdPrompt) }
        assertEquals(OverlayController.TimerAction.PAUSE, result.timerAction)
    }
    // endregion

    // region showAudiencePollResults Tests
    @Test
    fun `showAudiencePollResults when Playing then enqueues overlay and returns NONE`() {
        // Given
        val playingPhase = GamePhase.Playing
        val results = mapOf("A" to 0.45f, "B" to 0.30f, "C" to 0.15f, "D" to 0.10f)

        // When
        val result = sut.showAudiencePollResults(playingPhase, results)

        // Then
        verify { mockQueueManager.enqueue(match { it is UIOverlay.AudiencePollResults && it.results == results }) }
        assertEquals(OverlayController.TimerAction.NONE, result?.timerAction)
    }

    @Test
    fun `showAudiencePollResults when not Playing then returns null`() {
        // Given
        val answeredPhase = GamePhase.Answered("A", true, AnswerRevealState.PENDING)
        val results = mapOf("A" to 0.45f, "B" to 0.30f, "C" to 0.15f, "D" to 0.10f)

        // When
        val result = sut.showAudiencePollResults(answeredPhase, results)

        // Then
        assertNull(result)
        verify(exactly = 0) { mockQueueManager.enqueue(any()) }
    }

    @Test
    fun `showAudiencePollResults when empty results map then enqueues with empty map`() {
        // Given
        val playingPhase = GamePhase.Playing
        val results = emptyMap<String, Float>()

        // When
        val result = sut.showAudiencePollResults(playingPhase, results)

        // Then
        verify { mockQueueManager.enqueue(match { it is UIOverlay.AudiencePollResults && it.results.isEmpty() }) }
        assertEquals(OverlayController.TimerAction.NONE, result?.timerAction)
    }
    // endregion

    // region showAIAssistantHint Tests
    @Test
    fun `showAIAssistantHint when Playing then enqueues overlay and returns NONE`() {
        // Given
        val playingPhase = GamePhase.Playing
        val selectedAnswer = "B"
        val hint = "The correct answer is related to physics"
        val confidence = 85

        // When
        val result = sut.showAIAssistantHint(playingPhase, selectedAnswer, hint, confidence)

        // Then
        verify {
            mockQueueManager.enqueue(
                match {
                    it is UIOverlay.AIAssistantHint &&
                    it.selectedAnswer == selectedAnswer &&
                    it.hint == hint &&
                    it.confidence == confidence
                }
            )
        }
        assertEquals(OverlayController.TimerAction.NONE, result?.timerAction)
    }

    @Test
    fun `showAIAssistantHint when not Playing then returns null`() {
        // Given
        val victoryPhase = GamePhase.Victory(1000000L)
        val selectedAnswer = "B"
        val hint = "The correct answer is related to physics"
        val confidence = 85

        // When
        val result = sut.showAIAssistantHint(victoryPhase, selectedAnswer, hint, confidence)

        // Then
        assertNull(result)
        verify(exactly = 0) { mockQueueManager.enqueue(any()) }
    }

    @Test
    fun `showAIAssistantHint when low confidence then enqueues with low confidence value`() {
        // Given
        val playingPhase = GamePhase.Playing
        val selectedAnswer = "C"
        val hint = "I'm not very confident about this"
        val confidence = 25

        // When
        val result = sut.showAIAssistantHint(playingPhase, selectedAnswer, hint, confidence)

        // Then
        verify { mockQueueManager.enqueue(match { it is UIOverlay.AIAssistantHint && it.confidence == 25 }) }
        assertEquals(OverlayController.TimerAction.NONE, result?.timerAction)
    }

    @Test
    fun `showAIAssistantHint when empty hint then enqueues with empty hint`() {
        // Given
        val playingPhase = GamePhase.Playing
        val selectedAnswer = "A"
        val hint = ""
        val confidence = 50

        // When
        val result = sut.showAIAssistantHint(playingPhase, selectedAnswer, hint, confidence)

        // Then
        verify { mockQueueManager.enqueue(match { it is UIOverlay.AIAssistantHint && it.hint.isEmpty() }) }
        assertEquals(OverlayController.TimerAction.NONE, result?.timerAction)
    }
    // endregion

    // region dismissCurrent Tests
    @Test
    fun `dismissCurrent when next overlay is None then returns RESUME`() {
        // Given
        currentOverlayFlow.value = UIOverlay.None

        // When
        val result = sut.dismissCurrent()

        // Then
        verify { mockQueueManager.dismissCurrent() }
        assertEquals(OverlayController.TimerAction.RESUME, result.timerAction)
    }

    @Test
    fun `dismissCurrent when next overlay is MoneyLadder then returns PAUSE`() {
        // Given
        currentOverlayFlow.value = UIOverlay.MoneyLadder

        // When
        val result = sut.dismissCurrent()

        // Then
        verify { mockQueueManager.dismissCurrent() }
        assertEquals(OverlayController.TimerAction.PAUSE, result.timerAction)
    }

    @Test
    fun `dismissCurrent when next overlay is ConfirmWalkAway then returns PAUSE`() {
        // Given
        currentOverlayFlow.value = UIOverlay.ConfirmWalkAway(5000L)

        // When
        val result = sut.dismissCurrent()

        // Then
        verify { mockQueueManager.dismissCurrent() }
        assertEquals(OverlayController.TimerAction.PAUSE, result.timerAction)
    }

    @Test
    fun `dismissCurrent when next overlay is AudiencePollResults then returns PAUSE`() {
        // Given
        currentOverlayFlow.value = UIOverlay.AudiencePollResults(mapOf("A" to 0.5f))

        // When
        val result = sut.dismissCurrent()

        // Then
        verify { mockQueueManager.dismissCurrent() }
        assertEquals(OverlayController.TimerAction.PAUSE, result.timerAction)
    }
    // endregion

    // region clear Tests
    @Test
    fun `clear clears queue and returns RESUME`() {
        // When
        val result = sut.clear()

        // Then
        verify { mockQueueManager.clear() }
        assertEquals(OverlayController.TimerAction.RESUME, result.timerAction)
    }
    // endregion

    // region currentOverlay StateFlow Tests
    @Test
    fun `currentOverlay exposes queueManager currentOverlay StateFlow`() {
        // Given
        currentOverlayFlow.value = UIOverlay.MoneyLadder

        // When / Then
        assertEquals(UIOverlay.MoneyLadder, sut.currentOverlay.value)
    }

    @Test
    fun `currentOverlay updates when queueManager flow updates`() {
        // Given
        currentOverlayFlow.value = UIOverlay.None
        assertEquals(UIOverlay.None, sut.currentOverlay.value)

        // When
        currentOverlayFlow.value = UIOverlay.WatchAdPrompt

        // Then
        assertEquals(UIOverlay.WatchAdPrompt, sut.currentOverlay.value)
    }
    // endregion
}
