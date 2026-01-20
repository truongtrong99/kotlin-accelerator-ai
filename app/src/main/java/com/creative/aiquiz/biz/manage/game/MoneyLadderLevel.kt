package com.creative.aiquiz.biz.manage.game

import com.creative.aiquiz.biz.repo.question.QuestionDifficulty

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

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
