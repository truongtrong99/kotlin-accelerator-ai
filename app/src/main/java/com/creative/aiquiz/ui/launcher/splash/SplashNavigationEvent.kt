package com.creative.aiquiz.ui.launcher.splash

sealed interface SplashNavigationEvent {

    data object NavigateToMenu : SplashNavigationEvent
}