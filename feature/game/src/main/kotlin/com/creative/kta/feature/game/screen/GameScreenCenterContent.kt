package com.creative.kta.feature.game.screen

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.ui.component.game.money.GameMoneyAmount
import com.creative.kta.ui.component.game.question.QuestionPanel
import dev.chrisbanes.haze.HazeState

@Composable
internal fun BoxScope.GameScreenCenterContent(
    uiState: GameScreenUiState,
    hazeState: HazeState,
    onMoneyAmountClick: () -> Unit,
    onAnswerClick: (String) -> Unit
) {
    Column(
        Modifier
            .align(Alignment.Center)
            .wrapContentHeight()
            .fillMaxWidth()
            .padding(horizontal = QzdsPrimitiveSpacing.Xs)
    ) {

        GameMoneyAmount(
            Modifier.fillMaxWidth().wrapContentHeight(),
            uiState = uiState.moneyAmountUiState,
            onClick = onMoneyAmountClick
        )

        QuestionPanel(
            Modifier.fillMaxWidth().wrapContentHeight(),
            uiState = uiState.questionPanelUiState
        )

        GameScreenAnswerOptions(
            answerOptions = uiState.answerOptions,
            currentQuestionIndex = uiState.questionPanelUiState.currentQuestionIndex,
            hazeState = hazeState,
            onAnswerClick = onAnswerClick
        )
    }
}
