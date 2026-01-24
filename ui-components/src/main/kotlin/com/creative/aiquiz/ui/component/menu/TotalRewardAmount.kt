package com.creative.aiquiz.ui.component.menu

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.ui.components.R
import com.creative.aiquiz.ui.component.text.QzDsAnimatedMoneyCounter
import com.creative.aiquiz.theme.UiComponentsTheme
import com.creative.aiquiz.theme.RadiusLarge
import com.creative.aiquiz.theme.SpaceLarge
import com.creative.aiquiz.theme.SpaceMassive
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.SpaceXXS
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.typographyH5
import com.creative.aiquiz.theme.typographySubtitle1

@Composable
fun TotalRewardAmount(
    modifier: Modifier,
    uiState: TotalEarnedRewardUiState
) {
    Box(modifier) {
        AsyncImage(
            model = R.drawable.bg_total_reward, null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .border(
                    SpaceXXS, color = White.copy(alpha = 0.2F),
                    shape = RoundedCornerShape(RadiusLarge)
                )
                .clip(RoundedCornerShape(RadiusLarge))
                .clickable {}
        )
        Column(
            modifier = Modifier
                .wrapContentHeight()
                .align(Alignment.CenterStart)
                .padding(SpaceLarge),
            verticalArrangement = Arrangement.spacedBy(SpaceXS),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                stringResource(R.string.total_earned_reward),
                Modifier, style = typographySubtitle1.copy(
                    shadow = Shadow(
                        blurRadius = 8F, color = White
                    )
                ), color = White
            )
            QzDsAnimatedMoneyCounter(
                modifier = Modifier.wrapContentSize(),
                amount = uiState.moneyAmount,
                currencySymbol = "$",
                thousandSeparator = '.',
                showCurrencyAtEnd = true
            ) { char ->
                Text(
                    char.toString(),
                    style = typographyH5,
                    color = White
                )
            }
        }
    }
}

@Preview
@Composable
fun TotalRewardAmountPreview() {
    UiComponentsTheme {
        TotalRewardAmount(
            Modifier.fillMaxWidth().height(SpaceMassive), TotalEarnedRewardUiState(
                moneyAmount = 1245000000
            )
        )
    }
}

