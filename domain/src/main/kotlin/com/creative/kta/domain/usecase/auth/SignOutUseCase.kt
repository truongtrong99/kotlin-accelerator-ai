package com.creative.kta.domain.usecase.auth

import com.creative.kta.domain.manage.user.UserProfileManager
import com.creative.kta.domain.service.auth.AuthService
import com.creative.kta.core.usecase.UseCase

class SignOutUseCase(
    private val authService: AuthService,
    private val userProfileManager: UserProfileManager
) : UseCase<Unit, Unit>() {
    override suspend operator fun invoke(input: Unit) {
        authService.signOut()
        userProfileManager.resetToGuestDefaults()
    }
}
