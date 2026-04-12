package com.creative.aiquiz.ui.component.game.question

import androidx.compose.runtime.Immutable

@Immutable
data class QuestionPanelUiState(
    val questionText: String,
    val currentQuestionIndex: Int,
    val totalQuestions: Int,
    val category: String = "",
    val difficulty: String = ""
) {
    companion object {
        val empty = QuestionPanelUiState(
            questionText = "",
            currentQuestionIndex = 0,
            totalQuestions = 15,
            category = "",
            difficulty = ""
        )
    }
}