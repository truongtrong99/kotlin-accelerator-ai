package com.creative.aiquiz

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.creative.aiquiz.core.navigation.GameRouteData
import com.creative.aiquiz.data.repo.audio.AudioManager
import com.creative.aiquiz.data.repo.audio.AudioType
import com.creative.aiquiz.ui.navigation.AppNavHost
import org.koin.compose.koinInject

@Composable
fun AppContent() {
    val navController = rememberNavController()
    val audioManager: AudioManager = koinInject()
    val context = LocalContext.current
    val activity = context as? LauncherActivity

    // Start menu music when app content loads
    LaunchedEffect(Unit) {
        audioManager.startBackgroundMusic(AudioType.BackgroundMusic.MenuMusic)
    }

    // Listen to navigation changes to switch music tracks
    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val isGameScreen = destination.route?.contains(GameRouteData::class.qualifiedName ?: "GameRouteData") == true
            activity?.setGameScreen(isGameScreen)
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }

    AppNavHost(
        navController = navController,
        modifier = Modifier.fillMaxSize()
    )
}