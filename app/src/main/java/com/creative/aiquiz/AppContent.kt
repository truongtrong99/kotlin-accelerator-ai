package com.creative.aiquiz

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.creative.aiquiz.ui.navigation.AppNavHost

/**
 * Main content composable for the app.
 * Sets up the navigation controller and NavHost.
 */
@Composable
fun AppContent() {
    AppNavHost(
        navController = rememberNavController(),
        modifier = Modifier.fillMaxSize()
    )
}