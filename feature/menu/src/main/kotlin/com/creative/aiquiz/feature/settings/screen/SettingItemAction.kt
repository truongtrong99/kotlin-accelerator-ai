package com.creative.aiquiz.feature.settings.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import coil3.compose.AsyncImage
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Composable
fun SettingItemAction(
    modifier: Modifier = Modifier,
    uiState: SettingItem.SettingItemActionUiState,
    onClick: () -> Unit = {}
) {
    Row(
        modifier
            .background(
                color = QzdsPrimitiveColors.Grey100.copy(alpha = 0.5f),
                shape = QzdsPrimitiveShape.Md
            )
            .border(
                QzdsPrimitiveSpacing.Xxxs,
                color = QzdsPrimitiveColors.Purple100.copy(alpha = 0.3f),
                shape = QzdsPrimitiveShape.Md
            )
            .clickable(enabled = !uiState.isLoading) { onClick() }
            .padding(horizontal = QzdsPrimitiveSpacing.Sm, vertical = QzdsPrimitiveSpacing.Xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Sm)
    ) {
        Box(
            Modifier
                .size(QzdsPrimitiveIconSize.Xl)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(QzdsPrimitiveColors.Purple500, QzdsPrimitiveColors.Purple600)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = uiState.iconRes,
                contentDescription = uiState.label,
                modifier = Modifier.size(QzdsPrimitiveIconSize.SmPlus)
            )
        }

        Column(Modifier.weight(1f)) {
            Text(
                uiState.label,
                style = QzdsTheme.typography.subtitle2,
                color = QzdsPrimitiveColors.White
            )
            if (uiState.subtitle != null) {
                Text(
                    uiState.subtitle,
                    style = QzdsTheme.typography.caption1,
                    color = QzdsPrimitiveColors.White.copy(alpha = 0.7f)
                )
            }
        }

        AnimatedVisibility(
            visible = uiState.isLoading,
            enter = fadeIn(tween(QzdsPrimitiveMotion.MEDIUM)) + scaleIn(tween(QzdsPrimitiveMotion.MEDIUM), initialScale = 0.6f),
            exit = fadeOut(tween(QzdsPrimitiveMotion.SHORT)) + scaleOut(tween(QzdsPrimitiveMotion.SHORT), targetScale = 0.6f)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(QzdsPrimitiveSpacing.Lg),
                color = QzdsPrimitiveColors.Yellow500,
                strokeWidth = QzdsPrimitiveSpacing.Xxs
            )
        }
    }
}
