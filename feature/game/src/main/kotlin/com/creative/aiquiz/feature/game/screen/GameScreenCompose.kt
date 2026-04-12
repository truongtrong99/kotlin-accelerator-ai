package com.creative.aiquiz.feature.game.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeGesturesPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsTheme
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.game.R as GameR
import com.creative.aiquiz.ui.component.game.answer.AnswerOptionUiState
import com.creative.aiquiz.ui.component.game.answer.AnswerState
import com.creative.aiquiz.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.aiquiz.ui.component.game.money.GameMoneyAmountUiState
import com.creative.aiquiz.ui.component.game.question.QuestionPanelUiState
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonUiState
import com.creative.aiquiz.ui.component.button.QzdsActionButton
import com.creative.aiquiz.ui.component.game.answer.AnswerOption
import com.creative.aiquiz.ui.component.game.countdown.GameCountDownTimer
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButton
import com.creative.aiquiz.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.aiquiz.ui.component.game.money.GameMoneyAmount
import com.creative.aiquiz.ui.component.game.question.QuestionPanel
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay

@Composable
fun GameScreenCompose(
    modifier: Modifier = Modifier,
    uiState: GameScreenUiState,
    timerUiState: GameCountDownTimerUiState? = null,
    onMoneyAmountClick: () -> Unit = {},
    onAnswerClick: (String) -> Unit = {},
    onGameFeatureClick: (GameFeatureButtonType) -> Unit = {}
) {
    Box(modifier) {
        val hazeState = rememberHazeState()
        UniversalBackground(
            Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
        )
        Column(
            Modifier
                .align(Alignment.Center)
                .wrapContentHeight()
                .fillMaxWidth()
                .padding(horizontal = QzdsPrimitiveSpacing.Xs)
        ) {
            AnimatedVisibility(
                visible = uiState.isDailyChallenge,
                enter = fadeIn(tween(QzdsPrimitiveMotion.MEDIUM)),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = QzdsPrimitiveSpacing.Xs),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(GameR.string.daily_challenge_indicator),
                        style = QzdsTheme.typography.caption1,
                        color = QzdsPrimitiveColors.Yellow300,
                        modifier = Modifier
                            .background(
                                QzdsPrimitiveColors.Yellow600.copy(alpha = 0.2f),
                                RoundedCornerShape(QzdsPrimitiveSpacing.Sm)
                            )
                            .padding(
                                horizontal = QzdsPrimitiveSpacing.Sm,
                                vertical = QzdsPrimitiveSpacing.Xxs
                            )
                    )
                }
            }

            GameMoneyAmount(
                Modifier.fillMaxWidth().wrapContentHeight(),
                uiState = uiState.moneyAmountUiState,
                onClick = onMoneyAmountClick
            )

            QuestionPanel(
                Modifier.fillMaxWidth().wrapContentHeight(),
                uiState = uiState.questionPanelUiState
            )

            uiState.answerOptions.forEachIndexed { index, answerOptionUiState ->
                key(answerOptionUiState.answerLabel) {
                    val animationProgress = remember(uiState.questionPanelUiState.currentQuestionIndex) {
                        Animatable(0f)
                    }
                    LaunchedEffect(uiState.questionPanelUiState.currentQuestionIndex) {
                        animationProgress.snapTo(0f)
                        delay(index * QzdsPrimitiveMotion.SHORT.toLong())
                        animationProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(QzdsPrimitiveMotion.LONG, easing = QzdsPrimitiveMotion.EaseAccelerate)
                        )
                    }
                    AnswerOption(
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .padding(vertical = QzdsPrimitiveSpacing.Xs)
                            .graphicsLayer {
                                alpha = animationProgress.value
                                translationX = (1f - animationProgress.value) * size.width * 0.25f
                            },
                        uiState = answerOptionUiState,
                        hazeState = hazeState
                    ) {
                        onAnswerClick(answerOptionUiState.answerText)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.wrapContentWidth().wrapContentHeight()
                .align(Alignment.BottomCenter).safeGesturesPadding()
                .animateContentSize(alignment = Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
        ) {
            uiState.gameFeatureButtons.forEach { buttonState ->
                key(buttonState.type) {
                    val description = buttonState.type.toContentDescription()
                    GameFeatureButton(
                        modifier = Modifier.size(QzdsPrimitiveIconSize.Xxl),
                        uiState = buttonState.copy(contentDescription = description),
                        onClick = { onGameFeatureClick(buttonState.type) }
                    )
                }
            }
        }

        Column(
            Modifier.align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = QzdsPrimitiveSpacing.Md)
        ) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Box(Modifier.fillMaxWidth()) {
                QzdsActionButton(
                    modifier = Modifier.size(QzdsPrimitiveIconSize.Xl).align(Alignment.CenterStart),
                    iconRes = R.drawable.ic_back,
                    contentDescription = stringResource(GameR.string.exit_game)
                ) {
                    onGameFeatureClick(GameFeatureButtonType.EXIT_GAME)
                }
                GameCountDownTimer(
                    modifier = Modifier.align(Alignment.Center),
                    uiState = timerUiState,
                    hazeState = hazeState
                )
            }
        }
    }
}

