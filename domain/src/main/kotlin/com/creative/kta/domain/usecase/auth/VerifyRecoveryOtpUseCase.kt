package com.creative.kta.domain.usecase.auth

import com.creative.kta.core.usecase.UseCase
import com.creative.kta.domain.service.auth.AuthService

data class RecoveryOtpCredentials(val email: String, val token: String)

class VerifyRecoveryOtpUseCase(
    private val authService: AuthService
) : UseCase<RecoveryOtpCredentials, Result<Unit>>() {
    override suspend operator fun invoke(input: RecoveryOtpCredentials): Result<Unit> {
        return authService.verifyRecoveryOtp(input.email, input.token)
    }
}
