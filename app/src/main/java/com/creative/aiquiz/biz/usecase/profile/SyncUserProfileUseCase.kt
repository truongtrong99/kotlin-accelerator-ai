package com.creative.aiquiz.biz.usecase.profile

import com.creative.aiquiz.biz.service.sync.SyncManager
import com.creative.aiquiz.biz.usecase.base.UseCase

/**
 * UseCase for syncing user profile between local and remote.
 * Typically triggered after authentication.
 */
class SyncUserProfileUseCase(
    private val syncManager: SyncManager
) : UseCase<Unit, Unit>() {
    override suspend operator fun invoke(input: Unit) {
        syncManager.syncUserProfile()
    }
}
