package com.creative.aiquiz.data.service.sync

import kotlinx.coroutines.flow.Flow

interface SyncManager {

    val syncState: Flow<SyncState>

    suspend fun syncUserProfile()
}
