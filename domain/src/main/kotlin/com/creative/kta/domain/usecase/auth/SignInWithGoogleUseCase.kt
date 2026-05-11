package com.creative.kta.domain.usecase.auth

import android.content.Context
import com.creative.kta.core.usecase.UseCase
import com.creative.kta.domain.service.auth.AuthService
import com.creative.kta.domain.service.auth.AuthState
import com.creative.kta.domain.service.sync.SyncManager
import com.creative.kta.secrets.SecretManager
import com.creative.kta.secrets.StaticSecretKey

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
