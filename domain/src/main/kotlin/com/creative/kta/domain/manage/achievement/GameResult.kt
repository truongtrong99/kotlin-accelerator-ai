package com.creative.kta.domain.manage.achievement

data class GameResult(
    val moneyEarned: Long,
    val questionsCorrect: Int,
    val totalQuestions: Int,
    val isVictory: Boolean,
    val durationMs: Long,
    val category: String,
    val isDailyChallenge: Boolean,
)
