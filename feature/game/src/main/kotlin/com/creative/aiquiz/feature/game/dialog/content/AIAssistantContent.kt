package com.creative.aiquiz.feature.game.dialog.content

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
