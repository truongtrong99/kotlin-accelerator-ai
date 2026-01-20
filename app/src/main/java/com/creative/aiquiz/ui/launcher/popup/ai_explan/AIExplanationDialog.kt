package com.creative.aiquiz.ui.launcher.popup.ai_explan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.creative.aiquiz.R
import com.creative.aiquiz.ui.component.button.QzdsGameButton
import com.creative.aiquiz.ui.component.button.QzdsGameButtonUiState
import com.creative.aiquiz.ui.launcher.UniversalBackground
import com.creative.aiquiz.ui.launcher.game.dialog.content.AIExplanationContent
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.ui.theme.Black
import com.creative.aiquiz.ui.theme.Blue500
import com.creative.aiquiz.ui.theme.Green500
import com.creative.aiquiz.ui.theme.IconSizeMedium
import com.creative.aiquiz.ui.theme.IconSizeSmallPlus
import com.creative.aiquiz.ui.theme.IconSizeXXL
import com.creative.aiquiz.ui.theme.Mint500
import com.creative.aiquiz.ui.theme.Purple50
import com.creative.aiquiz.ui.theme.Purple600
import com.creative.aiquiz.ui.theme.RadiusFull
import com.creative.aiquiz.ui.theme.RadiusLarge
import com.creative.aiquiz.ui.theme.SpaceMedium
import com.creative.aiquiz.ui.theme.SpaceSmall
import com.creative.aiquiz.ui.theme.SpaceXS
import com.creative.aiquiz.ui.theme.SpaceXXL
import com.creative.aiquiz.ui.theme.SpaceXXXS
import com.creative.aiquiz.ui.theme.Transparent
import com.creative.aiquiz.ui.theme.White
import com.creative.aiquiz.ui.theme.typographyBody1Bold
import com.creative.aiquiz.ui.theme.typographyBody2
import com.creative.aiquiz.ui.theme.typographyCaption1
import com.creative.aiquiz.ui.theme.typographySubtitle2
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/** Created by dan on 09/11/25
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

@Composable
internal fun AIExplanationDialog(
    content: AIExplanationContent?,
    hazeState: HazeState,
    onDismiss: () -> Unit
) {
    DialogScaffold(content = content, hazeState = hazeState) { safeContent ->
        AIExplanationPopupContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(SpaceMedium),
            content = safeContent,
            onButtonClick = onDismiss
        )
    }
}

@Composable
internal fun AIExplanationPopupContent(
    modifier: Modifier,
    content: AIExplanationContent,
    onButtonClick: () -> Unit = {}
) {
    Box(modifier.padding(SpaceSmall)) {
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(colors = listOf(Purple600, Purple50)),
                    shape = RoundedCornerShape(RadiusLarge)
                )
                .border(
                    SpaceXXXS, brush = Brush.verticalGradient(colors = listOf(White.copy(alpha = 0.3F), White.copy(alpha = 0.1F))),
                    RoundedCornerShape(RadiusLarge)
                )
                .padding(SpaceMedium)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = White, shape = RoundedCornerShape(RadiusLarge))
                    .border(SpaceXXXS, White.copy(alpha = 0.2F), RoundedCornerShape(RadiusLarge))
            ) {
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(SpaceXXL)
                        .background(Blue500, shape = RoundedCornerShape(RadiusLarge, RadiusLarge, 0.dp, 0.dp))
                        .innerShadow(
                            shape = RoundedCornerShape(RadiusLarge, RadiusLarge, 0.dp, 0.dp),
                            shadow = Shadow(
                                radius = 8.dp,
                                color = White.copy(alpha = 0.64F),
                            )
                        )
                        .background(
                            brush = object : ShaderBrush() {
                                override fun createShader(size: Size): Shader {
                                    val biggerDimension = maxOf(size.height, size.width)
                                    return RadialGradientShader(
                                        colors = listOf(Mint500.copy(alpha = 0.86F), Transparent),
                                        center = size.center,
                                        radius = biggerDimension / 2.5f,
                                        colorStops = listOf(0f, 0.95f)
                                    )
                                }
                            },
                        ), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        stringResource(R.string.ai_explanations).uppercase(),
                        Modifier,
                        color = White,
                        style = typographySubtitle2.copy(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = White,
                                blurRadius = 4f
                            )
                        )
                    )
                    Spacer(Modifier.size(SpaceXS))
                    AsyncImage(
                        model = R.drawable.spark_colorful, null, Modifier.size(
                            IconSizeSmallPlus
                        )
                    )
                }

                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = SpaceXXL)
                        .padding(top = SpaceMedium)
                        .padding(horizontal = SpaceMedium)
                ) {
                    Text(
                        content.question,
                        Modifier
                            .fillMaxWidth(),
                        color = Black,
                        style = typographyBody1Bold,
                        textAlign = TextAlign.Start
                    )

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = SpaceSmall),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_lightning, null,
                            colorFilter = ColorFilter.tint(color = Green500),
                            modifier = Modifier.size(IconSizeMedium)
                        )
                        Spacer(Modifier.size(SpaceXS))
                        Text(
                            content.correctAnswer,
                            Modifier.wrapContentWidth(),
                            color = Black,
                            style = typographyBody2,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Box(Modifier.height(1.dp).fillMaxWidth().background(
                        color = Black.copy(alpha = 0.1F), shape = RoundedCornerShape(RadiusFull)
                    ))

                    Text(
                        content.explanation,
                        Modifier.padding(vertical = SpaceSmall),
                        color = Black,
                        style = typographyCaption1
                    )
                    QzdsGameButton(
                        Modifier
                            .padding(SpaceMedium)
                            .fillMaxWidth()
                            .height(IconSizeXXL),
                        QzdsGameButtonUiState(
                            text = content.buttonText,
                            iconUrl = null,
                            iconRes = null,
                            color = content.buttonColor,
                            textGlow = true
                        )
                    ) { onButtonClick() }
                }
            }
        }
    }
}

@Preview
@Composable
private fun AIExplanationDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(Modifier.fillMaxSize().hazeSource(haze))
        AIExplanationDialog(
            content = AIExplanationContent.sample,
            hazeState = haze,
            onDismiss = {}
        )
    }
}