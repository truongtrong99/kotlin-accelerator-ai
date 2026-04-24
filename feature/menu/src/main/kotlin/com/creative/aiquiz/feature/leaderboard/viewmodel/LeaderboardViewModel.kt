package com.creative.aiquiz.feature.leaderboard.viewmodel

import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.core.util.toMoneyDisplay
import com.creative.aiquiz.data.repo.leaderboard.LeaderboardEntry
import com.creative.aiquiz.data.repo.leaderboard.LeaderboardRepository
import com.creative.aiquiz.data.service.auth.AuthService
import com.creative.aiquiz.data.service.auth.AuthState
import com.creative.aiquiz.data.service.auth.AuthUser
import com.creative.aiquiz.feature.leaderboard.screen.LeaderBoardListUiState
import com.creative.aiquiz.ui.component.menu.UserProfileTier
import com.creative.aiquiz.ui.component.menu.UserProfileUiState
import dev.drekt.android.DreStoreViewModel
import dev.drekt.core.SideEffectHandler
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class LeaderboardViewModel(
    reducer: LeaderboardReducer,
    private val leaderboardRepository: LeaderboardRepository,
    private val authService: AuthService,
) : DreStoreViewModel<LeaderboardState, LeaderboardAction, LeaderboardEffect, LeaderboardAsyncOp>(
    reducer = reducer,
), ILeaderboardViewModel {

    // region ViewModel-owned state (not part of DRE state)

    private val _uiEvents = MutableSharedFlow<LeaderboardUiEvent>()
    override val uiEvents: SharedFlow<LeaderboardUiEvent> = _uiEvents.asSharedFlow()

    // endregion

    // region DreStoreViewModel overrides

    override val initialState: LeaderboardState = LeaderboardState()

    override val sideEffectHandlers: List<SideEffectHandler<LeaderboardEffect>> = listOf(
        LeaderboardUiEffectHandler(_uiEvents),
    )

    // endregion

    // region Derived UI state

    override val uiState: StateFlow<LeaderboardUiState> = state.map { s ->
        when {
            s.errorMessage != null -> LeaderboardUiState.Error(s.errorMessage)
            s.leaderboard == null && !s.isRefreshing -> LeaderboardUiState.Empty
            else -> LeaderboardUiState.Success(
                leaderboard = s.leaderboard ?: LeaderBoardListUiState(
                    myProfile = null,
                    topProfiles = List(SKELETON_COUNT) { null }.toImmutableList(),
                ),
                isRefreshing = s.isRefreshing,
            )
        }
    }.distinctUntilChanged().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        LeaderboardUiState.Success(
            leaderboard = LeaderBoardListUiState(
                myProfile = null,
                topProfiles = List(SKELETON_COUNT) { null }.toImmutableList(),
            ),
            isRefreshing = true,
        ),
    )

    // endregion

    init {
        loadLeaderboard()
    }

    // region Async operations

    override suspend fun executeAsyncOp(op: LeaderboardAsyncOp, stateSnapshot: LeaderboardState) {
        when (op) {
            is LeaderboardAsyncOp.FetchLeaderboard -> fetchLeaderboard()
        }
    }

    private suspend fun fetchLeaderboard() {
        val cached = leaderboardRepository.cachedList
        if (!cached.isNullOrEmpty()) {
            dispatch(LeaderboardAction.CacheLoaded(buildLeaderboardState(cached, getCurrentAuthUser())))
        }

        leaderboardRepository.fetchLeaderboard()
            .onSuccess { entries ->
                if (entries.isEmpty()) {
                    dispatch(LeaderboardAction.FetchEmpty)
                } else {
                    dispatch(LeaderboardAction.FetchSuccess(buildLeaderboardState(entries, getCurrentAuthUser())))
                }
            }
            .onFailure { error ->
                val hasCachedData = !cached.isNullOrEmpty()
                dispatch(LeaderboardAction.FetchFailed(
                    message = error.message ?: "Failed to load leaderboard",
                    hasCachedData = hasCachedData,
                ))
            }
    }

    // endregion

    // region Public dispatch methods

    override fun loadLeaderboard() {
        dispatch(LeaderboardAction.LoadLeaderboard)
    }

    // endregion

    // region Private helpers

    private suspend fun getCurrentAuthUser(): AuthUser? {
        return when (val authState = authService.authState.first()) {
            is AuthState.Authenticated -> authState.user
            is AuthState.Guest -> null
        }
    }

    private suspend fun buildLeaderboardState(
        entries: List<LeaderboardEntry>,
        authUser: AuthUser?,
    ): LeaderBoardListUiState {
        val myRank = authUser?.uid?.let {
            leaderboardRepository.getUserRank(it).getOrNull()
        }
        return entries.toLeaderBoardListUiState(myRank, authUser)
    }

    private fun List<LeaderboardEntry>.toLeaderBoardListUiState(
        myRank: LeaderboardEntry? = null,
        authUser: AuthUser? = null,
    ): LeaderBoardListUiState {
        val myProfile = when {
            myRank != null && authUser != null -> myRank.toUserProfileUiState(
                isCurrentUser = true,
                displayName = authUser.displayName,
                displayAvatar = authUser.photoUrl,
            )
            authUser != null -> UserProfileUiState(
                name = authUser.displayName,
                level = 1L,
                avatarUrl = authUser.photoUrl.ifEmpty { null },
                tier = UserProfileTier.MY_PROFILE,
                totalMoney = 0L.toMoneyDisplay(),
            )
            else -> UserProfileUiState.DefaultMyProfile
        }
        return LeaderBoardListUiState(
            myProfile = myProfile,
            topProfiles = map { it.toUserProfileUiState() }.toImmutableList(),
        )
    }

    private fun LeaderboardEntry.toUserProfileUiState(
        isCurrentUser: Boolean = false,
        displayName: String? = null,
        displayAvatar: String? = null,
    ): UserProfileUiState {
        val tier = if (isCurrentUser) {
            UserProfileTier.MY_PROFILE
        } else {
            when (rank) {
                1L -> UserProfileTier.GOLD
                2L -> UserProfileTier.SILVER
                3L -> UserProfileTier.BRONZE
                else -> UserProfileTier.NORMAL
            }
        }
        return UserProfileUiState(
            name = displayName ?: name,
            level = level.toLong(),
            avatarUrl = displayAvatar?.ifEmpty { null } ?: avatarUrl,
            tier = tier,
            totalMoney = totalMoneyWon.toMoneyDisplay(),
        )
    }

    // endregion
}

private const val SKELETON_COUNT = 6
