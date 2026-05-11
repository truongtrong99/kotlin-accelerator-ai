package com.creative.kta.feature.game.screen

import com.creative.kta.feature.game.domain.manage.CurrentGameSession
import com.creative.kta.feature.game.domain.manage.GameUiOverlay
import com.creative.kta.domain.model.LifelineState
import com.creative.kta.domain.model.LifelineType
import com.creative.kta.domain.repository.message.TextContentRepository
import com.creative.kta.domain.repository.message.data.ConfirmExitGameContent
import com.creative.kta.domain.repository.message.data.ConfirmWalkAwayContent
import com.creative.kta.domain.repository.message.data.GameEndedContent
import com.creative.kta.domain.repository.message.data.WatchAdContent
import com.creative.kta.domain.model.question.QuestionDifficulty
import com.creative.kta.domain.model.question.QuestionExplanation
import com.creative.kta.domain.model.question.QuizData
import com.creative.kta.feature.game.dialog.GameDialog
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameDialogMapperTest {

    private val mockTextRepo = MockTextContentRepository()

    // ========== Hidden State Tests ==========

    @Test
    fun `dialog is Hidden when UIOverlay None`() = runTest {
        val (session, overlay) = createSession(gameUiOverlay = GameUiOverlay.None)
        val dialog = session.buildGameDialog(mockTextRepo, overlay = overlay)
        assertEquals(GameDialog.Hidden, dialog)
    }

    @Test
    fun `dialog is AudiencePoll when AudiencePollResults overlay`() = runTest {
        val (session, overlay) = createSession(
            gameUiOverlay = GameUiOverlay.AudiencePollResults(persistentMapOf("A" to 0.5f, "B" to 0.3f, "C" to 0.15f, "D" to 0.05f)),
        )
        val dialog = session.buildGameDialog(mockTextRepo, overlay = overlay)
        assertTrue(dialog is GameDialog.AudiencePoll)
        val content = (dialog as GameDialog.AudiencePoll).content
        assertEquals(4, content.listAudienceHelps.size)
        assertEquals("50%", content.listAudienceHelps[0].percentage)
        assertEquals("A", content.listAudienceHelps[0].option)
    }

    // ========== End-Game Overlay Tests ==========

    @Test
    fun `dialog is GameEnded when GameEnded overlay`() = runTest {
        val (session, overlay) = createSession(
            gameUiOverlay = GameUiOverlay.GameEnded(finalAmount = 32000L)
        )
        val dialog = session.buildGameDialog(mockTextRepo, overlay = overlay)

        assertTrue(dialog is GameDialog.GameEnded)
        val content = (dialog as GameDialog.GameEnded).content
        assertEquals("$ 32.000", content.earnedAmount)
        assertEquals("Game Over", content.title)
    }

    @Test
    fun `dialog is GameVictory when GameVictory overlay`() = runTest {
        val (session, overlay) = createSession(
            gameUiOverlay = GameUiOverlay.GameVictory(totalAmount = 1000000L)
        )
        val dialog = session.buildGameDialog(mockTextRepo, overlay = overlay)

        assertTrue(dialog is GameDialog.GameVictory)
        val content = (dialog as GameDialog.GameVictory).content
        assertEquals("$ 1.000.000", content.earnedAmount)
    }

    // ========== GameUiOverlay Dialog Tests ==========

    @Test
    fun `dialog is MoneyLadder when UIOverlay MoneyLadder`() = runTest {
        val (session, overlay) = createSession(
            gameUiOverlay = GameUiOverlay.MoneyLadder,
            currentQuestionIndex = 0
        )
        val dialog = session.buildGameDialog(mockTextRepo, overlay = overlay)

        assertTrue(dialog is GameDialog.MoneyLadder)
        val content = (dialog as GameDialog.MoneyLadder).content
        assertEquals(15, content.items.size)
        assertTrue(content.items.any { it.index == 1 && it.isCurrent })
    }

    @Test
    fun `dialog is ConfirmWalkAway with correct amount`() = runTest {
        val (session, overlay) = createSession(
            gameUiOverlay = GameUiOverlay.ConfirmWalkAway(amount = 64000L)
        )
        val dialog = session.buildGameDialog(mockTextRepo, overlay = overlay)

        assertTrue(dialog is GameDialog.ConfirmWalkAway)
        val content = (dialog as GameDialog.ConfirmWalkAway).content
        assertEquals("$ 64.000", content.currentAmount)
        assertEquals("Walk Away?", content.title)
    }

    @Test
    fun `dialog is ConfirmExitGame with guaranteed amount`() = runTest {
        val (session, overlay) = createSession(
            gameUiOverlay = GameUiOverlay.ConfirmExitGame(guaranteedAmount = 1000L)
        )
        val dialog = session.buildGameDialog(mockTextRepo, overlay = overlay)

        assertTrue(dialog is GameDialog.ConfirmExitGame)
        val content = (dialog as GameDialog.ConfirmExitGame).content
        assertEquals("$ 1.000", content.guaranteedAmount)
    }

    @Test
    fun `dialog is AIExplanation for correct answer`() = runTest {
        val (session, overlay) = createSession(
            gameUiOverlay = GameUiOverlay.Explanation(isCorrect = true)
        )
        val dialog = session.buildGameDialog(mockTextRepo, overlay = overlay)

        assertTrue(dialog is GameDialog.AIExplanation)
        val content = (dialog as GameDialog.AIExplanation).content
        assertEquals("Correct explanation", content.explanation)
        assertEquals("UNDERSTAND", content.buttonText)
    }

    @Test
    fun `dialog is AIExplanation for wrong answer`() = runTest {
        val (session, overlay) = createSession(
            gameUiOverlay = GameUiOverlay.Explanation(isCorrect = false, wrongAnswer = "B")
        )
        val dialog = session.buildGameDialog(mockTextRepo, overlay = overlay)

        assertTrue(dialog is GameDialog.AIExplanation)
        val content = (dialog as GameDialog.AIExplanation).content
        assertEquals("Wrong answer B explanation", content.explanation)
    }

    // ========== AI Assistant Tests ==========

    @Test
    fun `dialog is AIAssistant when AIAssistantHint overlay`() = runTest {
        val (session, overlay) = createSession(
            gameUiOverlay = GameUiOverlay.AIAssistantHint(
                selectedAnswer = "C",
                hint = "AI thinks C is correct",
                confidence = 85
            )
        )
        val dialog = session.buildGameDialog(mockTextRepo, overlay = overlay)

        assertTrue(dialog is GameDialog.AIAssistant)
        val content = (dialog as GameDialog.AIAssistant).content
        assertEquals("C", content.selectedAnswer)
        assertEquals(85, content.confidencePercentage)
        assertEquals("AI thinks C is correct", content.explanation)
    }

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

    private data class SessionContext(
        val session: CurrentGameSession,
        val overlay: GameUiOverlay,
    )

    private fun createSession(
        gameUiOverlay: GameUiOverlay = GameUiOverlay.None,
        currentQuestionIndex: Int = 0
    ): SessionContext {
        val session = CurrentGameSession(
            sessionId = "test-session",
            questions = persistentListOf(createQuestion()),
            currentQuestionIndex = currentQuestionIndex,
            availableLifelines = persistentListOf(
                LifelineState(type = LifelineType.FIFTY_FIFTY, isUsed = false, isAvailable = true),
                LifelineState(type = LifelineType.AUDIENCE_POLL, isUsed = false, isAvailable = true),
                LifelineState(type = LifelineType.AI_ASSISTANT, isUsed = false, isAvailable = true)
            ),
            moneyEarned = 0L,
            guaranteedAmount = 0L,
        )
        return SessionContext(session, gameUiOverlay)
    }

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
            title = "Exit Game?",
            message = "You will lose your progress",
            confirmButtonText = "Exit",
            cancelButtonText = "Continue"
        )

        override suspend fun getGameEndedContent(): GameEndedContent = GameEndedContent(
            title = "Game Over",
            subtitle = "Better luck next time!",
            playAgainButtonText = "Play Again",
            backToMenuButtonText = "Back to Menu"
        )
    }
}
