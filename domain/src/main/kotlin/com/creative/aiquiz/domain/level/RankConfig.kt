package com.creative.aiquiz.domain.level

import androidx.compose.runtime.Stable
import com.creative.aiquiz.core.ui.BadgeType
import com.creative.aiquiz.core.config.LevelConfig

@Stable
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

    val badgeType: BadgeType
        get() = when {
            this == MILLIONAIRE_MIND -> BadgeType.ULTIMATE
            isMajorMilestone -> BadgeType.MAJOR
            minLevel in listOf(5L, 10L, 15L) -> BadgeType.MINOR
            else -> BadgeType.NORMAL
        }

    companion object {

        fun fromLevel(level: Long): Rank {
            val clampedLevel = level.coerceIn(LevelConfig.MIN_LEVEL, LevelConfig.MAX_LEVEL)
            return entries.find { clampedLevel in it.minLevel..it.maxLevel } ?: NOVICE
        }
    }
}
