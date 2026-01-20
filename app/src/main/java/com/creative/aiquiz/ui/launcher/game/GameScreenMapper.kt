package com.creative.aiquiz.ui.launcher.game

import com.creative.aiquiz.R
import com.creative.aiquiz.biz.manage.game.AnswerRevealState
import com.creative.aiquiz.biz.manage.game.CurrentGameSession
import com.creative.aiquiz.biz.manage.game.GamePhase
import com.creative.aiquiz.biz.manage.game.UIOverlay
import com.creative.aiquiz.biz.level.MoneyLadderConfig
import com.creative.aiquiz.biz.util.toMoneyDisplay
import com.creative.aiquiz.biz.repo.lifeline.LifelineType
import com.creative.aiquiz.biz.repo.message.TextContentRepository
import com.creative.aiquiz.ui.component.game.answer.AnswerOptionUiState
import com.creative.aiquiz.ui.component.game.answer.AnswerState
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonUiState
import com.creative.aiquiz.ui.component.game.money.GameMoneyAmountUiState
import com.creative.aiquiz.ui.component.game.question.QuestionPanelUiState
import com.creative.aiquiz.ui.launcher.game.dialog.GameDialog
import com.creative.aiquiz.ui.launcher.game.dialog.content.AIAssistantContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.AIExplanationContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.ConfirmExitGameContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.ConfirmWalkAwayContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.GameEndedContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.GameVictoryContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.MoneyLadderContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.MoneyLadderItemContent
import com.creative.aiquiz.ui.launcher.game.dialog.content.WatchAdContent
import com.creative.aiquiz.ui.theme.Blue400
import com.creative.aiquiz.ui.theme.Mint500
import com.creative.aiquiz.ui.theme.Purple500
import com.creative.aiquiz.ui.theme.Red500
import com.creative.aiquiz.ui.theme.Red700
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

suspend fun CurrentGameSession.toGameScreenUiState(
    textContentRepository: TextContentRepository,
    isLoading: Boolean = false
): GameScreenUiState {
    if (!isInitialized()) {
        return GameScreenUiState.empty
    }
    return GameScreenUiState(
        moneyAmountUiState = buildMoneyAmountUiState(),
        questionPanelUiState = buildQuestionPanelUiState(),
        answerOptions = buildAnswerOptions(),
        gameFeatureButtons = buildGameFeatureButtons(),
        dialog = buildGameDialog(textContentRepository),
        isLoading = isLoading
    )
}

/**
 * Builds the GameDialog sealed class from UIOverlay and GamePhase.
 * Single source of truth for dialog visibility and content.
 *
 * Priority: UIOverlay-first - overlays take precedence over GamePhase dialogs.
 */
private suspend fun CurrentGameSession.buildGameDialog(
    textContentRepository: TextContentRepository
): GameDialog {
    // UIOverlay takes precedence
    return when (val overlay = uiOverlay) {
        is UIOverlay.AIAssistantHint -> {
            GameDialog.AIAssistant(
                content = AIAssistantContent(
                    selectedAnswer = overlay.selectedAnswer,
                    confidencePercentage = overlay.confidence,
                    explanation = overlay.hint
                )
            )
        }

        is UIOverlay.Explanation -> {
            val explanation = if (overlay.isCorrect) {
                currentQuestion.explanation.explainForTrueAnswer
            } else {
                currentQuestion.explanation.explainForWrongAnswers[overlay.wrongAnswer]
                    ?: currentQuestion.explanation.aiHintMessage
            }
            GameDialog.AIExplanation(
                content = AIExplanationContent(
                    question = currentQuestion.question,
                    correctAnswer = currentQuestion.correctOption,
                    explanation = explanation,
                    buttonText = "UNDERSTAND",
                    buttonColor = Purple500
                )
            )
        }

        is UIOverlay.MoneyLadder -> {
            val currentLevel = currentQuestionIndex + 1
            GameDialog.MoneyLadder(
                content = MoneyLadderContent(
                    items = MoneyLadderConfig.DEFAULT_LADDER.map { level ->
                        MoneyLadderItemContent(
                            index = level.level,
                            amount = level.amount.toMoneyDisplay(),
                            isCurrent = (level.level == currentLevel),
                            isSpecial = level.isSafeHaven
                        )
                    }.reversed().toPersistentList()
                )
            )
        }

        is UIOverlay.ConfirmWalkAway -> {
            val content = textContentRepository.getConfirmWalkAwayContent()
            GameDialog.ConfirmWalkAway(
                content = ConfirmWalkAwayContent(
                    title = content.title,
                    message = content.message,
                    currentAmount = overlay.amount.toMoneyDisplay(),
                    slideToConfirmText = content.slideToConfirmText,
                    successText = content.successText,
                    continueButtonText = content.continueButtonText
                )
            )
        }

        is UIOverlay.ConfirmExitGame -> {
            val content = textContentRepository.getConfirmExitGameContent()
            GameDialog.ConfirmExitGame(
                content = ConfirmExitGameContent(
                    title = content.title,
                    message = content.message,
                    guaranteedAmount = overlay.guaranteedAmount.toMoneyDisplay(),
                    confirmButtonText = content.confirmButtonText,
                    cancelButtonText = content.cancelButtonText
                )
            )
        }

        is UIOverlay.WatchAdPrompt -> {
            val content = textContentRepository.getWatchAdContent()
            GameDialog.WatchAd(
                content = WatchAdContent(
                    title = content.title,
                    message = content.message,
                    buttonText = content.buttonText,
                    timeout = 10000L
                )
            )
        }

        is UIOverlay.AudiencePollResults -> {
            // Audience poll shows inline on answer buttons, not as dialog
            GameDialog.Hidden
        }

        UIOverlay.None -> {
            // Check game phase for end-game dialogs
            when (val phase = gamePhase) {
                is GamePhase.GameOver -> {
                    val content = textContentRepository.getGameEndedContent()
                    GameDialog.GameEnded(
                        content = GameEndedContent(
                            title = content.title,
                            subtitle = content.subtitle,
                            earnedAmount = phase.finalAmount.toMoneyDisplay(),
                            playAgainButtonText = content.playAgainButtonText,
                            backToMenuButtonText = content.backToMenuButtonText
                        )
                    )
                }

                is GamePhase.Victory -> {
                    GameDialog.GameVictory(
                        content = GameVictoryContent(
                            earnedAmount = phase.totalAmount.toMoneyDisplay(),
                            affirmationMessage = textContentRepository.getAffirmationMessage()
                        )
                    )
                }

                else -> GameDialog.Hidden
            }
        }
    }
}

