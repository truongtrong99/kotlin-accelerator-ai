package com.creative.aiquiz.biz.service.auth

/**
 * Created by dan on 17/11/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

sealed class AuthState {
    data object Guest : AuthState()
    data class Authenticated(val user: AuthUser) : AuthState()
}

data class AuthUser(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String,
)
