package com.creative.aiquiz.biz.usecase.auth

import com.creative.aiquiz.biz.manage.user.UserProfileManager
import com.creative.aiquiz.biz.service.auth.AuthService
import com.creative.aiquiz.biz.usecase.base.UseCase

/**
 * UseCase for user sign-out.
 * Handles both auth sign-out and profile reset to guest defaults.
 */
class SignOutUseCase(
    private val authService: AuthService,
    private val userProfileManager: UserProfileManager
) : UseCase<Unit, Unit>() {
    override suspend operator fun invoke(input: Unit) {
        authService.signOut()
        userProfileManager.resetToGuestDefaults()
    }
}
