package com.creative.aiquiz.feature.game.domain.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean

class GameTimer(private val scope: CoroutineScope) {

    companion object {
        private const val TAG = "GameTimer"
        private const val TICK_INTERVAL_MS = 16L // 60 FPS
        private const val PAUSE_CHECK_INTERVAL_MS = 50L // Snappy resume response
        private const val MAX_CONSECUTIVE_ERRORS = 3
    }

    private var timerJob: Job? = null
    private val isPaused = AtomicBoolean(false)

    fun start(
        totalMillis: Long,
        onTick: (Long) -> Unit,
        onComplete: suspend () -> Unit
    ) {
        stop()
        isPaused.set(false)

        onTick(totalMillis)

        timerJob = scope.launch {
            Timber.tag(TAG).d("Timer started: %dms", totalMillis)

            var endTime = System.currentTimeMillis() + totalMillis
            var consecutiveErrors = 0

            while (isActive) {
                if (isPaused.get()) {
                    val pauseStart = System.currentTimeMillis()
                    while (isPaused.get() && isActive) {
                        delay(PAUSE_CHECK_INTERVAL_MS)
                    }
                    val pauseDuration = System.currentTimeMillis() - pauseStart
                    endTime += pauseDuration
                    Timber.tag(TAG).d("Resumed after %dms pause", pauseDuration)
                    continue
                }

                val remaining = endTime - System.currentTimeMillis()

                if (remaining <= 0) {
                    try {
                        onTick(0L)
                        Timber.tag(TAG).d("Timer completed")
                        onComplete()
                    } catch (e: Exception) {
                        Timber.tag(TAG).e(e, "Error in onComplete callback")
                    }
                    break
                }

                try {
                    onTick(remaining)
                    consecutiveErrors = 0
                } catch (e: Exception) {
                    consecutiveErrors++
                    Timber.tag(TAG).e(e, "Error in onTick callback (%d/%d)", consecutiveErrors, MAX_CONSECUTIVE_ERRORS)
                    if (consecutiveErrors >= MAX_CONSECUTIVE_ERRORS) {
                        Timber.tag(TAG).e("Too many consecutive errors, stopping timer")
                        break
                    }
                }

                delay(TICK_INTERVAL_MS)
            }
        }
    }

    fun pause() {
        Timber.tag(TAG).d("Timer paused")
        isPaused.set(true)
    }

    fun resume() {
        Timber.tag(TAG).d("Timer resumed")
        isPaused.set(false)
    }

    fun stop() {
        Timber.tag(TAG).d("Timer stopped")
        timerJob?.cancel()
        timerJob = null
        isPaused.set(false)
    }
}
