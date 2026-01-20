package com.creative.aiquiz.biz.util

import com.creative.aiquiz.biz.level.MoneyLadderConfig
import com.creative.aiquiz.biz.repo.lifeline.LifelineType
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for GameConfig.
 * Tests configuration defaults, validation, and constraints.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
class GameConfigTest {

    // ========== Default Values Tests ==========

    @Test
    fun `Default config has 15 total questions`() {
        val config = GameConfig.Default

        assertEquals("Default should have 15 questions", 15, config.totalQuestions)
    }

    @Test
    fun `Default config has 30 second timer`() {
        val config = GameConfig.Default

        assertEquals("Default timer should be 30000ms", 30_000L, config.timePerQuestion)
    }

    @Test
    fun `Default config has all 3 lifelines enabled`() {
        val config = GameConfig.Default

        assertEquals("Should have 3 lifelines", 3, config.enabledLifelines.size)
        assertTrue("Should contain FIFTY_FIFTY", config.enabledLifelines.contains(LifelineType.FIFTY_FIFTY))
        assertTrue("Should contain AUDIENCE_POLL", config.enabledLifelines.contains(LifelineType.AUDIENCE_POLL))
        assertTrue("Should contain AI_ASSISTANT", config.enabledLifelines.contains(LifelineType.AI_ASSISTANT))
    }

    @Test
    fun `Default config uses DEFAULT_LADDER`() {
        val config = GameConfig.Default

        assertEquals("Should use default ladder", MoneyLadderConfig.DEFAULT_LADDER, config.moneyLadder)
    }

    @Test
    fun `Default config has 1 watch ad count`() {
        val config = GameConfig.Default

        assertEquals("Default watch ad count should be 1", 1, config.watchAdCount)
    }

    @Test
    fun `Default config questions per difficulty sums to 15`() {
        val config = GameConfig.Default
        val total = config.questionsPerDifficulty.values.sum()

        assertEquals("Difficulty questions should sum to 15", 15, total)
    }

    @Test
    fun `Default config has 5 questions per difficulty`() {
        val config = GameConfig.Default

        assertEquals("Should have 5 EASY", 5, config.questionsPerDifficulty[QuestionDifficulty.EASY])
        assertEquals("Should have 5 MEDIUM", 5, config.questionsPerDifficulty[QuestionDifficulty.MEDIUM])
        assertEquals("Should have 5 HARD", 5, config.questionsPerDifficulty[QuestionDifficulty.HARD])
    }

    // ========== Companion Object Tests ==========

    @Test
    fun `Default companion property returns valid config`() {
        val config = GameConfig.Default

        assertNotNull("Default config should not be null", config)
        assertEquals("Should be GameConfig instance", GameConfig::class.java, config.javaClass)
    }

    @Test
    fun `Default companion returns consistent instance`() {
        val config1 = GameConfig.Default
        val config2 = GameConfig.Default

        assertEquals("Should return equal configs", config1, config2)
    }

    // ========== Validation Tests - totalQuestions ==========

    @Test
    fun `constructor rejects zero total questions`() {
        assertThrows(IllegalArgumentException::class.java) {
            GameConfig(totalQuestions = 0)
        }
    }

    @Test
    fun `constructor rejects negative total questions`() {
        assertThrows(IllegalArgumentException::class.java) {
            GameConfig(totalQuestions = -1)
        }
    }

    // ========== Validation Tests - timePerQuestion ==========

    @Test
    fun `constructor rejects zero time per question`() {
        assertThrows(IllegalArgumentException::class.java) {
            GameConfig(timePerQuestion = 0)
        }
    }

    @Test
    fun `constructor rejects negative time per question`() {
        assertThrows(IllegalArgumentException::class.java) {
            GameConfig(timePerQuestion = -1000)
        }
    }

    @Test
    fun `constructor accepts positive time per question`() {
        // Should not throw
        val config = GameConfig(timePerQuestion = 60_000L)

        assertEquals("Should accept 60 seconds", 60_000L, config.timePerQuestion)
    }

    // ========== Validation Tests - moneyLadder size ==========

    @Test
    fun `constructor rejects mismatched money ladder size`() {
        val shortLadder = MoneyLadderConfig.DEFAULT_LADDER.take(10)

        assertThrows(IllegalArgumentException::class.java) {
            GameConfig(moneyLadder = shortLadder)
        }
    }

