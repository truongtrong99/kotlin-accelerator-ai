package com.creative.aiquiz.feature.menu.achievement

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.creative.aiquiz.ui.launcher.popup.defaultHazeStyle
import com.creative.aiquiz.core.R
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import com.creative.aiquiz.core.util.toMoneyDisplay
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.component.dialog.QzdsDialogCard
import com.creative.aiquiz.data.repo.history.GameHistoryEntry
import kotlinx.collections.immutable.ImmutableList

@Composable
fun GameHistoryDialog(
    entries: ImmutableList<GameHistoryEntry>,
    hazeState: HazeState,
    onDismiss: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .hazeEffect(hazeState, style = defaultHazeStyle)
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        GameHistoryContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(QzdsPrimitiveSpacing.Md)
                .clickable { },
            entries = entries,
        )
    }
}

@Composable
private fun GameHistoryContent(
    modifier: Modifier,
    entries: ImmutableList<GameHistoryEntry>,
) {
    QzdsDialogCard(
        headerTitle = stringResource(R.string.game_history),
        headerColor = QzdsPrimitiveColors.Blue500,
        headerGlowColor = QzdsPrimitiveColors.Blue100,
        headerIconRes = R.drawable.ic_trophy,
        modifier = modifier,
    ) {
        if (entries.isNotEmpty()) {
            val wins = remember(entries) { entries.count { it.isVictory } }
            val winRate = remember(entries) {
                if (entries.isNotEmpty()) (wins * 100 / entries.size) else 0
            }
            val avgScore = remember(entries) {
                entries.map { it.moneyEarned }.average().toLong().toMoneyDisplay()
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(
                        QzdsPrimitiveColors.Black.copy(alpha = 0.05f),
                        QzdsPrimitiveShape.Md
                    )
                    .padding(QzdsPrimitiveSpacing.Sm),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                GameHistoryStatItem(
                    icon = R.drawable.ic_trophy,
                    value = "$wins W",
                    contentDescription = "Wins"
                )
                GameHistoryStatItem(
                    icon = R.drawable.ic_level,
                    value = "$winRate%",
                    contentDescription = "Win rate"
                )
                GameHistoryStatItem(
                    icon = R.drawable.ic_money,
                    value = avgScore,
                    contentDescription = "Average score"
                )
            }
            Spacer(Modifier.height(QzdsPrimitiveSpacing.Sm))
        }

        if (entries.isEmpty()) {
            Text(
                stringResource(R.string.no_games_yet),
                style = QzdsTheme.typography.body1,
                color = QzdsPrimitiveColors.Black600,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = QzdsPrimitiveSpacing.Xl)
            )
        } else {
            LazyColumn(
                modifier = Modifier.height(QzdsPrimitiveSpacing.MassivePlus * 3),
                verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xxxs)
            ) {
                items(entries.size) { index ->
                    val entry = entries[index]
                    GameHistoryRow(entry)
                    HorizontalDivider(
                        color = QzdsPrimitiveColors.Black.copy(alpha = 0.08f)
                    )
                }
            }
        }
    }
}

