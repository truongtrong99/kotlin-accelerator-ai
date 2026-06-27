package com.creative.kta.feature.game.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.creative.kta.core.R
import com.creative.kta.ui.component.game.answer.AnswerOptionUiState
import com.creative.kta.ui.component.game.answer.AnswerState
import com.creative.kta.ui.component.game.countdown.GameCountDownTimerUiState
import com.creative.kta.ui.component.game.lifeline.GameFeatureButtonType
import com.creative.kta.ui.component.game.lifeline.GameFeatureButtonUiState
import com.creative.kta.ui.component.game.money.GameMoneyAmountUiState
import com.creative.kta.ui.component.game.question.QuestionPanelUiState
import kotlinx.collections.immutable.persistentListOf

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
