package com.creative.aiquiz.domain.usecase.profile

import app.cash.turbine.test
import com.creative.aiquiz.domain.level.Rank
import com.creative.aiquiz.domain.manage.user.UserProfile
import com.creative.aiquiz.domain.manage.user.UserProfileManager
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [ObserveUserProfileUseCase].
 * Verifies user profile observation flow from UserProfileManager.
 */
class ObserveUserProfileUseCaseTest {

    private lateinit var userProfileManager: UserProfileManager
    private lateinit var useCase: ObserveUserProfileUseCase

    private val sampleProfile = UserProfile(
        name = "Test User",
        level = 10,
        currentExp = 500,
        percentage = 0.5f,
        rank = Rank.SCHOLAR,
        totalGamesPlayed = 25,
        totalQuestionCount = 250,
        totalMoneyWon = 100000,
        avatarUrl = "https://example.com/avatar.jpg"
    )

    @Before
    fun setUp() {
        userProfileManager = mockk(relaxed = true)
        useCase = ObserveUserProfileUseCase(userProfileManager)
    }

    @Test
    fun `invoke returns userProfile flow from manager`() = runTest {
        every { userProfileManager.userProfile } returns flowOf(sampleProfile)

        useCase(Unit).test {
            assertEquals(sampleProfile, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke returns default profile for new user`() = runTest {
        val defaultProfile = UserProfile.createDefault()
        every { userProfileManager.userProfile } returns flowOf(defaultProfile)

        useCase(Unit).test {
            val profile = awaitItem()
            assertEquals("0XFF", profile.name)
            assertEquals(1L, profile.level)
            assertEquals(Rank.NOVICE, profile.rank)
            awaitComplete()
        }
    }

    @Test
    fun `invoke emits profile updates in sequence`() = runTest {
        val updatedProfile = sampleProfile.copy(level = 11, rank = Rank.SCHOLAR)
        every { userProfileManager.userProfile } returns flowOf(sampleProfile, updatedProfile)

        useCase(Unit).test {
            assertEquals(sampleProfile, awaitItem())
            assertEquals(updatedProfile, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke accesses userProfileManager userProfile property`() = runTest {
        every { userProfileManager.userProfile } returns flowOf(sampleProfile)

        useCase(Unit).test {
            awaitItem()
            awaitComplete()
        }

        verify(exactly = 1) { userProfileManager.userProfile }
    }
}
