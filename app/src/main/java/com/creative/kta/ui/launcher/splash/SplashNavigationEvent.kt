package com.creative.kta.ui.launcher.splash

sealed interface SplashNavigationEvent {

    data object NavigateToMenu : SplashNavigationEvent
}