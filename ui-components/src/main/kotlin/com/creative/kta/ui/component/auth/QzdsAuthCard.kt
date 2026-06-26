package com.creative.kta.ui.component.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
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
import coil3.compose.AsyncImage
import com.creative.kta.core.R
import com.creative.kta.theme.QzdsPrimitiveColors
import com.creative.kta.theme.QzdsPrimitiveIconSize
import com.creative.kta.theme.QzdsPrimitiveShape
import com.creative.kta.theme.QzdsPrimitiveSpacing
import com.creative.kta.theme.QzdsTheme

private val qzdsAuthCardBackgroundGradient = Brush.verticalGradient(
    colors = listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50)
)

private val qzdsAuthCardBorderGradient = Brush.verticalGradient(
    colors = listOf(
        QzdsPrimitiveColors.White.copy(alpha = 0.3F),
        QzdsPrimitiveColors.White.copy(alpha = 0.1F)
    )
)

private val qzdsAuthHeaderRadialGradient = object : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val biggerDimension = maxOf(size.height, size.width)
        return RadialGradientShader(
            colors = listOf(
                QzdsPrimitiveColors.Yellow100.copy(alpha = 0.42F),
                QzdsPrimitiveColors.Transparent
            ),
            center = size.center,
            radius = biggerDimension / 2.5f,
            colorStops = listOf(0f, 0.95f)
        )
    }
}

@Composable
internal fun QzdsAuthCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier
            .padding(QzdsPrimitiveSpacing.Sm)
            .fillMaxWidth()
            .wrapContentHeight()
            .background(
                brush = qzdsAuthCardBackgroundGradient,
                shape = QzdsPrimitiveShape.Lg
            )
            .border(
                width = QzdsPrimitiveSpacing.Xxxs,
                brush = qzdsAuthCardBorderGradient,
                shape = QzdsPrimitiveShape.Lg
            )
            .padding(QzdsPrimitiveSpacing.Md)
            .background(color = QzdsPrimitiveColors.White, shape = QzdsPrimitiveShape.Lg)
            .border(
                width = QzdsPrimitiveSpacing.Xxxs,
                color = QzdsPrimitiveColors.White.copy(alpha = 0.2F),
                shape = QzdsPrimitiveShape.Lg
            )
    ) {
        QzdsAuthHeader()
        content()
    }
}

@Composable
private fun QzdsAuthHeader() {
    Row(
        Modifier
            .fillMaxWidth()
            .height(QzdsPrimitiveSpacing.Xxl)
            .background(
                color = QzdsPrimitiveColors.Yellow500,
                shape = QzdsTheme.bottomSheet.containerShape
            )
            .innerShadow(
                shape = QzdsTheme.bottomSheet.containerShape,
                shadow = Shadow(
                    radius = QzdsPrimitiveSpacing.Sm2,
                    color = QzdsPrimitiveColors.White.copy(alpha = 0.64F),
                )
            )
            .background(brush = qzdsAuthHeaderRadialGradient),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.sync_your_progress).uppercase(),
            color = QzdsPrimitiveColors.White,
            style = QzdsTheme.typography.subtitle2.copy(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = QzdsPrimitiveColors.White,
                    blurRadius = 4f
                )
            )
        )
        Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
        AsyncImage(
            model = R.drawable.ic_login,
            contentDescription = stringResource(R.string.sync_your_progress),
            modifier = Modifier.size(QzdsPrimitiveIconSize.SmPlus)
        )
    }
}
