package com.creative.aiquiz.feature.menu.achievement

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.creative.aiquiz.core.util.toMoneyDisplay
import com.creative.aiquiz.core.R
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.component.dialog.QzdsDialogCard
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import com.creative.aiquiz.feature.menu.screen.MenuDialogState

@Composable
fun DailyChallengePopup(
    state: MenuDialogState.DailyChallenge,
    hazeState: HazeState,
    onPlay: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .hazeEffect(hazeState, style = defaultHazeStyle)
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        DailyChallengeContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md)
                .clickable { },
            state = state,
            onPlay = onPlay,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun DailyChallengeContent(
    modifier: Modifier,
    state: MenuDialogState.DailyChallenge,
    onPlay: () -> Unit,
    onDismiss: () -> Unit,
) {
    QzdsDialogCard(
        headerTitle = stringResource(R.string.daily_challenge).uppercase(),
        headerColor = QzdsPrimitiveColors.Yellow600,
        headerGlowColor = QzdsPrimitiveColors.Yellow100,
        headerIconRes = R.drawable.ic_bell_notification,
        modifier = modifier,
    ) {
        val statusText = if (state.isCompletedToday) {
            stringResource(R.string.daily_challenge_completed)
        } else {
            stringResource(R.string.daily_challenge_ready)
        }
        val statusColor = if (state.isCompletedToday) {
            QzdsPrimitiveColors.Green500
        } else {
            QzdsPrimitiveColors.Yellow600
        }

        Text(
            text = statusText,
            style = QzdsTheme.typography.h3,
            color = statusColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = QzdsPrimitiveSpacing.Sm),
        )

        if (state.isCompletedToday && state.todayScore > 0) {
            val scoreDisplay = remember(state.todayScore) { state.todayScore.toMoneyDisplay() }
            Text(
                text = stringResource(R.string.daily_challenge_score, scoreDisplay),
                style = QzdsTheme.typography.body1,
                color = QzdsPrimitiveColors.Black600,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = QzdsPrimitiveSpacing.Xs),
            )
        }

        Text(
            text = stringResource(R.string.daily_challenge_total, state.totalCompleted),
            style = QzdsTheme.typography.body2,
            color = QzdsPrimitiveColors.Black600,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = QzdsPrimitiveSpacing.Md),
        )

        Spacer(Modifier.height(QzdsPrimitiveSpacing.Xs))

        QzdsGameButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(QzdsPrimitiveSpacing.Xxl),
            uiState = QzdsGameButtonUiState(
                text = stringResource(R.string.play).uppercase(),
                color = QzdsPrimitiveColors.Green500,
                textGlow = true,
                isEnable = !state.isCompletedToday,
                iconRes = R.drawable.ic_play,
            ),
            onClick = onPlay,
        )

        Spacer(Modifier.height(QzdsPrimitiveSpacing.Xs))

        QzdsGameButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(QzdsPrimitiveSpacing.Xxl),
            uiState = QzdsGameButtonUiState(
                text = stringResource(R.string.close).uppercase(),
                color = QzdsPrimitiveColors.Purple500,
            ),
            onClick = onDismiss,
        )

        Spacer(Modifier.height(QzdsPrimitiveSpacing.Xs))
    }
}
