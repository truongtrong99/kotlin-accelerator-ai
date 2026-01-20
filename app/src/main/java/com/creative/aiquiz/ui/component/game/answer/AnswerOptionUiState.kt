package com.creative.aiquiz.ui.component.game.answer

import androidx.compose.ui.graphics.Color
import com.creative.aiquiz.ui.theme.Green500
import com.creative.aiquiz.ui.theme.Green700
import com.creative.aiquiz.ui.theme.Red500
import com.creative.aiquiz.ui.theme.Red700
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.Yellow400

/**
 * Created by dan on 9/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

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
