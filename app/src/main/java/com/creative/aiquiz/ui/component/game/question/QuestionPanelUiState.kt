package com.creative.aiquiz.ui.component.game.question

/**
 * Created by dan on 9/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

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