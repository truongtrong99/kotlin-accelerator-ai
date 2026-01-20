package com.creative.aiquiz.ui.launcher.game

import com.creative.aiquiz.biz.manage.game.CurrentGameSession
import com.creative.aiquiz.biz.manage.game.GamePhase
import com.creative.aiquiz.biz.manage.game.UIOverlay
import com.creative.aiquiz.biz.repo.lifeline.LifelineState
import com.creative.aiquiz.biz.repo.lifeline.LifelineType
import com.creative.aiquiz.biz.repo.message.TextContentRepository
import com.creative.aiquiz.biz.repo.message.data.ConfirmExitGameContent
import com.creative.aiquiz.biz.repo.message.data.ConfirmWalkAwayContent
import com.creative.aiquiz.biz.repo.message.data.GameEndedContent
import com.creative.aiquiz.biz.repo.message.data.WatchAdContent
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import com.creative.aiquiz.biz.repo.question.QuestionExplanation
import com.creative.aiquiz.biz.repo.question.QuizData
import com.creative.aiquiz.ui.launcher.game.dialog.GameDialog
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for GameDialog mapping in GameScreenMapper.
 * Verifies all UIOverlay and GamePhase combinations produce correct GameDialog variants.
 */
class GameDialogMapperTest {

    private val mockTextRepo = MockTextContentRepository()

    // ========== Hidden State Tests ==========

