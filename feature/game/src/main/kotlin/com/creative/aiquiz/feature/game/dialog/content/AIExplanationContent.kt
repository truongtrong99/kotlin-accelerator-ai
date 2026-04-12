package com.creative.aiquiz.feature.game.dialog.content

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.creative.aiquiz.theme.QzdsPrimitiveColors

@Immutable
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
            buttonColor = QzdsPrimitiveColors.Purple500
        )
    }
}
