package com.example.core.haptic

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Centralized Haptic Feedback engine for Shift Negar (شیفت‌نگار).
 * Coordinates all tactile feedback through user preferences (enabled state & intensity).
 * Provides clean, delicate, battery-friendly vibrations without duplicates or rattles.
 */
class HapticManager private constructor(private val appContext: Context) {

    private val preferences = HapticPreferences.getInstance(appContext)

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? by lazy {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (e: Exception) {
            null
        }
    }

    private var lastVibrateTimestamp = 0L
    private val debounceThresholdMs = 35L

    val isEnabled: Boolean
        get() = preferences.isHapticEnabled.value

    val intensity: HapticIntensity
        get() = preferences.hapticIntensity.value

    /**
     * Subtle, crisp feedback for bottom navigation and navigation rail tabs.
     */
    fun performNavFeedback() {
        performVibration(FeedbackType.NAV)
    }

    /**
     * Tangible, satisfying feedback for Quick Access menu cards on the dashboard.
     */
    fun performQuickAccessFeedback() {
        performVibration(FeedbackType.QUICK_ACCESS)
    }

    /**
     * Slightly firmer, definite feedback for primary buttons and confirmation actions.
     */
    fun performButtonFeedback() {
        performVibration(FeedbackType.PRIMARY_BUTTON)
    }

    /**
     * Light, delicate feedback for switches, radio options, chips, and segment toggles.
     */
    fun performSelectionFeedback() {
        performVibration(FeedbackType.SELECTION)
    }

    /**
     * Distinct dual-pulse feedback for successful operations (save, import, export).
     */
    fun performSuccessFeedback() {
        performVibration(FeedbackType.SUCCESS)
    }

    /**
     * Subtle warning pattern for validation errors or deletions.
     */
    fun performErrorFeedback() {
        performVibration(FeedbackType.ERROR)
    }

    /**
     * Test vibration specifically demonstrating the currently selected or specified intensity.
     */
    fun performTestFeedback(customIntensity: HapticIntensity? = null) {
        val targetIntensity = customIntensity ?: intensity
        performCustomVibration(FeedbackType.PRIMARY_BUTTON, targetIntensity, bypassDebounce = true)
    }

    private enum class FeedbackType {
        NAV,
        QUICK_ACCESS,
        PRIMARY_BUTTON,
        SELECTION,
        SUCCESS,
        ERROR
    }

    private fun performVibration(type: FeedbackType) {
        if (!isEnabled) return
        performCustomVibration(type, intensity, bypassDebounce = false)
    }

    private fun performCustomVibration(
        type: FeedbackType,
        targetIntensity: HapticIntensity,
        bypassDebounce: Boolean = false
    ) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return

        val now = SystemClock.uptimeMillis()
        if (!bypassDebounce && (now - lastVibrateTimestamp < debounceThresholdMs)) {
            return
        }
        lastVibrateTimestamp = now

