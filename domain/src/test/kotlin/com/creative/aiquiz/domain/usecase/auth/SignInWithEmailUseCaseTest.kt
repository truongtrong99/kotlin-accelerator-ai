package com.creative.aiquiz.domain.usecase.auth

import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.sync.SyncManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SignInWithEmailUseCaseTest {

    private lateinit var authService: AuthService
    private val syncManager: SyncManager = mockk(relaxed = true)
    private lateinit var useCase: SignInWithEmailUseCase

    @Before
    fun setUp() {
        authService = mockk(relaxed = true)
        useCase = SignInWithEmailUseCase(authService, syncManager)
    }

    @Test
    fun `invoke calls signInWithEmail with correct credentials`() = runTest {
        coEvery { authService.signInWithEmail("test@email.com", "pass123") } returns Result.success(Unit)

        val result = useCase(EmailCredentials("test@email.com", "pass123"))

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { authService.signInWithEmail("test@email.com", "pass123") }
    }

    @Test
    fun `invoke propagates exception on failure`() = runTest {
        coEvery { authService.signInWithEmail(any(), any()) } throws RuntimeException("Auth error")

        try {
            useCase(EmailCredentials("test@email.com", "pass123"))
            assert(false) { "Expected exception" }
        } catch (e: RuntimeException) {
            assert(e.message == "Auth error")
        }
    }
}
