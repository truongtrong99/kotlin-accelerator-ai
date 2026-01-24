package com.creative.aiquiz.feature.game.domain.manage

import com.creative.aiquiz.data.repo.question.QuestionDifficulty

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