    // ========== Validation Tests - questionsPerDifficulty ==========

    @Test
    fun `constructor rejects difficulty sum not matching total`() {
        val wrongDistribution = mapOf(
            QuestionDifficulty.EASY to 5,
            QuestionDifficulty.MEDIUM to 5,
            QuestionDifficulty.HARD to 3 // Only 13, not 15
        )

        assertThrows(IllegalArgumentException::class.java) {
            GameConfig(questionsPerDifficulty = wrongDistribution)
        }
    }

    @Test
    fun `constructor accepts matching difficulty sum`() {
        // Different distribution but same total
        val customDistribution = mapOf(
            QuestionDifficulty.EASY to 3,
            QuestionDifficulty.MEDIUM to 7,
            QuestionDifficulty.HARD to 5
        )

        // Should not throw
        val config = GameConfig(questionsPerDifficulty = customDistribution)

        assertEquals("Should accept custom distribution", customDistribution, config.questionsPerDifficulty)
    }

    // ========== Custom Configuration Tests ==========

    @Test
    fun `can create config with custom timer`() {
        val config = GameConfig(timePerQuestion = 45_000L)

        assertEquals("Should have custom timer", 45_000L, config.timePerQuestion)
    }

    @Test
    fun `can create config with limited lifelines`() {
        val config = GameConfig(enabledLifelines = listOf(LifelineType.FIFTY_FIFTY))

        assertEquals("Should have 1 lifeline", 1, config.enabledLifelines.size)
    }

    @Test
    fun `can create config with no lifelines`() {
        val config = GameConfig(enabledLifelines = emptyList())

        assertTrue("Should have no lifelines", config.enabledLifelines.isEmpty())
    }

    @Test
    fun `can create config with custom watch ad count`() {
        val config = GameConfig(watchAdCount = 3)

        assertEquals("Should have 3 ad watches", 3, config.watchAdCount)
    }

    // ========== Data Class Behavior Tests ==========

    @Test
    fun `copy preserves unmodified fields`() {
        val original = GameConfig.Default
        val copied = original.copy(timePerQuestion = 60_000L)

        assertEquals("Total questions should be preserved", original.totalQuestions, copied.totalQuestions)
        assertEquals("Lifelines should be preserved", original.enabledLifelines, copied.enabledLifelines)
        assertEquals("Timer should be updated", 60_000L, copied.timePerQuestion)
    }

    @Test
    fun `equals compares all fields`() {
        val config1 = GameConfig.Default
        val config2 = GameConfig()

        assertEquals("Same values should be equal", config1, config2)
    }

    @Test
    fun `hashCode is consistent with equals`() {
        val config1 = GameConfig.Default
        val config2 = GameConfig()

        assertEquals("Equal configs should have same hashCode", config1.hashCode(), config2.hashCode())
    }

    // ========== Timer Value Tests ==========

    @Test
    fun `timer is in milliseconds`() {
        val config = GameConfig.Default

        // 30 seconds = 30,000 ms
        assertTrue("Timer should be in milliseconds (>1000)", config.timePerQuestion >= 1000)
    }

    @Test
    fun `timer is reasonable for quiz game`() {
        val config = GameConfig.Default

        // Between 15 seconds and 2 minutes seems reasonable
        assertTrue("Timer should be at least 15 seconds", config.timePerQuestion >= 15_000L)
        assertTrue("Timer should be at most 2 minutes", config.timePerQuestion <= 120_000L)
    }

    // ========== Lifeline Order Tests ==========

    @Test
    fun `lifelines maintain expected order`() {
        val config = GameConfig.Default

        // Order: FIFTY_FIFTY, AUDIENCE_POLL, AI_ASSISTANT
        assertEquals("First lifeline should be FIFTY_FIFTY", LifelineType.FIFTY_FIFTY, config.enabledLifelines[0])
        assertEquals("Second lifeline should be AUDIENCE_POLL", LifelineType.AUDIENCE_POLL, config.enabledLifelines[1])
        assertEquals("Third lifeline should be AI_ASSISTANT", LifelineType.AI_ASSISTANT, config.enabledLifelines[2])
    }
}
