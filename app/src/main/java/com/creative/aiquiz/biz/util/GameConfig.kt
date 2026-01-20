package com.creative.aiquiz.biz.util

import com.creative.aiquiz.biz.repo.lifeline.LifelineType
import com.creative.aiquiz.biz.level.MoneyLadderConfig
import com.creative.aiquiz.biz.manage.game.MoneyLadderLevel
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

data class GameConfig(
    val totalQuestions: Int = 15,
    val timePerQuestion: Long = 30_000, // in milliseconds
    val enabledLifelines: List<LifelineType> = listOf(
        LifelineType.FIFTY_FIFTY,
        LifelineType.AUDIENCE_POLL,
        LifelineType.AI_ASSISTANT
    ),
    val moneyLadder: List<MoneyLadderLevel> = MoneyLadderConfig.DEFAULT_LADDER,
    val questionsPerDifficulty: Map<QuestionDifficulty, Int> = mapOf(
        QuestionDifficulty.EASY to 5,
        QuestionDifficulty.MEDIUM to 5,
        QuestionDifficulty.HARD to 5
    ),
    val watchAdCount: Int = 1
) {
    init {
        require(totalQuestions > 0) { "Total questions must be greater than 0" }
        require(timePerQuestion > 0) { "Time per question must be greater than 0" }
        require(moneyLadder.size == totalQuestions) {
            "Money ladder size must match total questions"
        }
        val totalDifficultyQuestions = questionsPerDifficulty.values.sum()
        require(totalDifficultyQuestions == totalQuestions) {
            "Sum of questions per difficulty ($totalDifficultyQuestions) must equal total questions ($totalQuestions)"
        }
    }

    companion object {
        val Default = GameConfig()
    }
}
