package com.creative.aiquiz.domain.usecase.auth

import com.creative.aiquiz.data.service.auth.AuthService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SignUpWithEmailUseCaseTest {

    private lateinit var authService: AuthService
    private lateinit var useCase: SignUpWithEmailUseCase

    @Before
    fun setUp() {
        authService = mockk(relaxed = true)
        useCase = SignUpWithEmailUseCase(authService)
    }

    @Test
    fun `invoke calls signUpWithEmail with correct credentials`() = runTest {
        coEvery { authService.signUpWithEmail("new@email.com", "pass123") } returns Result.success(Unit)

        val result = useCase(EmailCredentials("new@email.com", "pass123"))

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { authService.signUpWithEmail("new@email.com", "pass123") }
    }

    @Test
    fun `invoke propagates exception on failure`() = runTest {
        coEvery { authService.signUpWithEmail(any(), any()) } throws RuntimeException("Signup error")

        try {
            useCase(EmailCredentials("new@email.com", "pass123"))
            assert(false) { "Expected exception" }
        } catch (e: RuntimeException) {
            assert(e.message == "Signup error")
        }
    }
}
