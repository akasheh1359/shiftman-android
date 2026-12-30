package com.example.core.haptic

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Three levels of haptic intensity supported by Shift Negar.
 */
enum class HapticIntensity(val title: String, val subtitle: String) {
    MILD("ملایم", "ظریف و کم‌صدا"),
    MEDIUM("متوسط", "استاندارد و طبیعی"),
    STRONG("قوی", "محسوس و محکم")
}

/**
 * SharedPreferences storage for Haptic Feedback settings.
 * Persists user preference for enabled state and intensity across app restarts.
 */
class HapticPreferences private constructor(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _isHapticEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_HAPTIC_ENABLED, DEFAULT_HAPTIC_ENABLED)
    )
    val isHapticEnabled: StateFlow<Boolean> = _isHapticEnabled.asStateFlow()

    private val _hapticIntensity = MutableStateFlow(
        try {
            HapticIntensity.valueOf(
                prefs.getString(KEY_HAPTIC_INTENSITY, DEFAULT_HAPTIC_INTENSITY.name)
                    ?: DEFAULT_HAPTIC_INTENSITY.name
            )
        } catch (e: Exception) {
            DEFAULT_HAPTIC_INTENSITY
        }
    )
    val hapticIntensity: StateFlow<HapticIntensity> = _hapticIntensity.asStateFlow()

    fun setHapticEnabled(enabled: Boolean) {
        _isHapticEnabled.value = enabled
        prefs.edit().putBoolean(KEY_HAPTIC_ENABLED, enabled).apply()
    }

    fun setHapticIntensity(intensity: HapticIntensity) {
        _hapticIntensity.value = intensity
        prefs.edit().putString(KEY_HAPTIC_INTENSITY, intensity.name).apply()
    }

    companion object {
        private const val PREFS_NAME = "app_haptic_prefs"
        private const val KEY_HAPTIC_ENABLED = "key_haptic_enabled"
        private const val KEY_HAPTIC_INTENSITY = "key_haptic_intensity"

        const val DEFAULT_HAPTIC_ENABLED = true
        val DEFAULT_HAPTIC_INTENSITY = HapticIntensity.MEDIUM

        @Volatile
        private var INSTANCE: HapticPreferences? = null

        fun getInstance(context: Context): HapticPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: HapticPreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
