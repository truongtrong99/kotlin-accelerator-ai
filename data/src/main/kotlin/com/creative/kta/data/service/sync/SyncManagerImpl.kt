package com.creative.kta.data.service.sync

import com.creative.kta.core.dispatchers.QzDispatchers
import com.creative.kta.domain.local.LocalDataManager
import com.creative.kta.domain.local.UserProfileLocal
import com.creative.kta.domain.service.auth.AuthService
import com.creative.kta.domain.service.auth.AuthState
import com.creative.kta.domain.service.auth.AuthUser
import com.creative.kta.domain.service.sync.SyncManager
import com.creative.kta.domain.service.sync.SyncState
import com.creative.kta.data.service.user.AppUser
import com.creative.kta.data.service.user.UserService
import com.creative.kta.data.service.user.toUpsertUserRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import timber.log.Timber

class SyncManagerImpl(
    private val authService: AuthService,
    private val userService: UserService,
    private val localDataManager: LocalDataManager,
    private val dispatchers: QzDispatchers,
) : SyncManager {

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    override val syncState: Flow<SyncState> = _syncState

    override suspend fun syncUserProfile() = withContext(dispatchers.io) {
        if (_syncState.value == SyncState.Syncing) {
            Timber.tag(TAG).d("Sync already in progress, skipping new sync request")
            return@withContext
        }
        val currentAuthState = authService.loadAuthState()
        Timber.tag(TAG).d("Starting user profile sync $currentAuthState")
        if (currentAuthState !is AuthState.Authenticated) {
            Timber.tag(TAG).d("User not authenticated, skipping profile sync")
            return@withContext
        }
        val authUser = currentAuthState.user
        Timber.tag(TAG).d("Auth user: $authUser")
        runCatching {
            _syncState.value = SyncState.Syncing
            val localProfile = localDataManager.userProfile.first()
            Timber.tag(TAG).d("Fetched local profile: $localProfile")
            val remoteProfile = userService.fetchAppUser(authUser.uid)
            Timber.tag(TAG).d("Fetched remote profile: $remoteProfile")
            val mergedProfile = mergeProfiles(authUser, localProfile, remoteProfile)
            Timber.tag(TAG).d("-------- Sync Details Start ------")
            Timber.tag(TAG).d("Merged profile: $mergedProfile")
            Timber.tag(TAG).d("-------- Sync Details End ------")
            localDataManager.saveUserProfile(mergedProfile)
            userService.upsertUser(mergedProfile.toUpsertUserRequest(authUuid = authUser.uid))
        }.fold(
            {
                Timber.tag(TAG).d("User profile sync successful")
                _syncState.value = SyncState.Success("Profile synced to server")
            },
            { e ->
                Timber.tag(TAG).e(e)
                _syncState.value = SyncState.Error(e.message ?: "Sync failed")
            }
        )
    }

    internal fun mergeProfiles(
        authUser: AuthUser?,
        localProfile: UserProfileLocal,
        remoteProfile: AppUser?,
    ): UserProfileLocal {
        if (authUser == null) return localProfile.copy()

        if (remoteProfile == null) return localProfile.copy(
            name = authUser.displayName,
            avatarUrl = authUser.photoUrl
        )

        val useRemote = remoteProfile.totalMoneyWon >= localProfile.totalMoneyWon

        return if (useRemote) {
            localProfile.copy(
                name = remoteProfile.name,
                avatarUrl = remoteProfile.avatarUrl,
                level = remoteProfile.level.toLong(),
                currentExp = remoteProfile.currentExp.toLong(),
                totalGamesPlayed = remoteProfile.totalGamesPlayed.toLong(),
                totalQuestionCount = remoteProfile.totalQuestionCount.toLong(),
                totalMoneyWon = remoteProfile.totalMoneyWon
            )
        } else {
            localProfile.copy(
                name = remoteProfile.name,
                avatarUrl = remoteProfile.avatarUrl
            )
        }
    }

    companion object {
        private const val TAG = "SyncManagerImpl"
    }
}
