package com.creative.aiquiz.data.service.auth

import android.content.Context
import kotlinx.coroutines.flow.Flow

interface AuthService {
    val authState: Flow<AuthState>
    suspend fun loadAuthState(): AuthState?
    suspend fun signInWithGoogleCredential(context: Context, serverClientId: String): Result<Unit>
    suspend fun signUpWithEmail(email: String, password: String): Result<Unit>
    suspend fun signInWithEmail(email: String, password: String): Result<Unit>
    suspend fun resetPasswordForEmail(email: String): Result<Unit>
    suspend fun verifyRecoveryOtp(email: String, token: String): Result<Unit>
    suspend fun updatePassword(newPassword: String): Result<Unit>
    suspend fun signOut(): Result<Unit>
}
