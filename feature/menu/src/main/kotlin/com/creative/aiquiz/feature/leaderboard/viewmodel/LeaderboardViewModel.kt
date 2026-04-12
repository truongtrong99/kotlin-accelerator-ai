package com.creative.aiquiz.feature.leaderboard.viewmodel

import androidx.lifecycle.ViewModel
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
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LeaderboardViewModel(
    private val leaderboardRepository: LeaderboardRepository,
    private val authService: AuthService
) : ViewModel(), ILeaderboardViewModel {

    private val _uiState = MutableStateFlow<LeaderboardUiState>(
        LeaderboardUiState.Success(
            leaderboard = LeaderBoardListUiState(
                myProfile = null,
                topProfiles = List(SKELETON_COUNT) { null }.toImmutableList()
            ),
            isRefreshing = true
        )
    )
    override val uiState: StateFlow<LeaderboardUiState> = _uiState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<LeaderboardUiEvent>()
    override val uiEvents: SharedFlow<LeaderboardUiEvent> = _uiEvents.asSharedFlow()

    private var loadLeaderboardJob: Job? = null

    init {
        loadLeaderboard()
    }

    override fun loadLeaderboard() {
        loadLeaderboardJob?.cancel()
        loadLeaderboardJob = viewModelScope.launch {
            val cached = leaderboardRepository.cachedList
            if (!cached.isNullOrEmpty()) {
                _uiState.update {
                    LeaderboardUiState.Success(
                        leaderboard = buildLeaderboardState(cached, getCurrentAuthUser()),
                        isRefreshing = true,
                    )
                }
            } else {
                _uiState.update {
                    LeaderboardUiState.Success(
                        leaderboard = LeaderBoardListUiState(
                            myProfile = null,
                            topProfiles = List(SKELETON_COUNT) { null }.toImmutableList()
                        ),
                        isRefreshing = true
                    )
                }
            }

            leaderboardRepository.fetchLeaderboard()
                .onSuccess { entries ->
                    if (entries.isEmpty()) {
                        _uiState.update { LeaderboardUiState.Empty }
                        return@launch
                    }
                    _uiState.update {
                        LeaderboardUiState.Success(leaderboard = buildLeaderboardState(entries, getCurrentAuthUser()), isRefreshing = false)
                    }
                    _uiEvents.emit(LeaderboardUiEvent.RefreshSuccess)
                }
                .onFailure { error ->
                    _uiState.update { state ->
                        when {
                            state is LeaderboardUiState.Success &&
                                    state.leaderboard.topProfiles.any { profile -> profile != null } ->
                                state.copy(isRefreshing = false)

                            !cached.isNullOrEmpty() ->
                                (state as? LeaderboardUiState.Success)?.copy(isRefreshing = false) ?: state

                            else -> LeaderboardUiState.Error(message = error.message ?: "Failed to load leaderboard")
                        }
                    }
                }
        }
    }

    private suspend fun getCurrentAuthUser(): AuthUser? {
        return when (val state = authService.authState.first()) {
            is AuthState.Authenticated -> state.user
            is AuthState.Guest -> null
        }
    }

    private suspend fun buildLeaderboardState(
        entries: List<LeaderboardEntry>,
        authUser: AuthUser?
    ): LeaderBoardListUiState {
        val myRank = authUser?.uid?.let {
            leaderboardRepository.getUserRank(it).getOrNull()
        }
        return entries.toLeaderBoardListUiState(myRank, authUser)
    }

    private fun List<LeaderboardEntry>.toLeaderBoardListUiState(
        myRank: LeaderboardEntry? = null,
        authUser: AuthUser? = null
    ): LeaderBoardListUiState {
        val myProfile = when {
            myRank != null && authUser != null -> myRank.toUserProfileUiState(
                isCurrentUser = true,
                displayName = authUser.displayName,
                displayAvatar = authUser.photoUrl
            )
            authUser != null -> UserProfileUiState(
                name = authUser.displayName,
                level = 1L,
                avatarUrl = authUser.photoUrl.ifEmpty { null },
                tier = UserProfileTier.MY_PROFILE,
                totalMoney = 0L.toMoneyDisplay()
            )
            else -> UserProfileUiState.DefaultMyProfile
        }
        return LeaderBoardListUiState(
            myProfile = myProfile,
            topProfiles = map { it.toUserProfileUiState() }.toImmutableList()
        )
    }

    private fun LeaderboardEntry.toUserProfileUiState(
        isCurrentUser: Boolean = false,
        displayName: String? = null,
        displayAvatar: String? = null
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
            totalMoney = totalMoneyWon.toMoneyDisplay()
        )
    }
}

private const val SKELETON_COUNT = 6

sealed class LeaderboardUiEvent {
    data object RefreshSuccess : LeaderboardUiEvent()
}
