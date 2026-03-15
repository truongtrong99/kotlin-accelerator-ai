package com.creative.aiquiz.feature.leaderboard.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.feature.leaderboard.viewmodel.LeaderboardUiState
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.leaderboard.LeaderBoardTopbar
import com.creative.aiquiz.ui.launcher.UniversalBackground
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.collections.immutable.toImmutableList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderBoardScreen(
    modifier: Modifier = Modifier,
    uiState: LeaderboardUiState = LeaderboardUiState.Empty,
    onNavigateBack: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val hazeState = rememberHazeState()

    Box(modifier.hazeSource(hazeState)) {
        UniversalBackground(Modifier.fillMaxWidth())

        AsyncImage(
            model = R.drawable.leader_board_mini,
            "Leaderboard header image",
            Modifier.safeContentPadding().align(Alignment.TopCenter).width(256.dp),
            contentScale = ContentScale.Inside
        )

        Column(
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().wrapContentHeight()
        ) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            LeaderBoardTopbar(
                Modifier.fillMaxWidth().padding(horizontal = QzdsPrimitiveSpacing.Sm),
                onNavigateBack
            )
        }

        when (uiState) {

            is LeaderboardUiState.Empty -> {
                Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                    Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                    Spacer(Modifier.size(QzdsPrimitiveSpacing.Giant))
                    LeaderBoardFrame(
                        Modifier.padding(bottom = QzdsPrimitiveSpacing.Md).padding(horizontal = QzdsPrimitiveSpacing.Sm)
                    ) {
                        Text(
                            text = "No leaderboard data yet",
                            modifier = Modifier.align(Alignment.Center),
                            style = QzdsTheme.typography.subtitle1,
                            color = QzdsPrimitiveColors.White
                        )
                    }
                }
            }

            is LeaderboardUiState.Error -> {
                Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                    Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                    Spacer(Modifier.size(QzdsPrimitiveSpacing.Giant))
                    LeaderBoardFrame(
                        Modifier.padding(bottom = QzdsPrimitiveSpacing.Md).padding(horizontal = QzdsPrimitiveSpacing.Sm)
                    ) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
                        ) {
                            Text(
                                text = uiState.message,
                                style = QzdsTheme.typography.subtitle1,
                                color = QzdsPrimitiveColors.White.copy(alpha = 0.8f),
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
                                Text("Retry")
                            }
                        }
                    }
                }
            }

            is LeaderboardUiState.Success -> {
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRetry,
                    modifier = Modifier.fillMaxWidth().fillMaxHeight()
                ) {
                    Box(Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                            Spacer(Modifier.size(QzdsPrimitiveSpacing.Giant))
                            LeaderBoardList(
                                Modifier.padding(bottom = QzdsPrimitiveSpacing.Md).padding(horizontal = QzdsPrimitiveSpacing.Sm),
                                uiState.leaderboard
                            )
                        }

                        uiState.errorMessage?.let { msg ->
                            Snackbar(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(QzdsPrimitiveSpacing.Md),
                                action = {
                                    TextButton(onClick = onRetry) {
                                        Text("Retry", color = SnackbarDefaults.actionColor)
                                    }
                                }
                            ) {
                                Text(msg)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun LeaderBoardScreenLoadingPreview() {
    LeaderBoardScreen(
        modifier = Modifier.fillMaxSize(),
        uiState = LeaderboardUiState.Success(
            leaderboard = LeaderBoardListUiState(
                myProfile = null,
                topProfiles = List(6) { null }.toImmutableList()
            ),
            isRefreshing = true
        )
    )
}

@Preview
@Composable
private fun LeaderBoardScreenEmptyPreview() {
    LeaderBoardScreen(
        modifier = Modifier.fillMaxSize(),
        uiState = LeaderboardUiState.Empty
    )
}

@Preview
@Composable
private fun LeaderBoardScreenErrorPreview() {
    LeaderBoardScreen(
        modifier = Modifier.fillMaxSize(),
        uiState = LeaderboardUiState.Error("Unable to connect. Please check your internet connection.")
    )
}

@Preview
@Composable
private fun LeaderBoardScreenSuccessPreview() {
    LeaderBoardScreen(
        modifier = Modifier.fillMaxSize(),
        uiState = LeaderboardUiState.Success(sampleLeaderBoardListUiState)
    )
}
