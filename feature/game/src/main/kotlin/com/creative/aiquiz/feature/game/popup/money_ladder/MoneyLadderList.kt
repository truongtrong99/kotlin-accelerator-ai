package com.creative.aiquiz.feature.game.popup.money_ladder

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.game.R as GameR
import com.creative.aiquiz.feature.game.dialog.content.MoneyLadderContent
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Composable
internal fun MoneyLadderPopupContent(
    modifier: Modifier,
    content: MoneyLadderContent
) {
    Column(
        modifier,
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .height(QzdsPrimitiveSpacing.Huge)
                .clip(QzdsPrimitiveShape.Lg)
                .background(color = QzdsPrimitiveColors.Green500)
                .innerShadow(
                    shape = QzdsPrimitiveShape.Lg,
                    shadow = Shadow(
                        radius = QzdsPrimitiveSpacing.Md,
                        spread = 4.dp,
                        color = QzdsPrimitiveColors.White.copy(alpha = 0.5F),
                    )
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                stringResource(R.string.money_ladder).uppercase(),
                modifier = Modifier,
                style = QzdsTheme.typography.h5.copy(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        blurRadius = 12F, color = QzdsPrimitiveColors.Yellow50
                    )
                ),
                color = QzdsPrimitiveColors.White,
            )
            AsyncImage(
                model = R.drawable.ic_money_wave, stringResource(GameR.string.money_ladder_icon),
                modifier = Modifier.size(QzdsPrimitiveIconSize.Lg).padding(QzdsPrimitiveSpacing.Xxs)
            )
        }
        Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
        LazyColumn(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .border(
                    QzdsPrimitiveSpacing.Xxs,
                    brush = Brush.verticalGradient(
                        listOf(QzdsPrimitiveColors.White.copy(alpha = 0.3F), QzdsPrimitiveColors.White.copy(alpha = 0.9F), QzdsPrimitiveColors.White.copy(alpha = 0.3F))
                    ), QzdsPrimitiveShape.Lg
                )
                .padding(QzdsPrimitiveSpacing.Sm)
                .clip(QzdsPrimitiveShape.Lg),
            verticalArrangement = Arrangement.spacedBy(QzdsPrimitiveSpacing.Xs),
            horizontalAlignment = Alignment.Start
        ) {
            item {
                MoneyLadderGrandItem(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    content = content.items[0]
                )
            }
            items(
                content.items.size,
                key = { content.items[it].index }
            ) { index ->
                if (index > 0) {
                    MoneyLadderNormalItem(
                        Modifier.fillMaxWidth().wrapContentHeight().animateItem(),
                        content = content.items[index]
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun MoneyLadderPopupContentPreview() {
    MoneyLadderPopupContent(
        Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(QzdsPrimitiveSpacing.Md),
        content = MoneyLadderContent.sample
    )
}
