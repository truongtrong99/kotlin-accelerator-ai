package com.creative.aiquiz.ui.launcher.popup.money_ladder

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.launcher.game.dialog.content.MoneyLadderItemContent
import com.creative.aiquiz.ui.theme.IconSizeMedium
import com.creative.aiquiz.ui.theme.IconSizeXL
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.Red400
import com.creative.aiquiz.ui.theme.Red500
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.Transparent
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.Yellow500
import com.creative.aiquiz.ui.theme.typographyH3
import com.creative.aiquiz.ui.theme.typographySubtitle1

/**
 * Created by dan on 3/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */
 
@Composable
fun MoneyLadderGrandItem(modifier: Modifier, content: MoneyLadderItemContent) {
    Row(
        modifier = modifier.fillMaxWidth()
            .background(
            brush = Brush.verticalGradient(
                colors = listOf(White.copy(alpha = 0.1F), White.copy(alpha = 0.2F)),
            ), shape = RoundedCornerShape(RadiusLarge)
        ).let {
            if (content.isCurrent) {
                it.background(
                    brush = Brush.horizontalGradient(
                        0.0F to Red500,
                        0.42F to Red400.copy(alpha = 0.1F),
                        1F to Transparent
                    ),
                    shape = RoundedCornerShape(RadiusLarge)
                ).innerShadow(
                    shape = RoundedCornerShape(RadiusLarge),
                    shadow = androidx.compose.ui.graphics.shadow.Shadow(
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
                    shape = RoundedCornerShape(RadiusLarge)
                ).innerShadow(
                    shape = RoundedCornerShape(RadiusLarge),
                    shadow = androidx.compose.ui.graphics.shadow.Shadow(
                        radius = SpaceSmall, spread = 0.dp, color = White.copy(alpha = 0.6F),
                        offset = DpOffset(x = 0.dp, -SpaceXS)
                    )
                )
            } else {
                it
            }
        }.border(
                SpaceXXXS,
                brush = Brush.verticalGradient(listOf(White.copy(alpha = 0.1F), White.copy(alpha = 0.3F))),
                shape = RoundedCornerShape(RadiusLarge)
        ).padding(horizontal = SpaceSmall, vertical = SpaceSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Text(
            "${content.index}",
            style = typographySubtitle1,
            modifier = Modifier.width(IconSizeMedium).wrapContentHeight(),
            color = White,
            textAlign = TextAlign.Center
        )
        AsyncImage(
            model = R.drawable.ic_tropy_big,
            null,
            modifier = Modifier.padding(horizontal = SpaceSmall).size(IconSizeXL)
        )
        Text(
            content.amount,
            color = White,
            style = typographyH3.copy(
                shadow = Shadow(
                    color = White.copy(alpha = 0.8f),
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
        Modifier.fillMaxWidth().wrapContentHeight().padding(SpaceMedium),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MoneyLadderGrandItem(Modifier.padding(vertical = SpaceXS), MoneyLadderItemContent(15, "$1,000,000", isCurrent = true, isSpecial = true))
        MoneyLadderGrandItem(Modifier.padding(vertical = SpaceXS), MoneyLadderItemContent(15, "$1,000,000", isCurrent = false, isSpecial = true))
        MoneyLadderGrandItem(Modifier.padding(vertical = SpaceXS), MoneyLadderItemContent(15, "$1,000,000", isCurrent = false, isSpecial = false))
    }
}