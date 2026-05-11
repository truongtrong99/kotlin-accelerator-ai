package com.creative.kta.domain.usecase.auth

import com.creative.kta.domain.service.auth.AuthService
import com.creative.kta.core.usecase.UseCase

class ResetPasswordUseCase(
    private val authService: AuthService
) : UseCase<String, Result<Unit>>() {
    override suspend operator fun invoke(input: String): Result<Unit> {
        return authService.resetPasswordForEmail(input)
    }
}
