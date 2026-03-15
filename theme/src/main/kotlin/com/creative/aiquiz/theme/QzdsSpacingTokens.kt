package com.creative.aiquiz.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp

@Immutable
data class QzdsSpacingTokens(
    val componentPadding: Dp,
    val componentGap: Dp,
    val sectionPadding: Dp,
    val sectionGap: Dp,
    val screenPadding: Dp,
    val inlineGap: Dp,
    val stackGap: Dp,
    val touchTargetMin: Dp,
)

val defaultQzdsSpacing = QzdsSpacingTokens(
    componentPadding = QzdsPrimitiveSpacing.Sm,
    componentGap = QzdsPrimitiveSpacing.Xs,
    sectionPadding = QzdsPrimitiveSpacing.Md,
    sectionGap = QzdsPrimitiveSpacing.Sm,
    screenPadding = QzdsPrimitiveSpacing.Md,
    inlineGap = QzdsPrimitiveSpacing.Xs,
    stackGap = QzdsPrimitiveSpacing.Sm,
    touchTargetMin = QzdsPrimitiveSpacing.Xxxl,
)

val LocalQzdsSpacing = staticCompositionLocalOf { defaultQzdsSpacing }
