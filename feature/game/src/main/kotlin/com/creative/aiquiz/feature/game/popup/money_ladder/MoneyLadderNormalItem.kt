package com.creative.aiquiz.feature.game.popup.money_ladder

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.core.R
import com.creative.aiquiz.feature.game.dialog.content.MoneyLadderItemContent
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Composable
fun MoneyLadderNormalItem(modifier: Modifier, content: MoneyLadderItemContent) {
    val pulseScale = if (content.isCurrent) {
        val transition = rememberInfiniteTransition(label = "ladderPulse")
        val scale by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.03f,
            animationSpec = infiniteRepeatable(
                animation = tween(QzdsPrimitiveMotion.SLOW, easing = QzdsPrimitiveMotion.EaseStandard),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ladderScale"
        )
        scale
    } else 1f

    Row(
        modifier = modifier.scale(pulseScale).fillMaxWidth().background(
            brush = Brush.verticalGradient(
                colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.1F), QzdsPrimitiveColors.White.copy(alpha = 0.2F)),
            ), shape = QzdsPrimitiveShape.Full
        ).let {
            if (content.isCurrent) {
                it.background(
                    brush = Brush.horizontalGradient(
                        0.0F to QzdsPrimitiveColors.Green600,
                        0.42F to QzdsPrimitiveColors.Mint500.copy(alpha = 0.1F),
                        1F to QzdsPrimitiveColors.Transparent
                    ),
                    shape = QzdsPrimitiveShape.Full
                ).innerShadow(
                    shape = QzdsPrimitiveShape.Full,
                    shadow = Shadow(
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
                    shape = QzdsPrimitiveShape.Full
                ).innerShadow(
                    shape = QzdsPrimitiveShape.Full,
                    shadow = Shadow(
                        radius = QzdsPrimitiveSpacing.Sm, spread = 0.dp, color = QzdsPrimitiveColors.White.copy(alpha = 0.6F),
                        offset = DpOffset(x = 0.dp, -QzdsPrimitiveSpacing.Xs)
                    )
                )
            } else {
                it
            }
        }
        .border(
            QzdsPrimitiveSpacing.Xxxs,
            brush = Brush.verticalGradient(listOf(QzdsPrimitiveColors.White.copy(alpha = 0.1F), QzdsPrimitiveColors.White.copy(alpha = 0.3F))),
            shape = QzdsPrimitiveShape.Full
        ).padding(horizontal = QzdsPrimitiveSpacing.Sm, vertical = QzdsPrimitiveSpacing.Xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            "${content.index}",
            style = QzdsTheme.typography.body2Bold,
            modifier = Modifier.width(QzdsPrimitiveIconSize.Md).wrapContentHeight(),
            color = QzdsPrimitiveColors.White,
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier.weight(1F).wrapContentHeight()
                .padding(horizontal = QzdsPrimitiveSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(Modifier.weight(1F)
                .height(QzdsPrimitiveSpacing.Xxxs)
                .background(color = QzdsPrimitiveColors.White.copy(alpha = 0.2F), shape = QzdsPrimitiveShape.Full)
            )
            Spacer(Modifier.size(QzdsPrimitiveSpacing.Sm))
            Text(
                content.amount,
                color = QzdsPrimitiveColors.White,
                style = QzdsTheme.typography.body1Bold,
                modifier = Modifier.wrapContentWidth().wrapContentHeight(),
                textAlign = TextAlign.Center
            )
        }
        AsyncImage(
            model = R.drawable.ic_money,
            "Money icon",
            modifier = Modifier.size(QzdsPrimitiveIconSize.SmPlus)
        )
    }
}

@Preview
@Composable
fun MoneyLadderItemPreview() {
    Column(Modifier.fillMaxWidth().wrapContentHeight()) {
        MoneyLadderNormalItem(
            Modifier.fillMaxWidth().height(50.dp).padding(QzdsPrimitiveSpacing.Sm),
            MoneyLadderItemContent(1, "2.210.000 VNĐ", isCurrent = false, isSpecial = false)
        )
        MoneyLadderNormalItem(
            Modifier.fillMaxWidth().height(50.dp).padding(QzdsPrimitiveSpacing.Sm),
            MoneyLadderItemContent(2, "5.210.000 VNĐ", isCurrent = false, isSpecial = true)
        )
        MoneyLadderNormalItem(
            Modifier.fillMaxWidth().height(50.dp).padding(QzdsPrimitiveSpacing.Sm),
            MoneyLadderItemContent(3, "5.210.000 VNĐ", isCurrent = true, isSpecial = true)
        )
    }
}
