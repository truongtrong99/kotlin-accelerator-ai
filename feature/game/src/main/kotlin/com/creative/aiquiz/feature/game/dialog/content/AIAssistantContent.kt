package com.creative.aiquiz.feature.game.dialog.content

import androidx.compose.runtime.Immutable

@Immutable
data class AIAssistantContent(
    val selectedAnswer: String,
    val confidencePercentage: Int,
    val explanation: String,
    val isLoading: Boolean = false
) {
    companion object {
        val sample = AIAssistantContent(
            selectedAnswer = "B",
            confidencePercentage = 85,
            explanation = "Based on historical context, option B is most likely correct."
        )

        fun loading() = AIAssistantContent(
            selectedAnswer = "",
            confidencePercentage = 0,
            explanation = "",
            isLoading = true
        )
    }
}
