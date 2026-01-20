package com.creative.aiquiz.biz.level

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for RankConfig (Rank enum).
 * Tests 13-tier knowledge-themed rank system.
 */
class RankConfigTest {

    // ========== Boundary Tests ==========

    @Test
    fun `fromLevel should return NOVICE for level 1`() {
        assertEquals(Rank.NOVICE, Rank.fromLevel(1L))
    }

    @Test
    fun `fromLevel should return MILLIONAIRE_MIND for level 100`() {
        assertEquals(Rank.MILLIONAIRE_MIND, Rank.fromLevel(100L))
    }

    @Test
    fun `fromLevel should clamp levels below 1 to NOVICE`() {
        assertEquals(Rank.NOVICE, Rank.fromLevel(0L))
        assertEquals(Rank.NOVICE, Rank.fromLevel(-5L))
    }

    @Test
    fun `fromLevel should clamp levels above 100 to MILLIONAIRE_MIND`() {
        assertEquals(Rank.MILLIONAIRE_MIND, Rank.fromLevel(101L))
        assertEquals(Rank.MILLIONAIRE_MIND, Rank.fromLevel(999L))
    }

    // ========== Rank Tier Tests ==========

    @Test
    fun `fromLevel should return correct rank for each tier`() {
        // Novice: 1-4
        assertEquals(Rank.NOVICE, Rank.fromLevel(1L))
        assertEquals(Rank.NOVICE, Rank.fromLevel(4L))

        // Student: 5-9
        assertEquals(Rank.STUDENT, Rank.fromLevel(5L))
        assertEquals(Rank.STUDENT, Rank.fromLevel(9L))

        // Scholar: 10-14
        assertEquals(Rank.SCHOLAR, Rank.fromLevel(10L))
        assertEquals(Rank.SCHOLAR, Rank.fromLevel(14L))

        // Graduate: 15-19
        assertEquals(Rank.GRADUATE, Rank.fromLevel(15L))
        assertEquals(Rank.GRADUATE, Rank.fromLevel(19L))

        // Expert: 20-29
        assertEquals(Rank.EXPERT, Rank.fromLevel(20L))
        assertEquals(Rank.EXPERT, Rank.fromLevel(29L))

        // Professor: 30-39
        assertEquals(Rank.PROFESSOR, Rank.fromLevel(30L))
        assertEquals(Rank.PROFESSOR, Rank.fromLevel(39L))

        // Master: 40-49
        assertEquals(Rank.MASTER, Rank.fromLevel(40L))
        assertEquals(Rank.MASTER, Rank.fromLevel(49L))

        // Grandmaster: 50-59
        assertEquals(Rank.GRANDMASTER, Rank.fromLevel(50L))
        assertEquals(Rank.GRANDMASTER, Rank.fromLevel(59L))

        // Sage: 60-69
        assertEquals(Rank.SAGE, Rank.fromLevel(60L))
        assertEquals(Rank.SAGE, Rank.fromLevel(69L))

        // Oracle: 70-79
        assertEquals(Rank.ORACLE, Rank.fromLevel(70L))
        assertEquals(Rank.ORACLE, Rank.fromLevel(79L))

        // Luminary: 80-89
        assertEquals(Rank.LUMINARY, Rank.fromLevel(80L))
        assertEquals(Rank.LUMINARY, Rank.fromLevel(89L))

        // Legend: 90-99
        assertEquals(Rank.LEGEND, Rank.fromLevel(90L))
        assertEquals(Rank.LEGEND, Rank.fromLevel(99L))

        // Millionaire Mind: 100
        assertEquals(Rank.MILLIONAIRE_MIND, Rank.fromLevel(100L))
    }

    // ========== Transition Tests ==========

    @Test
    fun `ranks should transition correctly at boundaries`() {
        assertEquals(Rank.NOVICE, Rank.fromLevel(4L))
        assertEquals(Rank.STUDENT, Rank.fromLevel(5L))

        assertEquals(Rank.STUDENT, Rank.fromLevel(9L))
        assertEquals(Rank.SCHOLAR, Rank.fromLevel(10L))

        assertEquals(Rank.GRADUATE, Rank.fromLevel(19L))
        assertEquals(Rank.EXPERT, Rank.fromLevel(20L))

        assertEquals(Rank.LEGEND, Rank.fromLevel(99L))
        assertEquals(Rank.MILLIONAIRE_MIND, Rank.fromLevel(100L))
    }

    // ========== Enum Properties Tests ==========

    @Test
    fun `all ranks should have valid display names`() {
        Rank.entries.forEach { rank ->
            assert(rank.displayName.isNotBlank()) { "Rank ${rank.name} should have non-blank displayName" }
        }
    }

    @Test
    fun `all ranks should have valid color hex codes`() {
        val hexPattern = Regex("^#[0-9A-Fa-f]{6}$")
        Rank.entries.forEach { rank ->
            assert(hexPattern.matches(rank.colorHex)) { "Rank ${rank.name} should have valid hex color: ${rank.colorHex}" }
        }
    }

