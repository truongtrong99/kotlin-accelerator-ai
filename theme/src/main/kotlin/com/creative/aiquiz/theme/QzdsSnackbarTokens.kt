package com.creative.aiquiz.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

@Immutable
data class QzdsSnackbarTokens(
    // Container
    val containerShape: Shape,
    val containerColor: Color,
    val contentColor: Color,
    val actionColor: Color,
    val contentPadding: Dp,
    val elevation: Dp,
    // Variant colors
    val successContainerColor: Color,
    val successContentColor: Color,
    val errorContainerColor: Color,
    val errorContentColor: Color,
    val warningContainerColor: Color,
    val warningContentColor: Color,
    val infoContainerColor: Color,
    val infoContentColor: Color,
    // Icon
    val iconSize: Dp,
    val iconPadding: Dp,
    // Motion
    val enterDurationMs: Int,
    val exitDurationMs: Int,
    val autoDismissDurationMs: Long,
)

val defaultQzdsSnackbar = QzdsSnackbarTokens(
    containerShape = QzdsPrimitiveShape.Xxxl,
    containerColor = QzdsPrimitiveColors.Black800,
    contentColor = QzdsPrimitiveColors.White,
    actionColor = QzdsPrimitiveColors.Purple400,
    contentPadding = QzdsPrimitiveSpacing.Md,
    elevation = QzdsPrimitiveElevation.Medium,
    successContainerColor = QzdsPrimitiveColors.Green900,
    successContentColor = QzdsPrimitiveColors.Green100,
    errorContainerColor = QzdsPrimitiveColors.Red900,
    errorContentColor = QzdsPrimitiveColors.Red100,
    warningContainerColor = QzdsPrimitiveColors.Yellow900,
    warningContentColor = QzdsPrimitiveColors.Yellow100,
    infoContainerColor = QzdsPrimitiveColors.Blue900,
    infoContentColor = QzdsPrimitiveColors.Blue100,
    iconSize = QzdsPrimitiveSpacing.Lg,
    iconPadding = QzdsPrimitiveSpacing.Sm2,
    enterDurationMs = QzdsPrimitiveMotion.Medium,
    exitDurationMs = QzdsPrimitiveMotion.Short,
    autoDismissDurationMs = 4000L,
)

val LocalQzdsSnackbar = staticCompositionLocalOf { defaultQzdsSnackbar }
