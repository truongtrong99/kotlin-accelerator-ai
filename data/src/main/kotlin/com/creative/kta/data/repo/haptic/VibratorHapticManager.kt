package com.creative.kta.data.repo.haptic

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi
import com.creative.kta.domain.local.LocalDataManager
import com.creative.kta.domain.service.haptic.HapticManager
import com.creative.kta.domain.service.haptic.HapticType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber

class VibratorHapticManager(
    context: Context,
    private val localDataManager: LocalDataManager,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob())
) : HapticManager {

    companion object {
        private const val THROTTLE_MS = 150L
    }

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
            ?.defaultVibrator?.takeIf { it.hasVibrator() }
    } else {
        @Suppress("DEPRECATION")
        (context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)
            ?.takeIf { it.hasVibrator() }
    }

    @Volatile
    private var hapticEnabledCached = true

    @Volatile
    private var lastPlayTimeMs = 0L

    override val isHapticEnabled: Flow<Boolean> =
        localDataManager.userSetting.map { it.hapticEnabled }

    init {
        scope.launch {
            isHapticEnabled.collect { hapticEnabledCached = it }
        }
    }

    override fun playHaptic(type: HapticType) {
        val v = vibrator ?: return
        if (!hapticEnabledCached) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastPlayTimeMs < THROTTLE_MS) return
        lastPlayTimeMs = now

        safeVibrate(v, effectForType(type))
    }

    override suspend fun setHapticEnabled(enabled: Boolean) {
        val current = localDataManager.userSetting.first()
        localDataManager.saveUserSetting(current.copy(hapticEnabled = enabled))
    }

    private fun effectForType(type: HapticType): VibrationEffect = when (type) {
        HapticType.ButtonClick -> clickEffect()
        HapticType.AnswerSelected -> mediumEffect()
        HapticType.AnswerCorrect -> successEffect()
        HapticType.AnswerWrong -> errorEffect()
        HapticType.LifelineUsed -> mediumEffect()
        HapticType.LevelUp -> doubleClickEffect()
        HapticType.Victory -> victoryEffect()
        HapticType.GameOver -> heavyEffect()
        HapticType.TimerWarning -> timerWarningEffect()
        HapticType.TimerCritical -> timerCriticalEffect()
        HapticType.CorrectAnswerReveal -> correctRevealEffect()
        HapticType.WatchAdContinue -> watchAdEffect()
        HapticType.WalkAwayConfirm -> walkAwayEffect()
        HapticType.MilestoneReached -> milestoneEffect()
    }

    private fun safeVibrate(v: Vibrator, effect: VibrationEffect) {
        try {
            v.cancel()
            v.vibrate(effect)
        } catch (_: Exception) {
            // Silently ignore — haptics are non-critical feedback
        }
    }

    // ========== Composition Safety Helper ==========

    @RequiresApi(Build.VERSION_CODES.R)
    private fun compositionOrFallback(
        primitiveIds: IntArray,
        composition: () -> VibrationEffect,
        fallback: () -> VibrationEffect
    ): VibrationEffect {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val v = vibrator ?: return fallback()
            if (v.arePrimitivesSupported(*primitiveIds).all { it }) {
                return try {
                    composition()
                } catch (e: IllegalArgumentException) {
                    Timber.w(e, "Composition failed, using fallback")
                    fallback()
                }
            }
        }
        return fallback()
    }

    // ========== Existing Vibration Patterns (upgraded) ==========

    private fun clickEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
        } else {
            VibrationEffect.createOneShot(10L, VibrationEffect.DEFAULT_AMPLITUDE)
        }

    private fun mediumEffect(): VibrationEffect =
        VibrationEffect.createOneShot(30L, 150)

    private fun successEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            compositionOrFallback(
                primitiveIds = intArrayOf(
                    VibrationEffect.Composition.PRIMITIVE_CLICK
                ),
                composition = {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.8f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 100)
                        .compose()
                },
                fallback = { successWaveform() }
            )
        } else {
            successWaveform()
        }

    private fun successWaveform(): VibrationEffect =
        VibrationEffect.createWaveform(
            longArrayOf(0, 40, 60, 40, 60, 40),
            intArrayOf(0, 180, 0, 200, 0, 220),
            -1
        )

    private fun errorEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            compositionOrFallback(
                primitiveIds = intArrayOf(
                    VibrationEffect.Composition.PRIMITIVE_QUICK_FALL,
                    VibrationEffect.Composition.PRIMITIVE_CLICK
                ),
                composition = {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_FALL, 1.0f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.8f, 150)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_FALL, 1.0f, 150)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f, 150)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_FALL, 1.0f, 150)
                        .compose()
                },
                fallback = { errorWaveform() }
            )
        } else {
            errorWaveform()
        }

    /** Strong 1-second buzzing pattern for wrong answer */
    private fun errorWaveform(): VibrationEffect =
        VibrationEffect.createWaveform(
            longArrayOf(0, 150, 50, 200, 50, 200, 50, 150, 50, 100),
            intArrayOf(0, 255, 0, 255, 0, 255, 0, 230, 0, 200),
            -1
        )

    private fun doubleClickEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK)
        } else {
            VibrationEffect.createWaveform(
                longArrayOf(0, 15, 50, 15),
                intArrayOf(0, 200, 0, 200),
                -1
            )
        }

    private fun victoryEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            compositionOrFallback(
                primitiveIds = intArrayOf(
                    VibrationEffect.Composition.PRIMITIVE_SLOW_RISE,
                    VibrationEffect.Composition.PRIMITIVE_CLICK
                ),
                composition = {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE, 0.5f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.7f, 60)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 60)
                        .compose()
                },
                fallback = { victoryWaveform() }
            )
        } else {
            victoryWaveform()
        }

    private fun victoryWaveform(): VibrationEffect =
        VibrationEffect.createWaveform(
            longArrayOf(0, 60, 80, 80, 80, 100, 80, 120),
            intArrayOf(0, 100, 0, 150, 0, 200, 0, 255),
            -1
        )

    private fun heavyEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
        } else {
            VibrationEffect.createOneShot(50L, 255)
        }

    // ========== New Vibration Patterns ==========

    private fun timerWarningEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            compositionOrFallback(
                primitiveIds = intArrayOf(VibrationEffect.Composition.PRIMITIVE_TICK),
                composition = {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.4f)
                        .compose()
                },
                fallback = { VibrationEffect.createOneShot(15L, 100) }
            )
        } else {
            VibrationEffect.createOneShot(15L, 100)
        }

    private fun timerCriticalEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            compositionOrFallback(
                primitiveIds = intArrayOf(VibrationEffect.Composition.PRIMITIVE_CLICK),
                composition = {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.7f)
                        .compose()
                },
                fallback = { VibrationEffect.createOneShot(20L, 180) }
            )
        } else {
            VibrationEffect.createOneShot(20L, 180)
        }

    private fun correctRevealEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            compositionOrFallback(
                primitiveIds = intArrayOf(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE),
                composition = {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE, 0.6f)
                        .compose()
                },
                fallback = {
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 30, 30),
                        intArrayOf(0, 100, 200),
                        -1
                    )
                }
            )
        } else {
            VibrationEffect.createWaveform(
                longArrayOf(0, 30, 30),
                intArrayOf(0, 100, 200),
                -1
            )
        }

    private fun watchAdEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            compositionOrFallback(
                primitiveIds = intArrayOf(
                    VibrationEffect.Composition.PRIMITIVE_CLICK,
                    VibrationEffect.Composition.PRIMITIVE_TICK
                ),
                composition = {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.5f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.3f, 80)
                        .compose()
                },
                fallback = {
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 20, 60, 15),
                        intArrayOf(0, 140, 0, 80),
                        -1
                    )
                }
            )
        } else {
            VibrationEffect.createWaveform(
                longArrayOf(0, 20, 60, 15),
                intArrayOf(0, 140, 0, 80),
                -1
            )
        }

    private fun walkAwayEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            compositionOrFallback(
                primitiveIds = intArrayOf(VibrationEffect.Composition.PRIMITIVE_CLICK),
                composition = {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.8f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.6f, 50)
                        .compose()
                },
                fallback = {
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 25, 50, 25),
                        intArrayOf(0, 200, 0, 160),
                        -1
                    )
                }
            )
        } else {
            VibrationEffect.createWaveform(
                longArrayOf(0, 25, 50, 25),
                intArrayOf(0, 200, 0, 160),
                -1
            )
        }

    private fun milestoneEffect(): VibrationEffect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            compositionOrFallback(
                primitiveIds = intArrayOf(
                    VibrationEffect.Composition.PRIMITIVE_TICK,
                    VibrationEffect.Composition.PRIMITIVE_CLICK
                ),
                composition = {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.4f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.6f, 40)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f, 40)
                        .compose()
                },
                fallback = {
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 15, 20, 25, 20, 35),
                        intArrayOf(0, 100, 0, 150, 0, 200),
                        -1
                    )
                }
            )
        } else {
            VibrationEffect.createWaveform(
                longArrayOf(0, 15, 20, 25, 20, 35),
                intArrayOf(0, 100, 0, 150, 0, 200),
                -1
            )
        }
}
