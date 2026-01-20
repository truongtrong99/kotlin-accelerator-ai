package com.creative.aiquiz.ui.viewmodel.game

import app.cash.turbine.test
import androidx.lifecycle.ViewModel
import com.creative.aiquiz.biz.manage.game.CurrentGameSession
import com.creative.aiquiz.biz.manage.game.GameManager
import com.creative.aiquiz.biz.manage.game.TimerData
import com.creative.aiquiz.biz.repo.audio.AudioManager
import com.creative.aiquiz.biz.repo.audio.AudioType
import com.creative.aiquiz.biz.repo.message.TextContentRepository
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import io.mockk.clearAllMocks
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [GameViewModel].
 *
 * Tests cover all public methods and state flows.
 *
 * Created by dan on 11/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private lateinit var mockGameManager: GameManager
    private lateinit var mockTextContentRepository: TextContentRepository
    private lateinit var mockAudioManager: AudioManager
    private lateinit var viewModel: GameViewModel

    private val testDispatcher = StandardTestDispatcher()
    private val sessionFlow = MutableStateFlow(CurrentGameSession.empty())
    private val timerFlow = MutableStateFlow(TimerData.empty())

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        mockGameManager = mockk(relaxed = true)
        mockTextContentRepository = mockk(relaxed = true)
        mockAudioManager = mockk(relaxed = true)

        // Setup default flows for GameManager
        every { mockGameManager.currentSession } returns sessionFlow
        every { mockGameManager.timerData } returns timerFlow
    }

    @After
    fun tearDown() {
        clearAllMocks()
        Dispatchers.resetMain()
    }

    private fun createViewModel(): GameViewModel {
        return GameViewModel(
            gameManager = mockGameManager,
            textContentRepository = mockTextContentRepository,
            audioManager = mockAudioManager
        )
    }

    /**
     * Invokes protected onCleared() method via reflection.
     * This simulates Android lifecycle clearing the ViewModel.
     */
    private fun ViewModel.invokeOnCleared() {
        val method = ViewModel::class.java.getDeclaredMethod("onCleared")
        method.isAccessible = true
        method.invoke(this)
    }

    // ========== onCleared Tests ==========

    @Test
    fun `onCleared should stop the game timer`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.invokeOnCleared()

        // Then
        verify(exactly = 1) { mockGameManager.stopTimer() }
    }

    @Test
    fun `onCleared should stop timer even when game is in progress`() = runTest(testDispatcher) {
        // Given
        val activeSession = CurrentGameSession.empty().copy(
            questions = listOf(mockk(relaxed = true)),
            currentQuestionIndex = 5
        )
        sessionFlow.value = activeSession
        viewModel = createViewModel()

        // When
        viewModel.invokeOnCleared()

        // Then
        verify(exactly = 1) { mockGameManager.stopTimer() }
    }

    // ========== startNewGame Tests ==========

    @Test
    fun `startNewGame should call gameManager startGame`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.startNewGame()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.startGame() }
    }

    // ========== submitAnswer Tests ==========

    @Test
    fun `submitAnswer should play sound effect and call gameManager`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        val answer = "Option A"

        // When
        viewModel.submitAnswer(answer)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.AnswerSelected) }
        coVerify(exactly = 1) { mockGameManager.submitAnswer(answer) }
    }

    // ========== Lifeline Tests ==========

    @Test
    fun `useFiftyFifty should play lifeline sound and call gameManager`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.useFiftyFifty()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.LifelineUsed) }
        coVerify(exactly = 1) { mockGameManager.useFiftyFifty() }
    }

    @Test
    fun `useAudiencePoll should play lifeline sound and call gameManager`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.useAudiencePoll()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.LifelineUsed) }
        coVerify(exactly = 1) { mockGameManager.useAudiencePoll() }
    }

    @Test
    fun `useAIAssistant should play lifeline sound and call gameManager`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.useAIAssistant()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.LifelineUsed) }
        coVerify(exactly = 1) { mockGameManager.useAIAssistant() }
    }

    // ========== Confirmation Dialog Tests ==========

    @Test
    fun `showConfirmWalkAway should play button click and call gameManager`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.showConfirmWalkAway()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
        coVerify(exactly = 1) { mockGameManager.showConfirmWalkAway() }
    }

    @Test
    fun `showConfirmExitGame should play button click and call gameManager`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.showConfirmExitGame()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
        coVerify(exactly = 1) { mockGameManager.showConfirmExitGame() }
    }

    // ========== toggleMoneyLadder Tests ==========

    @Test
    fun `toggleMoneyLadder show should play button click and call gameManager`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.toggleMoneyLadder(true)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
        coVerify(exactly = 1) { mockGameManager.toggleMoneyLadder(true) }
    }

    @Test
    fun `toggleMoneyLadder hide should play button click and call gameManager`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.toggleMoneyLadder(false)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockAudioManager.playSoundEffect(AudioType.SoundEffect.ButtonClick) }
        coVerify(exactly = 1) { mockGameManager.toggleMoneyLadder(false) }
    }

    // ========== handleGameFeatureClick Tests ==========

    @Test
    fun `handleGameFeatureClick FIFTY_FIFTY should call useFiftyFifty`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.handleGameFeatureClick(GameFeatureButtonType.LIFELINE_FIFTY_FIFTY)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.useFiftyFifty() }
    }

    @Test
    fun `handleGameFeatureClick AUDIENCE_POLL should call useAudiencePoll`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.handleGameFeatureClick(GameFeatureButtonType.LIFELINE_AUDIENCE_POLL)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.useAudiencePoll() }
    }

    @Test
    fun `handleGameFeatureClick AI_ASSISTANT should call useAIAssistant`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.handleGameFeatureClick(GameFeatureButtonType.LIFELINE_AI_ASSISTANT)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.useAIAssistant() }
    }

    @Test
    fun `handleGameFeatureClick WALK_AWAY should call showConfirmWalkAway`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.handleGameFeatureClick(GameFeatureButtonType.WALK_AWAY)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.showConfirmWalkAway() }
    }

    @Test
    fun `handleGameFeatureClick EXIT_GAME should call showConfirmExitGame`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.handleGameFeatureClick(GameFeatureButtonType.EXIT_GAME)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.showConfirmExitGame() }
    }

    // ========== Dialog Listener Tests ==========

    @Test
    fun `onDismissDialog should call gameManager handleDismissDialog`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.onDismissDialog()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.handleDismissDialog() }
    }

    @Test
    fun `onConfirmWalkAway should call gameManager walkAway`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.onConfirmWalkAway()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.walkAway() }
    }

    @Test
    fun `onBackToMenu should record game ended and emit NavigateToMenu event`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When/Then
        viewModel.gameEvents.test {
            viewModel.onBackToMenu()
            advanceUntilIdle()

            val event = awaitItem()
            assertTrue("Event should be NavigateToMenu", event is GameEvent.NavigateToMenu)
            coVerify(exactly = 1) { mockGameManager.recordGameEnded() }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onPlayAgain should record game ended and start new game`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.onPlayAgain()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.recordGameEnded() }
        coVerify(exactly = 1) { mockGameManager.startGame() }
    }

    @Test
    fun `onWatchAd should call gameManager watchAdAndContinue`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.onWatchAd()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.watchAdAndContinue() }
    }

    @Test
    fun `onWatchAdTimeout should call gameManager handleWatchAdTimeout`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()

        // When
        viewModel.onWatchAdTimeout()
        advanceUntilIdle()

        // Then
        coVerify(exactly = 1) { mockGameManager.handleWatchAdTimeout() }
    }

    // ========== timerUiState Tests ==========

    @Test
    fun `timerUiState should be null when timerData is not initialized`() = runTest(testDispatcher) {
        // Given
        timerFlow.value = TimerData.empty()
        viewModel = createViewModel()

        // When/Then - Use Turbine to collect from StateFlow
        viewModel.timerUiState.test {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `timerUiState should map timerData when initialized`() = runTest(testDispatcher) {
        // Given
        timerFlow.value = TimerData(timeRemaining = 15000L, totalTime = 30000L)
        viewModel = createViewModel()

        // When/Then
        viewModel.timerUiState.test {
            // May get null initially, then mapped value
            var uiState = awaitItem()
            if (uiState == null) {
                uiState = awaitItem()
            }
            assertEquals(30000L, uiState?.totalTime)
            assertEquals(15000L, uiState?.remainingTime)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `timerUiState should update when timerData changes`() = runTest(testDispatcher) {
        // Given
        timerFlow.value = TimerData(timeRemaining = 30000L, totalTime = 30000L)
        viewModel = createViewModel()

        // When/Then
        viewModel.timerUiState.test {
            // Get initial value
            skipItems(1)

            // Update timer data
            timerFlow.value = TimerData(timeRemaining = 10000L, totalTime = 30000L)
            advanceUntilIdle()

            val uiState = awaitItem()
            assertEquals(10000L, uiState?.remainingTime)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
