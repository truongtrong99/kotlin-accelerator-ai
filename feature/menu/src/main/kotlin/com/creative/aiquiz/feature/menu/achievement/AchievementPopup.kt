package com.creative.aiquiz.feature.menu.achievement

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.menu.screen.BadgeUiState
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.component.dialog.QzdsDialogCard
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import kotlinx.collections.immutable.ImmutableList

@Composable
fun AchievementPopup(
    badges: ImmutableList<BadgeUiState>,
    hazeState: HazeState,
    onDismiss: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .hazeEffect(hazeState, style = defaultHazeStyle)
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        AchievementContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md)
                .clickable { },
            badges = badges,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun AchievementContent(
    modifier: Modifier,
    badges: ImmutableList<BadgeUiState>,
    onDismiss: () -> Unit,
) {
    QzdsDialogCard(
        headerTitle = stringResource(R.string.achievements).uppercase(),
        headerColor = QzdsPrimitiveColors.Purple500,
        headerGlowColor = QzdsPrimitiveColors.Purple100,
        headerIconRes = R.drawable.ic_trophy,
        modifier = modifier,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.heightIn(max = QzdsPrimitiveSpacing.MassivePlus * 3),
            horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs),
            verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs),
        ) {
            items(badges.size) { index ->
                BadgeCard(badge = badges[index])
            }
        }

        Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm))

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

@Composable
private fun BadgeCard(badge: BadgeUiState) {
    val borderColor = rarityBorderColor(badge.rarity)
    val alpha = if (badge.isUnlocked) 1f else 0.4f
    val description = if (badge.isUnlocked) badge.description else stringResource(R.string.achievement_locked)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, QzdsPrimitiveShape.Md)
            .padding(QzdsPrimitiveSpacing.Sm)
            .alpha(alpha),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xxxs),
    ) {
        Text(
            text = badge.name,
            style = QzdsTheme.typography.label,
            color = QzdsPrimitiveColors.Black900,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Text(
            text = description,
            style = QzdsTheme.typography.body2,
            color = QzdsPrimitiveColors.Black600,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

private fun rarityBorderColor(rarity: String): Color = when (rarity) {
    "RARE" -> QzdsPrimitiveColors.Blue500
    "EPIC" -> QzdsPrimitiveColors.Purple500
    else -> QzdsPrimitiveColors.Grey400 // COMMON
}
