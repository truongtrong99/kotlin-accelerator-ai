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
