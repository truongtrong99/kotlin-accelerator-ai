package com.creative.aiquiz.biz.usecase.auth

import android.content.Context
import com.creative.aiquiz.biz.service.auth.AuthService
import com.creative.aiquiz.secrets.SecretManager
import com.creative.aiquiz.secrets.StaticSecretKey
import com.creative.aiquiz.biz.usecase.base.UseCase

/**
 * UseCase for Google OAuth sign-in via Supabase.
 * Retrieves OAuth client ID from SecretManager internally.
 */
class SignInWithGoogleUseCase(
    private val authService: AuthService,
    private val secretManager: SecretManager
) : UseCase<Context, Result<Unit>>() {
    override suspend operator fun invoke(input: Context): Result<Unit> {
        val serverClientId = secretManager.getStaticSecret(StaticSecretKey.GOOGLE_OAUTH_CLIENT_ID)
        return authService.signInWithGoogleCredential(input, serverClientId)
    }
}
