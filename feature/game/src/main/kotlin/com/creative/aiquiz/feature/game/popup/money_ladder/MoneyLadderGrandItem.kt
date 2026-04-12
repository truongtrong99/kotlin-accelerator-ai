package com.creative.aiquiz.feature.game.popup.money_ladder

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.game.dialog.content.MoneyLadderItemContent
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Composable
fun MoneyLadderGrandItem(modifier: Modifier, content: MoneyLadderItemContent) {
    Row(
        modifier = modifier.fillMaxWidth()
            .background(
            brush = Brush.verticalGradient(
                colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.1F), QzdsPrimitiveColors.White.copy(alpha = 0.2F)),
            ), shape = QzdsPrimitiveShape.Lg
        ).let {
            if (content.isCurrent) {
                it.background(
                    brush = Brush.horizontalGradient(
                        0.0F to QzdsPrimitiveColors.Red500,
                        0.42F to QzdsPrimitiveColors.Red400.copy(alpha = 0.1F),
                        1F to QzdsPrimitiveColors.Transparent
                    ),
                    shape = QzdsPrimitiveShape.Lg
                ).innerShadow(
                    shape = QzdsPrimitiveShape.Lg,
                    shadow = androidx.compose.ui.graphics.shadow.Shadow(
                        radius = QzdsPrimitiveSpacing.Sm, spread = 0.dp, color = QzdsPrimitiveColors.White.copy(alpha = 0.6F),
                        offset = DpOffset(x = 0.dp, -QzdsPrimitiveSpacing.Xs)
                    )
                )
            } else if (content.isSpecial) {
                it.background(
                    brush = Brush.horizontalGradient(
                        0.0F to QzdsPrimitiveColors.Yellow500,
                        0.42F to QzdsPrimitiveColors.MilestoneGold.copy(alpha = 0.1F),
                        1F to QzdsPrimitiveColors.Transparent
                    ),
                    shape = QzdsPrimitiveShape.Lg
                ).innerShadow(
                    shape = QzdsPrimitiveShape.Lg,
                    shadow = androidx.compose.ui.graphics.shadow.Shadow(
                        radius = QzdsPrimitiveSpacing.Sm, spread = 0.dp, color = QzdsPrimitiveColors.White.copy(alpha = 0.6F),
                        offset = DpOffset(x = 0.dp, -QzdsPrimitiveSpacing.Xs)
                    )
                )
            } else {
                it
            }
        }.border(
                QzdsPrimitiveSpacing.Xxxs,
                brush = Brush.verticalGradient(listOf(QzdsPrimitiveColors.White.copy(alpha = 0.1F), QzdsPrimitiveColors.White.copy(alpha = 0.3F))),
                shape = QzdsPrimitiveShape.Lg
        ).padding(horizontal = QzdsPrimitiveSpacing.Sm, vertical = QzdsPrimitiveSpacing.Sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            "${content.index}",
            style = QzdsTheme.typography.subtitle1,
            modifier = Modifier.width(QzdsPrimitiveIconSize.Md).wrapContentHeight(),
            color = QzdsPrimitiveColors.White,
            textAlign = TextAlign.Center
        )
        AsyncImage(
            model = R.drawable.ic_tropy_big,
            "Grand prize trophy icon",
            modifier = Modifier.padding(horizontal = QzdsPrimitiveSpacing.Sm).size(QzdsPrimitiveIconSize.Xl)
        )
        Text(
            content.amount,
            color = QzdsPrimitiveColors.White,
            style = QzdsTheme.typography.h3.copy(
                shadow = Shadow(
                    color = QzdsPrimitiveColors.White.copy(alpha = 0.8f),
                    blurRadius = 16F
                ),
                fontWeight = FontWeight.Black
            ),
            modifier = Modifier.wrapContentWidth().wrapContentHeight(),
            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
fun MoneyLadderGrandItemPreview() {
    Column(
        Modifier.fillMaxWidth().wrapContentHeight().padding(QzdsPrimitiveSpacing.Md),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MoneyLadderGrandItem(Modifier.padding(vertical = QzdsPrimitiveSpacing.Xs), MoneyLadderItemContent(15, "$1,000,000", isCurrent = true, isSpecial = true))
        MoneyLadderGrandItem(Modifier.padding(vertical = QzdsPrimitiveSpacing.Xs), MoneyLadderItemContent(15, "$1,000,000", isCurrent = false, isSpecial = true))
        MoneyLadderGrandItem(Modifier.padding(vertical = QzdsPrimitiveSpacing.Xs), MoneyLadderItemContent(15, "$1,000,000", isCurrent = false, isSpecial = false))
    }
}
