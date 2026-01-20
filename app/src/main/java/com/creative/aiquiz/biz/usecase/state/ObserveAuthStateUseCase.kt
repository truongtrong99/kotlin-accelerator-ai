package com.creative.aiquiz.biz.usecase.state

import com.creative.aiquiz.biz.service.auth.AuthService
import com.creative.aiquiz.biz.service.auth.AuthState
import com.creative.aiquiz.biz.usecase.base.FlowUseCase
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

/**
 * UseCase for observing authentication state changes.
 * Returns Flow<AuthState> for reactive auth status updates.
 */
class ObserveAuthStateUseCase(
    private val authService: AuthService
) : FlowUseCase<Unit, AuthState>() {
    override operator fun invoke(input: Unit): Flow<AuthState> {
        Timber.tag("ObserveAuthStateUseCase").d("Observing auth state changes")
        return authService.authState
    }
}
