package com.creative.aiquiz.feature.game.domain.manage.handler

import com.creative.aiquiz.feature.game.domain.manage.FeedbackType
import com.creative.aiquiz.feature.game.domain.manage.GameSideEffect
import com.creative.aiquiz.feature.game.domain.manage.GameFeedbackController
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class FeedbackSideEffectHandlerTest {

    private val feedbackController: GameFeedbackController = mockk(relaxed = true)
    private lateinit var sut: FeedbackSideEffectHandler

    @Before
    fun setup() {
        sut = FeedbackSideEffectHandler(feedbackController)
    }

    @Test
    fun `ANSWER_CORRECT calls onAnswerCorrect`() = runTest {
        sut.handle(GameSideEffect.PlayFeedback(FeedbackType.ANSWER_CORRECT))
        coVerify { feedbackController.onAnswerCorrect() }
    }

    @Test
    fun `ANSWER_WRONG calls onAnswerWrong`() = runTest {
        sut.handle(GameSideEffect.PlayFeedback(FeedbackType.ANSWER_WRONG))
        coVerify { feedbackController.onAnswerWrong() }
    }

    @Test
    fun `QUESTION_OPENING calls onQuestionOpening with isLevelUp false`() = runTest {
        sut.handle(GameSideEffect.PlayFeedback(FeedbackType.QUESTION_OPENING))
        coVerify { feedbackController.onQuestionOpening(isLevelUp = false) }
    }

    @Test
    fun `QUESTION_OPENING_LEVEL_UP calls onQuestionOpening with isLevelUp true`() = runTest {
        sut.handle(GameSideEffect.PlayFeedback(FeedbackType.QUESTION_OPENING_LEVEL_UP))
        coVerify { feedbackController.onQuestionOpening(isLevelUp = true) }
    }

    @Test
    fun `VICTORY calls onVictory`() = runTest {
        sut.handle(GameSideEffect.PlayFeedback(FeedbackType.VICTORY))
        coVerify { feedbackController.onVictory() }
    }

    @Test
    fun `ignores non-feedback effects`() = runTest {
        sut.handle(GameSideEffect.StopTimer)
        coVerify(exactly = 0) { feedbackController.onAnswerCorrect() }
    }
}
