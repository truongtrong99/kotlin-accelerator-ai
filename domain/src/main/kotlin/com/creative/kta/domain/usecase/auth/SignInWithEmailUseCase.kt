package com.creative.kta.domain.usecase.auth

import com.creative.kta.domain.service.auth.AuthService
import com.creative.kta.domain.service.auth.AuthState
import com.creative.kta.core.usecase.UseCase
import com.creative.kta.domain.service.sync.SyncManager

class SignInWithEmailUseCase(
    private val authService: AuthService,
    private val syncManager: SyncManager
) : UseCase<EmailCredentials, Result<Unit>>() {
    override suspend operator fun invoke(input: EmailCredentials): Result<Unit> {
        val result = authService.signInWithEmail(input.email, input.password)
        if (result.isSuccess) {
            val state = authService.loadAuthState()
            if (state is AuthState.Authenticated) {
                syncManager.syncUserProfile()
            }
        }
        return result
    }
}
