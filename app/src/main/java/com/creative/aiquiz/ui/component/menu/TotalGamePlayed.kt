package com.creative.aiquiz.ui.component.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.text.QzDsAnimatedTextCounter
import com.creative.aiquiz.ui.theme.Green
import com.creative.aiquiz.ui.theme.IconSizeHuge
import com.creative.aiquiz.ui.theme.Purple
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.SpaceMassive
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXS
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.typographyBody1Bold
import com.creative.aiquiz.ui.theme.typographyH5

/**
 * Created by dan on 26/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
internal fun GamePlayedRect(
    modifier: Modifier,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = White.copy(alpha = 0.1F),
                shape = RoundedCornerShape(RadiusLarge)
            )
            .border(
                SpaceXXS,
                color = White.copy(alpha = 0.1F),
                shape = RoundedCornerShape(RadiusLarge)
            )
            .clip(RoundedCornerShape(RadiusLarge))
            .clickable {
                onClick.invoke()
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun TotalGamePlayed(modifier: Modifier, uiState: TotalGamePlayedUiState) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpaceXS)
    ) {
        GamePlayedRect(
            modifier = Modifier.weight(0.5F), {},
        ) {
            AsyncImage(
                model =
                    R.drawable.ic_game_pad, null,
                modifier = Modifier
                    .size(IconSizeHuge)
                    .align(Alignment.BottomEnd)
                    .graphicsLayer {
                        translationX = 68F
                        translationY = -10F
                        rotationZ = 32F
                    }
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(SpaceMedium),
                verticalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                Text(
                    stringResource(R.string.game_played).uppercase(),
                    style = typographyBody1Bold.copy(
                        shadow = Shadow(
                            blurRadius = 8F, color = White
                        )
                    ),
                    color = White
                )
                QzDsAnimatedTextCounter(
                    modifier = Modifier.wrapContentSize(),
                    count = uiState.gamesPlayed.toLong()
                ) {
                    Text(
                        it.toString(), style = typographyH5, color = Green
                    )
                }
            }
        }

        GamePlayedRect(
            modifier = Modifier.weight(0.5F), {}
        ) {
            AsyncImage(
                model =
                    R.drawable.ic_tropy_purple, null,
                modifier = Modifier
                    .size(IconSizeHuge)
                    .align(Alignment.BottomEnd)
                    .graphicsLayer {
                        translationX = 68F
                        rotationZ = 25F
                    }
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(SpaceMedium),
                verticalArrangement = Arrangement.spacedBy(SpaceXS)
            ) {
                Text(
                    stringResource(R.string.question_won).uppercase(), style = typographyBody1Bold.copy(
                        shadow = Shadow(
                            blurRadius = 8F, color = White
                        )
                    ), color = White
                )
                QzDsAnimatedTextCounter(
                    modifier = Modifier.wrapContentSize(),
                    count = uiState.questionCount.toLong()
                ) {
                    Text(
                        it.toString(), style = typographyH5, color = Purple
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun TotalGamePlayedPreview() {
    TotalGamePlayed(
        Modifier
            .fillMaxWidth()
            .height(SpaceMassive),
        TotalGamePlayedUiState(
            gamesPlayed = 199,
            questionCount = 42
        )
    )
}