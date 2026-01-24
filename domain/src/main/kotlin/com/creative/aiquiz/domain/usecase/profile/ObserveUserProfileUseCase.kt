package com.creative.aiquiz.domain.usecase.profile

import com.creative.aiquiz.domain.manage.user.UserProfile
import com.creative.aiquiz.domain.manage.user.UserProfileManager
import com.creative.aiquiz.core.usecase.FlowUseCase
import kotlinx.coroutines.flow.Flow

class ObserveUserProfileUseCase(
    private val userProfileManager: UserProfileManager
) : FlowUseCase<Unit, UserProfile>() {
    override operator fun invoke(input: Unit): Flow<UserProfile> = userProfileManager.userProfile
}
