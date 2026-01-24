package com.creative.aiquiz.data.config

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
        100L to 5.0
    )

    fun getExpRequiredForLevel(level: Long): Long {
        if (level < MIN_LEVEL) return 0L
        if (level >= MAX_LEVEL) return Long.MAX_VALUE

        val baseXp = BASE_EXP + (level * GROWTH_PER_LEVEL)
        val targetLevel = level + 1
        val multiplier = MILESTONE_MULTIPLIERS[targetLevel] ?: 1.0
        return (baseXp * multiplier).toLong()
    }

    fun getCumulativeExpForLevel(level: Long): Long {
        if (level <= MIN_LEVEL) return 0L
        var total = 0L
        for (i in MIN_LEVEL until level) {
            total += getExpRequiredForLevel(i)
        }
        return total
    }

    fun getMilestoneMultiplier(targetLevel: Long): Double {
        return MILESTONE_MULTIPLIERS[targetLevel] ?: 1.0
    }

    fun isMilestoneLevel(level: Long): Boolean {
        return level in MILESTONE_MULTIPLIERS.keys
    }

    fun isMajorMilestone(level: Long): Boolean {
        return getMilestoneMultiplier(level) >= 3.0
    }
}
