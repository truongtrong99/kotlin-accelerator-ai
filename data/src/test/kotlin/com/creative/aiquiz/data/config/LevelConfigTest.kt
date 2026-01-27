package com.creative.aiquiz.data.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Unit tests for [LevelConfig].
 * Verifies EXP calculations, milestone levels, and cumulative experience.
 */
@RunWith(JUnit4::class)
class LevelConfigTest {

    // region getExpRequiredForLevel Tests

    @Test
    fun `getExpRequiredForLevel when level below minimum then returns zero`() {
        val result = LevelConfig.getExpRequiredForLevel(0)
        assertEquals(0L, result)
    }

    @Test
    fun `getExpRequiredForLevel when level is minimum then returns base calculation`() {
        // Level 1: BASE_EXP + (1 * GROWTH_PER_LEVEL) = 30000 + 5000 = 35000
        // No multiplier for level 2
        val result = LevelConfig.getExpRequiredForLevel(1)
        assertEquals(35_000L, result)
    }

    @Test
    fun `getExpRequiredForLevel when target is milestone level then applies multiplier`() {
        // Level 4 → 5 (Student milestone with 1.5x multiplier)
        // Base: 30000 + (4 * 5000) = 50000
        // With 1.5x multiplier: 50000 * 1.5 = 75000
        val result = LevelConfig.getExpRequiredForLevel(4)
        assertEquals(75_000L, result)
    }

    @Test
    fun `getExpRequiredForLevel when target is major milestone then applies large multiplier`() {
        // Level 19 → 20 (Expert milestone with 3.0x multiplier)
        // Base: 30000 + (19 * 5000) = 125000
        // With 3.0x multiplier: 125000 * 3.0 = 375000
        val result = LevelConfig.getExpRequiredForLevel(19)
        assertEquals(375_000L, result)
    }

    @Test
    fun `getExpRequiredForLevel when level is max level then returns Long MAX_VALUE`() {
        val result = LevelConfig.getExpRequiredForLevel(100)
        assertEquals(Long.MAX_VALUE, result)
    }

    @Test
    fun `getExpRequiredForLevel when level above max then returns Long MAX_VALUE`() {
        val result = LevelConfig.getExpRequiredForLevel(101)
        assertEquals(Long.MAX_VALUE, result)
    }

    @Test
    fun `getExpRequiredForLevel when no milestone multiplier then uses default 1_0`() {
        // Level 8 → 9 (no milestone)
        // Base: 30000 + (8 * 5000) = 70000
        // No multiplier: 70000 * 1.0 = 70000
        val result = LevelConfig.getExpRequiredForLevel(8)
        assertEquals(70_000L, result)
    }

    // endregion

    // region getCumulativeExpForLevel Tests

    @Test
    fun `getCumulativeExpForLevel when level is minimum or below then returns zero`() {
        assertEquals(0L, LevelConfig.getCumulativeExpForLevel(1))
        assertEquals(0L, LevelConfig.getCumulativeExpForLevel(0))
    }

    @Test
    fun `getCumulativeExpForLevel when level is 2 then returns exp for level 1`() {
        // Only level 1 exp needed to reach level 2
        val level1Exp = LevelConfig.getExpRequiredForLevel(1)
        val result = LevelConfig.getCumulativeExpForLevel(2)
        assertEquals(level1Exp, result)
    }

    @Test
    fun `getCumulativeExpForLevel when level is 5 then sums all previous levels`() {
        // Sum exp required for levels 1, 2, 3, 4
        val expected = LevelConfig.getExpRequiredForLevel(1) +
                LevelConfig.getExpRequiredForLevel(2) +
                LevelConfig.getExpRequiredForLevel(3) +
                LevelConfig.getExpRequiredForLevel(4)

        val result = LevelConfig.getCumulativeExpForLevel(5)
        assertEquals(expected, result)
    }

    @Test
    fun `getCumulativeExpForLevel when level includes milestone then accounts for multiplier`() {
        // Level 6 cumulative should include milestone at level 5
        val result = LevelConfig.getCumulativeExpForLevel(6)

        // Manual calculation to verify milestone is included
        var expected = 0L
        for (i in 1L until 6L) {
            expected += LevelConfig.getExpRequiredForLevel(i)
        }

        assertEquals(expected, result)
    }

    @Test
    fun `getCumulativeExpForLevel when level is 10 then cumulative increases significantly`() {
        val level5Cumulative = LevelConfig.getCumulativeExpForLevel(5)
        val level10Cumulative = LevelConfig.getCumulativeExpForLevel(10)

        // Level 10 cumulative should be much larger due to growth and milestones
        assertTrue(level10Cumulative > level5Cumulative * 2)
    }

