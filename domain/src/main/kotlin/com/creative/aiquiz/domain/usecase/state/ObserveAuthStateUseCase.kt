package com.creative.aiquiz.domain.usecase.state

import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.core.usecase.FlowUseCase
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

class ObserveAuthStateUseCase(
    private val authService: AuthService
) : FlowUseCase<Unit, AuthState>() {
    override operator fun invoke(input: Unit): Flow<AuthState> {
        Timber.tag("ObserveAuthStateUseCase").d("Observing auth state changes")
        return authService.authState
    }
}
