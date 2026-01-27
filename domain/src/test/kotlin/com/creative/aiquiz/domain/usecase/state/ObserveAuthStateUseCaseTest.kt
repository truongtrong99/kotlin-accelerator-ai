package com.creative.aiquiz.domain.usecase.state

import app.cash.turbine.test
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.data.service.auth.AuthUser
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [ObserveAuthStateUseCase].
 * Verifies auth state observation flow from AuthService.
 */
class ObserveAuthStateUseCaseTest {

    private lateinit var authService: AuthService
    private lateinit var useCase: ObserveAuthStateUseCase

    private val sampleAuthUser = AuthUser(
        uid = "test-uid-123",
        email = "test@example.com",
        displayName = "Test User",
        photoUrl = "https://example.com/photo.jpg"
    )

    @Before
    fun setUp() {
        authService = mockk(relaxed = true)
        useCase = ObserveAuthStateUseCase(authService)
    }

    @Test
    fun `invoke returns authState flow from authService`() = runTest {
        val expectedState = AuthState.Guest
        every { authService.authState } returns flowOf(expectedState)

        val result = useCase(Unit)

        result.test {
            assertEquals(expectedState, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke returns Guest state when user is not authenticated`() = runTest {
        every { authService.authState } returns flowOf(AuthState.Guest)

        useCase(Unit).test {
            val state = awaitItem()
            assertTrue(state is AuthState.Guest)
            awaitComplete()
        }
    }

    @Test
    fun `invoke returns Authenticated state with user data`() = runTest {
        val authenticatedState = AuthState.Authenticated(sampleAuthUser)
        every { authService.authState } returns flowOf(authenticatedState)

        useCase(Unit).test {
            val state = awaitItem()
            assertTrue(state is AuthState.Authenticated)
            assertEquals(sampleAuthUser, (state as AuthState.Authenticated).user)
            awaitComplete()
        }
    }

    @Test
    fun `invoke emits multiple state changes in sequence`() = runTest {
        val states = listOf(
            AuthState.Guest,
            AuthState.Authenticated(sampleAuthUser),
            AuthState.Guest
        )
        every { authService.authState } returns flowOf(*states.toTypedArray())

        useCase(Unit).test {
            assertEquals(AuthState.Guest, awaitItem())
            assertEquals(AuthState.Authenticated(sampleAuthUser), awaitItem())
            assertEquals(AuthState.Guest, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke accesses authService authState property`() = runTest {
        every { authService.authState } returns flowOf(AuthState.Guest)

        useCase(Unit).test {
            awaitItem()
            awaitComplete()
        }

        verify(exactly = 1) { authService.authState }
    }

    @Test
    fun `invoke returns flow that can be collected multiple times`() = runTest {
        every { authService.authState } returns flowOf(AuthState.Guest)

        val flow = useCase(Unit)

        flow.test {
            assertEquals(AuthState.Guest, awaitItem())
            awaitComplete()
        }

        // Collect again
        flow.test {
            assertEquals(AuthState.Guest, awaitItem())
            awaitComplete()
        }
    }
}
