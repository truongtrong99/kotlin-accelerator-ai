package com.creative.aiquiz.ui.launcher.popup.money_ladder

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.launcher.game.dialog.content.MoneyLadderItemContent
import com.creative.aiquiz.ui.theme.Green600
import com.creative.aiquiz.ui.theme.IconSizeMedium
import com.creative.aiquiz.ui.theme.IconSizeSmallPlus
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.Transparent
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.Yellow500
import com.creative.aiquiz.ui.theme.typographyBody1Bold
import com.creative.aiquiz.ui.theme.typographyBody2Bold

@Composable
fun MoneyLadderNormalItem(modifier: Modifier, content: MoneyLadderItemContent) {
    Row(
        modifier = modifier.fillMaxWidth().background(
            brush = Brush.verticalGradient(
                colors = listOf(White.copy(alpha = 0.1F), White.copy(alpha = 0.2F)),
            ), shape = RoundedCornerShape(RadiusFull)
        ).let {
            if (content.isCurrent) {
                it.background(
                    brush = Brush.horizontalGradient(
                        0.0F to Green600,
                        0.42F to Color(0xFF00E0FF).copy(alpha = 0.1F),
                        1F to Transparent
                    ),
                    shape = RoundedCornerShape(RadiusFull)
                ).innerShadow(
                    shape = RoundedCornerShape(RadiusFull),
                    shadow = Shadow(
                        radius = SpaceSmall, spread = 0.dp, color = White.copy(alpha = 0.6F),
                        offset = DpOffset(x = 0.dp, -SpaceXS)
                    )
                )
            } else if (content.isSpecial) {
                it.background(
                    brush = Brush.horizontalGradient(
                        0.0F to Yellow500,
                        0.42F to Color(0xFFFFCC00).copy(alpha = 0.1F),
                        1F to Transparent
                    ),
                    shape = RoundedCornerShape(RadiusFull)
                ).innerShadow(
                    shape = RoundedCornerShape(RadiusFull),
                    shadow = Shadow(
                        radius = SpaceSmall, spread = 0.dp, color = White.copy(alpha = 0.6F),
                        offset = DpOffset(x = 0.dp, -SpaceXS)
                    )
                )
            } else {
                it
            }
        }
        .border(
            SpaceXXXS,
            brush = Brush.verticalGradient(listOf(White.copy(alpha = 0.1F), White.copy(alpha = 0.3F))),
            shape = RoundedCornerShape(RadiusFull)
        ).padding(horizontal = SpaceSmall, vertical = SpaceXS),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            "${content.index}",
            style = typographyBody2Bold,
            modifier = Modifier.width(IconSizeMedium).wrapContentHeight(),
            color = White,
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier.weight(1F).wrapContentHeight()
                .padding(horizontal = SpaceSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(Modifier.weight(1F)
                .height(SpaceXXXS)
                .background(color = White.copy(alpha = 0.2F), shape = RoundedCornerShape(RadiusFull))
            )
            Spacer(Modifier.size(SpaceSmall))
            Text(
                content.amount,
                color = White,
                style = typographyBody1Bold,
                modifier = Modifier.wrapContentWidth().wrapContentHeight(),
                textAlign = TextAlign.Center
            )
        }
        AsyncImage(
            model = R.drawable.ic_money,
            null,
            modifier = Modifier.size(IconSizeSmallPlus)
        )
    }
}

@Preview
@Composable
fun MoneyLadderItemPreview() {
    Column(Modifier.fillMaxWidth().wrapContentHeight()) {
        MoneyLadderNormalItem(
            Modifier.fillMaxWidth().height(50.dp).padding(SpaceSmall),
            MoneyLadderItemContent(1, "2.210.000 VNĐ", isCurrent = false, isSpecial = false)
        )
        MoneyLadderNormalItem(
            Modifier.fillMaxWidth().height(50.dp).padding(SpaceSmall),
            MoneyLadderItemContent(2, "5.210.000 VNĐ", isCurrent = false, isSpecial = true)
        )
        MoneyLadderNormalItem(
            Modifier.fillMaxWidth().height(50.dp).padding(SpaceSmall),
            MoneyLadderItemContent(3, "5.210.000 VNĐ", isCurrent = true, isSpecial = true)
        )
    }
}
