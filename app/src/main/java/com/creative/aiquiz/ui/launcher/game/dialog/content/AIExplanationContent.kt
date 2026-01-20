package com.creative.aiquiz.ui.launcher.game.dialog.content

import androidx.compose.ui.graphics.Color

/**
 * Content for AI Explanation dialog (correct/wrong answer).
 * Shows question, correct answer, and detailed explanation.
 */
data class AIExplanationContent(
    val question: String,
    val correctAnswer: String,
    val explanation: String,
    val buttonText: String,
    val buttonColor: Color
) {
    companion object {
        val sample = AIExplanationContent(
            question = "What is the capital of France?",
            correctAnswer = "Paris",
            explanation = "Paris has been the capital of France since the 10th century.",
            buttonText = "UNDERSTAND",
            buttonColor = Color(0xFF9C27B0)
        )
    }
}
