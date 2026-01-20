package com.creative.aiquiz.biz.usecase.state

import app.cash.turbine.test
import com.creative.aiquiz.biz.service.auth.AuthService
import com.creative.aiquiz.biz.service.auth.AuthState
import com.creative.aiquiz.biz.service.auth.AuthUser
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [ObserveAuthStateUseCase].
 *
 * Tests cover:
 * - Flow delegation to AuthService
 * - Guest and Authenticated state emissions
 * - State transitions
 */
class ObserveAuthStateUseCaseTest {

    private lateinit var mockAuthService: AuthService
    private lateinit var useCase: ObserveAuthStateUseCase

    private val sampleAuthUser = AuthUser(
        uid = "test-uid-123",
        email = "test@example.com",
        displayName = "Test User",
        photoUrl = "https://example.com/photo.jpg"
    )

    @Before
    fun setUp() {
        mockAuthService = mockk(relaxed = true)
        useCase = ObserveAuthStateUseCase(mockAuthService)
    }

    // ========== Happy Path Tests ==========

    @Test
    fun `invoke should return flow from authService`() = runTest {
        // Arrange
        every { mockAuthService.authState } returns flowOf(AuthState.Guest)

        // Act
        val result = useCase(Unit)

        // Assert
        result.test {
            assertEquals(AuthState.Guest, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke should delegate to authService authState property`() = runTest {
        // Arrange
        every { mockAuthService.authState } returns flowOf(AuthState.Guest)

        // Act
        useCase(Unit)

        // Assert
        verify { mockAuthService.authState }
    }

    // ========== Guest State Tests ==========

    @Test
    fun `invoke should emit Guest state`() = runTest {
        // Arrange
        every { mockAuthService.authState } returns flowOf(AuthState.Guest)

        // Act & Assert
        useCase(Unit).test {
            val state = awaitItem()
            assertTrue(state is AuthState.Guest)
            awaitComplete()
        }
    }

    // ========== Authenticated State Tests ==========

    @Test
    fun `invoke should emit Authenticated state with user data`() = runTest {
        // Arrange
        val authenticatedState = AuthState.Authenticated(sampleAuthUser)
        every { mockAuthService.authState } returns flowOf(authenticatedState)

        // Act & Assert
        useCase(Unit).test {
            val state = awaitItem()
            assertTrue(state is AuthState.Authenticated)
            val authState = state as AuthState.Authenticated
            assertEquals("test-uid-123", authState.user.uid)
            assertEquals("test@example.com", authState.user.email)
            assertEquals("Test User", authState.user.displayName)
            assertEquals("https://example.com/photo.jpg", authState.user.photoUrl)
            awaitComplete()
        }
    }

    @Test
    fun `invoke should preserve all AuthUser fields`() = runTest {
        // Arrange
        val detailedUser = AuthUser(
            uid = "detailed-uid-456",
            email = "detailed@example.com",
            displayName = "Detailed User Name",
            photoUrl = "https://example.com/detailed-photo.png"
        )
        every { mockAuthService.authState } returns flowOf(AuthState.Authenticated(detailedUser))

        // Act & Assert
        useCase(Unit).test {
            val state = awaitItem() as AuthState.Authenticated
            assertEquals("detailed-uid-456", state.user.uid)
            assertEquals("detailed@example.com", state.user.email)
            assertEquals("Detailed User Name", state.user.displayName)
            assertEquals("https://example.com/detailed-photo.png", state.user.photoUrl)
            awaitComplete()
        }
    }

    // ========== State Transition Tests ==========

    @Test
    fun `invoke should emit state transitions from Guest to Authenticated`() = runTest {
        // Arrange
        val stateFlow = MutableStateFlow<AuthState>(AuthState.Guest)
        every { mockAuthService.authState } returns stateFlow

        // Act & Assert
        useCase(Unit).test {
            assertEquals(AuthState.Guest, awaitItem())

            // Simulate login
            val authenticatedState = AuthState.Authenticated(sampleAuthUser)
            stateFlow.value = authenticatedState
            assertEquals(authenticatedState, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `invoke should emit state transitions from Authenticated to Guest`() = runTest {
        // Arrange
        val authenticatedState = AuthState.Authenticated(sampleAuthUser)
        val stateFlow = MutableStateFlow<AuthState>(authenticatedState)
        every { mockAuthService.authState } returns stateFlow

        // Act & Assert
        useCase(Unit).test {
            assertTrue(awaitItem() is AuthState.Authenticated)

            // Simulate logout
            stateFlow.value = AuthState.Guest
            assertEquals(AuthState.Guest, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `invoke should emit multiple state changes`() = runTest {
        // Arrange
        val user1 = sampleAuthUser.copy(uid = "user-1")
        val user2 = sampleAuthUser.copy(uid = "user-2")
        every { mockAuthService.authState } returns flowOf(
            AuthState.Guest,
            AuthState.Authenticated(user1),
            AuthState.Guest,
            AuthState.Authenticated(user2)
        )

        // Act & Assert
        useCase(Unit).test {
            assertEquals(AuthState.Guest, awaitItem())
            assertEquals("user-1", (awaitItem() as AuthState.Authenticated).user.uid)
            assertEquals(AuthState.Guest, awaitItem())
            assertEquals("user-2", (awaitItem() as AuthState.Authenticated).user.uid)
            awaitComplete()
        }
    }

    // ========== Edge Case Tests ==========

    @Test
    fun `invoke should handle user with empty photo url`() = runTest {
        // Arrange
        val userWithEmptyPhoto = sampleAuthUser.copy(photoUrl = "")
        every { mockAuthService.authState } returns flowOf(AuthState.Authenticated(userWithEmptyPhoto))

        // Act & Assert
        useCase(Unit).test {
            val state = awaitItem() as AuthState.Authenticated
            assertEquals("", state.user.photoUrl)
            awaitComplete()
        }
    }

    @Test
    fun `invoke should handle user with empty display name`() = runTest {
        // Arrange
        val userWithEmptyName = sampleAuthUser.copy(displayName = "")
        every { mockAuthService.authState } returns flowOf(AuthState.Authenticated(userWithEmptyName))

        // Act & Assert
        useCase(Unit).test {
            val state = awaitItem() as AuthState.Authenticated
            assertEquals("", state.user.displayName)
            awaitComplete()
        }
    }
}
