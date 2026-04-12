package com.creative.aiquiz.domain.usecase.auth

import android.content.Context
import com.creative.aiquiz.core.usecase.UseCase
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.data.service.sync.SyncManager
import com.creative.aiquiz.secrets.SecretManager
import com.creative.aiquiz.secrets.StaticSecretKey

class SignInWithGoogleUseCase(
    private val authService: AuthService,
    private val secretManager: SecretManager,
    private val syncManager: SyncManager
) : UseCase<Context, Result<Unit>>() {
    override suspend operator fun invoke(input: Context): Result<Unit> {
        val serverClientId = secretManager.getStaticSecret(StaticSecretKey.GOOGLE_OAUTH_CLIENT_ID)
        val result = authService.signInWithGoogleCredential(input, serverClientId)
        if (result.isSuccess) {
            val state = authService.loadAuthState()
            if (state is AuthState.Authenticated) {
                syncManager.syncUserProfile()
            }
        }
        return result
    }
}
