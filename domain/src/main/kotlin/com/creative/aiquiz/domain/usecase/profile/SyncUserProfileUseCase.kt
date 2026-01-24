package com.creative.aiquiz.domain.usecase.profile

import com.creative.aiquiz.data.service.sync.SyncManager
import com.creative.aiquiz.core.usecase.UseCase

class SyncUserProfileUseCase(
    private val syncManager: SyncManager
) : UseCase<Unit, Unit>() {
    override suspend operator fun invoke(input: Unit) {
        syncManager.syncUserProfile()
    }
}
