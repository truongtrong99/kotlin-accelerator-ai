package com.creative.aiquiz.domain.usecase.auth

import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.data.service.subscription.SubscriptionService
import com.creative.aiquiz.core.usecase.UseCase
import com.creative.aiquiz.data.service.sync.SyncManager
import timber.log.Timber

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
