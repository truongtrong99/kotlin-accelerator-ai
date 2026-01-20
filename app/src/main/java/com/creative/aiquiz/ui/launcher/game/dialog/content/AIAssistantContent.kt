package com.creative.aiquiz.ui.launcher.game.dialog.content

/**
 * Content for AI Assistant hint dialog.
 * Shows AI's selected answer, confidence level, and explanation.
 */
data class AIAssistantContent(
    val selectedAnswer: String,
    val confidencePercentage: Int,
    val explanation: String
) {
    companion object {
        val sample = AIAssistantContent(
            selectedAnswer = "B",
            confidencePercentage = 85,
            explanation = "Based on historical context, option B is most likely correct."
        )
    }
}
