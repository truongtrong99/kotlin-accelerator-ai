package com.creative.aiquiz.biz.level

import com.creative.aiquiz.biz.manage.game.MoneyLadderLevel
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty

object MoneyLadderConfig {
    val DEFAULT_LADDER = listOf(
        // Tier 1: Easy - build confidence
        MoneyLadderLevel(1, 1_000L, false, QuestionDifficulty.EASY),
        MoneyLadderLevel(2, 2_000L, false, QuestionDifficulty.EASY),
        MoneyLadderLevel(3, 5_000L, false, QuestionDifficulty.EASY),
        MoneyLadderLevel(4, 10_000L, false, QuestionDifficulty.EASY),
        MoneyLadderLevel(5, 20_000L, true, QuestionDifficulty.EASY),     // Safe Haven 1

        // Tier 2: Medium - stakes rise
        MoneyLadderLevel(6, 40_000L, false, QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(7, 80_000L, false, QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(8, 150_000L, false, QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(9, 250_000L, false, QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(10, 400_000L, true, QuestionDifficulty.MEDIUM), // Safe Haven 2

        // Tier 3: Hard - big rewards
        MoneyLadderLevel(11, 500_000L, false, QuestionDifficulty.HARD),
        MoneyLadderLevel(12, 600_000L, false, QuestionDifficulty.HARD),
        MoneyLadderLevel(13, 750_000L, false, QuestionDifficulty.HARD),
        MoneyLadderLevel(14, 900_000L, false, QuestionDifficulty.HARD),
        MoneyLadderLevel(15, 1_000_000L, true, QuestionDifficulty.HARD)  // Final Victory - 1 Triệu!
    )
}