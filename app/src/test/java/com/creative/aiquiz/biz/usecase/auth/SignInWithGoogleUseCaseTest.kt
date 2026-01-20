package com.creative.aiquiz.biz.usecase.auth

import android.content.Context
import com.creative.aiquiz.biz.service.auth.AuthService
import com.creative.aiquiz.secrets.SecretManager
import com.creative.aiquiz.secrets.StaticSecretKey
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SignInWithGoogleUseCase].
 *
 * Tests cover:
 * - Happy path: successful sign-in delegation
 * - SecretManager integration for clientId retrieval
 * - Error propagation from AuthService
 */
class SignInWithGoogleUseCaseTest {

    private lateinit var mockAuthService: AuthService
    private lateinit var mockSecretManager: SecretManager
    private lateinit var mockContext: Context
    private lateinit var useCase: SignInWithGoogleUseCase

    private val testServerClientId = "test-server-client-id"

    @Before
    fun setUp() {
        mockAuthService = mockk(relaxed = true)
        mockSecretManager = mockk(relaxed = true)
        mockContext = mockk(relaxed = true)

        every {
            mockSecretManager.getStaticSecret(StaticSecretKey.GOOGLE_OAUTH_CLIENT_ID)
        } returns testServerClientId

        useCase = SignInWithGoogleUseCase(mockAuthService, mockSecretManager)
    }

    // ========== Happy Path Tests ==========

    @Test
    fun `invoke should retrieve clientId from SecretManager`() = runTest {
        // Arrange
        coEvery { mockAuthService.signInWithGoogleCredential(any(), any()) } returns Result.success(Unit)

        // Act
        useCase(mockContext)

        // Assert
        verify(exactly = 1) { mockSecretManager.getStaticSecret(StaticSecretKey.GOOGLE_OAUTH_CLIENT_ID) }
    }

    @Test
    fun `invoke should delegate to authService with clientId from SecretManager`() = runTest {
        // Arrange
        coEvery { mockAuthService.signInWithGoogleCredential(any(), any()) } returns Result.success(Unit)

        // Act
        useCase(mockContext)

        // Assert
        coVerify(exactly = 1) { mockAuthService.signInWithGoogleCredential(mockContext, testServerClientId) }
    }

    @Test
    fun `invoke should pass correct context to authService`() = runTest {
        // Arrange
        coEvery { mockAuthService.signInWithGoogleCredential(any(), any()) } returns Result.success(Unit)

        // Act
        useCase(mockContext)

        // Assert
        coVerify { mockAuthService.signInWithGoogleCredential(eq(mockContext), any()) }
    }

    // ========== Error Handling Tests ==========

    @Test
    fun `invoke should propagate exception when authService throws`() = runTest {
        // Arrange
        val expectedException = RuntimeException("Sign-in failed")
        coEvery { mockAuthService.signInWithGoogleCredential(any(), any()) } throws expectedException

        // Act & Assert
        val thrown = assertThrows(RuntimeException::class.java) {
            kotlinx.coroutines.test.runTest {
                useCase(mockContext)
            }
        }
        assert(thrown.message == "Sign-in failed")
    }

    @Test
    fun `invoke should propagate network exception from authService`() = runTest {
        // Arrange
        coEvery { mockAuthService.signInWithGoogleCredential(any(), any()) } throws java.io.IOException("Network error")

        // Act & Assert
        val thrown = assertThrows(java.io.IOException::class.java) {
            kotlinx.coroutines.test.runTest {
                useCase(mockContext)
            }
        }
        assert(thrown.message == "Network error")
    }
}
