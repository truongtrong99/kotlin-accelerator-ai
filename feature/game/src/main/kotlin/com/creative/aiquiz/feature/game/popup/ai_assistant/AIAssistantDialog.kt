package com.creative.aiquiz.feature.game.popup.ai_assistant

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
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
import com.creative.aiquiz.feature.game.dialog.content.AIAssistantContent
import com.creative.aiquiz.ui.launcher.popup.DialogScaffold
import com.creative.aiquiz.theme.Black
import com.creative.aiquiz.theme.Blue400
import com.creative.aiquiz.theme.Blue500
import com.creative.aiquiz.theme.Green200
import com.creative.aiquiz.theme.Grey500
import com.creative.aiquiz.theme.Green400
import com.creative.aiquiz.theme.IconSizeSmallPlus
import com.creative.aiquiz.theme.IconSizeXXL
import com.creative.aiquiz.theme.Mint500
import com.creative.aiquiz.theme.Purple50
import com.creative.aiquiz.theme.Purple500
import com.creative.aiquiz.theme.Purple600
import com.creative.aiquiz.theme.RadiusFull
import com.creative.aiquiz.theme.RadiusLarge
import com.creative.aiquiz.theme.RadiusMedium
import com.creative.aiquiz.theme.SpaceLarge
import com.creative.aiquiz.theme.SpaceMedium
import com.creative.aiquiz.theme.SpaceSmall
import com.creative.aiquiz.theme.SpaceXS
import com.creative.aiquiz.theme.SpaceXXL
import com.creative.aiquiz.theme.SpaceXXS
import com.creative.aiquiz.theme.SpaceXXXS
import com.creative.aiquiz.theme.Transparent
import com.creative.aiquiz.theme.White
import com.creative.aiquiz.theme.typographyBody2Bold
import com.creative.aiquiz.theme.typographyCaption1
import com.creative.aiquiz.theme.typographyH3
import com.creative.aiquiz.theme.typographySubtitle2
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
internal fun AIAssistantDialog(
    content: AIAssistantContent?,
    hazeState: HazeState,
    onDismiss: () -> Unit
) {
    DialogScaffold(content = content, hazeState = hazeState) { safeContent ->
        AIAssistantPopupContent(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(SpaceMedium),
            content = safeContent,
            onUnderstandClick = onDismiss
        )
    }
}

@Composable
internal fun AIAssistantPopupContent(
    modifier: Modifier,
    content: AIAssistantContent,
    onUnderstandClick: () -> Unit = {}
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
                                radius = RadiusMedium,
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
                        stringResource(R.string.ai_assistant).uppercase(),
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
                    AnimatedContent(
                        targetState = content.isLoading,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "ai_assistant_loading"
                    ) { isLoading ->
                        if (isLoading) {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = SpaceLarge),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(SpaceXXL),
                                    color = Purple500
                                )
                                Spacer(Modifier.height(SpaceMedium))
                                Text(
                                    stringResource(R.string.ai_is_thinking),
                                    color = Black.copy(alpha = 0.6F),
                                    style = typographyCaption1
                                )
                            }
                        } else {
                            Column(Modifier.fillMaxWidth()) {
                                Text(
                                    content.selectedAnswer,
                                    Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = Green200.copy(alpha = 0.3F),
                                            shape = RoundedCornerShape(RadiusFull)
                                        )
                                        .padding(vertical = SpaceSmall, horizontal = SpaceLarge),
                                    color = Green400,
                                    style = typographyBody2Bold,
                                    textAlign = TextAlign.Center
                                )

                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = SpaceSmall),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier
                                            .weight(0.3F)
                                            .height(SpaceXXS)
                                            .background(color = Black.copy(alpha = 0.35F), shape = RoundedCornerShape(RadiusFull))
                                    )
                                    Text(
                                        "${content.confidencePercentage}%",
                                        Modifier.weight(0.3F),
                                        color = Blue400,
                                        style = typographyH3,
                                        textAlign = TextAlign.Center,
                                    )
                                    Box(
                                        Modifier
                                            .weight(0.3F)
                                            .height(SpaceXXS)
                                            .background(color = Black.copy(alpha = 0.35F), shape = RoundedCornerShape(RadiusFull))
                                    )
                                }
                                Text(
                                    content.explanation,
                                    Modifier.padding(vertical = SpaceXS),
                                    color = Black,
                                    style = typographyCaption1
                                )
                            }
                        }
                    }
                    QzdsGameButton(
                        Modifier
                            .padding(SpaceMedium)
                            .fillMaxWidth()
                            .height(IconSizeXXL), QzdsGameButtonUiState(
                            text = stringResource(R.string.understand).uppercase(),
                            iconUrl = null,
                            iconRes = null,
                            color = if (content.isLoading) Grey500 else Purple500,
                            isEnable = !content.isLoading
                        )
                    ) { onUnderstandClick() }
                }
            }
        }
    }
}

@Preview
@Composable
private fun AIAssistantDialogPreview() {
    Box(Modifier.fillMaxSize()) {
        val haze = rememberHazeState()
        UniversalBackground(Modifier
            .fillMaxSize()
            .hazeSource(haze)
        )
        AIAssistantDialog(
            content = AIAssistantContent(
                selectedAnswer = "C - Alexander Graham Bell",
                confidencePercentage = 95,
                explanation = "The telephone was invented by Alexander Graham Bell in 1876. He was a Scottish-born inventor, scientist, and engineer who is credited with inventing the first practical telephone. Bell's invention revolutionized communication and laid the foundation for modern telecommunications.",
            ),
            hazeState = haze,
            onDismiss = {}
        )
    }
}