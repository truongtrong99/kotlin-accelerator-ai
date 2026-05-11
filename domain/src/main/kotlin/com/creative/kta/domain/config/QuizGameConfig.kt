package com.creative.kta.domain.config

import com.creative.kta.domain.model.LifelineType
import com.creative.kta.domain.model.MoneyLadderLevel
import com.creative.kta.domain.model.question.QuestionDifficulty
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

object QuizGameConfig {
    const val TIME_PER_QUESTION: Long = 30_000

    val MONEY_LADDER = persistentListOf(
        // Tier 1: Easy - build confidence
        MoneyLadderLevel(1, 1_000L, false, QuestionDifficulty.EASY),
        MoneyLadderLevel(2, 2_000L, false, QuestionDifficulty.EASY),
        MoneyLadderLevel(3, 5_000L, false, QuestionDifficulty.EASY),
        MoneyLadderLevel(4, 10_000L, false, QuestionDifficulty.EASY),
        MoneyLadderLevel(5, 20_000L, true, QuestionDifficulty.EASY),     // Safe Haven 1

        // Tier 2: MEDIUM - stakes rise
        MoneyLadderLevel(6, 40_000L, false, QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(7, 80_000L, false, QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(8, 150_000L, false, QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(9, 250_000L, false, QuestionDifficulty.MEDIUM),
        MoneyLadderLevel(10, 400_000L, true, QuestionDifficulty.MEDIUM), // Safe Haven 2

        MoneyLadderLevel(11, 500_000L, false, QuestionDifficulty.HARD),
        MoneyLadderLevel(12, 600_000L, false, QuestionDifficulty.HARD),
        MoneyLadderLevel(13, 750_000L, false, QuestionDifficulty.HARD),
        MoneyLadderLevel(14, 900_000L, false, QuestionDifficulty.HARD),
        MoneyLadderLevel(15, 1_000_000L, true, QuestionDifficulty.HARD)
    )

    val ENABLED_LIFE_LINES: ImmutableList<LifelineType> = persistentListOf(
        LifelineType.FIFTY_FIFTY,
        LifelineType.AUDIENCE_POLL,
        LifelineType.AI_ASSISTANT
    )

    val QUESTION_DIFFICULTIES: ImmutableMap<QuestionDifficulty, Int> = persistentMapOf(
        QuestionDifficulty.EASY to 5,
        QuestionDifficulty.MEDIUM to 5,
        QuestionDifficulty.HARD to 5
    )
}