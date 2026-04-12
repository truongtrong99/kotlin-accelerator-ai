package com.creative.aiquiz.ui.component.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.creative.aiquiz.theme.QzdsSnackbarTokens
import com.creative.aiquiz.theme.QzdsTheme
import com.creative.aiquiz.ui.components.R
import kotlinx.coroutines.delay

@Stable
sealed interface QzdsSnackbarVariant {
    data object Default : QzdsSnackbarVariant
    data object Success : QzdsSnackbarVariant
    data object Error : QzdsSnackbarVariant
    data object Warning : QzdsSnackbarVariant
    data object Info : QzdsSnackbarVariant
}

@Composable
fun QzdsSnackbar(
    message: String,
    variant: QzdsSnackbarVariant,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    icon: (@Composable () -> Unit)? = null,
) {
    val tokens = QzdsTheme.snackbar

    val containerColor = variantContainerColor(variant, tokens)
    val contentColor = variantContentColor(variant, tokens)

    LaunchedEffect(visible) {
        if (visible) {
            delay(tokens.autoDismissDurationMs)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(tween(tokens.enterDurationMs)) { it } +
            fadeIn(tween(tokens.enterDurationMs)),
        exit = slideOutVertically(tween(tokens.exitDurationMs)) { it } +
            fadeOut(tween(tokens.exitDurationMs)),
    ) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = tokens.containerShape,
            color = containerColor,
            contentColor = contentColor,
            shadowElevation = tokens.elevation,
        ) {
            Row(
                modifier = Modifier.padding(tokens.contentPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
            ) {
                if (icon != null) {
                    icon()
                    Spacer(Modifier.size(tokens.iconPadding))
                } else {
                    variantIconRes(variant)?.let { iconRes ->
                        AsyncImage(
                            model = iconRes,
                            contentDescription = "Snackbar status icon",
                            modifier = Modifier.size(tokens.iconSize),
                            colorFilter = ColorFilter.tint(contentColor),
                        )
                        Spacer(Modifier.size(tokens.iconPadding))
                    }
                }

                Text(
                    text = message,
                    modifier = Modifier.weight(1f),
                    style = QzdsTheme.typography.body2Bold,
                    color = contentColor,
                )

                if (actionLabel != null && onAction != null) {
                    Spacer(Modifier.width(tokens.iconPadding))
                    TextButton(onClick = onAction) {
                        Text(
                            text = actionLabel,
                            color = tokens.actionColor,
                            style = QzdsTheme.typography.body2Bold,
                        )
                    }
                }
            }
        }
    }
}

private fun variantIconRes(variant: QzdsSnackbarVariant): Int? = when (variant) {
    QzdsSnackbarVariant.Default -> null
    QzdsSnackbarVariant.Success -> R.drawable.ic_check_circle
    QzdsSnackbarVariant.Error -> R.drawable.ic_x_circle
    QzdsSnackbarVariant.Warning -> R.drawable.ic_warning_triangle
    QzdsSnackbarVariant.Info -> R.drawable.ic_info_circle
}

@Composable
private fun variantContainerColor(
    variant: QzdsSnackbarVariant,
    tokens: QzdsSnackbarTokens,
): Color = when (variant) {
    QzdsSnackbarVariant.Default -> tokens.containerColor
    QzdsSnackbarVariant.Success -> tokens.successContainerColor
    QzdsSnackbarVariant.Error -> tokens.errorContainerColor
    QzdsSnackbarVariant.Warning -> tokens.warningContainerColor
    QzdsSnackbarVariant.Info -> tokens.infoContainerColor
}

@Composable
private fun variantContentColor(
    variant: QzdsSnackbarVariant,
    tokens: QzdsSnackbarTokens,
): Color = when (variant) {
    QzdsSnackbarVariant.Default -> tokens.contentColor
    QzdsSnackbarVariant.Success -> tokens.successContentColor
    QzdsSnackbarVariant.Error -> tokens.errorContentColor
    QzdsSnackbarVariant.Warning -> tokens.warningContentColor
    QzdsSnackbarVariant.Info -> tokens.infoContentColor
}

@Preview
@Composable
private fun QzdsSnackbarSuccessPreview() {
    QzdsSnackbar(
        message = "Quiz saved successfully!",
        variant = QzdsSnackbarVariant.Success,
        onDismiss = {},
    )
}

@Preview
@Composable
private fun QzdsSnackbarErrorPreview() {
    QzdsSnackbar(
        message = "Failed to load quiz.",
        variant = QzdsSnackbarVariant.Error,
        actionLabel = "Retry",
        onAction = {},
        onDismiss = {},
    )
}