private fun CurrentGameSession.buildAnswerOptions(): ImmutableList<AnswerOptionUiState> {
    val pollResults = (uiOverlay as? UIOverlay.AudiencePollResults)?.results
    return currentQuestion.options.mapIndexed { index, optionText ->
        AnswerOptionUiState(
            answerLabel = ('A' + index).toString(),
            answerText = optionText,
            state = mapAnswerState(
                optionText = optionText,
                correctAnswer = currentQuestion.correctOption,
                gamePhase = gamePhase,
            ),
            percentile = pollResults?.get(optionText)?.let { (it * 100).toInt() }
        )
    }.toImmutableList()
}

private fun CurrentGameSession.buildMoneyAmountUiState(): GameMoneyAmountUiState {
    return GameMoneyAmountUiState(
        amount = moneyEarned.toMoneyDisplay()
    )
}

private fun CurrentGameSession.buildQuestionPanelUiState(): QuestionPanelUiState {
    return QuestionPanelUiState(
        questionText = currentQuestion.question,
        currentQuestionIndex = currentQuestionIndex,
        totalQuestions = questions.size
    )
}

private fun CurrentGameSession.buildGameFeatureButtons(): ImmutableList<GameFeatureButtonUiState> {
    return mutableListOf(
        // 50:50
        GameFeatureButtonUiState(
            iconRes = R.drawable.ic_ff,
            gradientColors = if (canUseLifeline(LifelineType.FIFTY_FIFTY)) {
                persistentListOf(Mint500, Blue400)
            } else {
                persistentListOf(Mint500.copy(alpha = 0.3f), Blue400.copy(alpha = 0.3f))
            },
            isEnable = canUseLifeline(LifelineType.FIFTY_FIFTY),
            type = GameFeatureButtonType.LIFELINE_FIFTY_FIFTY
        ),
        // Audience Poll
        GameFeatureButtonUiState(
            iconRes = R.drawable.ic_audience,
            gradientColors = if (canUseLifeline(LifelineType.AUDIENCE_POLL)) {
                persistentListOf(Mint500, Blue400)
            } else {
                persistentListOf(Mint500.copy(alpha = 0.3f), Blue400.copy(alpha = 0.3f))
            },
            isEnable = canUseLifeline(LifelineType.AUDIENCE_POLL),
            type = GameFeatureButtonType.LIFELINE_AUDIENCE_POLL
        ),
        // AI Assistant
        GameFeatureButtonUiState(
            iconRes = R.drawable.ic_sparkle,
            gradientColors = if (canUseLifeline(LifelineType.AI_ASSISTANT)) {
                persistentListOf(Mint500, Blue400)
            } else {
                persistentListOf(Mint500.copy(alpha = 0.3f), Blue400.copy(alpha = 0.3f))
            },
            isEnable = canUseLifeline(LifelineType.AI_ASSISTANT),
            type = GameFeatureButtonType.LIFELINE_AI_ASSISTANT
        ),
    ).apply {
        // Walk Away button
        if (guaranteedAmount > 0) {
            val isPlaying = gamePhase is GamePhase.Playing
            add(
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_tropy_big,
                    gradientColors = if (isPlaying) {
                        persistentListOf(Red700, Red500)
                    } else {
                        persistentListOf(Red700.copy(alpha = 0.3f), Red500.copy(alpha = 0.3f))
                    },
                    isEnable = isPlaying,
                    type = GameFeatureButtonType.WALK_AWAY
                )
            )
        }
    }.toPersistentList()
}

private fun mapAnswerState(
    optionText: String,
    correctAnswer: String,
    gamePhase: GamePhase
): AnswerState {
    if (optionText.isEmpty()) {
        return AnswerState.IDLE
    }
    return when (gamePhase) {
        is GamePhase.Answered -> {
            val selectedAnswer = gamePhase.selectedAnswer
            when (gamePhase.revealState) {
                AnswerRevealState.PENDING -> {
                    if (selectedAnswer == optionText) {
                        AnswerState.SELECTED
                    } else {
                        AnswerState.IDLE
                    }
                }

                AnswerRevealState.REVEALED -> {
                    if (optionText == correctAnswer) {
                        AnswerState.CORRECT
                    } else {
                        if (optionText == selectedAnswer) {
                            AnswerState.INCORRECT
                        } else {
                            AnswerState.IDLE
                        }
                    }
                }
            }
        }

        else -> AnswerState.IDLE
    }
}
