package com.creative.aiquiz.feature.game.domain.manage.handler

import com.creative.aiquiz.feature.game.domain.manage.FeedbackType
import com.creative.aiquiz.feature.game.domain.manage.GameFeedbackController
import com.creative.aiquiz.feature.game.domain.manage.GameSideEffect
import dev.drekt.core.SideEffectHandler

class FeedbackSideEffectHandler(
    private val feedbackController: GameFeedbackController,
) : SideEffectHandler<GameSideEffect> {

    private val feedbackActions: Map<FeedbackType, suspend () -> Unit> by lazy {
        mapOf(
            FeedbackType.QUESTION_OPENING to { feedbackController.onQuestionOpening(isLevelUp = false) },
            FeedbackType.QUESTION_OPENING_LEVEL_UP to { feedbackController.onQuestionOpening(isLevelUp = true) },
            FeedbackType.ANSWER_CORRECT to { feedbackController.onAnswerCorrect() },
            FeedbackType.ANSWER_WRONG to { feedbackController.onAnswerWrong() },
            FeedbackType.CORRECT_ANSWER_REVEAL to { feedbackController.onCorrectAnswerReveal() },
            FeedbackType.GAME_OVER to { feedbackController.onGameOver() },
            FeedbackType.VICTORY to { feedbackController.onVictory() },
            FeedbackType.MILESTONE_REACHED to { feedbackController.onMilestoneReached() },
            FeedbackType.BUTTON_CLICK to { feedbackController.onButtonClick() },
            FeedbackType.ANSWER_SELECTED to { feedbackController.onAnswerSelected() },
            FeedbackType.LIFELINE_USED to { feedbackController.onLifelineUsed() },
            FeedbackType.WALK_AWAY_CONFIRM to { feedbackController.onWalkAwayConfirm() },
        )
    }

    override suspend fun handle(effect: GameSideEffect) {
        if (effect !is GameSideEffect.PlayFeedback) return
        feedbackActions[effect.type]?.invoke()
    }
}
