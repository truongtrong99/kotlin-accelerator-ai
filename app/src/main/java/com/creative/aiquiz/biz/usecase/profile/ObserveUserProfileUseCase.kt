package com.creative.aiquiz.biz.usecase.profile

import com.creative.aiquiz.biz.manage.user.UserProfile
import com.creative.aiquiz.biz.manage.user.UserProfileManager
import com.creative.aiquiz.biz.usecase.base.FlowUseCase
import kotlinx.coroutines.flow.Flow

/**
 * UseCase for observing user profile changes.
 * Returns Flow<UserProfile> for reactive UI updates.
 */
class ObserveUserProfileUseCase(
    private val userProfileManager: UserProfileManager
) : FlowUseCase<Unit, UserProfile>() {
    override operator fun invoke(input: Unit): Flow<UserProfile> = userProfileManager.userProfile
}
