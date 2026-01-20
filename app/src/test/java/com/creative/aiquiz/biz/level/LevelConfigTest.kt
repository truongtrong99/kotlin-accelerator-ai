package com.creative.aiquiz.biz.level

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for LevelConfig milestone-based XP system.
 * Formula: BASE_EXP + (level * GROWTH) * milestone_multiplier
 * BASE = 30,000, GROWTH = 5,000
 */
class LevelConfigTest {

    // ========== Constants Tests ==========

    @Test
    fun `MAX_LEVEL should be 100`() {
        assertEquals(100L, LevelConfig.MAX_LEVEL)
    }

    @Test
    fun `MIN_LEVEL should be 1`() {
        assertEquals(1L, LevelConfig.MIN_LEVEL)
    }

    // ========== Boundary Tests ==========

    @Test
    fun `getExpRequiredForLevel returns 0 for level below minimum`() {
        assertEquals(0L, LevelConfig.getExpRequiredForLevel(0L))
        assertEquals(0L, LevelConfig.getExpRequiredForLevel(-1L))
    }

    @Test
    fun `getExpRequiredForLevel returns MAX_VALUE for max level and above`() {
        assertEquals(Long.MAX_VALUE, LevelConfig.getExpRequiredForLevel(100L))
        assertEquals(Long.MAX_VALUE, LevelConfig.getExpRequiredForLevel(101L))
    }

    // ========== Base Formula Tests (Non-Milestone Levels) ==========

    @Test
    fun `getExpRequiredForLevel returns correct base values for non-milestone levels`() {
        // Level 1→2: 30K + 1*5K = 35K (no multiplier)
        assertEquals(35_000L, LevelConfig.getExpRequiredForLevel(1L))
        // Level 2→3: 30K + 2*5K = 40K
        assertEquals(40_000L, LevelConfig.getExpRequiredForLevel(2L))
        // Level 3→4: 30K + 3*5K = 45K
        assertEquals(45_000L, LevelConfig.getExpRequiredForLevel(3L))
    }

    @Test
    fun `getExpRequiredForLevel increases linearly for non-milestone levels`() {
        val exp1to2 = LevelConfig.getExpRequiredForLevel(1L)
        val exp2to3 = LevelConfig.getExpRequiredForLevel(2L)
        val exp3to4 = LevelConfig.getExpRequiredForLevel(3L)

        val diff1 = exp2to3 - exp1to2
        val diff2 = exp3to4 - exp2to3

        assertEquals("Growth should be 5,000 per level", 5_000L, diff1)
        assertEquals("Growth should be consistent", diff1, diff2)
    }

    // ========== Milestone Multiplier Tests ==========

    @Test
    fun `getExpRequiredForLevel applies 1_5x multiplier for minor milestones`() {
        // Level 4→5 (Student): (30K + 4*5K) * 1.5 = 50K * 1.5 = 75K
        assertEquals(75_000L, LevelConfig.getExpRequiredForLevel(4L))
        // Level 9→10 (Scholar): (30K + 9*5K) * 1.5 = 75K * 1.5 = 112.5K
        assertEquals(112_500L, LevelConfig.getExpRequiredForLevel(9L))
        // Level 14→15 (Graduate): (30K + 14*5K) * 1.5 = 100K * 1.5 = 150K
        assertEquals(150_000L, LevelConfig.getExpRequiredForLevel(14L))
    }

    @Test
    fun `getExpRequiredForLevel applies 3x multiplier for major milestones`() {
        // Level 19→20 (Expert): (30K + 19*5K) * 3 = 125K * 3 = 375K
        assertEquals(375_000L, LevelConfig.getExpRequiredForLevel(19L))
        // Level 39→40 (Master): (30K + 39*5K) * 3 = 225K * 3 = 675K
        assertEquals(675_000L, LevelConfig.getExpRequiredForLevel(39L))
        // Level 59→60 (Sage): (30K + 59*5K) * 3 = 325K * 3 = 975K
        assertEquals(975_000L, LevelConfig.getExpRequiredForLevel(59L))
    }

    @Test
    fun `getExpRequiredForLevel applies 2x multiplier for medium milestones`() {
        // Level 29→30 (Professor): (30K + 29*5K) * 2 = 175K * 2 = 350K
        assertEquals(350_000L, LevelConfig.getExpRequiredForLevel(29L))
        // Level 49→50 (Grandmaster): (30K + 49*5K) * 2 = 275K * 2 = 550K
        assertEquals(550_000L, LevelConfig.getExpRequiredForLevel(49L))
    }

    @Test
    fun `getExpRequiredForLevel applies 4x multiplier for Legend`() {
        // Level 89→90 (Legend): (30K + 89*5K) * 4 = 475K * 4 = 1.9M
        assertEquals(1_900_000L, LevelConfig.getExpRequiredForLevel(89L))
    }

    @Test
    fun `getExpRequiredForLevel applies 5x multiplier for Millionaire Mind`() {
        // Level 99→100: (30K + 99*5K) * 5 = 525K * 5 = 2.625M
        assertEquals(2_625_000L, LevelConfig.getExpRequiredForLevel(99L))
    }

