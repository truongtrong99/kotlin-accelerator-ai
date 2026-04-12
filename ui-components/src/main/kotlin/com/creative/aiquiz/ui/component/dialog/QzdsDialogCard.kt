package com.creative.aiquiz.ui.component.dialog

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveIconSize
import com.creative.aiquiz.theme.QzdsPrimitiveShape
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing
import com.creative.aiquiz.theme.QzdsTheme

/**
 * Reusable dialog card with a gradient outer container, white inner box,
 * and a colored header row with RadialGradientShader glow effect.
 *
 * Shared by: OnboardingCard, CategoryPickerContent, GameHistoryContent.
 */
@Composable
fun QzdsDialogCard(
    headerTitle: String,
    headerColor: Color,
    headerGlowColor: Color,
    @DrawableRes headerIconRes: Int,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier.padding(QzdsPrimitiveSpacing.Sm)) {
        // Outer purple gradient container
        Box(
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(QzdsPrimitiveColors.Purple600, QzdsPrimitiveColors.Purple50)
                    ),
                    shape = QzdsPrimitiveShape.Lg
                )
                .border(
                    QzdsPrimitiveSpacing.Xxxs,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            QzdsPrimitiveColors.White.copy(alpha = 0.3f),
                            QzdsPrimitiveColors.White.copy(alpha = 0.1f)
                        )
                    ),
                    QzdsPrimitiveShape.Lg
                )
                .padding(QzdsPrimitiveSpacing.Md)
        ) {
            // Inner white content container
            Box(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(color = QzdsPrimitiveColors.White, shape = QzdsPrimitiveShape.Lg)
                    .border(
                        QzdsPrimitiveSpacing.Xxxs,
                        QzdsPrimitiveColors.White.copy(alpha = 0.2f),
                        QzdsPrimitiveShape.Lg
                    )
            ) {
                // Colored header strip with title and icon
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(QzdsPrimitiveSpacing.Xxl)
                        .background(headerColor, shape = QzdsTheme.bottomSheet.containerShape)
                        .innerShadow(
                            shape = QzdsTheme.bottomSheet.containerShape,
                            shadow = Shadow(
                                radius = QzdsPrimitiveSpacing.Sm2,
                                color = QzdsPrimitiveColors.White.copy(alpha = 0.64f)
                            )
                        )
                        .background(
                            brush = remember(headerGlowColor) {
                                object : ShaderBrush() {
                                    override fun createShader(size: Size): Shader {
                                        val biggerDimension = maxOf(size.height, size.width)
                                        return RadialGradientShader(
                                            colors = listOf(
                                                headerGlowColor.copy(alpha = 0.42f),
                                                QzdsPrimitiveColors.Transparent
                                            ),
                                            center = size.center,
                                            radius = biggerDimension / 2.5f,
                                            colorStops = listOf(0f, 0.95f)
                                        )
                                    }
                                }
                            }
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        headerTitle.uppercase(),
                        color = QzdsPrimitiveColors.White,
                        style = QzdsTheme.typography.subtitle2.copy(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = QzdsPrimitiveColors.White,
                                blurRadius = 4f
                            )
                        )
                    )
                    Spacer(Modifier.size(QzdsPrimitiveSpacing.Xs))
                    Icon(
                        painter = painterResource(id = headerIconRes),
                        contentDescription = headerTitle,
                        tint = QzdsPrimitiveColors.White,
                        modifier = Modifier.size(QzdsPrimitiveIconSize.SmPlus)
                    )
                }

                // Content area below header
                Column(
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = QzdsPrimitiveSpacing.Xxl)
                        .padding(top = QzdsPrimitiveSpacing.Md)
                        .padding(horizontal = QzdsPrimitiveSpacing.Md)
                        .padding(bottom = QzdsPrimitiveSpacing.Md),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = content
                )
            }
        }
    }
}
