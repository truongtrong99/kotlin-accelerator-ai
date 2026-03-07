package com.creative.aiquiz.feature.leaderboard.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.leaderboard.LeaderBoardProfile
import com.creative.aiquiz.theme.RadiusLarge
import com.creative.aiquiz.theme.SpaceEnormous
import com.creative.aiquiz.theme.SpaceMedium
import com.creative.aiquiz.theme.SpaceSmall
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.SpaceXXS
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.Yellow50
import com.creative.aiquiz.theme.Yellow500
import com.creative.aiquiz.theme.typographyH5

@Composable
fun LeaderBoardFrame(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Column(
        modifier, verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(55.dp)
                .clip(
                    RoundedCornerShape(RadiusLarge, RadiusLarge, RadiusLarge, RadiusLarge)
                )
                .background(color = Yellow500)
                .innerShadow(
                    shape = RoundedCornerShape(RadiusLarge, RadiusLarge, RadiusLarge, RadiusLarge),
                    shadow = Shadow(
                        radius = 16.dp,
                        spread = 4.dp,
                        color = Yellow50.copy(alpha = 0.88F),
                    )
                )
        ) {
            Text(
                stringResource(R.string.leaderboard).uppercase(),
                modifier = Modifier.align(Alignment.Center),
                style = typographyH5.copy(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        blurRadius = 12F, color = Yellow50
                    )
                ),
                color = White,
            )
        }
        Spacer(Modifier.size(SpaceXS))
        Box(
            Modifier
                .fillMaxSize()
                .weight(1F)
                .border(
                    SpaceXXS,
                    brush = Brush.verticalGradient(
                        listOf(White.copy(alpha = 0.3F), White.copy(alpha = 0.9F), White.copy(alpha = 0.3F))
                    ), RoundedCornerShape(RadiusLarge)
                ),
            content = content
        )
    }
}

@Composable
fun LeaderBoardList(
    modifier: Modifier,
    uiState: LeaderBoardListUiState
) {
    LeaderBoardFrame(modifier) {
        LazyColumn(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxSize()
                .padding(SpaceSmall)
                .padding(bottom = SpaceEnormous + SpaceSmall).clip(
                    RoundedCornerShape(RadiusLarge)
                ),
            verticalArrangement = Arrangement.spacedBy(SpaceXS),
            horizontalAlignment = Alignment.Start
        ) {
            items(
                uiState.topProfiles.size, key = {
                    it
                },
                contentType = {
                    0
                }) { index ->
                LeaderBoardProfile(
                    Modifier.fillMaxWidth().animateItem(),
                    uiState = uiState.topProfiles[index]
                )
            }
        }

        LeaderBoardProfile(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(SpaceSmall)
                .fillMaxWidth()
                .height(SpaceEnormous),
            uiState = uiState.myProfile,
        )
    }
}

@Preview
@Composable
fun LeaderBoardListPreview() {
    LeaderBoardList(
        Modifier
            .fillMaxSize()
            .padding(SpaceMedium),
        uiState = sampleLeaderBoardListUiState
    )
}
