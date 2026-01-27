package com.creative.aiquiz.domain.level

import com.creative.aiquiz.core.ui.BadgeType
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for [Rank] enum class.
 * Tests rank determination from level and badge type mapping.
 */
class RankTest {

    // ==================== fromLevel Tests ====================

    @Test
    fun `fromLevel returns NOVICE for levels 1-4`() {
        assertEquals(Rank.NOVICE, Rank.fromLevel(1))
        assertEquals(Rank.NOVICE, Rank.fromLevel(2))
        assertEquals(Rank.NOVICE, Rank.fromLevel(4))
    }

    @Test
    fun `fromLevel returns STUDENT for levels 5-9`() {
        assertEquals(Rank.STUDENT, Rank.fromLevel(5))
        assertEquals(Rank.STUDENT, Rank.fromLevel(7))
        assertEquals(Rank.STUDENT, Rank.fromLevel(9))
    }

    @Test
    fun `fromLevel returns SCHOLAR for levels 10-14`() {
        assertEquals(Rank.SCHOLAR, Rank.fromLevel(10))
        assertEquals(Rank.SCHOLAR, Rank.fromLevel(14))
    }

    @Test
    fun `fromLevel returns GRADUATE for levels 15-19`() {
        assertEquals(Rank.GRADUATE, Rank.fromLevel(15))
        assertEquals(Rank.GRADUATE, Rank.fromLevel(19))
    }

    @Test
    fun `fromLevel returns EXPERT for levels 20-29`() {
        assertEquals(Rank.EXPERT, Rank.fromLevel(20))
        assertEquals(Rank.EXPERT, Rank.fromLevel(29))
    }

    @Test
    fun `fromLevel returns PROFESSOR for levels 30-39`() {
        assertEquals(Rank.PROFESSOR, Rank.fromLevel(30))
        assertEquals(Rank.PROFESSOR, Rank.fromLevel(39))
    }

    @Test
    fun `fromLevel returns MASTER for levels 40-49`() {
        assertEquals(Rank.MASTER, Rank.fromLevel(40))
        assertEquals(Rank.MASTER, Rank.fromLevel(49))
    }

    @Test
    fun `fromLevel returns GRANDMASTER for levels 50-59`() {
        assertEquals(Rank.GRANDMASTER, Rank.fromLevel(50))
        assertEquals(Rank.GRANDMASTER, Rank.fromLevel(59))
    }

    @Test
    fun `fromLevel returns SAGE for levels 60-69`() {
        assertEquals(Rank.SAGE, Rank.fromLevel(60))
        assertEquals(Rank.SAGE, Rank.fromLevel(69))
    }

    @Test
    fun `fromLevel returns ORACLE for levels 70-79`() {
        assertEquals(Rank.ORACLE, Rank.fromLevel(70))
        assertEquals(Rank.ORACLE, Rank.fromLevel(79))
    }

    @Test
    fun `fromLevel returns LUMINARY for levels 80-89`() {
        assertEquals(Rank.LUMINARY, Rank.fromLevel(80))
        assertEquals(Rank.LUMINARY, Rank.fromLevel(89))
    }

    @Test
    fun `fromLevel returns LEGEND for levels 90-99`() {
        assertEquals(Rank.LEGEND, Rank.fromLevel(90))
        assertEquals(Rank.LEGEND, Rank.fromLevel(99))
    }

    @Test
    fun `fromLevel returns MILLIONAIRE_MIND for level 100`() {
        assertEquals(Rank.MILLIONAIRE_MIND, Rank.fromLevel(100))
    }

    // ==================== Edge Cases ====================

    @Test
    fun `fromLevel clamps level below minimum to NOVICE`() {
        assertEquals(Rank.NOVICE, Rank.fromLevel(0))
        assertEquals(Rank.NOVICE, Rank.fromLevel(-1))
        assertEquals(Rank.NOVICE, Rank.fromLevel(-100))
    }

    @Test
    fun `fromLevel clamps level above maximum to MILLIONAIRE_MIND`() {
        assertEquals(Rank.MILLIONAIRE_MIND, Rank.fromLevel(101))
        assertEquals(Rank.MILLIONAIRE_MIND, Rank.fromLevel(1000))
    }

    // ==================== Badge Type Tests ====================

    @Test
    fun `MILLIONAIRE_MIND has ULTIMATE badge type`() {
        assertEquals(BadgeType.ULTIMATE, Rank.MILLIONAIRE_MIND.badgeType)
    }

    @Test
    fun `major milestone ranks have MAJOR badge type`() {
        assertEquals(BadgeType.MAJOR, Rank.EXPERT.badgeType)
        assertEquals(BadgeType.MAJOR, Rank.MASTER.badgeType)
        assertEquals(BadgeType.MAJOR, Rank.SAGE.badgeType)
        assertEquals(BadgeType.MAJOR, Rank.LEGEND.badgeType)
    }

    @Test
    fun `STUDENT and SCHOLAR and GRADUATE have MINOR badge type`() {
        assertEquals(BadgeType.MINOR, Rank.STUDENT.badgeType)
        assertEquals(BadgeType.MINOR, Rank.SCHOLAR.badgeType)
        assertEquals(BadgeType.MINOR, Rank.GRADUATE.badgeType)
    }

    @Test
    fun `NOVICE has NORMAL badge type`() {
        assertEquals(BadgeType.NORMAL, Rank.NOVICE.badgeType)
    }

    @Test
    fun `non-milestone high ranks have NORMAL badge type`() {
        assertEquals(BadgeType.NORMAL, Rank.PROFESSOR.badgeType)
        assertEquals(BadgeType.NORMAL, Rank.GRANDMASTER.badgeType)
        assertEquals(BadgeType.NORMAL, Rank.ORACLE.badgeType)
        assertEquals(BadgeType.NORMAL, Rank.LUMINARY.badgeType)
    }

    // ==================== Rank Properties Tests ====================

    @Test
    fun `all ranks have valid display names`() {
        Rank.entries.forEach { rank ->
            assert(rank.displayName.isNotBlank()) { "${rank.name} has blank displayName" }
        }
    }

    @Test
    fun `all ranks have valid color hex codes`() {
        val hexPattern = Regex("^#[0-9A-Fa-f]{6}$")
        Rank.entries.forEach { rank ->
            assert(hexPattern.matches(rank.colorHex)) {
                "${rank.name} has invalid colorHex: ${rank.colorHex}"
            }
        }
    }

    @Test
    fun `rank level ranges are contiguous with no gaps`() {
        val sortedRanks = Rank.entries.sortedBy { it.minLevel }
        for (i in 0 until sortedRanks.size - 1) {
            val current = sortedRanks[i]
            val next = sortedRanks[i + 1]
            assertEquals(
                "Gap between ${current.name} and ${next.name}",
                current.maxLevel + 1,
                next.minLevel
            )
        }
    }
}
