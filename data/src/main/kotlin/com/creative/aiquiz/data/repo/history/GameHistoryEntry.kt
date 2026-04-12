package com.creative.aiquiz.data.repo.history

import androidx.compose.runtime.Stable
import kotlinx.serialization.Serializable

@Serializable
@Stable
data class GameHistoryEntry(
    val id: String,
    val moneyEarned: Long,
    val questionsCorrect: Int,
    val totalQuestions: Int,
    val isVictory: Boolean,
    val timestampMs: Long,
    val category: String = ""
)
