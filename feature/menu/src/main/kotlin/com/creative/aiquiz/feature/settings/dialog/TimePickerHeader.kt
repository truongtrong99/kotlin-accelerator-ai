package com.creative.aiquiz.feature.settings.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.creative.aiquiz.core.R
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

@Composable
internal fun TimePickerHeader(modifier: Modifier = Modifier) {
    val radialGlowBrush = remember {
        object : ShaderBrush() {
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
    }

    Row(
        modifier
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
            .background(brush = radialGlowBrush),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.notification_time),
            color = QzdsPrimitiveColors.White,
            style = QzdsTheme.typography.subtitle2.copy(
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = QzdsPrimitiveColors.White,
                    blurRadius = 4f
                )
            )
        )
        Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
        Image(
            painter = painterResource(R.drawable.ic_bell_notification),
            contentDescription = stringResource(R.string.notification_bell_icon),
            modifier = Modifier.size(QzdsPrimitiveIconSize.SmPlus)
        )
    }
}
