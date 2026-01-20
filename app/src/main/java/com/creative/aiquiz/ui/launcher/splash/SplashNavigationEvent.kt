package com.creative.aiquiz.ui.launcher.splash

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

/**
 * Navigation gameEvents from Splash screen
 */
sealed interface SplashNavigationEvent {
    /**
     * Navigate to Menu screen after loading completes
     */
    data object NavigateToMenu : SplashNavigationEvent
}