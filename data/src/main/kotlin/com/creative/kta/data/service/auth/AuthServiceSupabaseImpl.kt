package com.creative.kta.data.service.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.domain.service.auth.AuthService
import com.creative.kta.domain.service.auth.AuthState
import com.creative.kta.domain.service.auth.AuthUser
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonPrimitive
import timber.log.Timber
import java.security.MessageDigest
import java.util.UUID

class AuthServiceSupabaseImpl(
    private val supabaseClient: SupabaseClient,
    private val dispatchers: QzDispatchers
) : AuthService {

    override val authState: Flow<AuthState> = supabaseClient.auth.sessionStatus.map {
        when (it) {
            is SessionStatus.Authenticated -> {
                val user = it.session.user ?: return@map AuthState.Guest
                AuthState.Authenticated(
                    AuthUser(
                        uid = user.id,
                        email = user.email.orEmpty(),
                        displayName = user.userMetadata?.get("full_name")?.jsonPrimitive?.content.orEmpty(),
                        photoUrl = user.userMetadata?.get("avatar_url")?.jsonPrimitive?.content.orEmpty(),
                        hasEmailProvider = user.hasEmailProvider(),
                    )
                )
            }
            else -> AuthState.Guest
        }
    }

    override suspend fun loadAuthState(): AuthState? = withContext(dispatchers.io) {
        runCatching {
            val user = supabaseClient.auth.currentSessionOrNull()?.user ?: return@withContext AuthState.Guest
            AuthState.Authenticated(
                AuthUser(
                    uid = user.id,
                    email = user.email.orEmpty(),
                    displayName = user.userMetadata?.get("full_name")?.jsonPrimitive?.content.orEmpty(),
                    photoUrl = user.userMetadata?.get("avatar_url")?.jsonPrimitive?.content.orEmpty(),
                    hasEmailProvider = user.hasEmailProvider(),
                )
            )
        }.fold(
            {
                Timber.tag(TAG).d("Successfully loaded auth state")
                it
            }, {
                Timber.tag(TAG).e(it, "Failed to load auth state")
                null
            }
        )
    }

    companion object Companion {
        private const val TAG = "AuthServiceSupabaseImpl"
    }

    override suspend fun signInWithGoogleCredential(context: Context, serverClientId: String) = withContext(dispatchers.io) {
        runCatching {
            val credentialManager = CredentialManager.create(context)
            // Generate a nonce and hash it with SHA-256
            val rawNonce = UUID.randomUUID().toString()
            val bytes = rawNonce.toByteArray()
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(bytes)
            val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }

            // Build Google ID option with nonce
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setNonce(hashedNonce)
                .build()

            // Create credential request
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            // Get credential from Google
            val result = credentialManager.getCredential(
                request = request,
                context = context,
            )

            val googleIdToken = GoogleIdTokenCredential.createFrom(result.credential.data).idToken

            supabaseClient.auth.signInWith(IDToken) {
                idToken = googleIdToken
                provider = Google
                nonce = rawNonce
            }
        }.fold({
            Result.success(Unit)
        }, {
            Timber.tag(TAG).e(it, "Sign in with Google credential failed")
            Result.failure(it)
        })
    }

    override suspend fun signUpWithEmail(email: String, password: String) = withContext(dispatchers.io) {
        runCatching {
            supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
        }.fold({
            Result.success(Unit)
        }, {
            Timber.tag(TAG).e(it, "Sign up with email failed")
            Result.failure(it)
        })
    }

    override suspend fun signInWithEmail(email: String, password: String) = withContext(dispatchers.io) {
        runCatching {
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        }.fold({
            Result.success(Unit)
        }, {
            Timber.tag(TAG).e(it, "Sign in with email failed")
            Result.failure(it)
        })
    }

    override suspend fun resetPasswordForEmail(email: String) = withContext(dispatchers.io) {
        runCatching {
            supabaseClient.auth.resetPasswordForEmail(email)
        }.fold({
            Result.success(Unit)
        }, {
            Timber.tag(TAG).e(it, "Reset password failed")
            Result.failure(it)
        })
    }

    override suspend fun verifyRecoveryOtp(email: String, token: String) = withContext(dispatchers.io) {
        runCatching {
            supabaseClient.auth.verifyEmailOtp(
                type = OtpType.Email.RECOVERY,
                email = email,
                token = token
            )
        }.fold({
            Result.success(Unit)
        }, {
            Timber.tag(TAG).e(it, "Verify recovery OTP failed")
            Result.failure(it)
        })
    }

    override suspend fun updatePassword(newPassword: String) = withContext(dispatchers.io) {
        runCatching {
            supabaseClient.auth.updateUser {
                this.password = newPassword
            }
        }.fold({
            Result.success(Unit)
        }, {
            Timber.tag(TAG).e(it, "Update password failed")
            Result.failure(it)
        })
    }

    override suspend fun signOut() = withContext(dispatchers.io) {
        runCatching {
            supabaseClient.auth.signOut()
        }.fold(
            {
                Result.success(Unit)
            }, {
                Timber.tag(TAG).e(it, "Sign out failed")
                Result.failure(it)
            }
        )
    }
}

private fun io.github.jan.supabase.auth.user.UserInfo.hasEmailProvider(): Boolean {
    return identities?.any { it.provider == "email" } == true
        || (identities == null && appMetadata?.get("provider")?.jsonPrimitive?.content == "email")
}