        try {
            when (type) {
                FeedbackType.NAV, FeedbackType.SELECTION -> {
                    triggerTick(vib, targetIntensity)
                }
                FeedbackType.QUICK_ACCESS -> {
                    triggerClick(vib, targetIntensity)
                }
                FeedbackType.PRIMARY_BUTTON -> {
                    triggerHeavyClick(vib, targetIntensity)
                }
                FeedbackType.SUCCESS -> {
                    triggerSuccessPattern(vib, targetIntensity)
                }
                FeedbackType.ERROR -> {
                    triggerErrorPattern(vib, targetIntensity)
                }
            }
        } catch (_: Exception) {
            // Gracefully ignore device-specific vibrator exceptions
        }
    }

    private fun triggerTick(vib: Vibrator, intensity: HapticIntensity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && intensity == HapticIntensity.MILD) {
            vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            return
        }

        val (duration, amplitude) = when (intensity) {
            HapticIntensity.MILD -> Pair(10L, 40)
            HapticIntensity.MEDIUM -> Pair(16L, 90)
            HapticIntensity.STRONG -> Pair(26L, 180)
        }
        vibrateOneShot(vib, duration, amplitude)
    }

    private fun triggerClick(vib: Vibrator, intensity: HapticIntensity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && intensity == HapticIntensity.MEDIUM) {
            vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            return
        }

        val (duration, amplitude) = when (intensity) {
            HapticIntensity.MILD -> Pair(12L, 55)
            HapticIntensity.MEDIUM -> Pair(20L, 120)
            HapticIntensity.STRONG -> Pair(32L, 210)
        }
        vibrateOneShot(vib, duration, amplitude)
    }

    private fun triggerHeavyClick(vib: Vibrator, intensity: HapticIntensity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && intensity == HapticIntensity.STRONG) {
            vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
            return
        }

        val (duration, amplitude) = when (intensity) {
            HapticIntensity.MILD -> Pair(18L, 75)
            HapticIntensity.MEDIUM -> Pair(28L, 160)
            HapticIntensity.STRONG -> Pair(44L, 255)
        }
        vibrateOneShot(vib, duration, amplitude)
    }

    private fun triggerSuccessPattern(vib: Vibrator, intensity: HapticIntensity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val (pulse1, pause, pulse2) = when (intensity) {
                HapticIntensity.MILD -> Triple(12L, 45L, 14L)
                HapticIntensity.MEDIUM -> Triple(18L, 45L, 22L)
                HapticIntensity.STRONG -> Triple(26L, 45L, 32L)
            }
            val (amp1, amp2) = when (intensity) {
                HapticIntensity.MILD -> Pair(50, 75)
                HapticIntensity.MEDIUM -> Pair(100, 160)
                HapticIntensity.STRONG -> Pair(180, 255)
            }
            if (vib.hasAmplitudeControl()) {
                val timings = longArrayOf(0, pulse1, pause, pulse2)
                val amplitudes = intArrayOf(0, amp1, 0, amp2)
                vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                return
            }
        }
        val timings = when (intensity) {
            HapticIntensity.MILD -> longArrayOf(0, 14, 45, 16)
            HapticIntensity.MEDIUM -> longArrayOf(0, 20, 45, 24)
            HapticIntensity.STRONG -> longArrayOf(0, 30, 45, 36)
        }
        @Suppress("DEPRECATION")
        vib.vibrate(timings, -1)
    }

    private fun triggerErrorPattern(vib: Vibrator, intensity: HapticIntensity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val (pulse, pause) = when (intensity) {
                HapticIntensity.MILD -> Pair(20L, 40L)
                HapticIntensity.MEDIUM -> Pair(30L, 45L)
                HapticIntensity.STRONG -> Pair(42L, 50L)
            }
            val amp = when (intensity) {
                HapticIntensity.MILD -> 80
                HapticIntensity.MEDIUM -> 160
                HapticIntensity.STRONG -> 255
            }
            if (vib.hasAmplitudeControl()) {
                val timings = longArrayOf(0, pulse, pause, pulse)
                val amplitudes = intArrayOf(0, amp, 0, amp)
                vib.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                return
            }
        }
        val timings = when (intensity) {
            HapticIntensity.MILD -> longArrayOf(0, 20, 40, 20)
            HapticIntensity.MEDIUM -> longArrayOf(0, 30, 45, 30)
            HapticIntensity.STRONG -> longArrayOf(0, 42, 50, 42)
        }
        @Suppress("DEPRECATION")
        vib.vibrate(timings, -1)
    }

    private fun vibrateOneShot(vib: Vibrator, durationMs: Long, amplitude: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val clampedAmplitude = amplitude.coerceIn(1, 255)
            val effect = if (vib.hasAmplitudeControl()) {
                VibrationEffect.createOneShot(durationMs, clampedAmplitude)
            } else {
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            vib.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(durationMs)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: HapticManager? = null

        fun getInstance(context: Context): HapticManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: HapticManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}

/**
 * Convenient Compose helper to retrieve the app's central [HapticManager].
 */
@Composable
fun rememberHapticManager(): HapticManager {
    val context = LocalContext.current
    return remember(context) { HapticManager.getInstance(context) }
}
