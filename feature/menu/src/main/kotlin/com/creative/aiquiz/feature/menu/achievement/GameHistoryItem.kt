package com.creative.aiquiz.feature.menu.achievement

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.creative.aiquiz.core.R
import com.creative.aiquiz.core.util.toMoneyDisplay
import com.creative.aiquiz.data.repo.history.GameHistoryEntry
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun GameHistoryRow(entry: GameHistoryEntry) {
    val dateFormat = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
    val dateText = remember(entry.timestampMs) { dateFormat.format(Date(entry.timestampMs)) }
    val moneyText = remember(entry.moneyEarned) { entry.moneyEarned.toMoneyDisplay() }
    val resultDescription = if (entry.isVictory) "Victory" else "Game over"

    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = QzdsPrimitiveSpacing.Sm2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(
                if (entry.isVictory) R.drawable.ic_trophy else R.drawable.ic_game_pad
            ),
            contentDescription = resultDescription,
            modifier = Modifier.size(QzdsPrimitiveIconSize.Md),
            tint = if (entry.isVictory) QzdsPrimitiveColors.Green700
            else QzdsPrimitiveColors.Black600
        )

        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = QzdsPrimitiveSpacing.Sm)
        ) {
            Text(
                moneyText,
                style = QzdsTheme.typography.subtitle2,
                color = if (entry.isVictory) QzdsPrimitiveColors.Green700
                else QzdsPrimitiveColors.Black
            )
            Row(horizontalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs)) {
                Text(
                    stringResource(
                        R.string.correct_format,
                        entry.questionsCorrect,
                        entry.totalQuestions
                    ),
                    style = QzdsTheme.typography.caption1,
                    color = QzdsPrimitiveColors.Black600
                )
                if (entry.category.isNotEmpty()) {
                    Text(
                        "\u2022 ${entry.category}",
                        style = QzdsTheme.typography.caption1,
                        color = QzdsPrimitiveColors.Black600.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Text(
            dateText,
            style = QzdsTheme.typography.caption1,
            color = QzdsPrimitiveColors.Black600
        )
    }
}

@Composable
internal fun GameHistoryStatItem(
    @DrawableRes icon: Int,
    value: String,
    contentDescription: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(QzdsPrimitiveIconSize.Md),
            tint = QzdsPrimitiveColors.Purple500
        )
        Spacer(Modifier.height(QzdsPrimitiveSpacing.Xxs))
        Text(
            value,
            style = QzdsTheme.typography.subtitle2,
            color = QzdsPrimitiveColors.Black
        )
    }
}
