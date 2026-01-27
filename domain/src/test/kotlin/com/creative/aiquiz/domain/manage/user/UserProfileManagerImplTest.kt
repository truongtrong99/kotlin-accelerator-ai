package com.creative.aiquiz.domain.manage.user

import app.cash.turbine.test
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.local.UserProfileLocal
import com.creative.aiquiz.domain.level.Rank
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [UserProfileManagerImpl].
 * Verifies profile transformation, stats update, and reset functionality.
 */
class UserProfileManagerImplTest {

    private lateinit var localDataManager: LocalDataManager
    private lateinit var manager: UserProfileManagerImpl

    private val sampleLocalProfile = UserProfileLocal(
        name = "Test User",
        level = 10,
        currentExp = 500,
        totalGamesPlayed = 25,
        totalQuestionCount = 250,
        totalMoneyWon = 100000,
        avatarUrl = "https://example.com/avatar.jpg"
    )

    @Before
    fun setUp() {
        localDataManager = mockk(relaxed = true)
        every { localDataManager.userProfile } returns flowOf(sampleLocalProfile)
        manager = UserProfileManagerImpl(localDataManager)
    }

    // ==================== userProfile Flow Tests ====================

    @Test
    fun `userProfile maps LocalProfile to UserProfile correctly`() = runTest {
        manager.userProfile.test {
            val profile = awaitItem()
            assertEquals("Test User", profile.name)
            assertEquals(10L, profile.level)
            assertEquals(500L, profile.currentExp)
            assertEquals(Rank.SCHOLAR, profile.rank)
            awaitComplete()
        }
    }

    @Test
    fun `userProfile calculates rank from level correctly`() = runTest {
        val level5Profile = sampleLocalProfile.copy(level = 5)
        every { localDataManager.userProfile } returns flowOf(level5Profile)
        manager = UserProfileManagerImpl(localDataManager)

        manager.userProfile.test {
            assertEquals(Rank.STUDENT, awaitItem().rank)
            awaitComplete()
        }
    }

    @Test
    fun `userProfile percentage is clamped between 0 and 1`() = runTest {
        manager.userProfile.test {
            val profile = awaitItem()
            assert(profile.percentage in 0f..1f)
            awaitComplete()
        }
    }

    @Test
    fun `userProfile emits updates when source changes`() = runTest {
        val updatedProfile = sampleLocalProfile.copy(level = 15)
        every { localDataManager.userProfile } returns flowOf(sampleLocalProfile, updatedProfile)
        manager = UserProfileManagerImpl(localDataManager)

        manager.userProfile.test {
            assertEquals(10L, awaitItem().level)
            assertEquals(15L, awaitItem().level)
            awaitComplete()
        }
    }

    // ==================== addGameStats Tests ====================

    @Test
    fun `addGameStats delegates to dataStore`() = runTest {
        coEvery { localDataManager.addGameStats(any(), any()) } returns Result.success(true)

        manager.addGameStats(1000, 10)

        coVerify(exactly = 1) { localDataManager.addGameStats(1000, 10) }
    }

    @Test
    fun `addGameStats passes correct parameters`() = runTest {
        coEvery { localDataManager.addGameStats(5000, 15) } returns Result.success(true)

        manager.addGameStats(5000, 15)

        coVerify { localDataManager.addGameStats(5000, 15) }
    }

    // ==================== resetToGuestDefaults Tests ====================

    @Test
    fun `resetToGuestDefaults delegates to dataStore clearUserProfile`() = runTest {
        coEvery { localDataManager.clearUserProfile() } returns Unit

        manager.resetToGuestDefaults()

        coVerify(exactly = 1) { localDataManager.clearUserProfile() }
    }
}
