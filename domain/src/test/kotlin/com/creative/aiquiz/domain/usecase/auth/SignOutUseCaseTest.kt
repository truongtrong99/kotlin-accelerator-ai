package com.creative.aiquiz.domain.usecase.auth

import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.data.service.auth.AuthService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SignOutUseCase].
 * Verifies sign-out clears auth and resets user profile.
 */
class SignOutUseCaseTest {

    private lateinit var authService: AuthService
    private lateinit var userProfileManager: UserProfileManager
    private lateinit var useCase: SignOutUseCase

    @Before
    fun setUp() {
        authService = mockk(relaxed = true)
        userProfileManager = mockk(relaxed = true)
        useCase = SignOutUseCase(authService, userProfileManager)
    }

    @Test
    fun `invoke calls authService signOut`() = runTest {
        useCase(Unit)

        coVerify(exactly = 1) { authService.signOut() }
    }

    @Test
    fun `invoke resets user profile to guest defaults`() = runTest {
        useCase(Unit)

        coVerify(exactly = 1) { userProfileManager.resetToGuestDefaults() }
    }

    @Test
    fun `invoke calls signOut before resetting profile`() = runTest {
        useCase(Unit)

        coVerifyOrder {
            authService.signOut()
            userProfileManager.resetToGuestDefaults()
        }
    }

    @Test
    fun `invoke propagates authService exception`() = runTest {
        val expectedException = RuntimeException("Auth error")
        coEvery { authService.signOut() } throws expectedException

        try {
            useCase(Unit)
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assert(e.message == "Auth error")
        }

        coVerify(exactly = 0) { userProfileManager.resetToGuestDefaults() }
    }

    @Test
    fun `invoke propagates userProfileManager exception`() = runTest {
        val expectedException = RuntimeException("Profile reset error")
        coEvery { userProfileManager.resetToGuestDefaults() } throws expectedException

        try {
            useCase(Unit)
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assert(e.message == "Profile reset error")
        }
    }
}
