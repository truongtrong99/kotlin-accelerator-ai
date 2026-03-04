package com.creative.aiquiz.domain.usecase.auth

import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.core.usecase.UseCase

class ResetPasswordUseCase(
    private val authService: AuthService
) : UseCase<String, Result<Unit>>() {
    override suspend operator fun invoke(input: String): Result<Unit> {
        return authService.resetPasswordForEmail(input)
    }
}
