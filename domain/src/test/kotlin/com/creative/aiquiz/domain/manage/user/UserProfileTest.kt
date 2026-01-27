package com.creative.aiquiz.domain.manage.user

import com.creative.aiquiz.domain.level.Rank
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for [UserProfile] data class.
 * Verifies default factory and data integrity.
 */
class UserProfileTest {

    @Test
    fun `createDefault returns profile with guest name`() {
        val profile = UserProfile.createDefault()
        assertEquals("0XFF", profile.name)
    }

    @Test
    fun `createDefault returns profile at level 1`() {
        val profile = UserProfile.createDefault()
        assertEquals(1L, profile.level)
    }

    @Test
    fun `createDefault returns profile with zero experience`() {
        val profile = UserProfile.createDefault()
        assertEquals(0L, profile.currentExp)
    }

    @Test
    fun `createDefault returns profile with zero percentage`() {
        val profile = UserProfile.createDefault()
        assertEquals(0f, profile.percentage)
    }

    @Test
    fun `createDefault returns profile with NOVICE rank`() {
        val profile = UserProfile.createDefault()
        assertEquals(Rank.NOVICE, profile.rank)
    }

    @Test
    fun `createDefault returns profile with zero games played`() {
        val profile = UserProfile.createDefault()
        assertEquals(0L, profile.totalGamesPlayed)
    }

    @Test
    fun `createDefault returns profile with zero questions answered`() {
        val profile = UserProfile.createDefault()
        assertEquals(0L, profile.totalQuestionCount)
    }

    @Test
    fun `createDefault returns profile with zero money won`() {
        val profile = UserProfile.createDefault()
        assertEquals(0L, profile.totalMoneyWon)
    }

    @Test
    fun `createDefault returns profile with empty avatar url`() {
        val profile = UserProfile.createDefault()
        assertEquals("", profile.avatarUrl)
    }

    @Test
    fun `data class copy works correctly`() {
        val original = UserProfile.createDefault()
        val modified = original.copy(name = "TestUser", level = 10)

        assertEquals("TestUser", modified.name)
        assertEquals(10L, modified.level)
        assertEquals(original.currentExp, modified.currentExp)
    }

    @Test
    fun `data class equals works correctly`() {
        val profile1 = UserProfile.createDefault()
        val profile2 = UserProfile.createDefault()

        assertEquals(profile1, profile2)
    }
}
