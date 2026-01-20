package com.creative.aiquiz.biz.service.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.creative.aiquiz.biz.dispatchers.QzDispatchers
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonPrimitive
import timber.log.Timber
import java.security.MessageDigest
import java.util.UUID

/**
 * Implementation of AuthService using Supabase Auth.
 * 
 * Created by dan on 17/11/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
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
                    )
                )
            }
            else -> AuthState.Guest
        }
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
            // Parse Google ID token
            val googleIdToken = GoogleIdTokenCredential.createFrom(result.credential.data).idToken
            // Sign in with Supabase (30 second timeout)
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
