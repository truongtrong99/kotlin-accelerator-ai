package com.creative.aiquiz.ui.component.game.question

data class QuestionPanelUiState(
    val questionText: String,
    val currentQuestionIndex: Int,
    val totalQuestions: Int
) {
    companion object {
        val empty = QuestionPanelUiState(
            questionText = "",
            currentQuestionIndex = 0,
            totalQuestions = 15
        )
    }
}