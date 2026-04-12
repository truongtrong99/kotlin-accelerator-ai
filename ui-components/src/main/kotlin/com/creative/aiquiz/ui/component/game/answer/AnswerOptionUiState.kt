package com.creative.aiquiz.ui.component.game.answer

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.creative.aiquiz.theme.QzdsPrimitiveColors

@Immutable
data class AnswerOptionUiState(
    val answerLabel: String,
    val answerText: String,
    val state: AnswerState = AnswerState.IDLE,
    val percentile: Int? = null
)

fun AnswerState.toBackgroundColor(): Color = when (this) {
    AnswerState.IDLE -> QzdsPrimitiveColors.White.copy(alpha = 0.1f)
    AnswerState.SELECTED -> QzdsPrimitiveColors.Yellow400.copy(alpha = 0.5f)
    AnswerState.CORRECT -> QzdsPrimitiveColors.Green500.copy(alpha = 0.5f)
    AnswerState.INCORRECT -> QzdsPrimitiveColors.Red500.copy(alpha = 0.5f)
}

fun AnswerState.toBorderColor(): Color = when (this) {
    AnswerState.IDLE -> QzdsPrimitiveColors.White.copy(alpha = 0.7f)
    AnswerState.SELECTED -> QzdsPrimitiveColors.Yellow400
    AnswerState.CORRECT -> QzdsPrimitiveColors.Green700
    AnswerState.INCORRECT -> QzdsPrimitiveColors.Red700
}
