package com.creative.aiquiz.data.service.sync

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import com.creative.aiquiz.data.local.LocalDataManager
import com.creative.aiquiz.data.local.UserProfileLocal
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.data.service.auth.AuthUser
import com.creative.aiquiz.data.service.user.AppUser
import com.creative.aiquiz.data.service.user.UserService
import com.creative.aiquiz.data.service.user.toUpsertUserRequest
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
            // Prevent concurrent syncs
            return@withContext
        }
        val currentAuthState = authService.authState.first()
        if (currentAuthState !is AuthState.Authenticated) {
            return@withContext
        }
        val authUser = currentAuthState.user
        runCatching {
            _syncState.value = SyncState.Syncing
            val localProfile = localDataManager.userProfile.first()
            val remoteProfile = userService.fetchAppUser(authUser.uid)
            val mergedProfile = mergeProfiles(authUser, localProfile, remoteProfile)
            Timber.tag(TAG).d("-------- Sync Details Start ------")
            Timber.tag(TAG).d("Auth user: $authUser")
            Timber.tag(TAG).d("Local profile: $localProfile")
            Timber.tag(TAG).d("Remote profile: $remoteProfile")
            Timber.tag(TAG).d("Merged profile: $mergedProfile")
            Timber.tag(TAG).d("-------- Sync Details End ------")
            localDataManager.saveUserProfile(mergedProfile)
            userService.upsertUser(mergedProfile.toUpsertUserRequest(authUuid = authUser.uid,))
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
