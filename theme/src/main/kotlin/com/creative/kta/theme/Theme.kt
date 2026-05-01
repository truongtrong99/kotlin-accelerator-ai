package com.creative.kta.theme

import androidx.compose.runtime.Composable

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    QzdsTheme(content = content)
}

@Composable
fun UiComponentsTheme(content: @Composable () -> Unit) {
    AppTheme(content = content)
}
