package com.creative.aiquiz.biz.service.sync

import kotlinx.coroutines.flow.Flow

/**
 * Contract for synchronizing user data between local storage and Supabase backend.
 *
 * @see SyncState for possible sync states
 * @see SyncManagerImpl for implementation details
 */
interface SyncManager {
    /** Observable sync state flow for UI updates. */
    val syncState: Flow<SyncState>

    /** Syncs user profile between local and remote. Requires authenticated state. */
    suspend fun syncUserProfile()
}

