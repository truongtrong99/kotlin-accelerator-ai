package com.creative.aiquiz.data.service.auth

import android.content.Context
import kotlinx.coroutines.flow.Flow

interface AuthService {
    val authState: Flow<AuthState>
    suspend fun loadAuthState(): AuthState?
    suspend fun signInWithGoogleCredential(context: Context, serverClientId: String): Result<Unit>
    suspend fun signOut(): Result<Unit>
}
