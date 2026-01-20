package com.creative.aiquiz.biz.level

/**
 * Created by dan on 07/01/26
 *
 * Copyright © 2026 Dan Tech. All rights reserved.
 *
 * 13-tier knowledge-themed rank system based on player level.
 * Includes milestone badge types for UI visual feedback.
 */

/**
 * Badge types for level display styling in UI.
 */
enum class BadgeType {
    NORMAL,     // White/Gray frame (default levels)
    MINOR,      // Silver frame (5, 10, 15)
    MAJOR,      // Gold frame + glow (20, 40, 60, 90)
    ULTIMATE    // Animated rainbow/gold (100)
}

enum class Rank(
    val displayName: String,
    val minLevel: Long,
    val maxLevel: Long,
    val colorHex: String,
    val isMajorMilestone: Boolean = false
) {
    NOVICE("Novice", 1, 4, "#9E9E9E"),
    STUDENT("Student", 5, 9, "#4CAF50"),
    SCHOLAR("Scholar", 10, 14, "#2196F3"),
    GRADUATE("Graduate", 15, 19, "#9C27B0"),
    EXPERT("Expert", 20, 29, "#FF9800", isMajorMilestone = true),
    PROFESSOR("Professor", 30, 39, "#F44336"),
    MASTER("Master", 40, 49, "#FFD700", isMajorMilestone = true),
    GRANDMASTER("Grandmaster", 50, 59, "#E5E4E2"),
    SAGE("Sage", 60, 69, "#50C878", isMajorMilestone = true),
    ORACLE("Oracle", 70, 79, "#0F52BA"),
    LUMINARY("Luminary", 80, 89, "#B9F2FF"),
    LEGEND("Legend", 90, 99, "#FFD700", isMajorMilestone = true),
    MILLIONAIRE_MIND("Millionaire Mind", 100, 100, "#FFD700", isMajorMilestone = true);

    /**
     * Badge type for UI display styling.
     * ULTIMATE for max level, MAJOR for 3×+ multiplier ranks,
     * MINOR for 1.5× multiplier ranks, NORMAL otherwise.
     */
    val badgeType: BadgeType
        get() = when {
            this == MILLIONAIRE_MIND -> BadgeType.ULTIMATE
            isMajorMilestone -> BadgeType.MAJOR
            minLevel in listOf(5L, 10L, 15L) -> BadgeType.MINOR
            else -> BadgeType.NORMAL
        }

    companion object {
        /**
         * Returns the rank for a given level.
         * @param level Player level (1-100)
         * @return Corresponding Rank
         */
        fun fromLevel(level: Long): Rank {
            val clampedLevel = level.coerceIn(LevelConfig.MIN_LEVEL, LevelConfig.MAX_LEVEL)
            return entries.find { clampedLevel in it.minLevel..it.maxLevel } ?: NOVICE
        }
    }
}
