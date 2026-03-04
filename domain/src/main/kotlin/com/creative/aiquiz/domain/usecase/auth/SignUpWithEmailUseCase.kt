package com.creative.aiquiz.domain.usecase.auth

import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.core.usecase.UseCase

data class EmailCredentials(val email: String, val password: String)

class SignUpWithEmailUseCase(
    private val authService: AuthService
) : UseCase<EmailCredentials, Result<Unit>>() {
    override suspend operator fun invoke(input: EmailCredentials): Result<Unit> {
        return authService.signUpWithEmail(input.email, input.password)
    }
}
