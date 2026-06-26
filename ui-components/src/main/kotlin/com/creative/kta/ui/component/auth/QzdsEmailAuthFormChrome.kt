package com.creative.kta.ui.component.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveShape
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.theme.QzdsTheme
import com.creative.kta.ui.component.text.QzDsAnimatedText

// Keep card brushes stable so auth dialog recomposition does not recreate them.
internal val headerRadialGradient = object : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val biggerDimension = maxOf(size.height, size.width)
        return RadialGradientShader(
            colors = listOf(QzdsPrimitiveColors.Yellow100.copy(alpha = 0.42F), QzdsPrimitiveColors.Transparent),
            center = size.center,
            radius = biggerDimension / 2.5f,
            colorStops = listOf(0f, 0.95f)
        )
    }
}

internal val cardBackgroundGradient = Brush.verticalGradient(
    colors = listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50)
)

internal val cardBorderGradient = Brush.verticalGradient(
    colors = listOf(QzdsPrimitiveColors.White.copy(alpha = 0.3F), QzdsPrimitiveColors.White.copy(alpha = 0.1F))
)

@Composable
internal fun QzdsEmailAuthFormCard(
    modifier: Modifier,
    title: String,
    content: @Composable () -> Unit
) {
    Box(
        modifier
            .padding(QzdsPrimitiveSpacing.Sm)
            .fillMaxWidth()
            .wrapContentHeight()
            .background(brush = cardBackgroundGradient, shape = QzdsPrimitiveShape.Lg)
            .border(QzdsPrimitiveSpacing.Xxxs, brush = cardBorderGradient, QzdsPrimitiveShape.Lg)
            .padding(QzdsPrimitiveSpacing.Md)
            .clip(QzdsPrimitiveShape.Lg)
            .background(color = QzdsPrimitiveColors.White, shape = QzdsPrimitiveShape.Lg)
            .border(QzdsPrimitiveSpacing.Xxxs, QzdsPrimitiveColors.White.copy(alpha = 0.2F), QzdsPrimitiveShape.Lg)
    ) {
        QzdsEmailAuthHeader(title = title)

        Column(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(top = QzdsPrimitiveSpacing.Xxl)
                .padding(top = QzdsPrimitiveSpacing.Md)
                .padding(horizontal = QzdsPrimitiveSpacing.Md)
        ) {
            content()
        }
    }
}

@Composable
internal fun QzdsEmailAuthStatusMessages(
    errorMessage: String?,
    successMessage: String?
) {
    QzdsEmailAuthStatusMessage(
        message = errorMessage,
        color = QzdsPrimitiveColors.Red500
    )
    QzdsEmailAuthStatusMessage(
        message = successMessage,
        color = QzdsPrimitiveColors.Green500
    )
}

@Composable
private fun BoxScope.QzdsEmailAuthHeader(title: String) {
    Row(
        Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .height(QzdsPrimitiveSpacing.Xxl)
            .background(
                QzdsPrimitiveColors.Yellow500,
                shape = QzdsTheme.bottomSheet.containerShape
            )
            .innerShadow(
                shape = QzdsTheme.bottomSheet.containerShape,
                shadow = Shadow(
                    radius = QzdsPrimitiveSpacing.Sm2,
                    color = QzdsPrimitiveColors.White.copy(alpha = 0.64F),
                )
            )
            .background(brush = headerRadialGradient),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            QzDsAnimatedText(text = title) { char ->
                Text(
                    char.toString(),
                    color = QzdsPrimitiveColors.White,
                    style = QzdsTheme.typography.subtitle2.copy(
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = QzdsPrimitiveColors.White,
                            blurRadius = 4f
                        )
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun QzdsEmailAuthStatusMessage(
    message: String?,
    color: Color
) {
    AnimatedVisibility(
        visible = message != null,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        Text(
            message.orEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = QzdsPrimitiveSpacing.Xs),
            style = QzdsTheme.typography.body2,
            color = color,
            textAlign = TextAlign.Center
        )
    }
}
