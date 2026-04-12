package com.creative.aiquiz.feature.onboard

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
internal data class OnboardHeaderConfig(
    @param:StringRes val titleRes: Int,
    val color: Color,
    val glowColor: Color,
    @param:DrawableRes val iconRes: Int
)
