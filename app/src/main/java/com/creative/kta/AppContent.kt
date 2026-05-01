package com.creative.kta

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.creative.kta.ui.navigation.AppNavHost

@Composable
fun AppContent() {
    AppNavHost(
        navController = rememberNavController(),
        modifier = Modifier.fillMaxSize()
    )
}