@Composable
private fun GameFeatureButtonType.toContentDescription(): String = when (this) {
    GameFeatureButtonType.LIFELINE_FIFTY_FIFTY -> stringResource(GameR.string.fifty_fifty)
    GameFeatureButtonType.LIFELINE_AUDIENCE_POLL -> stringResource(GameR.string.audience_help)
    GameFeatureButtonType.LIFELINE_AI_ASSISTANT -> stringResource(GameR.string.ai_assistant)
    GameFeatureButtonType.WALK_AWAY -> stringResource(GameR.string.walk_away)
    GameFeatureButtonType.EXIT_GAME -> stringResource(GameR.string.exit_game)
}

@Preview(showBackground = true)
@Composable
private fun GameScreenComposePreview() {
    GameScreenCompose(
        modifier = Modifier.fillMaxSize(),
        uiState = GameScreenUiState.empty
    )
}

@Preview(showBackground = true, name = "Active Game")
@Composable
private fun GameScreenComposeActivePreview() {
    GameScreenCompose(
        modifier = Modifier.fillMaxSize(),
        uiState = GameScreenUiState.empty.copy(
            moneyAmountUiState = GameMoneyAmountUiState(amount = "$1,000"),
            questionPanelUiState = QuestionPanelUiState(
                questionText = "Ai là người sáng lập Microsoft?",
                currentQuestionIndex = 4,
                totalQuestions = 15
            ),
            answerOptions = persistentListOf(
                AnswerOptionUiState(answerLabel = "A", answerText = "Steve Jobs"),
                AnswerOptionUiState(answerLabel = "B", answerText = "Bill Gates"),
                AnswerOptionUiState(answerLabel = "C", answerText = "Mark Zuckerberg"),
                AnswerOptionUiState(answerLabel = "D", answerText = "Jeff Bezos")
            ),
            gameFeatureButtons = persistentListOf(
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_ff,
                    type = GameFeatureButtonType.LIFELINE_FIFTY_FIFTY,
                    isEnable = true
                ),
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_audience,
                    type = GameFeatureButtonType.LIFELINE_AUDIENCE_POLL,
                    isEnable = true
                ),
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_sparkle,
                    type = GameFeatureButtonType.LIFELINE_AI_ASSISTANT,
                    isEnable = true
                )
            )
        ),
        timerUiState = GameCountDownTimerUiState(
            totalTime = 30000L,
            remainingTime = 25000L
        )
    )
}

@Preview(showBackground = true, name = "Answer Selected")
@Composable
private fun GameScreenComposeSelectedAnswerPreview() {
    GameScreenCompose(
        modifier = Modifier.fillMaxSize(),
        uiState = GameScreenUiState.empty.copy(
            moneyAmountUiState = GameMoneyAmountUiState(amount = "$32,000"),
            questionPanelUiState = QuestionPanelUiState(
                questionText = "Thủ đô của Nhật Bản là gì?",
                currentQuestionIndex = 7,
                totalQuestions = 15
            ),
            answerOptions = persistentListOf(
                AnswerOptionUiState(answerLabel = "A", answerText = "Osaka"),
                AnswerOptionUiState(
                    answerLabel = "B",
                    answerText = "Tokyo",
                    state = AnswerState.SELECTED
                ),
                AnswerOptionUiState(answerLabel = "C", answerText = "Kyoto"),
                AnswerOptionUiState(answerLabel = "D", answerText = "Hokkaido")
            ),
            gameFeatureButtons = persistentListOf(
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_ff,
                    type = GameFeatureButtonType.LIFELINE_FIFTY_FIFTY,
                    isEnable = false
                ),
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_audience,
                    type = GameFeatureButtonType.LIFELINE_AUDIENCE_POLL,
                    isEnable = true
                )
            )
        ),
        timerUiState = GameCountDownTimerUiState(
            totalTime = 30000L,
            remainingTime = 10000L
        )
    )
}

