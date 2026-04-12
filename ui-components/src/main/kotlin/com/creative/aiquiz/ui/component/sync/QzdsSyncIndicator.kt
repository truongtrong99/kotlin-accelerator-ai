package com.creative.aiquiz.ui.component.sync

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.creative.aiquiz.theme.QzdsPrimitiveBorder
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

sealed class SyncIndicatorState {
    data object Syncing : SyncIndicatorState()
    data class Success(val message: String) : SyncIndicatorState()
    data class Error(val message: String) : SyncIndicatorState()
}

@Composable
fun QzdsSyncIndicator(
    modifier: Modifier = Modifier,
    state: SyncIndicatorState
) {
    val backgroundColor by animateColorAsState(
        targetValue = when (state) {
            is SyncIndicatorState.Syncing -> QzdsPrimitiveColors.Purple500.copy(alpha = 0.9f)
            is SyncIndicatorState.Success -> QzdsPrimitiveColors.Green500.copy(alpha = 0.9f)
            is SyncIndicatorState.Error -> QzdsPrimitiveColors.Red500.copy(alpha = 0.9f)
        },
        animationSpec = tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseStandard),
        label = "syncBgColor"
    )

    val text = when (state) {
        is SyncIndicatorState.Syncing -> "Syncing..."
        is SyncIndicatorState.Success -> state.message
        is SyncIndicatorState.Error -> state.message
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = backgroundColor,
                shape = QzdsPrimitiveShape.Md
            )
            .padding(horizontal = QzdsPrimitiveSpacing.Md, vertical = QzdsPrimitiveSpacing.Sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(
                visible = state is SyncIndicatorState.Syncing,
                enter = fadeIn(tween(QzdsPrimitiveMotion.MEDIUM)) + scaleIn(tween(QzdsPrimitiveMotion.MEDIUM), initialScale = 0.6f),
                exit = fadeOut(tween(QzdsPrimitiveMotion.SHORT)) + scaleOut(tween(QzdsPrimitiveMotion.SHORT), targetScale = 0.6f)
            ) {
                Row {
                    CircularProgressIndicator(
                        modifier = Modifier.size(QzdsPrimitiveIconSize.Sm),
                        color = QzdsPrimitiveColors.White,
                        strokeWidth = QzdsPrimitiveBorder.Medium
                    )
                    Spacer(modifier = Modifier.width(QzdsPrimitiveSpacing.Sm))
                }
            }

            Text(
                text = text,
                style = QzdsTheme.typography.body2Bold,
                color = QzdsPrimitiveColors.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
private fun QzdsSyncIndicatorSyncingPreview() {
    QzdsSyncIndicator(
        state = SyncIndicatorState.Syncing
    )
}

@Preview
@Composable
private fun QzdsSyncIndicatorSuccessPreview() {
    QzdsSyncIndicator(
        state = SyncIndicatorState.Success("Synced successfully!")
    )
}

@Preview
@Composable
private fun QzdsSyncIndicatorErrorPreview() {
    QzdsSyncIndicator(
        state = SyncIndicatorState.Error("Sync failed")
    )
}
