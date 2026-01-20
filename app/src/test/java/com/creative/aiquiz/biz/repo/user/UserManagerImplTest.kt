package com.creative.aiquiz.biz.repo.user

import app.cash.turbine.test
import com.creative.aiquiz.biz.level.LevelConfig
import com.creative.aiquiz.biz.manage.user.UserProfileManager
import com.creative.aiquiz.biz.manage.user.UserProfileManagerImpl
import com.creative.aiquiz.biz.manage.local.LocalDataManager
import com.creative.aiquiz.biz.manage.local.UserProfileLocal
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Created by dan on 14/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

class UserManagerImplTest {

    private lateinit var mockDataStore: LocalDataManager
    private lateinit var userProfileManager: UserProfileManager

    // Sample test data
    private val sampleUserProfileLocal = UserProfileLocal(
        name = "TestUser",
        level = 1,
        currentExp = 0L,
        totalGamesPlayed = 0,
        totalQuestionCount = 0,
        totalMoneyWon = 0,
        avatarUrl = "https://example.com/avatar.jpg"
    )

    private val sampleUserProfileLocalLevel5 = UserProfileLocal(
        name = "ProPlayer",
        level = 5,
        currentExp = 27_500L, // ~50% progress toward next level (expRequired ~55K)
        totalGamesPlayed = 25,
        totalQuestionCount = 375,
        totalMoneyWon = 50_000_000L,
        avatarUrl = "https://example.com/pro-avatar.jpg"
    )

    @Before
    fun setUp() {
        mockDataStore = mockk(relaxed = true)
        // Note: userProfileManager is created in each test after setting up the mock flow
    }

    @After
    fun tearDown() {
        // Clean up resources after each test
    }

    /**
     * Helper function to create UserProfileManager with mocked DataStore flow
     */
    private fun createUserManagerWithFlow(userProfileLocal: UserProfileLocal): UserProfileManager {
        coEvery { mockDataStore.userProfile } returns flowOf(userProfileLocal)
        return UserProfileManagerImpl(mockDataStore)
    }

    /**
     * Helper function to create UserProfileManager with multiple emissions
     */
    private fun createUserManagerWithMultipleEmissions(vararg profiles: UserProfileLocal): UserProfileManager {
        coEvery { mockDataStore.userProfile } returns flowOf(*profiles)
        return UserProfileManagerImpl(mockDataStore)
    }

    // ========== Happy Path Tests ==========

