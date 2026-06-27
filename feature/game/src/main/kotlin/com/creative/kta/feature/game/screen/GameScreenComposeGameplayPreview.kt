package com.creative.kta.feature.game.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.kta.core.R
import com.creative.kta.ui.component.game.answer.AnswerOptionUiState
import com.creative.kta.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.kta.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.kta.ui.component.game.lifeline.GameFeatureButtonUiState
import com.creative.kta.ui.component.game.money.GameMoneyAmountUiState
import com.creative.kta.ui.component.game.question.QuestionPanelUiState
import kotlinx.collections.immutable.persistentListOf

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
