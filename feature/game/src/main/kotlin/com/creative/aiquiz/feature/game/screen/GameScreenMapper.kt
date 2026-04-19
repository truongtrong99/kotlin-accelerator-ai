package com.creative.aiquiz.feature.game.screen

import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.game.domain.manage.AnswerRevealState
import com.creative.aiquiz.feature.game.domain.manage.CurrentGameSession
import com.creative.aiquiz.feature.game.domain.manage.GamePhase
import com.creative.aiquiz.feature.game.domain.manage.GameUiOverlay
import com.creative.aiquiz.data.model.LifelineType
import com.creative.aiquiz.core.util.toMoneyDisplay
import com.creative.aiquiz.data.repo.message.TextContentRepository
import com.creative.aiquiz.feature.game.popup.audience_help.AudienceHelpItemUiState
import com.creative.aiquiz.feature.game.popup.audience_help.AudienceHelpUiState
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
import com.creative.aiquiz.data.QuizGameConfig
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList

fun CurrentGameSession.toGameScreenUiState(
    gamePhase: GamePhase = GamePhase.NotStarted,
): GameScreenUiState {
    if (!isInitialized()) {
        return GameScreenUiState.empty
    }
    return GameScreenUiState(
        moneyAmountUiState = buildMoneyAmountUiState(),
        questionPanelUiState = buildQuestionPanelUiState(),
        answerOptions = buildAnswerOptions(gamePhase),
        gameFeatureButtons = buildGameFeatureButtons(gamePhase),
    )
}

suspend fun CurrentGameSession.buildGameDialog(
    textContentRepository: TextContentRepository,
    overlay: GameUiOverlay = GameUiOverlay.None
): GameDialog {
    return when (overlay) {
        is GameUiOverlay.AIAssistantHint -> {
            GameDialog.AIAssistant(
                content = AIAssistantContent(
                    selectedAnswer = overlay.selectedAnswer,
                    confidencePercentage = overlay.confidence,
                    explanation = overlay.hint,
                    isLoading = overlay.isLoading
                )
            )
        }

        is GameUiOverlay.Explanation -> {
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

        is GameUiOverlay.MoneyLadder -> {
            val currentLevel = currentQuestionIndex + 1
            GameDialog.MoneyLadder(
                content = MoneyLadderContent(
                    items = QuizGameConfig.MONEY_LADDER.map { level ->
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

        is GameUiOverlay.ConfirmWalkAway -> {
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

        is GameUiOverlay.ConfirmExitGame -> {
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

        is GameUiOverlay.AudiencePollResults -> {
            GameDialog.AudiencePoll(
                content = buildAudiencePollContent(overlay.results)
            )
        }

        is GameUiOverlay.GameEnded -> {
            val content = textContentRepository.getGameEndedContent()
            GameDialog.GameEnded(
                content = GameEndedContent(
                    title = content.title,
                    subtitle = content.subtitle,
                    earnedAmount = overlay.finalAmount.toMoneyDisplay(),
                    playAgainButtonText = content.playAgainButtonText,
                    backToMenuButtonText = content.backToMenuButtonText,
                )
            )
        }

        is GameUiOverlay.GameVictory -> {
            GameDialog.GameVictory(
                content = GameVictoryContent(
                    earnedAmount = overlay.totalAmount.toMoneyDisplay(),
                    affirmationMessage = textContentRepository.getAffirmationMessage()
                )
            )
        }

        GameUiOverlay.None -> GameDialog.Hidden
    }
}

private fun CurrentGameSession.buildAnswerOptions(
    gamePhase: GamePhase = GamePhase.NotStarted,
): ImmutableList<AnswerOptionUiState> {
    return currentQuestion.options.mapIndexed { index, optionText ->
        AnswerOptionUiState(
            answerLabel = ('A' + index).toString(),
            answerText = optionText,
            state = mapAnswerState(
                optionText = optionText,
                correctAnswer = currentQuestion.correctOption,
                gamePhase = gamePhase,
            ),
            percentile = audiencePollResults?.get(optionText)?.let { (it * 100).toInt() }
        )
    }.toImmutableList()
}

private fun CurrentGameSession.buildAudiencePollContent(
    results: Map<String, Float>
): AudienceHelpUiState {
    val items = currentQuestion.options.mapIndexed { index, optionText ->
        val progress = results[optionText] ?: 0f
        AudienceHelpItemUiState(
            option = ('A' + index).toString(),
            percentage = "${(progress * 100).toInt()}%",
            progress = progress
        )
    }.toImmutableList()
    return AudienceHelpUiState(listAudienceHelps = items)
}

private fun CurrentGameSession.buildMoneyAmountUiState(): GameMoneyAmountUiState {
    return GameMoneyAmountUiState(
        amount = moneyEarned.toMoneyDisplay(),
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
private val LIFELINE_GRADIENT_DISABLED =
    persistentListOf(QzdsPrimitiveColors.Mint500.copy(alpha = 0.3f), QzdsPrimitiveColors.Blue400.copy(alpha = 0.3f))
private val WALK_AWAY_GRADIENT_ENABLED = persistentListOf(QzdsPrimitiveColors.Red700, QzdsPrimitiveColors.Red500)
private val WALK_AWAY_GRADIENT_DISABLED =
    persistentListOf(QzdsPrimitiveColors.Red700.copy(alpha = 0.3f), QzdsPrimitiveColors.Red500.copy(alpha = 0.3f))

private fun lifelineGradient(enabled: Boolean) = if (enabled) LIFELINE_GRADIENT_ENABLED else LIFELINE_GRADIENT_DISABLED

private fun CurrentGameSession.buildGameFeatureButtons(
    gamePhase: GamePhase = GamePhase.NotStarted
): ImmutableList<GameFeatureButtonUiState> {
    val isPlaying = gamePhase is GamePhase.Playing
    val canFiftyFifty = availableLifelines.find { it.type == LifelineType.FIFTY_FIFTY }?.canBeUsed() == true && isPlaying
    val canAudiencePoll = availableLifelines.find { it.type == LifelineType.AUDIENCE_POLL }?.canBeUsed() == true && isPlaying
    val canAIAssistant = availableLifelines.find { it.type == LifelineType.AI_ASSISTANT }?.canBeUsed() == true && isPlaying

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
