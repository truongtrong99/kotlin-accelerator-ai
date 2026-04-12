package com.creative.aiquiz.feature.menu.viewmodel

import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.domain.manage.user.UserProfile

internal data class MenuBizData(
    val authState: AuthState = AuthState.Guest,
    val userProfile: UserProfile = UserProfile.createDefault(),
)
