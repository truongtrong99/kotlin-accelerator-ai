package com.creative.aiquiz.ui.component.game.answer

import androidx.compose.ui.graphics.Color
import com.creative.aiquiz.theme.Green500
import com.creative.aiquiz.theme.Green700
import com.creative.aiquiz.theme.Red500
import com.creative.aiquiz.theme.Red700
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.Yellow400

data class AnswerOptionUiState(
    val answerLabel: String,
    val answerText: String,
    val state: AnswerState = AnswerState.IDLE,
    val percentile: Int? = null
)

fun AnswerState.toBackgroundColor(): Color = when (this) {
    AnswerState.IDLE -> White.copy(alpha = 0.1f)
    AnswerState.SELECTED -> Yellow400.copy(alpha = 0.5f)
    AnswerState.CORRECT -> Green500.copy(alpha = 0.5f)
    AnswerState.INCORRECT -> Red500.copy(alpha = 0.5f)
}

fun AnswerState.toBorderColor(): Color = when (this) {
    AnswerState.IDLE -> White.copy(alpha = 0.7f)
    AnswerState.SELECTED -> Yellow400
    AnswerState.CORRECT -> Green700
    AnswerState.INCORRECT -> Red700
}