    // endregion

    // region getMilestoneMultiplier Tests

    @Test
    fun `getMilestoneMultiplier when level is milestone then returns correct multiplier`() {
        assertEquals(1.5, LevelConfig.getMilestoneMultiplier(5), 0.001)
        assertEquals(1.5, LevelConfig.getMilestoneMultiplier(10), 0.001)
        assertEquals(3.0, LevelConfig.getMilestoneMultiplier(20), 0.001)
        assertEquals(5.0, LevelConfig.getMilestoneMultiplier(100), 0.001)
    }

    @Test
    fun `getMilestoneMultiplier when level is not milestone then returns 1_0`() {
        assertEquals(1.0, LevelConfig.getMilestoneMultiplier(3), 0.001)
        assertEquals(1.0, LevelConfig.getMilestoneMultiplier(8), 0.001)
        assertEquals(1.0, LevelConfig.getMilestoneMultiplier(25), 0.001)
    }

    @Test
    fun `getMilestoneMultiplier when level is zero then returns 1_0`() {
        assertEquals(1.0, LevelConfig.getMilestoneMultiplier(0), 0.001)
    }

    // endregion

    // region isMilestoneLevel Tests

    @Test
    fun `isMilestoneLevel when level is milestone then returns true`() {
        assertTrue(LevelConfig.isMilestoneLevel(5))
        assertTrue(LevelConfig.isMilestoneLevel(10))
        assertTrue(LevelConfig.isMilestoneLevel(20))
        assertTrue(LevelConfig.isMilestoneLevel(40))
        assertTrue(LevelConfig.isMilestoneLevel(100))
    }

    @Test
    fun `isMilestoneLevel when level is not milestone then returns false`() {
        assertFalse(LevelConfig.isMilestoneLevel(1))
        assertFalse(LevelConfig.isMilestoneLevel(3))
        assertFalse(LevelConfig.isMilestoneLevel(8))
        assertFalse(LevelConfig.isMilestoneLevel(25))
        assertFalse(LevelConfig.isMilestoneLevel(99))
    }

    @Test
    fun `isMilestoneLevel when all defined milestones are verified`() {
        val expectedMilestones = listOf(5L, 10L, 15L, 20L, 30L, 40L, 50L, 60L, 70L, 80L, 90L, 100L)
        expectedMilestones.forEach { level ->
            assertTrue("Level $level should be a milestone", LevelConfig.isMilestoneLevel(level))
        }
    }

    // endregion

    // region isMajorMilestone Tests

    @Test
    fun `isMajorMilestone when multiplier is 3_0 or higher then returns true`() {
        assertTrue(LevelConfig.isMajorMilestone(20))  // 3.0x
        assertTrue(LevelConfig.isMajorMilestone(40))  // 3.0x
        assertTrue(LevelConfig.isMajorMilestone(60))  // 3.0x
        assertTrue(LevelConfig.isMajorMilestone(90))  // 4.0x
        assertTrue(LevelConfig.isMajorMilestone(100)) // 5.0x
    }

    @Test
    fun `isMajorMilestone when multiplier is below 3_0 then returns false`() {
        assertFalse(LevelConfig.isMajorMilestone(5))  // 1.5x
        assertFalse(LevelConfig.isMajorMilestone(10)) // 1.5x
        assertFalse(LevelConfig.isMajorMilestone(15)) // 1.5x
        assertFalse(LevelConfig.isMajorMilestone(30)) // 2.0x
        assertFalse(LevelConfig.isMajorMilestone(50)) // 2.0x
    }

    @Test
    fun `isMajorMilestone when level is not milestone then returns false`() {
        assertFalse(LevelConfig.isMajorMilestone(1))
        assertFalse(LevelConfig.isMajorMilestone(8))
        assertFalse(LevelConfig.isMajorMilestone(25))
    }

    // endregion

    // region Edge Cases and Boundaries

    @Test
    fun `constants have expected values`() {
        assertEquals(100L, LevelConfig.MAX_LEVEL)
        assertEquals(1L, LevelConfig.MIN_LEVEL)
    }

    @Test
    fun `getExpRequiredForLevel progression increases with level`() {
        val level5Exp = LevelConfig.getExpRequiredForLevel(5)
        val level6Exp = LevelConfig.getExpRequiredForLevel(6)

        // Even without milestone, exp should generally increase
        assertTrue(level6Exp >= level5Exp)
    }

    @Test
    fun `cumulative exp at max level is finite`() {
        val result = LevelConfig.getCumulativeExpForLevel(99)

        // Should be large but not overflow
        assertTrue(result > 0)
        assertTrue(result < Long.MAX_VALUE)
    }

    // endregion
}
