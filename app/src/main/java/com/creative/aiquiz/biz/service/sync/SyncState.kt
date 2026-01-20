package com.creative.aiquiz.biz.service.sync

/**
 * Created by dan on 01/01/26
 *
 * Copyright © 2026 Dan Tech. All rights reserved.
 */

sealed class SyncState {
    data object Idle : SyncState()
    data object Syncing : SyncState()
    data class Success(val message: String) : SyncState()
    data class Error(val message: String) : SyncState()
}
