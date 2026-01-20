package com.creative.aiquiz.biz.usecase.auth

import com.creative.aiquiz.biz.manage.user.UserProfileManager
import com.creative.aiquiz.biz.service.auth.AuthService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SignOutUseCase].
 *
 * Tests cover:
 * - Happy path: sign-out and profile reset
 * - Execution order verification
 * - Error propagation from dependencies
 */
class SignOutUseCaseTest {

    private lateinit var mockAuthService: AuthService
    private lateinit var mockUserProfileManager: UserProfileManager
    private lateinit var useCase: SignOutUseCase

    @Before
    fun setUp() {
        mockAuthService = mockk(relaxed = true)
        mockUserProfileManager = mockk(relaxed = true)
        useCase = SignOutUseCase(mockAuthService, mockUserProfileManager)
    }

    // ========== Happy Path Tests ==========

    @Test
    fun `invoke should call authService signOut`() = runTest {
        // Arrange
        coEvery { mockAuthService.signOut() } returns Result.success(Unit)
        coEvery { mockUserProfileManager.resetToGuestDefaults() } returns Unit

        // Act
        useCase(Unit)

        // Assert
        coVerify(exactly = 1) { mockAuthService.signOut() }
    }

    @Test
    fun `invoke should call userProfileManager resetToGuestDefaults`() = runTest {
        // Arrange
        coEvery { mockAuthService.signOut() } returns Result.success(Unit)
        coEvery { mockUserProfileManager.resetToGuestDefaults() } returns Unit

        // Act
        useCase(Unit)

        // Assert
        coVerify(exactly = 1) { mockUserProfileManager.resetToGuestDefaults() }
    }

    @Test
    fun `invoke should call signOut before resetToGuestDefaults`() = runTest {
        // Arrange
        coEvery { mockAuthService.signOut() } returns Result.success(Unit)
        coEvery { mockUserProfileManager.resetToGuestDefaults() } returns Unit

        // Act
        useCase(Unit)

        // Assert - order matters: sign out first, then reset profile
        coVerifyOrder {
            mockAuthService.signOut()
            mockUserProfileManager.resetToGuestDefaults()
        }
    }

    // ========== Error Handling Tests ==========

    @Test
    fun `invoke should propagate exception when signOut throws`() = runTest {
        // Arrange
        coEvery { mockAuthService.signOut() } throws RuntimeException("Sign-out failed")

        // Act & Assert
        val thrown = assertThrows(RuntimeException::class.java) {
            kotlinx.coroutines.test.runTest {
                useCase(Unit)
            }
        }
        assert(thrown.message == "Sign-out failed")
    }

    @Test
    fun `invoke should propagate exception when resetToGuestDefaults throws`() = runTest {
        // Arrange
        coEvery { mockAuthService.signOut() } returns Result.success(Unit)
        coEvery { mockUserProfileManager.resetToGuestDefaults() } throws RuntimeException("Reset failed")

        // Act & Assert
        val thrown = assertThrows(RuntimeException::class.java) {
            kotlinx.coroutines.test.runTest {
                useCase(Unit)
            }
        }
        assert(thrown.message == "Reset failed")
    }

    @Test
    fun `invoke should not call resetToGuestDefaults when signOut throws`() = runTest {
        // Arrange
        coEvery { mockAuthService.signOut() } throws RuntimeException("Sign-out failed")

        // Act
        try {
            useCase(Unit)
        } catch (_: RuntimeException) {
            // Expected
        }

        // Assert - resetToGuestDefaults should not be called if signOut fails
        coVerify(exactly = 0) { mockUserProfileManager.resetToGuestDefaults() }
    }

    // ========== Edge Case Tests ==========

    @Test
    fun `invoke should complete successfully when both operations succeed`() = runTest {
        // Arrange
        coEvery { mockAuthService.signOut() } returns Result.success(Unit)
        coEvery { mockUserProfileManager.resetToGuestDefaults() } returns Unit

        // Act - should not throw
        useCase(Unit)

        // Assert
        coVerify { mockAuthService.signOut() }
        coVerify { mockUserProfileManager.resetToGuestDefaults() }
    }
}
