package com.creative.aiquiz.domain.usecase.auth

import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.core.usecase.UseCase

class SignOutUseCase(
    private val authService: AuthService,
    private val userProfileManager: UserProfileManager
) : UseCase<Unit, Unit>() {
    override suspend operator fun invoke(input: Unit) {
        authService.signOut()
        userProfileManager.resetToGuestDefaults()
    }
}
