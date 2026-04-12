package com.creative.aiquiz.data.service.auth

import androidx.compose.runtime.Stable

@Stable
sealed class AuthState {
    @Stable
    data object Guest : AuthState()
    @Stable
    data class Authenticated(val user: AuthUser) : AuthState()
}

@Stable
data class AuthUser(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String,
    val hasEmailProvider: Boolean = false,
)