    @Test
    fun `all ranks should have valid level ranges`() {
        Rank.entries.forEach { rank ->
            assert(rank.minLevel >= 1) { "Rank ${rank.name} minLevel should be >= 1" }
            assert(rank.maxLevel <= 100) { "Rank ${rank.name} maxLevel should be <= 100" }
            assert(rank.minLevel <= rank.maxLevel) { "Rank ${rank.name} minLevel should <= maxLevel" }
        }
    }

    @Test
    fun `ranks should cover all levels from 1 to 100 without gaps`() {
        for (level in 1L..100L) {
            val rank = Rank.fromLevel(level)
            assert(level in rank.minLevel..rank.maxLevel) {
                "Level $level should be within rank ${rank.name} range (${rank.minLevel}-${rank.maxLevel})"
            }
        }
    }

    @Test
    fun `there should be exactly 13 ranks`() {
        assertEquals(13, Rank.entries.size)
    }

    // ========== BadgeType Tests ==========

    @Test
    fun `BadgeType should have exactly 4 types`() {
        assertEquals(4, BadgeType.entries.size)
        assertEquals(
            listOf(BadgeType.NORMAL, BadgeType.MINOR, BadgeType.MAJOR, BadgeType.ULTIMATE),
            BadgeType.entries
        )
    }

    // ========== isMajorMilestone Tests ==========

    @Test
    fun `major milestone ranks should have isMajorMilestone true`() {
        val majorMilestoneRanks = listOf(
            Rank.EXPERT,       // 20-29
            Rank.MASTER,       // 40-49
            Rank.SAGE,         // 60-69
            Rank.LEGEND,       // 90-99
            Rank.MILLIONAIRE_MIND  // 100
        )
        majorMilestoneRanks.forEach { rank ->
            assert(rank.isMajorMilestone) { "${rank.name} should be a major milestone" }
        }
    }

    @Test
    fun `non-major milestone ranks should have isMajorMilestone false`() {
        val nonMajorRanks = listOf(
            Rank.NOVICE,
            Rank.STUDENT,
            Rank.SCHOLAR,
            Rank.GRADUATE,
            Rank.PROFESSOR,
            Rank.GRANDMASTER,
            Rank.ORACLE,
            Rank.LUMINARY
        )
        nonMajorRanks.forEach { rank ->
            assert(!rank.isMajorMilestone) { "${rank.name} should NOT be a major milestone" }
        }
    }

    // ========== badgeType Computed Property Tests ==========

    @Test
    fun `MILLIONAIRE_MIND should have ULTIMATE badge type`() {
        assertEquals(BadgeType.ULTIMATE, Rank.MILLIONAIRE_MIND.badgeType)
    }

    @Test
    fun `major milestone ranks should have MAJOR badge type`() {
        assertEquals(BadgeType.MAJOR, Rank.EXPERT.badgeType)
        assertEquals(BadgeType.MAJOR, Rank.MASTER.badgeType)
        assertEquals(BadgeType.MAJOR, Rank.SAGE.badgeType)
        assertEquals(BadgeType.MAJOR, Rank.LEGEND.badgeType)
    }

    @Test
    fun `minor milestone ranks should have MINOR badge type`() {
        // Ranks starting at levels 5, 10, 15
        assertEquals(BadgeType.MINOR, Rank.STUDENT.badgeType)   // minLevel 5
        assertEquals(BadgeType.MINOR, Rank.SCHOLAR.badgeType)   // minLevel 10
        assertEquals(BadgeType.MINOR, Rank.GRADUATE.badgeType)  // minLevel 15
    }

    @Test
    fun `non-milestone ranks should have NORMAL badge type`() {
        assertEquals(BadgeType.NORMAL, Rank.NOVICE.badgeType)
        assertEquals(BadgeType.NORMAL, Rank.PROFESSOR.badgeType)
        assertEquals(BadgeType.NORMAL, Rank.GRANDMASTER.badgeType)
        assertEquals(BadgeType.NORMAL, Rank.ORACLE.badgeType)
        assertEquals(BadgeType.NORMAL, Rank.LUMINARY.badgeType)
    }

    @Test
    fun `all ranks should have valid badge types`() {
        Rank.entries.forEach { rank ->
            val badgeType = rank.badgeType
            assert(badgeType in BadgeType.entries) {
                "Rank ${rank.name} should have valid badge type"
            }
        }
    }

    // ========== Badge Type Distribution Tests ==========

    @Test
    fun `badge type distribution should match expected counts`() {
        val badgeCounts = Rank.entries.groupingBy { it.badgeType }.eachCount()

        assertEquals(1, badgeCounts[BadgeType.ULTIMATE])  // MILLIONAIRE_MIND only
        assertEquals(4, badgeCounts[BadgeType.MAJOR])     // EXPERT, MASTER, SAGE, LEGEND
        assertEquals(3, badgeCounts[BadgeType.MINOR])     // STUDENT, SCHOLAR, GRADUATE
        assertEquals(5, badgeCounts[BadgeType.NORMAL])    // NOVICE, PROFESSOR, GRANDMASTER, ORACLE, LUMINARY
    }
}
