package com.creative.aiquiz.feature.leaderboard.screen

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.leaderboard.viewmodel.ILeaderboardViewModel
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardUiEvent
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardUiState
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardViewModel
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel

@Composable
fun LeaderboardPopup(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: ILeaderboardViewModel = koinViewModel<LeaderboardViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collectLatest { event ->
            when (event) {
                is LeaderboardUiEvent.RefreshSuccess -> {
                    Toast.makeText(context.applicationContext, R.string.leaderboard_updated, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LeaderboardPopupContent(
        uiState = uiState,
        onDismiss = onDismiss,
        onRetry = viewModel::loadLeaderboard,
        onRefresh = viewModel::loadLeaderboard,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LeaderboardPopupContent(
    uiState: LeaderboardUiState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize().clickable(onClick = onDismiss)) {
        AnimatedContent(
            targetState = uiState,
            modifier = Modifier.align(Alignment.Center).fillMaxSize().safeContentPadding().padding(vertical = QzdsTheme.spacing.touchTargetMin).clickable { },
            transitionSpec = {
                fadeIn(tween(QzdsPrimitiveMotion.LONG)) togetherWith fadeOut(tween(QzdsPrimitiveMotion.LONG))
            },
            contentKey = { it::class },
            label = "leaderboard_popup_state"
        ) { state ->
            when (state) {
                is LeaderboardUiState.Empty -> {
                    LeaderBoardFrame(Modifier.fillMaxSize()) {
                        Text(
                            text = stringResource(R.string.leaderboard_empty),
                            modifier = Modifier.align(Alignment.Center),
                            style = QzdsTheme.typography.subtitle1,
                            color = QzdsPrimitiveColors.White
                        )
                    }
                }

                is LeaderboardUiState.Error -> {
                    LeaderBoardFrame(Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
                        ) {
                            Text(
                                text = state.message,
                                style = QzdsTheme.typography.subtitle1,
                                color = QzdsPrimitiveColors.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = QzdsPrimitiveSpacing.Lg)
                            )
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = QzdsPrimitiveColors.White.copy(alpha = 0.15f),
                                    contentColor = QzdsPrimitiveColors.White
                                )
                            ) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                }

                is LeaderboardUiState.Success -> {
                    PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
                        LeaderBoardList(Modifier.fillMaxSize(), state.leaderboard)
                    }
                }
            }
        }
    }
}
