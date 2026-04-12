package com.creative.aiquiz.domain.usecase.auth

import android.content.Context
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.data.service.auth.AuthUser
import com.creative.aiquiz.data.service.sync.SyncManager
import com.creative.aiquiz.secrets.SecretManager
import com.creative.aiquiz.secrets.StaticSecretKey
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SignInWithGoogleUseCaseTest {

    private lateinit var authService: AuthService
    private lateinit var secretManager: SecretManager
    private lateinit var syncManager: SyncManager
    private lateinit var context: Context
    private lateinit var useCase: SignInWithGoogleUseCase

    private val testClientId = "test-google-client-id-123.apps.googleusercontent.com"

    @Before
    fun setUp() {
        authService = mockk(relaxed = true)
        secretManager = mockk(relaxed = true)
        syncManager = mockk(relaxed = true)
        context = mockk(relaxed = true)
        useCase = SignInWithGoogleUseCase(authService, secretManager, syncManager)

        every { secretManager.getStaticSecret(StaticSecretKey.GOOGLE_OAUTH_CLIENT_ID) } returns testClientId
    }

    @Test
    fun `invoke retrieves Google OAuth client ID from secret manager`() = runTest {
        coEvery { authService.signInWithGoogleCredential(any(), any()) } returns Result.success(Unit)

        useCase(context)

        verify(exactly = 1) { secretManager.getStaticSecret(StaticSecretKey.GOOGLE_OAUTH_CLIENT_ID) }
    }

    @Test
    fun `invoke calls authService with context and client ID`() = runTest {
        coEvery { authService.signInWithGoogleCredential(any(), any()) } returns Result.success(Unit)

        useCase(context)

        coVerify(exactly = 1) { authService.signInWithGoogleCredential(context, testClientId) }
    }

    @Test
    fun `invoke returns success when auth service succeeds`() = runTest {
        coEvery { authService.signInWithGoogleCredential(any(), any()) } returns Result.success(Unit)

        val result = useCase(context)

        assertTrue(result.isSuccess)
    }

    @Test
    fun `invoke returns failure when auth service fails`() = runTest {
        val expectedException = RuntimeException("Google sign-in failed")
        coEvery { authService.signInWithGoogleCredential(any(), any()) } returns Result.failure(expectedException)

        val result = useCase(context)

        assertTrue(result.isFailure)
        assertEquals("Google sign-in failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke propagates exception when secret manager throws`() = runTest {
        val expectedException = RuntimeException("Secret not found")
        every { secretManager.getStaticSecret(any()) } throws expectedException

        try {
            useCase(context)
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assertEquals("Secret not found", e.message)
        }

        coVerify(exactly = 0) { authService.signInWithGoogleCredential(any(), any()) }
    }

    @Test
    fun `invoke propagates exception when auth service throws`() = runTest {
        val expectedException = RuntimeException("Network error")
        coEvery { authService.signInWithGoogleCredential(any(), any()) } throws expectedException

        try {
            useCase(context)
            assert(false) { "Expected exception to be thrown" }
        } catch (e: RuntimeException) {
            assertEquals("Network error", e.message)
        }
    }

    @Test
    fun `invoke uses correct secret key for Google OAuth`() = runTest {
        coEvery { authService.signInWithGoogleCredential(any(), any()) } returns Result.success(Unit)

        useCase(context)

        verify { secretManager.getStaticSecret(StaticSecretKey.GOOGLE_OAUTH_CLIENT_ID) }
        verify(exactly = 0) { secretManager.getStaticSecret(StaticSecretKey.SUPABASE_URL) }
        verify(exactly = 0) { secretManager.getStaticSecret(StaticSecretKey.SUPABASE_ANON_KEY) }
    }

    @Test
    fun `invoke passes empty client ID when secret manager returns empty string`() = runTest {
        every { secretManager.getStaticSecret(StaticSecretKey.GOOGLE_OAUTH_CLIENT_ID) } returns ""
        coEvery { authService.signInWithGoogleCredential(any(), any()) } returns Result.success(Unit)

        useCase(context)

        coVerify { authService.signInWithGoogleCredential(context, "") }
    }

    @Test
    fun `invoke syncs user profile on successful sign-in with authenticated state`() = runTest {
        val authUser = AuthUser(
            uid = "uid-123",
            email = "test@gmail.com",
            displayName = "John Doe",
            photoUrl = "https://photo.url/avatar.jpg",
            hasEmailProvider = false
        )
        coEvery { authService.signInWithGoogleCredential(any(), any()) } returns Result.success(Unit)
        coEvery { authService.loadAuthState() } returns AuthState.Authenticated(authUser)

        useCase(context)

        coVerify { syncManager.syncUserProfile() }
    }

    @Test
    fun `invoke does not sync profile on failed sign-in`() = runTest {
        coEvery { authService.signInWithGoogleCredential(any(), any()) } returns Result.failure(RuntimeException("fail"))

        useCase(context)

        coVerify(exactly = 0) { syncManager.syncUserProfile() }
    }
}