    @Test
    fun `dialog is Hidden when UIOverlay None and Playing phase`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.None,
            gamePhase = GamePhase.Playing
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertEquals(GameDialog.Hidden, uiState.dialog)
    }

    @Test
    fun `dialog is Hidden when AudiencePollResults overlay`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.AudiencePollResults(mapOf("A" to 0.5f, "B" to 0.3f, "C" to 0.15f, "D" to 0.05f)),
            gamePhase = GamePhase.Playing
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertEquals(GameDialog.Hidden, uiState.dialog)
    }

    // ========== GamePhase Dialog Tests ==========

    @Test
    fun `dialog is GameEnded when GameOver phase`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.None,
            gamePhase = GamePhase.GameOver(finalAmount = 32000L)
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertTrue(uiState.dialog is GameDialog.GameEnded)
        val content = (uiState.dialog as GameDialog.GameEnded).content
        assertEquals("$ 32.000", content.earnedAmount)  // US format with dot separator
        assertEquals("Game Over", content.title)
    }

    @Test
    fun `dialog is GameVictory when Victory phase`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.None,
            gamePhase = GamePhase.Victory(totalAmount = 1000000L)
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertTrue(uiState.dialog is GameDialog.GameVictory)
        val content = (uiState.dialog as GameDialog.GameVictory).content
        assertEquals("$ 1.000.000", content.earnedAmount)  // US format with dot separator
    }

    // ========== UIOverlay Dialog Tests ==========

    @Test
    fun `dialog is MoneyLadder when UIOverlay MoneyLadder`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.MoneyLadder,
            currentQuestionIndex = 0  // Level 1
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertTrue(uiState.dialog is GameDialog.MoneyLadder)
        val content = (uiState.dialog as GameDialog.MoneyLadder).content
        assertEquals(15, content.items.size)
        assertTrue(content.items.any { it.index == 1 && it.isCurrent })
    }

    @Test
    fun `dialog is ConfirmWalkAway with correct amount`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.ConfirmWalkAway(amount = 64000L)
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertTrue(uiState.dialog is GameDialog.ConfirmWalkAway)
        val content = (uiState.dialog as GameDialog.ConfirmWalkAway).content
        assertEquals("$ 64.000", content.currentAmount)  // US format with dot separator
        assertEquals("Walk Away?", content.title)
    }

    @Test
    fun `dialog is ConfirmExitGame with guaranteed amount`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.ConfirmExitGame(guaranteedAmount = 1000L)
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertTrue(uiState.dialog is GameDialog.ConfirmExitGame)
        val content = (uiState.dialog as GameDialog.ConfirmExitGame).content
        assertEquals("$ 1.000", content.guaranteedAmount)  // US format with dot separator
    }

    @Test
    fun `dialog is AIExplanation for correct answer`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.Explanation(isCorrect = true)
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertTrue(uiState.dialog is GameDialog.AIExplanation)
        val content = (uiState.dialog as GameDialog.AIExplanation).content
        assertEquals("Correct explanation", content.explanation)
        assertEquals("UNDERSTAND", content.buttonText)
    }

    @Test
    fun `dialog is AIExplanation for wrong answer`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.Explanation(isCorrect = false, wrongAnswer = "B")
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertTrue(uiState.dialog is GameDialog.AIExplanation)
        val content = (uiState.dialog as GameDialog.AIExplanation).content
        assertEquals("Wrong answer B explanation", content.explanation)
    }

    @Test
    fun `dialog is WatchAd when WatchAdPrompt overlay`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.WatchAdPrompt
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertTrue(uiState.dialog is GameDialog.WatchAd)
        val content = (uiState.dialog as GameDialog.WatchAd).content
        assertEquals(10000L, content.timeout)
        assertEquals("Watch Ad", content.buttonText)
    }

    // ========== AI Assistant Tests ==========

    @Test
    fun `dialog is AIAssistant when AIAssistantHint overlay`() = runTest {
        val session = createSession(
            uiOverlay = UIOverlay.AIAssistantHint(
                selectedAnswer = "C",
                hint = "AI thinks C is correct",
                confidence = 85
            )
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        assertTrue(uiState.dialog is GameDialog.AIAssistant)
        val content = (uiState.dialog as GameDialog.AIAssistant).content
        assertEquals("C", content.selectedAnswer)
        assertEquals(85, content.confidencePercentage)
        assertEquals("AI thinks C is correct", content.explanation)
    }

    // ========== Priority Tests ==========

    @Test
    fun `UIOverlay takes precedence over GamePhase`() = runTest {
        // MoneyLadder overlay should show even during GameOver phase
        val session = createSession(
            uiOverlay = UIOverlay.MoneyLadder,
            gamePhase = GamePhase.GameOver(finalAmount = 0L)
        )
        val uiState = session.toGameScreenUiState(mockTextRepo)

        // UIOverlay.MoneyLadder should win
        assertTrue(uiState.dialog is GameDialog.MoneyLadder)
    }

    // ========== Helper Functions ==========

    private fun createQuestion() = QuizData(
        id = 1,
        question = "Test Question?",
        options = listOf("A", "B", "C", "D"),
        correctOption = "A",
        category = "Test",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "Correct explanation",
            explainForWrongAnswers = mapOf(
                "B" to "Wrong answer B explanation",
                "C" to "Wrong answer C explanation",
                "D" to "Wrong answer D explanation"
            ),
            aiHintMessage = "AI hint fallback"
        ),
        language = "en",
        difficulty = QuestionDifficulty.EASY
    )

    private fun createSession(
        uiOverlay: UIOverlay = UIOverlay.None,
        gamePhase: GamePhase = GamePhase.Playing,
        currentQuestionIndex: Int = 0
    ): CurrentGameSession {
        return CurrentGameSession(
            sessionId = "test-session",
            questions = listOf(createQuestion()),
            currentQuestionIndex = currentQuestionIndex,
            availableLifelines = listOf(
                LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = true),
                LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true),
                LifelineState(type = LifelineType.AI_ASSISTANT, isUsed = false, isAvailable = true)
            ),
            moneyEarned = 0L,
            guaranteedAmount = 0L,
            gamePhase = gamePhase,
            uiOverlay = uiOverlay,
            watchAdCount = 1
        )
    }

    /**
     * Mock implementation of TextContentRepository for testing.
     */
    private class MockTextContentRepository : TextContentRepository {
        override suspend fun getAffirmationMessage(): String = "Congratulations!"

        override suspend fun getWatchAdContent(): WatchAdContent = WatchAdContent(
            title = "Continue?",
            message = "Watch an ad to continue",
            buttonText = "Watch Ad"
        )

        override suspend fun getConfirmWalkAwayContent(): ConfirmWalkAwayContent = ConfirmWalkAwayContent(
            title = "Walk Away?",
            message = "Are you sure?",
            slideToConfirmText = "Slide to confirm",
            successText = "Confirmed!",
            continueButtonText = "Continue"
        )

        override suspend fun getConfirmExitGameContent(): ConfirmExitGameContent = ConfirmExitGameContent(
            title = "Exit?",
            message = "You will lose progress",
            confirmButtonText = "Exit",
            cancelButtonText = "Cancel"
        )

        override suspend fun getGameEndedContent(): GameEndedContent = GameEndedContent(
            title = "Game Over",
            subtitle = "Better luck next time",
            playAgainButtonText = "Play Again",
            backToMenuButtonText = "Menu"
        )
    }
}
