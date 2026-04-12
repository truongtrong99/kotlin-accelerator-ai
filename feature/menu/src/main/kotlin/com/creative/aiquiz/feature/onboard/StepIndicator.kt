package com.creative.aiquiz.feature.onboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.creative.aiquiz.theme.QzdsPrimitiveColors
import com.creative.aiquiz.theme.QzdsPrimitiveMotion
import com.creative.aiquiz.theme.QzdsPrimitiveSpacing

@Composable
internal fun StepIndicator(
    modifier: Modifier = Modifier,
    currentState: OnboardingUiState,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OnboardingUiState.steps.forEachIndexed { index, stepClass ->
            val isActive = currentState::class == stepClass
            val dotColor by animateColorAsState(
                targetValue = if (isActive) QzdsPrimitiveColors.White else QzdsPrimitiveColors.White.copy(alpha = 0.3f),
                animationSpec = tween(QzdsPrimitiveMotion.MEDIUM, easing = QzdsPrimitiveMotion.EaseStandard),
                label = "dot_color_$index"
            )
            Box(
                modifier = Modifier
                    .animateContentSize()
                    .clip(if (isActive) RoundedCornerShape(4.dp) else CircleShape)
                    .background(dotColor)
                    .then(
                        if (isActive) Modifier.width(24.dp).height(8.dp)
                        else Modifier.size(8.dp)
                    )
            )
            if (index < OnboardingUiState.steps.lastIndex) {
                Spacer(modifier = Modifier.width(QzdsPrimitiveSpacing.Sm2))
            }
        }
    }
}
