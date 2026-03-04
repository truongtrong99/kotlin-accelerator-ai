package com.creative.aiquiz.domain.usecase.auth

import com.creative.aiquiz.data.service.auth.AuthService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ResetPasswordUseCaseTest {

    private lateinit var authService: AuthService
    private lateinit var useCase: ResetPasswordUseCase

    @Before
    fun setUp() {
        authService = mockk(relaxed = true)
        useCase = ResetPasswordUseCase(authService)
    }

    @Test
    fun `invoke calls resetPasswordForEmail with correct email`() = runTest {
        coEvery { authService.resetPasswordForEmail("test@email.com") } returns Result.success(Unit)

        val result = useCase("test@email.com")

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { authService.resetPasswordForEmail("test@email.com") }
    }

    @Test
    fun `invoke propagates exception on failure`() = runTest {
        coEvery { authService.resetPasswordForEmail(any()) } throws RuntimeException("Reset error")

        try {
            useCase("test@email.com")
            assert(false) { "Expected exception" }
        } catch (e: RuntimeException) {
            assert(e.message == "Reset error")
        }
    }
}
