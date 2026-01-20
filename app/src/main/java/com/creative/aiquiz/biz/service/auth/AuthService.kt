package com.creative.aiquiz.biz.service.auth

import android.content.Context
import kotlinx.coroutines.flow.Flow

/**
 * Remote authentication manager contract.
 * Manages Google OAuth and Supabase session.
 * 
 * Created by dan on 17/11/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

interface AuthService {
    val authState: Flow<AuthState>
    suspend fun signInWithGoogleCredential(context: Context, serverClientId: String): Result<Unit>
    suspend fun signOut(): Result<Unit>
}
