package com.creative.aiquiz.ui.launcher.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.SpaceEnormous
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.Yellow50
import com.creative.aiquiz.ui.theme.Yellow500
import com.creative.aiquiz.ui.theme.typographyH5

/**
 * Created by dan on 9/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
fun LeaderBoardList(
    modifier: Modifier,
    uiState: LeaderBoardListUiState
) {
    Column(
        modifier, verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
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
                )
        ) {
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
                        Modifier.fillMaxWidth(),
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