    @Test
    fun `userProfile should emit transformed UserProfile from DataStore`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocal)

        // When/Then
        userProfileManager.userProfile.test {
            val userProfile = awaitItem()

            // Verify transformation
            assertEquals("Name should match", sampleUserProfileLocal.name, userProfile.name)
            assertEquals("Level should match", sampleUserProfileLocal.level, userProfile.level)
            assertEquals("Total games played should match", sampleUserProfileLocal.totalGamesPlayed, userProfile.totalGamesPlayed)
            assertEquals("Total question count should match", sampleUserProfileLocal.totalQuestionCount, userProfile.totalQuestionCount)
            assertEquals("Total money won should match", sampleUserProfileLocal.totalMoneyWon, userProfile.totalMoneyWon)
            assertEquals("Avatar URL should match", sampleUserProfileLocal.avatarUrl, userProfile.avatarUrl)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `userProfile should calculate correct percentage for level progression`() = runTest {
        // Given
        val level = 2L
        val currentExp = 20_000L // ~50% of expRequired (40K for level 2→3)
        // New formula: getExpRequiredForLevel(level) returns XP to advance FROM level to next
        val expRequiredForNextLevel = LevelConfig.getExpRequiredForLevel(level)
        val expectedPercentage = (currentExp / expRequiredForNextLevel.toFloat()).coerceIn(0f, 1f)

        val userProfileLocal = UserProfileLocal(
            name = "TestUser",
            level = level,
            currentExp = currentExp,
            totalGamesPlayed = 5,
            totalQuestionCount = 75,
            totalMoneyWon = 5_000_000L,
            avatarUrl = ""
        )

        userProfileManager = createUserManagerWithFlow(userProfileLocal)

        // When/Then
        userProfileManager.userProfile.test {
            val userProfile = awaitItem()

            assertEquals("Percentage should be calculated correctly", expectedPercentage, userProfile.percentage, 0.001f)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addGameStats should delegate to DataStore with correct parameters`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocal)
        val moneyWon = 10_000_000L
        val questionCount = 15L
        coEvery { mockDataStore.addGameStats(moneyWon, questionCount) } returns Result.success(true)

        // When
        val result = userProfileManager.addGameStats(moneyWon, questionCount)

        // Then
        coVerify(exactly = 1) { mockDataStore.addGameStats(moneyWon, questionCount) }
        assertTrue("Should return success result", result.isSuccess)
        assertEquals("Should return true", true, result.getOrNull())
    }

    @Test
    fun `userProfile should emit multiple updates as DataStore changes`() = runTest {
        // Given
        val initialProfile = sampleUserProfileLocal
        val updatedProfile = sampleUserProfileLocal.copy(
            totalGamesPlayed = 1,
            totalQuestionCount = 15,
            totalMoneyWon = 5_000_000L,
            currentExp = 5_000_000L
        )

        userProfileManager = createUserManagerWithMultipleEmissions(initialProfile, updatedProfile)

        // When/Then
        userProfileManager.userProfile.test {
            val first = awaitItem()
            assertEquals("First emission should have 0 games played", 0L, first.totalGamesPlayed)

            val second = awaitItem()
            assertEquals("Second emission should have 1 game played", 1L, second.totalGamesPlayed)
            assertEquals("Second emission should have 15 questions", 15L, second.totalQuestionCount)
            assertEquals("Second emission should have 5M money won", 5_000_000L, second.totalMoneyWon)

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Edge Case Tests ==========

    @Test
    fun `userProfile should handle zero experience correctly`() = runTest {
        // Given
        val userProfileLocal = sampleUserProfileLocal.copy(currentExp = 0L)
        userProfileManager = createUserManagerWithFlow(userProfileLocal)

        // When/Then
        userProfileManager.userProfile.test {
            val userProfile = awaitItem()

            assertEquals("Percentage should be 0 for zero exp", 0f, userProfile.percentage, 0.001f)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `userProfile should handle minimum level correctly`() = runTest {
        // Given
        val userProfileLocal = sampleUserProfileLocal.copy(level = LevelConfig.MIN_LEVEL)
        userProfileManager = createUserManagerWithFlow(userProfileLocal)

        // When/Then
        userProfileManager.userProfile.test {
            val userProfile = awaitItem()

            assertEquals("Level should be minimum level", LevelConfig.MIN_LEVEL, userProfile.level)
            assertNotNull("UserProfile should not be null", userProfile)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `userProfile should handle high level correctly`() = runTest {
        // Given
        val highLevel = 50L
        val userProfileLocal = sampleUserProfileLocal.copy(
            level = highLevel,
            currentExp = 1_000_000_000L
        )
        userProfileManager = createUserManagerWithFlow(userProfileLocal)

        // When/Then
        userProfileManager.userProfile.test {
            val userProfile = awaitItem()

            assertEquals("Level should be high level", highLevel, userProfile.level)
            assertTrue("Percentage should be between 0 and 1", userProfile.percentage >= 0f && userProfile.percentage <= 1f)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `userProfile should handle empty avatar URL`() = runTest {
        // Given
        val userProfileLocal = sampleUserProfileLocal.copy(avatarUrl = "")
        userProfileManager = createUserManagerWithFlow(userProfileLocal)

        // When/Then
        userProfileManager.userProfile.test {
            val userProfile = awaitItem()

            assertEquals("Avatar URL should be empty string", "", userProfile.avatarUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addGameStats should handle zero money won`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocal)
        val moneyWon = 0L
        val questionCount = 5L
        coEvery { mockDataStore.addGameStats(moneyWon, questionCount) } returns Result.success(true)

        // When
        val result = userProfileManager.addGameStats(moneyWon, questionCount)

        // Then
        coVerify(exactly = 1) { mockDataStore.addGameStats(moneyWon, questionCount) }
        assertTrue("Should return success for zero money", result.isSuccess)
    }

    @Test
    fun `addGameStats should handle zero question count`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocal)
        val moneyWon = 1_000_000L
        val questionCount = 0L
        coEvery { mockDataStore.addGameStats(moneyWon, questionCount) } returns Result.success(true)

        // When
        val result = userProfileManager.addGameStats(moneyWon, questionCount)

        // Then
        coVerify(exactly = 1) { mockDataStore.addGameStats(moneyWon, questionCount) }
        assertTrue("Should return success for zero questions", result.isSuccess)
    }

    @Test
    fun `addGameStats should handle both zero values`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocal)
        val moneyWon = 0L
        val questionCount = 0L
        coEvery { mockDataStore.addGameStats(moneyWon, questionCount) } returns Result.success(true)

        // When
        val result = userProfileManager.addGameStats(moneyWon, questionCount)

        // Then
        coVerify(exactly = 1) { mockDataStore.addGameStats(moneyWon, questionCount) }
        assertTrue("Should return success for both zero", result.isSuccess)
    }

    @Test
    fun `addGameStats should handle large money values`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocal)
        val moneyWon = 1_000_000_000_000L // 1 trillion
        val questionCount = 15L
        coEvery { mockDataStore.addGameStats(moneyWon, questionCount) } returns Result.success(true)

        // When
        val result = userProfileManager.addGameStats(moneyWon, questionCount)

        // Then
        coVerify(exactly = 1) { mockDataStore.addGameStats(moneyWon, questionCount) }
        assertTrue("Should handle large money values", result.isSuccess)
    }

    @Test
    fun `addGameStats should handle large question count`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocal)
        val moneyWon = 10_000_000L
        val questionCount = 1000L
        coEvery { mockDataStore.addGameStats(moneyWon, questionCount) } returns Result.success(true)

        // When
        val result = userProfileManager.addGameStats(moneyWon, questionCount)

        // Then
        coVerify(exactly = 1) { mockDataStore.addGameStats(moneyWon, questionCount) }
        assertTrue("Should handle large question count", result.isSuccess)
    }

    // ========== Error Case Tests ==========

    @Test
    fun `addGameStats should propagate failure from DataStore`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocal)
        val moneyWon = 10_000_000L
        val questionCount = 15L
        val error = Exception("DataStore error")
        coEvery { mockDataStore.addGameStats(moneyWon, questionCount) } returns Result.failure(error)

        // When
        val result = userProfileManager.addGameStats(moneyWon, questionCount)

        // Then
        assertTrue("Should return failure result", result.isFailure)
        assertEquals("Should propagate error message", error, result.exceptionOrNull())
    }

    // ========== Data Integrity Tests ==========

    @Test
    fun `userProfile transformation should preserve all UserProfileLocal fields`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocalLevel5)

        // When/Then
        userProfileManager.userProfile.test {
            val userProfile = awaitItem()

            // Verify all fields are correctly transformed
            assertEquals("Name should be preserved", sampleUserProfileLocalLevel5.name, userProfile.name)
            assertEquals("Level should be preserved", sampleUserProfileLocalLevel5.level, userProfile.level)
            assertEquals("Total games played should be preserved", sampleUserProfileLocalLevel5.totalGamesPlayed, userProfile.totalGamesPlayed)
            assertEquals("Total question count should be preserved", sampleUserProfileLocalLevel5.totalQuestionCount, userProfile.totalQuestionCount)
            assertEquals("Total money won should be preserved", sampleUserProfileLocalLevel5.totalMoneyWon, userProfile.totalMoneyWon)
            assertEquals("Avatar URL should be preserved", sampleUserProfileLocalLevel5.avatarUrl, userProfile.avatarUrl)

            // Verify percentage calculation (new formula: getExpRequiredForLevel(level) returns XP to advance FROM level)
            val expectedPercentage = (sampleUserProfileLocalLevel5.currentExp / LevelConfig.getExpRequiredForLevel(sampleUserProfileLocalLevel5.level).toFloat()).coerceIn(0f, 1f)
            assertEquals("Percentage should be calculated from currentExp", expectedPercentage, userProfile.percentage, 0.001f)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `userProfile should handle percentage calculation for level at exact exp threshold`() = runTest {
        // Given
        val level = 3L
        val expRequired = LevelConfig.getExpRequiredForLevel(level) // XP to advance FROM level 3
        val userProfileLocal = sampleUserProfileLocal.copy(
            level = level,
            currentExp = expRequired // Exactly at threshold
        )
        userProfileManager = createUserManagerWithFlow(userProfileLocal)

        // When/Then
        userProfileManager.userProfile.test {
            val userProfile = awaitItem()

            assertEquals("Percentage should be 1.0 at exact threshold", 1.0f, userProfile.percentage, 0.001f)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `userProfile should handle percentage calculation for halfway to next level`() = runTest {
        // Given
        val level = 4L
        val expRequired = LevelConfig.getExpRequiredForLevel(level) // XP to advance FROM level 4
        val halfwayExp = expRequired / 2
        val userProfileLocal = sampleUserProfileLocal.copy(
            level = level,
            currentExp = halfwayExp
        )
        userProfileManager = createUserManagerWithFlow(userProfileLocal)

        // When/Then
        userProfileManager.userProfile.test {
            val userProfile = awaitItem()

            assertTrue("Percentage should be approximately 0.5", userProfile.percentage > 0.4f && userProfile.percentage < 0.6f)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `userProfile should not be null for any valid UserProfileLocal`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocal)

        // When/Then
        userProfileManager.userProfile.test {
            val userProfile = awaitItem()

            assertNotNull("UserProfile should never be null", userProfile)
            assertNotNull("Name should not be null", userProfile.name)
            assertNotNull("Avatar URL should not be null", userProfile.avatarUrl)

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Concurrency Tests ==========

    @Test
    fun `userProfile should handle rapid successive emissions from DataStore`() = runTest {
        // Given
        val profiles = (1..10).map { index ->
            sampleUserProfileLocal.copy(
                totalGamesPlayed = index.toLong(),
                totalMoneyWon = index * 1_000_000L
            )
        }
        userProfileManager = createUserManagerWithMultipleEmissions(*profiles.toTypedArray())

        // When/Then
        userProfileManager.userProfile.test {
            profiles.forEachIndexed { index, expected ->
                val userProfile = awaitItem()
                assertEquals("Emission $index should have correct games played", expected.totalGamesPlayed, userProfile.totalGamesPlayed)
                assertEquals("Emission $index should have correct money won", expected.totalMoneyWon, userProfile.totalMoneyWon)
            }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addGameStats should be called multiple times sequentially without issues`() = runTest {
        // Given
        userProfileManager = createUserManagerWithFlow(sampleUserProfileLocal)
        coEvery { mockDataStore.addGameStats(any(), any()) } returns Result.success(true)

        // When
        val result1 = userProfileManager.addGameStats(1_000_000L, 5L)
        val result2 = userProfileManager.addGameStats(2_000_000L, 10L)
        val result3 = userProfileManager.addGameStats(3_000_000L, 15L)

        // Then
        assertTrue("First call should succeed", result1.isSuccess)
        assertTrue("Second call should succeed", result2.isSuccess)
        assertTrue("Third call should succeed", result3.isSuccess)
        coVerify(exactly = 3) { mockDataStore.addGameStats(any(), any()) }
    }
}