@Preview(showBackground = true, name = "Correct Answer Revealed")
@Composable
private fun GameScreenComposeCorrectAnswerPreview() {
    GameScreenCompose(
        modifier = Modifier.fillMaxSize(),
        uiState = GameScreenUiState.empty.copy(
            moneyAmountUiState = GameMoneyAmountUiState(amount = "$64,000"),
            questionPanelUiState = QuestionPanelUiState(
                questionText = "Nguyên tố hóa học nào có ký hiệu Au?",
                currentQuestionIndex = 9,
                totalQuestions = 15
            ),
            answerOptions = persistentListOf(
                AnswerOptionUiState(answerLabel = "A", answerText = "Bạc"),
                AnswerOptionUiState(
                    answerLabel = "B",
                    answerText = "Vàng",
                    state = AnswerState.CORRECT
                ),
                AnswerOptionUiState(answerLabel = "C", answerText = "Đồng"),
                AnswerOptionUiState(answerLabel = "D", answerText = "Sắt")
            ),
            gameFeatureButtons = persistentListOf()
        ),
        timerUiState = null
    )
}

@Preview(showBackground = true, name = "Incorrect Answer Revealed")
@Composable
private fun GameScreenComposeIncorrectAnswerPreview() {
    GameScreenCompose(
        modifier = Modifier.fillMaxSize(),
        uiState = GameScreenUiState.empty.copy(
            moneyAmountUiState = GameMoneyAmountUiState(amount = "$125,000"),
            questionPanelUiState = QuestionPanelUiState(
                questionText = "Sông dài nhất thế giới là sông nào?",
                currentQuestionIndex = 11,
                totalQuestions = 15
            ),
            answerOptions = persistentListOf(
                AnswerOptionUiState(
                    answerLabel = "A",
                    answerText = "Amazon",
                    state = AnswerState.INCORRECT
                ),
                AnswerOptionUiState(
                    answerLabel = "B",
                    answerText = "Nile",
                    state = AnswerState.CORRECT
                ),
                AnswerOptionUiState(answerLabel = "C", answerText = "Yangtze"),
                AnswerOptionUiState(answerLabel = "D", answerText = "Mississippi")
            ),
            gameFeatureButtons = persistentListOf()
        ),
        timerUiState = null
    )
}

@Preview(showBackground = true, name = "50:50 Lifeline Used")
@Composable
private fun GameScreenComposeFiftyFiftyPreview() {
    GameScreenCompose(
        modifier = Modifier.fillMaxSize(),
        uiState = GameScreenUiState.empty.copy(
            moneyAmountUiState = GameMoneyAmountUiState(amount = "$16,000"),
            questionPanelUiState = QuestionPanelUiState(
                questionText = "Loại vitamin nào được gọi là \"vitamin mặt trời\"?",
                currentQuestionIndex = 6,
                totalQuestions = 15
            ),
            answerOptions = persistentListOf(
                AnswerOptionUiState(answerLabel = "A", answerText = ""),
                AnswerOptionUiState(answerLabel = "B", answerText = "Vitamin D"),
                AnswerOptionUiState(answerLabel = "C", answerText = ""),
                AnswerOptionUiState(answerLabel = "D", answerText = "Vitamin B12")
            ),
            gameFeatureButtons = persistentListOf(
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_ff,
                    type = GameFeatureButtonType.LIFELINE_FIFTY_FIFTY,
                    isEnable = false
                ),
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_audience,
                    type = GameFeatureButtonType.LIFELINE_AUDIENCE_POLL,
                    isEnable = true
                ),
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_sparkle,
                    type = GameFeatureButtonType.LIFELINE_AI_ASSISTANT,
                    isEnable = true
                )
            )
        ),
        timerUiState = GameCountDownTimerUiState(
            totalTime = 30000L,
            remainingTime = 18000L
        )
    )
}

