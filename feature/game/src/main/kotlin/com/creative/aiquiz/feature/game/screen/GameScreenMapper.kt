package com.creative.aiquiz.feature.game.screen

import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.game.domain.manage.AnswerRevealState
import com.creative.aiquiz.feature.game.domain.manage.CurrentGameSession
import com.creative.aiquiz.feature.game.domain.manage.GamePhase
import com.creative.aiquiz.feature.game.domain.manage.UIOverlay
import com.creative.aiquiz.feature.game.domain.level.MoneyLadderConfig
import com.creative.aiquiz.feature.game.domain.lifeline.LifelineType
import com.creative.aiquiz.core.util.toMoneyDisplay
import com.creative.aiquiz.data.repo.message.TextContentRepository
import com.creative.aiquiz.ui.component.game.answer.AnswerOptionUiState
import com.creative.aiquiz.ui.component.game.answer.AnswerState
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonUiState
import com.creative.aiquiz.ui.component.game.money.GameMoneyAmountUiState
import com.creative.aiquiz.ui.component.game.question.QuestionPanelUiState
import com.creative.aiquiz.feature.game.dialog.GameDialog
import com.creative.aiquiz.feature.game.dialog.content.AIAssistantContent
import com.creative.aiquiz.feature.game.dialog.content.AIExplanationContent
import com.creative.aiquiz.feature.game.dialog.content.ConfirmExitGameContent
import com.creative.aiquiz.feature.game.dialog.content.ConfirmWalkAwayContent
import com.creative.aiquiz.feature.game.dialog.content.GameEndedContent
import com.creative.aiquiz.feature.game.dialog.content.GameVictoryContent
import com.creative.aiquiz.feature.game.dialog.content.MoneyLadderContent
import com.creative.aiquiz.feature.game.dialog.content.MoneyLadderItemContent
import com.creative.aiquiz.feature.game.dialog.content.WatchAdContent
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList

suspend fun CurrentGameSession.toGameScreenUiState(
    textContentRepository: TextContentRepository,
    isLoading: Boolean = false,
    isPremium: Boolean = false
): GameScreenUiState {
    if (!isInitialized()) {
        return GameScreenUiState.empty
    }
    return GameScreenUiState(
        moneyAmountUiState = buildMoneyAmountUiState(),
        questionPanelUiState = buildQuestionPanelUiState(),
        answerOptions = buildAnswerOptions(),
        gameFeatureButtons = buildGameFeatureButtons(),
        dialog = buildGameDialog(textContentRepository, isPremium),
        isLoading = isLoading,
        isDailyChallenge = isDailyChallenge
    )
}

private suspend fun CurrentGameSession.buildGameDialog(
    textContentRepository: TextContentRepository,
    isPremium: Boolean = false
): GameDialog {
    // UIOverlay takes precedence
    return when (val overlay = uiOverlay) {
        is UIOverlay.AIAssistantHint -> {
            GameDialog.AIAssistant(
                content = AIAssistantContent(
                    selectedAnswer = overlay.selectedAnswer,
                    confidencePercentage = overlay.confidence,
                    explanation = overlay.hint,
                    isLoading = overlay.isLoading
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
                    buttonColor = QzdsPrimitiveColors.Purple500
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
                            backToMenuButtonText = content.backToMenuButtonText,
                            showUpsell = !isPremium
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
        amount = moneyEarned.toMoneyDisplay(),
        guaranteedAmount = if (guaranteedAmount > 0) guaranteedAmount.toMoneyDisplay() else null
    )
}

private fun CurrentGameSession.buildQuestionPanelUiState(): QuestionPanelUiState {
    return QuestionPanelUiState(
        questionText = currentQuestion.question,
        currentQuestionIndex = currentQuestionIndex,
        totalQuestions = questions.size,
        category = currentQuestion.category,
        difficulty = currentQuestion.difficulty.value.replaceFirstChar { it.uppercase() }
    )
}

private val LIFELINE_GRADIENT_ENABLED = persistentListOf(QzdsPrimitiveColors.Mint500, QzdsPrimitiveColors.Blue400)
private val LIFELINE_GRADIENT_DISABLED = persistentListOf(QzdsPrimitiveColors.Mint500.copy(alpha = 0.3f), QzdsPrimitiveColors.Blue400.copy(alpha = 0.3f))
private val WALK_AWAY_GRADIENT_ENABLED = persistentListOf(QzdsPrimitiveColors.Red700, QzdsPrimitiveColors.Red500)
private val WALK_AWAY_GRADIENT_DISABLED = persistentListOf(QzdsPrimitiveColors.Red700.copy(alpha = 0.3f), QzdsPrimitiveColors.Red500.copy(alpha = 0.3f))

private fun lifelineGradient(enabled: Boolean) = if (enabled) LIFELINE_GRADIENT_ENABLED else LIFELINE_GRADIENT_DISABLED

private fun CurrentGameSession.buildGameFeatureButtons(): ImmutableList<GameFeatureButtonUiState> {
    val canFiftyFifty = canUseLifeline(LifelineType.FIFTY_FIFTY)
    val canAudiencePoll = canUseLifeline(LifelineType.AUDIENCE_POLL)
    val canAIAssistant = canUseLifeline(LifelineType.AI_ASSISTANT)

    return mutableListOf(
        GameFeatureButtonUiState(
            iconRes = R.drawable.ic_ff,
            gradientColors = lifelineGradient(canFiftyFifty),
            isEnable = canFiftyFifty,
            type = GameFeatureButtonType.LIFELINE_FIFTY_FIFTY
        ),
        GameFeatureButtonUiState(
            iconRes = R.drawable.ic_audience,
            gradientColors = lifelineGradient(canAudiencePoll),
            isEnable = canAudiencePoll,
            type = GameFeatureButtonType.LIFELINE_AUDIENCE_POLL
        ),
        GameFeatureButtonUiState(
            iconRes = R.drawable.ic_sparkle,
            gradientColors = lifelineGradient(canAIAssistant),
            isEnable = canAIAssistant,
            type = GameFeatureButtonType.LIFELINE_AI_ASSISTANT
        ),
    ).apply {
        if (guaranteedAmount > 0) {
            val isPlaying = gamePhase is GamePhase.Playing
            add(
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_tropy_big,
                    gradientColors = if (isPlaying) WALK_AWAY_GRADIENT_ENABLED else WALK_AWAY_GRADIENT_DISABLED,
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
