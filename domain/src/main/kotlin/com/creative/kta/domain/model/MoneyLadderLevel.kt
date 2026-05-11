package com.creative.kta.domain.model

import com.creative.kta.domain.model.question.QuestionDifficulty

data class MoneyLadderLevel(
    val level: Int,
    val amount: Long,
    val isSafeHaven: Boolean = false,
    val difficulty: QuestionDifficulty
) {
    init {
        require(level in 1..15) { "Level must be between 1 and 15" }
        require(amount >= 0) { "Amount cannot be negative" }
    }
}