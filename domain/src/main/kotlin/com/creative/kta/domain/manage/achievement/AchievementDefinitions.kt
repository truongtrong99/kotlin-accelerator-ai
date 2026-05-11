package com.creative.kta.domain.manage.achievement

import com.creative.kta.domain.repository.daily.DailyChallengeRepository
import com.creative.kta.domain.repository.history.GameHistoryRepository

enum class AchievementCategory { PERFORMANCE, CONSISTENCY, MILESTONE }

enum class AchievementRarity { COMMON, RARE, EPIC }

data class AchievementDefinition(
    val id: String,
    val name: String,
    val description: String,
    val category: AchievementCategory,
    val rarity: AchievementRarity,
    val criteria: suspend (GameResult, GameHistoryRepository, DailyChallengeRepository) -> Boolean,
)

val ALL_ACHIEVEMENTS: List<AchievementDefinition> = listOf(
    AchievementDefinition(
        id = "first_win",
        name = "First Victory",
        description = "Win your first game",
        category = AchievementCategory.PERFORMANCE,
        rarity = AchievementRarity.COMMON,
        criteria = { result, _, _ -> result.isVictory },
    ),
    AchievementDefinition(
        id = "streak_3",
        name = "Hot Streak",
        description = "Play 3 days in a row",
        category = AchievementCategory.CONSISTENCY,
        rarity = AchievementRarity.COMMON,
        criteria = { _, history, _ -> history.getCurrentStreak() >= 3 },
    ),
    AchievementDefinition(
        id = "streak_7",
        name = "Week Warrior",
        description = "Play 7 days in a row",
        category = AchievementCategory.CONSISTENCY,
        rarity = AchievementRarity.RARE,
        criteria = { _, history, _ -> history.getCurrentStreak() >= 7 },
    ),
    AchievementDefinition(
        id = "streak_14",
        name = "Fortnight Fighter",
        description = "Play 14 days in a row",
        category = AchievementCategory.CONSISTENCY,
        rarity = AchievementRarity.RARE,
        criteria = { _, history, _ -> history.getCurrentStreak() >= 14 },
    ),
    AchievementDefinition(
        id = "streak_30",
        name = "Monthly Master",
        description = "Play 30 days in a row",
        category = AchievementCategory.CONSISTENCY,
        rarity = AchievementRarity.EPIC,
        criteria = { _, history, _ -> history.getCurrentStreak() >= 30 },
    ),
    AchievementDefinition(
        id = "perfect_game",
        name = "Perfect Round",
        description = "Answer all questions correctly",
        category = AchievementCategory.PERFORMANCE,
        rarity = AchievementRarity.RARE,
        criteria = { result, _, _ ->
            result.questionsCorrect == result.totalQuestions && result.totalQuestions > 0
        },
    ),
    AchievementDefinition(
        id = "speed_demon",
        name = "Speed Demon",
        description = "Win in under 3 minutes",
        category = AchievementCategory.PERFORMANCE,
        rarity = AchievementRarity.RARE,
        criteria = { result, _, _ -> result.isVictory && result.durationMs < 180_000 },
    ),
    AchievementDefinition(
        id = "millionaire",
        name = "Millionaire",
        description = "Earn 1,000,000 in one game",
        category = AchievementCategory.PERFORMANCE,
        rarity = AchievementRarity.EPIC,
        criteria = { result, _, _ -> result.moneyEarned >= 1_000_000 },
    ),
    AchievementDefinition(
        id = "category_master",
        name = "Category Master",
        description = "Win in every category",
        category = AchievementCategory.MILESTONE,
        rarity = AchievementRarity.EPIC,
        criteria = { _, history, _ ->
            val recentGames = history.getRecentGames(200)
            val wonCategories = recentGames
                .filter { it.isVictory && it.category.isNotBlank() }
                .map { it.category }
                .toSet()
            wonCategories.size >= 3
        },
    ),
    AchievementDefinition(
        id = "daily_first",
        name = "Daily Starter",
        description = "Complete first daily challenge",
        category = AchievementCategory.MILESTONE,
        rarity = AchievementRarity.COMMON,
        criteria = { result, _, daily ->
            result.isDailyChallenge && daily.getDailyChallengeCount() >= 1
        },
    ),
    AchievementDefinition(
        id = "daily_7",
        name = "Daily Dedicated",
        description = "Complete 7 daily challenges",
        category = AchievementCategory.MILESTONE,
        rarity = AchievementRarity.RARE,
        criteria = { _, _, daily -> daily.getDailyChallengeCount() >= 7 },
    ),
    AchievementDefinition(
        id = "games_50",
        name = "Veteran",
        description = "Play 50 games total",
        category = AchievementCategory.MILESTONE,
        rarity = AchievementRarity.RARE,
        criteria = { _, history, _ -> history.getRecentGames(50).size >= 50 },
    ),
)
