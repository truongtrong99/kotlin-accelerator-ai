package com.creative.aiquiz.ui.launcher.popup.money_ladder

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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.launcher.game.dialog.content.MoneyLadderContent
import com.creative.aiquiz.ui.theme.Green500
import com.creative.aiquiz.ui.theme.IconSizeLarge
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.SpaceHuge
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.Yellow50
import com.creative.aiquiz.ui.theme.typographyH5

/**
 * Created by dan on 3/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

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
                .height(SpaceHuge)
                .clip(RoundedCornerShape(RadiusLarge))
                .background(color = Green500)
                .innerShadow(
                    shape = RoundedCornerShape(RadiusLarge),
                    shadow = Shadow(
                        radius = 16.dp,
                        spread = 4.dp,
                        color = White.copy(alpha = 0.5F),
                    )
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                stringResource(R.string.money_ladder).uppercase(),
                modifier = Modifier,
                style = typographyH5.copy(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        blurRadius = 12F, color = Yellow50
                    )
                ),
                color = White,
            )
            AsyncImage(
                model = R.drawable.ic_money_wave, null,
                modifier = Modifier.size(IconSizeLarge).padding(SpaceXXS)
            )
        }
        Spacer(Modifier.size(SpaceXS))
        LazyColumn(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .border(
                    SpaceXXS,
                    brush = Brush.verticalGradient(
                        listOf(White.copy(alpha = 0.3F), White.copy(alpha = 0.9F), White.copy(alpha = 0.3F))
                    ), RoundedCornerShape(RadiusLarge)
                )
                .padding(SpaceSmall)
                .clip(RoundedCornerShape(RadiusLarge)),
            verticalArrangement = Arrangement.spacedBy(SpaceXS),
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
            items(content.items.size) { index ->
                if (index > 0) {
                    MoneyLadderNormalItem(
                        Modifier.fillMaxWidth().wrapContentHeight(),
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
            .padding(SpaceMedium),
        content = MoneyLadderContent.sample
    )
}