    // ========== Cumulative XP Tests ==========

    @Test
    fun `getCumulativeExpForLevel returns 0 for level 1 or below`() {
        assertEquals(0L, LevelConfig.getCumulativeExpForLevel(1L))
        assertEquals(0L, LevelConfig.getCumulativeExpForLevel(0L))
        assertEquals(0L, LevelConfig.getCumulativeExpForLevel(-5L))
    }

    @Test
    fun `getCumulativeExpForLevel returns sum of previous levels`() {
        // Level 2: exp(1) = 35K
        assertEquals(35_000L, LevelConfig.getCumulativeExpForLevel(2L))
        // Level 3: 35K + 40K = 75K
        assertEquals(75_000L, LevelConfig.getCumulativeExpForLevel(3L))
        // Level 4: 75K + 45K = 120K
        assertEquals(120_000L, LevelConfig.getCumulativeExpForLevel(4L))
    }

    @Test
    fun `getCumulativeExpForLevel handles milestone correctly`() {
        // Level 5: cumulative(4) + exp(4) = 120K + 75K (1.5x) = 195K
        assertEquals(195_000L, LevelConfig.getCumulativeExpForLevel(5L))
    }

    @Test
    fun `getCumulativeExpForLevel does not overflow at max level`() {
        val cumulative = LevelConfig.getCumulativeExpForLevel(100L)
        assertTrue("Should be positive", cumulative > 0L)
        assertTrue("Should not overflow", cumulative < Long.MAX_VALUE)
    }

    // ========== Milestone Helper Tests ==========

    @Test
    fun `getMilestoneMultiplier returns correct multipliers`() {
        assertEquals(1.5, LevelConfig.getMilestoneMultiplier(5L), 0.01)
        assertEquals(1.5, LevelConfig.getMilestoneMultiplier(10L), 0.01)
        assertEquals(3.0, LevelConfig.getMilestoneMultiplier(20L), 0.01)
        assertEquals(3.0, LevelConfig.getMilestoneMultiplier(40L), 0.01)
        assertEquals(4.0, LevelConfig.getMilestoneMultiplier(90L), 0.01)
        assertEquals(5.0, LevelConfig.getMilestoneMultiplier(100L), 0.01)
        assertEquals(1.0, LevelConfig.getMilestoneMultiplier(7L), 0.01)  // Non-milestone
    }

    @Test
    fun `isMilestoneLevel returns true for milestone levels`() {
        assertTrue(LevelConfig.isMilestoneLevel(5L))
        assertTrue(LevelConfig.isMilestoneLevel(10L))
        assertTrue(LevelConfig.isMilestoneLevel(20L))
        assertTrue(LevelConfig.isMilestoneLevel(100L))
    }

    @Test
    fun `isMilestoneLevel returns false for non-milestone levels`() {
        assertFalse(LevelConfig.isMilestoneLevel(1L))
        assertFalse(LevelConfig.isMilestoneLevel(7L))
        assertFalse(LevelConfig.isMilestoneLevel(25L))
        assertFalse(LevelConfig.isMilestoneLevel(99L))
    }

    @Test
    fun `isMajorMilestone returns true only for major milestones`() {
        assertTrue(LevelConfig.isMajorMilestone(20L))
        assertTrue(LevelConfig.isMajorMilestone(40L))
        assertTrue(LevelConfig.isMajorMilestone(60L))
        assertTrue(LevelConfig.isMajorMilestone(90L))
        assertTrue(LevelConfig.isMajorMilestone(100L))

        assertFalse(LevelConfig.isMajorMilestone(5L))   // Minor
        assertFalse(LevelConfig.isMajorMilestone(10L))  // Minor
        assertFalse(LevelConfig.isMajorMilestone(30L))  // Medium
    }

    // ========== Progression Sanity Tests ==========

    @Test
    fun `all valid levels should require positive XP`() {
        for (level in 1L until 100L) {
            val exp = LevelConfig.getExpRequiredForLevel(level)
            assertTrue("Level $level should require positive XP", exp > 0L)
        }
    }

    @Test
    fun `level 2 should be achievable in 1 perfect game`() {
        val expForLevel2 = LevelConfig.getExpRequiredForLevel(1L)
        val perfectGameXp = 1_000_000L  // Max money from ladder
        assertTrue(
            "Level 2 ($expForLevel2) achievable with perfect game ($perfectGameXp)",
            expForLevel2 <= perfectGameXp
        )
    }

    @Test
    fun `level 10 should be achievable in approximately 2 games`() {
        val cumulativeToLevel10 = LevelConfig.getCumulativeExpForLevel(10L)
        val avgGameXp = 500_000L  // Average game (reach Q10-Q11)
        val estimatedGames = cumulativeToLevel10 / avgGameXp

        // With new formula: cumulative ~557K, so ~1-2 games
        assertTrue(
            "Level 10 should take ~1-3 games, got $estimatedGames",
            estimatedGames in 0..3
        )
    }
}
