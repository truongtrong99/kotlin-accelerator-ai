package com.creative.aiquiz.biz.level

/**
 * Created by dan on 12/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 *
 * Level progression uses milestone-based XP system:
 * Base formula: BASE_EXP + (level * GROWTH_PER_LEVEL)
 * Milestone multiplier applied when reaching rank unlock levels.
 *
 * Level 1→2: 35K XP (5 correct answers), Level 99→100: 2.625M XP (5× multiplier)
 * Level 2 achievable in 1 game (Q1-Q5), Level 100 in ~2-3 months.
 */

object LevelConfig {

    private const val BASE_EXP = 30_000L       // 30K base
    private const val GROWTH_PER_LEVEL = 5_000L // 5K per level
    const val MAX_LEVEL = 100L
    const val MIN_LEVEL = 1L

    // Milestone levels where rank unlocks (multiplier applied when REACHING these levels)
    private val MILESTONE_MULTIPLIERS = mapOf(
        5L to 1.5,    // → Student
        10L to 1.5,   // → Scholar
        15L to 1.5,   // → Graduate
        20L to 3.0,   // → Expert (MAJOR)
        30L to 2.0,   // → Professor
        40L to 3.0,   // → Master (MAJOR)
        50L to 2.0,   // → Grandmaster
        60L to 3.0,   // → Sage (MAJOR)
        70L to 2.0,   // → Oracle
        80L to 2.0,   // → Luminary
        90L to 4.0,   // → Legend (MAJOR)
        100L to 5.0   // → Millionaire Mind (ULTIMATE)
    )

    /**
     * Returns XP required to advance FROM the given level TO the next level.
     * Base formula: 300,000 + (level × 50,000) × milestone_multiplier
     *
     * @param level Current level (1-99)
     * @return XP needed to reach next level, or Long.MAX_VALUE if at/beyond max
     */
    fun getExpRequiredForLevel(level: Long): Long {
        if (level < MIN_LEVEL) return 0L
        if (level >= MAX_LEVEL) return Long.MAX_VALUE

        val baseXp = BASE_EXP + (level * GROWTH_PER_LEVEL)
        val targetLevel = level + 1
        val multiplier = MILESTONE_MULTIPLIERS[targetLevel] ?: 1.0
        return (baseXp * multiplier).toLong()
    }

    /**
     * Returns cumulative XP required to reach the given level from level 1.
     * Must iterate due to variable multipliers (no closed-form formula).
     *
     * Performance: O(n) time, O(1) space. Max 99 iterations for level 100.
     * Not cached - avoid calling in hot loops. Use getExpRequiredForLevel() for level-up checks.
     *
     * @param level Target level (1-100)
     * @return Total XP needed from start
     */
    fun getCumulativeExpForLevel(level: Long): Long {
        if (level <= MIN_LEVEL) return 0L
        var total = 0L
        for (i in MIN_LEVEL until level) {
            total += getExpRequiredForLevel(i)
        }
        return total
    }

    /**
     * Returns milestone multiplier for reaching a specific level.
     * Used by UI to determine visual feedback intensity.
     *
     * @param targetLevel Level being reached (2-100)
     * @return Multiplier (1.0 for non-milestone, 1.5-5.0 for milestones)
     */
    fun getMilestoneMultiplier(targetLevel: Long): Double {
        return MILESTONE_MULTIPLIERS[targetLevel] ?: 1.0
    }

    /**
     * Checks if a level is a milestone level (has XP multiplier).
     *
     * @param level Level to check
     * @return True if milestone
     */
    fun isMilestoneLevel(level: Long): Boolean {
        return level in MILESTONE_MULTIPLIERS.keys
    }

    /**
     * Checks if a level is a MAJOR milestone (Expert, Master, Sage, Legend, Max).
     * Major milestones have 3× or higher multiplier.
     *
     * @param level Level to check
     * @return True if major milestone
     */
    fun isMajorMilestone(level: Long): Boolean {
        return getMilestoneMultiplier(level) >= 3.0
    }
}
