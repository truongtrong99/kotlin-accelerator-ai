package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.data.repo.question.QuestionDifficulty
import com.creative.aiquiz.data.repo.question.QuestionExplanation
import com.creative.aiquiz.data.repo.question.QuizData
import com.creative.aiquiz.data.service.analytics.AnalyticsEvent
import com.creative.aiquiz.data.model.LifelineState
import com.creative.aiquiz.data.model.LifelineType
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class GameStateMachineTest {

    private lateinit var sut: GameStateMachine

    private val testQuestion = QuizData(
        id = 1,
        question = "What is 2+2?",
        options = listOf("3", "4", "5", "6"),
        correctOption = "4",
        category = "Math",
        explanation = QuestionExplanation("Correct!", emptyMap(), "hint"),
        language = "en",
        difficulty = QuestionDifficulty.EASY,
    )

    private val testSession = CurrentGameSession(
        sessionId = "test-session",
        questions = persistentListOf(testQuestion, testQuestion, testQuestion),
        currentQuestionIndex = 0,
        availableLifelines = persistentListOf(
            LifelineState(LifelineType.FIFTY_FIFTY),
            LifelineState(LifelineType.AUDIENCE_POLL),
            LifelineState(LifelineType.AI_ASSISTANT),
        ),
        moneyEarned = 0L,
        guaranteedAmount = 0L,
    )

    private val playingState = GameState(
        phase = GamePhase.Playing,
        session = testSession,
        timePerQuestion = 30_000L,
    )

    @Before
    fun setup() {
        sut = GameStateMachine()
    }

    // region StartGame

    @Test
    fun `StartGame resets state and emits load + analytics effects`() {
        val result = sut.reduce(GameState.initial, GameAction.StartGame)

        assertEquals(GamePhase.NotStarted, result.state.phase)
        assertTrue(result.sideEffects.contains(GameSideEffect.StopTimer))
        assertTrue(result.sideEffects.contains(GameSideEffect.ClearOverlays))
        assertEquals(GameAsyncOp.LoadGame, result.asyncOp)
    }

    // endregion

    // region GameLoaded

    @Test
    fun `GameLoaded transitions to Playing and starts timer`() {
        val action = GameAction.GameLoaded(session = testSession, timePerQuestion = 30_000L)
        val result = sut.reduce(GameState.initial, action)

        assertEquals(GamePhase.Playing, result.state.phase)
        assertEquals(testSession, result.state.session)
        assertEquals(30_000L, result.state.timePerQuestion)
        assertTrue(result.sideEffects.contains(GameSideEffect.StartTimer(30_000L)))
        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.QUESTION_OPENING)))
        assertNull(result.asyncOp)
    }

    // endregion

    // region SubmitAnswer

    @Test
    fun `SubmitAnswer when Playing transitions to Answered PENDING`() {
        val result = sut.reduce(playingState, GameAction.SubmitAnswer("4"))

        val phase = result.state.phase as GamePhase.Answered
        assertEquals("4", phase.selectedAnswer)
        assertEquals(AnswerRevealState.PENDING, phase.revealState)
        assertTrue(result.sideEffects.contains(GameSideEffect.PauseTimer))
        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.ANSWER_SELECTED)))
        assertTrue(result.sideEffects.contains(GameSideEffect.LogAnalytics(AnalyticsEvent.ANSWER_SUBMITTED)))
        assertEquals(GameAsyncOp.ProcessAnswer("4"), result.asyncOp)
    }

    @Test
    fun `SubmitAnswer when not Playing is no-op`() {
        val state = GameState.initial // NotStarted
        val result = sut.reduce(state, GameAction.SubmitAnswer("4"))

        assertEquals(state, result.state)
        assertTrue(result.sideEffects.isEmpty())
        assertNull(result.asyncOp)
    }

    // endregion

    // region TimeOut

    @Test
    fun `TimeOut when Playing transitions to Answered PENDING and emits StopTimer`() {
        val result = sut.reduce(playingState, GameAction.TimeOut)

        val phase = result.state.phase as GamePhase.Answered
        assertEquals(AnswerProcessor.TIMEOUT_ANSWER, phase.selectedAnswer)
        assertEquals(AnswerRevealState.PENDING, phase.revealState)
        assertTrue(result.sideEffects.contains(GameSideEffect.StopTimer))
        assertEquals(GameAsyncOp.ProcessAnswer(AnswerProcessor.TIMEOUT_ANSWER), result.asyncOp)
    }

    @Test
    fun `TimeOut when not Playing is no-op`() {
        val state = GameState.initial
        val result = sut.reduce(state, GameAction.TimeOut)

        assertEquals(state, result.state)
        assertTrue(result.sideEffects.isEmpty())
        assertNull(result.asyncOp)
    }

    // endregion

    // region AnswerRevealed

    @Test
    fun `AnswerRevealed correct updates session money and feedback`() {
        val answeredState = playingState.copy(
            phase = GamePhase.Answered("4", isCorrect = false, AnswerRevealState.PENDING)
        )
        val answerResult = AnswerProcessor.AnswerResult(
            isCorrect = true, isTimeout = false,
            newMoneyEarned = 100L, newGuaranteedAmount = 0L, isSafeHaven = false
        )

        val result = sut.reduce(answeredState, GameAction.AnswerRevealed(answerResult))

        val phase = result.state.phase as GamePhase.Answered
        assertTrue(phase.isCorrect)
        assertEquals(AnswerRevealState.REVEALED, phase.revealState)
        assertEquals(100L, result.state.session.moneyEarned)
        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.ANSWER_CORRECT)))
        assertEquals(GameAsyncOp.ShowExplanation(isCorrect = true, wrongAnswer = null), result.asyncOp)
    }

    @Test
    fun `AnswerRevealed wrong emits wrong and reveal feedback`() {
        val answeredState = playingState.copy(
            phase = GamePhase.Answered("3", isCorrect = false, AnswerRevealState.PENDING)
        )
        val answerResult = AnswerProcessor.AnswerResult(
            isCorrect = false, isTimeout = false,
            newMoneyEarned = 0L, newGuaranteedAmount = 0L, isSafeHaven = false
        )

        val result = sut.reduce(answeredState, GameAction.AnswerRevealed(answerResult))

        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.ANSWER_WRONG)))
        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.CORRECT_ANSWER_REVEAL)))
        assertEquals(GameAsyncOp.ShowExplanation(isCorrect = false, wrongAnswer = "3"), result.asyncOp)
    }

    @Test
    fun `AnswerRevealed correct with safe haven triggers milestone`() {
        val answeredState = playingState.copy(
            phase = GamePhase.Answered("4", isCorrect = false, AnswerRevealState.PENDING),
        )
        val answerResult = AnswerProcessor.AnswerResult(
            isCorrect = true, isTimeout = false,
            newMoneyEarned = 1000L, newGuaranteedAmount = 1000L, isSafeHaven = true
        )

        val result = sut.reduce(answeredState, GameAction.AnswerRevealed(answerResult))

        assertEquals(1000L, result.state.session.guaranteedAmount)
        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.MILESTONE_REACHED)))
    }

    // endregion

    // region DismissOverlay

    @Test
    fun `DismissOverlay on correct Explanation loads next question via asyncOp`() {
        val state = playingState.copy(
            phase = GamePhase.Answered("4", isCorrect = true, AnswerRevealState.REVEALED)
        )
        val overlay = GameUiOverlay.Explanation(isCorrect = true)

        val result = sut.reduce(state, GameAction.DismissOverlay(overlay))

        assertTrue(result.sideEffects.contains(GameSideEffect.DismissCurrentOverlay))
        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.QUESTION_OPENING_LEVEL_UP)))
        assertEquals(GameAsyncOp.LoadNextQuestion, result.asyncOp)
    }

    @Test
    fun `DismissOverlay on wrong Explanation transitions to GameOver`() {
        val state = playingState.copy(
            phase = GamePhase.Answered("3", isCorrect = false, AnswerRevealState.REVEALED),
            session = testSession.copy(guaranteedAmount = 500L),
        )
        val overlay = GameUiOverlay.Explanation(isCorrect = false, wrongAnswer = "3")

        val result = sut.reduce(state, GameAction.DismissOverlay(overlay))

        val phase = result.state.phase as GamePhase.GameOver
        assertEquals(500L, phase.finalAmount)
        assertTrue(result.sideEffects.contains(GameSideEffect.StopTimer))
        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.GAME_OVER)))
        assertNull(result.asyncOp)
    }

    @Test
    fun `DismissOverlay on non-Explanation dismisses and resumes timer`() {
        val overlay = GameUiOverlay.MoneyLadder

        val result = sut.reduce(playingState, GameAction.DismissOverlay(overlay))

        assertEquals(playingState, result.state)
        assertTrue(result.sideEffects.contains(GameSideEffect.DismissCurrentOverlay))
        assertTrue(result.sideEffects.contains(GameSideEffect.ResumeTimer))
    }

    @Test
    fun `DismissOverlay on None is no-op`() {
        val result = sut.reduce(playingState, GameAction.DismissOverlay(GameUiOverlay.None))
        assertTrue(result.sideEffects.isEmpty())
        assertNull(result.asyncOp)
    }

    // endregion

    // region NextQuestionLoaded

    @Test
    fun `NextQuestionLoaded with more questions transitions to Playing`() {
        val state = playingState.copy(
            phase = GamePhase.Answered("4", true, AnswerRevealState.REVEALED)
        )

        val result = sut.reduce(state, GameAction.NextQuestionLoaded)

        assertEquals(GamePhase.Playing, result.state.phase)
        assertEquals(1, result.state.session.currentQuestionIndex)
        assertTrue(result.sideEffects.contains(GameSideEffect.StartTimer(30_000L)))
    }

    @Test
    fun `NextQuestionLoaded on last question transitions to Victory`() {
        val state = playingState.copy(
            session = testSession.copy(currentQuestionIndex = 2, moneyEarned = 5000L),
        )

        val result = sut.reduce(state, GameAction.NextQuestionLoaded)

        val phase = result.state.phase as GamePhase.Victory
        assertEquals(5000L, phase.totalAmount)
        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.VICTORY)))
    }

    // endregion

    // region Lifelines

    @Test
    fun `UseFiftyFifty when Playing emits request and analytics`() {
        val result = sut.reduce(playingState, GameAction.UseFiftyFifty)

        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.LIFELINE_USED)))
        assertEquals(GameAsyncOp.RequestFiftyFifty, result.asyncOp)
        val analytics = result.sideEffects.filterIsInstance<GameSideEffect.LogAnalytics>().first()
        assertEquals("fifty_fifty", analytics.params[AnalyticsEvent.Param.LIFELINE_TYPE])
    }

    @Test
    fun `UseFiftyFifty when not Playing is no-op`() {
        val result = sut.reduce(GameState.initial, GameAction.UseFiftyFifty)
        assertTrue(result.sideEffects.isEmpty())
        assertNull(result.asyncOp)
    }

    @Test
    fun `UseAudiencePoll when Playing emits request`() {
        val result = sut.reduce(playingState, GameAction.UseAudiencePoll)

        assertEquals(GameAsyncOp.RequestAudiencePoll, result.asyncOp)
    }

    @Test
    fun `UseAIAssistant when Playing emits request`() {
        val result = sut.reduce(playingState, GameAction.UseAIAssistant)

        assertEquals(GameAsyncOp.RequestAIAssistant, result.asyncOp)
    }

    @Test
    fun `FiftyFiftyApplied updates session`() {
        val updatedSession = testSession.copy(moneyEarned = 999L)
        val result = sut.reduce(playingState, GameAction.FiftyFiftyApplied(updatedSession))

        assertEquals(updatedSession, result.state.session)
        assertTrue(result.sideEffects.isEmpty())
        assertNull(result.asyncOp)
    }

    @Test
    fun `AIAssistantResult with data enqueues overlay`() {
        val data = AIAssistantData("4", "It's 4", 90)
        val result = sut.reduce(playingState, GameAction.AIAssistantResult(data))

        val overlay = result.sideEffects.filterIsInstance<GameSideEffect.EnqueueOverlay>().first()
        assertTrue(overlay.overlay is GameUiOverlay.AIAssistantHint)
    }

    @Test
    fun `AIAssistantResult null dismisses overlay and resumes timer`() {
        val result = sut.reduce(playingState, GameAction.AIAssistantResult(null))

        assertTrue(result.sideEffects.contains(GameSideEffect.DismissCurrentOverlay))
        assertTrue(result.sideEffects.contains(GameSideEffect.ResumeTimer))
    }

    @Test
    fun `AudiencePollResult with data enqueues overlay`() {
        val results = mapOf("A" to 0.4f, "B" to 0.3f, "C" to 0.2f, "D" to 0.1f)
        val result = sut.reduce(playingState, GameAction.AudiencePollResult(results))

        val overlay = result.sideEffects.filterIsInstance<GameSideEffect.EnqueueOverlay>().first()
        assertTrue(overlay.overlay is GameUiOverlay.AudiencePollResults)
    }

    @Test
    fun `AudiencePollResult null is no-op`() {
        val result = sut.reduce(playingState, GameAction.AudiencePollResult(null))
        assertTrue(result.sideEffects.isEmpty())
    }

    // endregion

    // region Walk Away / Confirm

    @Test
    fun `ShowConfirmWalkAway when Playing with money enqueues overlay`() {
        val state = playingState.copy(
            session = testSession.copy(guaranteedAmount = 1000L, moneyEarned = 2000L)
        )
        val result = sut.reduce(state, GameAction.ShowConfirmWalkAway)

        assertTrue(result.sideEffects.any { it is GameSideEffect.EnqueueOverlay })
        assertTrue(result.sideEffects.contains(GameSideEffect.PauseTimer))
    }

    @Test
    fun `ShowConfirmWalkAway with no money is no-op`() {
        val result = sut.reduce(playingState, GameAction.ShowConfirmWalkAway)
        assertTrue(result.sideEffects.isEmpty())
    }

    @Test
    fun `ConfirmWalkAway transitions to Victory`() {
        val state = playingState.copy(
            session = testSession.copy(guaranteedAmount = 1000L, moneyEarned = 2000L)
        )
        val result = sut.reduce(state, GameAction.ConfirmWalkAway)

        val phase = result.state.phase as GamePhase.Victory
        assertEquals(2000L, phase.totalAmount)
        assertTrue(result.sideEffects.contains(GameSideEffect.StopTimer))
        assertTrue(result.sideEffects.contains(GameSideEffect.ClearOverlays))
        assertTrue(result.sideEffects.contains(GameSideEffect.PlayFeedback(FeedbackType.VICTORY)))
        assertTrue(result.sideEffects.any { it is GameSideEffect.RecordGameStats })
        assertNull(result.asyncOp)
    }

    // endregion

    // region ToggleMoneyLadder

    @Test
    fun `ToggleMoneyLadder show enqueues overlay and pauses timer`() {
        val result = sut.reduce(playingState, GameAction.ToggleMoneyLadder(show = true))

        assertTrue(result.sideEffects.contains(GameSideEffect.EnqueueOverlay(GameUiOverlay.MoneyLadder)))
        assertTrue(result.sideEffects.contains(GameSideEffect.PauseTimer))
    }

    @Test
    fun `ToggleMoneyLadder hide dismisses overlay and resumes timer`() {
        val result = sut.reduce(playingState, GameAction.ToggleMoneyLadder(show = false))

        assertTrue(result.sideEffects.contains(GameSideEffect.DismissCurrentOverlay))
        assertTrue(result.sideEffects.contains(GameSideEffect.ResumeTimer))
    }

    // endregion

    // region Navigation

    @Test
    fun `BackToMenu emits stop timer, record, analytics, navigate`() {
        val result = sut.reduce(playingState, GameAction.BackToMenu)

        assertTrue(result.sideEffects.contains(GameSideEffect.StopTimer))
        assertTrue(result.sideEffects.any { it is GameSideEffect.RecordGameStats })
        assertTrue(result.sideEffects.contains(GameSideEffect.NavigateToMenu))
        assertNull(result.asyncOp)
    }

    @Test
    fun `PlayAgain resets state and loads new game`() {
        val state = playingState.copy(phase = GamePhase.GameOver(0L))
        val result = sut.reduce(state, GameAction.PlayAgain)

        assertEquals(GamePhase.NotStarted, result.state.phase)
        assertTrue(result.sideEffects.contains(GameSideEffect.StopTimer))
        assertTrue(result.sideEffects.any { it is GameSideEffect.RecordGameStats })
        assertTrue(result.sideEffects.contains(GameSideEffect.ClearOverlays))
        assertEquals(GameAsyncOp.LoadGame, result.asyncOp)
    }

    @Test
    fun `ShareResult emits ShareText`() {
        val result = sut.reduce(playingState, GameAction.ShareResult("I won!"))

        assertEquals(listOf(GameSideEffect.ShareText("I won!")), result.sideEffects)
        assertNull(result.asyncOp)
    }

    // endregion
}
