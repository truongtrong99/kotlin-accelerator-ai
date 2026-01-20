package com.creative.aiquiz.biz.usecase.profile

import app.cash.turbine.test
import com.creative.aiquiz.biz.level.Rank
import com.creative.aiquiz.biz.manage.user.UserProfile
import com.creative.aiquiz.biz.manage.user.UserProfileManager
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [ObserveUserProfileUseCase].
 *
 * Tests cover:
 * - Flow delegation to UserProfileManager
 * - Single and multiple emissions
 * - Profile data integrity
 */
class ObserveUserProfileUseCaseTest {

    private lateinit var mockUserProfileManager: UserProfileManager
    private lateinit var useCase: ObserveUserProfileUseCase

    private val sampleProfile = UserProfile(
        name = "Test User",
        level = 5,
        currentExp = 2500L,
        percentage = 0.5f,
        rank = Rank.STUDENT,
        totalGamesPlayed = 10,
        totalQuestionCount = 100,
        totalMoneyWon = 500_000L,
        avatarUrl = "https://example.com/avatar.jpg"
    )

    @Before
    fun setUp() {
        mockUserProfileManager = mockk(relaxed = true)
        useCase = ObserveUserProfileUseCase(mockUserProfileManager)
    }

    // ========== Happy Path Tests ==========

    @Test
    fun `invoke should return flow from userProfileManager`() = runTest {
        // Arrange
        every { mockUserProfileManager.userProfile } returns flowOf(sampleProfile)

        // Act
        val result = useCase(Unit)

        // Assert
        result.test {
            assertEquals(sampleProfile, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke should delegate to userProfileManager userProfile property`() = runTest {
        // Arrange
        every { mockUserProfileManager.userProfile } returns flowOf(sampleProfile)

        // Act
        useCase(Unit)

        // Assert
        verify { mockUserProfileManager.userProfile }
    }

    // ========== Multiple Emissions Tests ==========

    @Test
    fun `invoke should emit multiple profile updates`() = runTest {
        // Arrange
        val profile1 = sampleProfile.copy(level = 1)
        val profile2 = sampleProfile.copy(level = 2)
        val profile3 = sampleProfile.copy(level = 3)
        every { mockUserProfileManager.userProfile } returns flowOf(profile1, profile2, profile3)

        // Act & Assert
        useCase(Unit).test {
            assertEquals(1L, awaitItem().level)
            assertEquals(2L, awaitItem().level)
            assertEquals(3L, awaitItem().level)
            awaitComplete()
        }
    }

    @Test
    fun `invoke should emit profile changes from StateFlow`() = runTest {
        // Arrange
        val profileFlow = MutableStateFlow(sampleProfile)
        every { mockUserProfileManager.userProfile } returns profileFlow

        // Act & Assert
        useCase(Unit).test {
            assertEquals(sampleProfile, awaitItem())

            // Update profile
            val updatedProfile = sampleProfile.copy(level = 10, totalMoneyWon = 1_000_000L)
            profileFlow.value = updatedProfile
            assertEquals(updatedProfile, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ========== Profile Data Integrity Tests ==========

    @Test
    fun `invoke should preserve all profile fields`() = runTest {
        // Arrange
        val detailedProfile = UserProfile(
            name = "Detailed User",
            level = 99,
            currentExp = 99999L,
            percentage = 0.99f,
            rank = Rank.LEGEND,
            totalGamesPlayed = 1000,
            totalQuestionCount = 15000,
            totalMoneyWon = 999_999_999L,
            avatarUrl = "https://example.com/detailed-avatar.png"
        )
        every { mockUserProfileManager.userProfile } returns flowOf(detailedProfile)

        // Act & Assert
        useCase(Unit).test {
            val emitted = awaitItem()
            assertEquals("Detailed User", emitted.name)
            assertEquals(99L, emitted.level)
            assertEquals(99999L, emitted.currentExp)
            assertEquals(0.99f, emitted.percentage, 0.001f)
            assertEquals(1000L, emitted.totalGamesPlayed)
            assertEquals(15000L, emitted.totalQuestionCount)
            assertEquals(999_999_999L, emitted.totalMoneyWon)
            assertEquals("https://example.com/detailed-avatar.png", emitted.avatarUrl)
            awaitComplete()
        }
    }

    @Test
    fun `invoke should handle default profile`() = runTest {
        // Arrange
        val defaultProfile = UserProfile.createDefault()
        every { mockUserProfileManager.userProfile } returns flowOf(defaultProfile)

        // Act & Assert
        useCase(Unit).test {
            val emitted = awaitItem()
            assertEquals("0XFF", emitted.name)
            assertEquals(1L, emitted.level)
            assertEquals(0L, emitted.currentExp)
            assertEquals(0f, emitted.percentage, 0.001f)
            assertEquals(0L, emitted.totalGamesPlayed)
            assertEquals(0L, emitted.totalQuestionCount)
            assertEquals(0L, emitted.totalMoneyWon)
            assertEquals("", emitted.avatarUrl)
            awaitComplete()
        }
    }

    // ========== Edge Case Tests ==========

    @Test
    fun `invoke should handle empty avatar url`() = runTest {
        // Arrange
        val profileWithEmptyAvatar = sampleProfile.copy(avatarUrl = "")
        every { mockUserProfileManager.userProfile } returns flowOf(profileWithEmptyAvatar)

        // Act & Assert
        useCase(Unit).test {
            assertEquals("", awaitItem().avatarUrl)
            awaitComplete()
        }
    }

    @Test
    fun `invoke should handle zero stats`() = runTest {
        // Arrange
        val zeroStatsProfile = UserProfile(
            name = "New User",
            level = 1,
            currentExp = 0L,
            percentage = 0f,
            rank = Rank.NOVICE,
            totalGamesPlayed = 0,
            totalQuestionCount = 0,
            totalMoneyWon = 0L,
            avatarUrl = ""
        )
        every { mockUserProfileManager.userProfile } returns flowOf(zeroStatsProfile)

        // Act & Assert
        useCase(Unit).test {
            val emitted = awaitItem()
            assertEquals(0L, emitted.currentExp)
            assertEquals(0L, emitted.totalGamesPlayed)
            assertEquals(0L, emitted.totalQuestionCount)
            assertEquals(0L, emitted.totalMoneyWon)
            awaitComplete()
        }
    }
}