@Preview(showBackground = true, name = "Audience Poll Results")
@Composable
private fun GameScreenComposeAudiencePollPreview() {
    GameScreenCompose(
        modifier = Modifier.fillMaxSize(),
        uiState = GameScreenUiState.empty.copy(
            moneyAmountUiState = GameMoneyAmountUiState(amount = "$500,000"),
            questionPanelUiState = QuestionPanelUiState(
                questionText = "Năm nào Việt Nam giành độc lập?",
                currentQuestionIndex = 13,
                totalQuestions = 15
            ),
            answerOptions = persistentListOf(
                AnswerOptionUiState(
                    answerLabel = "A",
                    answerText = "1945",
                    percentile = 68
                ),
                AnswerOptionUiState(
                    answerLabel = "B",
                    answerText = "1954",
                    percentile = 22
                ),
                AnswerOptionUiState(
                    answerLabel = "C",
                    answerText = "1975",
                    percentile = 7
                ),
                AnswerOptionUiState(
                    answerLabel = "D",
                    answerText = "1930",
                    percentile = 3
                )
            ),
            gameFeatureButtons = persistentListOf(
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_audience,
                    type = GameFeatureButtonType.LIFELINE_AUDIENCE_POLL,
                    isEnable = false
                )
            )
        ),
        timerUiState = GameCountDownTimerUiState(
            totalTime = 30000L,
            remainingTime = 20000L
        )
    )
}

@Preview(showBackground = true, name = "Million Dollar Question")
@Composable
private fun GameScreenComposeMillionPreview() {
    GameScreenCompose(
        modifier = Modifier.fillMaxSize(),
        uiState = GameScreenUiState.empty.copy(
            moneyAmountUiState = GameMoneyAmountUiState(amount = "$1,000,000"),
            questionPanelUiState = QuestionPanelUiState(
                questionText = "Hành tinh nào trong hệ mặt trời có nhiều vệ tinh tự nhiên nhất?",
                currentQuestionIndex = 14,
                totalQuestions = 15
            ),
            answerOptions = persistentListOf(
                AnswerOptionUiState(answerLabel = "A", answerText = "Jupiter"),
                AnswerOptionUiState(answerLabel = "B", answerText = "Saturn"),
                AnswerOptionUiState(answerLabel = "C", answerText = "Uranus"),
                AnswerOptionUiState(answerLabel = "D", answerText = "Neptune")
            ),
            gameFeatureButtons = persistentListOf()
        ),
        timerUiState = GameCountDownTimerUiState(
            totalTime = 60000L,
            remainingTime = 45000L
        )
    )
}

@Preview(showBackground = true, name = "Timer Critical")
@Composable
private fun GameScreenComposeTimerCriticalPreview() {
    GameScreenCompose(
        modifier = Modifier.fillMaxSize(),
        uiState = GameScreenUiState.empty.copy(
            moneyAmountUiState = GameMoneyAmountUiState(amount = "$8,000"),
            questionPanelUiState = QuestionPanelUiState(
                questionText = "Đơn vị tiền tệ của Nhật Bản là gì?",
                currentQuestionIndex = 5,
                totalQuestions = 15
            ),
            answerOptions = persistentListOf(
                AnswerOptionUiState(answerLabel = "A", answerText = "Won"),
                AnswerOptionUiState(answerLabel = "B", answerText = "Yuan"),
                AnswerOptionUiState(answerLabel = "C", answerText = "Yen"),
                AnswerOptionUiState(answerLabel = "D", answerText = "Baht")
            ),
            gameFeatureButtons = persistentListOf(
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_ff,
                    type = GameFeatureButtonType.LIFELINE_FIFTY_FIFTY,
                    isEnable = true
                ),
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_audience,
                    type = GameFeatureButtonType.LIFELINE_AUDIENCE_POLL,
                    isEnable = true
                ),
                GameFeatureButtonUiState(
                    iconRes = R.drawable.ic_sparkle,
                    type = GameFeatureButtonType.LIFELINE_AI_ASSISTANT,
                    isEnable = true
                )
            )
        ),
        timerUiState = GameCountDownTimerUiState(
            totalTime = 30000L,
            remainingTime = 5000L
        )
    )
}
