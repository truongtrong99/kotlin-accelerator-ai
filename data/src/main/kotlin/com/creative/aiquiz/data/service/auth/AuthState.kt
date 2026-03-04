package com.creative.aiquiz.data.service.auth

sealed class AuthState {
    data object Guest : AuthState()
    data class Authenticated(val user: AuthUser) : AuthState()
}

data class AuthUser(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String,
    val hasEmailProvider: Boolean = false,
)
