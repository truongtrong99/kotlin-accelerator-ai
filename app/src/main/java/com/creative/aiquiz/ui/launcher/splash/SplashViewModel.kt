package com.creative.aiquiz.ui.launcher.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.creative.aiquiz.biz.repo.audio.AudioManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Created by dan on 11/10/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

interface ISplashViewModel {
    val loadingProgress: StateFlow<Float>
    val navigationEvent: SharedFlow<SplashNavigationEvent>
}

class SplashViewModel(
    private val audioManager: AudioManager
) : ViewModel(), ISplashViewModel {

    private val _loadingProgress = MutableStateFlow(0.0f)
    override val loadingProgress: StateFlow<Float> = _loadingProgress.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<SplashNavigationEvent>()
    override val navigationEvent: SharedFlow<SplashNavigationEvent> = _navigationEvent.asSharedFlow()

    init {
        startLoading()
    }

    private fun startLoading() {
        viewModelScope.launch(Dispatchers.IO) {
            _loadingProgress.value = 0.0f

            // Initialize audio manager during splash (preload all sounds)
            audioManager.initialize()

            // Random loading duration between 3000ms and 4201ms
            val loadingDurationMs = Random.nextLong(3000, 4201)
            // Progress update interval (update every 50ms for smooth animation)
            val updateIntervalMs = 16L
            val totalSteps = loadingDurationMs / updateIntervalMs
            // Simulate loading with progress updates
            var currentStep = 0
            while (currentStep < totalSteps) {
                delay(updateIntervalMs)
                currentStep++

                // Calculate progress (0.0 to 1.0)
                val newProgress = (currentStep.toFloat() / totalSteps).coerceIn(0.0f, 1.0f)
                _loadingProgress.value = newProgress
            }

            // Ensure progress reaches 100%
            _loadingProgress.value = 1.0f

            // Brief pause to show 100% completion
            delay(100)

            // Start background music (will respect music setting)
            audioManager.startBackgroundMusic()

            // Emit navigation event
            _navigationEvent.emit(SplashNavigationEvent.NavigateToMenu)
        }
    }
}
