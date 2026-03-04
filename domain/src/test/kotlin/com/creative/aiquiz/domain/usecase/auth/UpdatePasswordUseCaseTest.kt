package com.creative.aiquiz.domain.usecase.auth

import com.creative.aiquiz.data.service.auth.AuthService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UpdatePasswordUseCaseTest {

    private lateinit var authService: AuthService
    private lateinit var useCase: UpdatePasswordUseCase

    @Before
    fun setUp() {
        authService = mockk(relaxed = true)
        useCase = UpdatePasswordUseCase(authService)
    }

    @Test
    fun `invoke calls updatePassword with correct password`() = runTest {
        coEvery { authService.updatePassword("newPass123") } returns Result.success(Unit)

        val result = useCase("newPass123")

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { authService.updatePassword("newPass123") }
    }

    @Test
    fun `invoke propagates exception on failure`() = runTest {
        coEvery { authService.updatePassword(any()) } throws RuntimeException("Update error")

        try {
            useCase("newPass123")
            assert(false) { "Expected exception" }
        } catch (e: RuntimeException) {
            assert(e.message == "Update error")
        }
    }
}
