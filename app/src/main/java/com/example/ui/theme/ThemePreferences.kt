package com.example.ui.theme

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val title: String) {
    SYSTEM("پیروی از سیستم"),
    LIGHT("روز (روشن)"),
    DARK("شب (تاریک)")
}

enum class AppThemeStyle(val title: String, val subtitle: String) {
    GLASSY("تم شیشه‌ای", "نئون و کریستال"),
    LUXURY("تم لاکچری", "طلایی و لوکس"),
    CLASSIC("تم کلاسیک", "پیش‌فرض شیفت من"),
    HEAVY("تم سنگین", "تیتانیوم و سربی")
}

class ThemePreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_theme_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(
        try {
            ThemeMode.valueOf(prefs.getString(KEY_THEME_MODE, ThemeMode.LIGHT.name) ?: ThemeMode.LIGHT.name)
        } catch (e: Exception) {
            ThemeMode.LIGHT
        }
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _themeStyle = MutableStateFlow(
        try {
            AppThemeStyle.valueOf(prefs.getString(KEY_THEME_STYLE, AppThemeStyle.CLASSIC.name) ?: AppThemeStyle.CLASSIC.name)
        } catch (e: Exception) {
            AppThemeStyle.CLASSIC
        }
    )
    val themeStyle: StateFlow<AppThemeStyle> = _themeStyle.asStateFlow()

    private val _appFont = MutableStateFlow(
        try {
            AppFont.valueOf(prefs.getString(KEY_APP_FONT, AppFont.VAZIRMATN.name) ?: AppFont.VAZIRMATN.name)
        } catch (e: Exception) {
            AppFont.VAZIRMATN
        }
    )
    val appFont: StateFlow<AppFont> = _appFont.asStateFlow()

    private val _fontSizeOption = MutableStateFlow(
        try {
            FontSizeOption.valueOf(prefs.getString(KEY_FONT_SIZE, FontSizeOption.MEDIUM.name) ?: FontSizeOption.MEDIUM.name)
        } catch (e: Exception) {
            FontSizeOption.MEDIUM
        }
    )
    val fontSizeOption: StateFlow<FontSizeOption> = _fontSizeOption.asStateFlow()

    private val _hasCompletedOnboarding = MutableStateFlow(
        prefs.getBoolean(KEY_HAS_COMPLETED_ONBOARDING, false)
    )
    val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding.asStateFlow()

    private val _isInitialShiftSetupDone = MutableStateFlow(
        prefs.getBoolean(KEY_INITIAL_SHIFT_SETUP_DONE, false)
    )
    val isInitialShiftSetupDone: StateFlow<Boolean> = _isInitialShiftSetupDone.asStateFlow()

    private val _selectedPresetId = MutableStateFlow(
        prefs.getString(KEY_SELECTED_PRESET_ID, "2_2_1_2_1") ?: "2_2_1_2_1"
    )
    val selectedPresetId: StateFlow<String> = _selectedPresetId.asStateFlow()

    private val _mainShiftType = MutableStateFlow(
        try {
            com.example.core.shift.MainShiftType.valueOf(
                prefs.getString(KEY_MAIN_SHIFT_TYPE, com.example.core.shift.MainShiftType.IRREGULAR_THREE_SHIFT.name)
                    ?: com.example.core.shift.MainShiftType.IRREGULAR_THREE_SHIFT.name
            )
        } catch (e: Exception) {
            com.example.core.shift.MainShiftType.IRREGULAR_THREE_SHIFT
        }
    )
    val mainShiftType: StateFlow<com.example.core.shift.MainShiftType> = _mainShiftType.asStateFlow()

    private val _shiftGroup = MutableStateFlow(
        try {
            com.example.core.shift.ShiftGroup.valueOf(
                prefs.getString(KEY_SHIFT_GROUP, com.example.core.shift.ShiftGroup.A.name)
                    ?: com.example.core.shift.ShiftGroup.A.name
            )
        } catch (e: Exception) {
            com.example.core.shift.ShiftGroup.A
        }
    )
    val shiftGroup: StateFlow<com.example.core.shift.ShiftGroup> = _shiftGroup.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun setThemeStyle(style: AppThemeStyle) {
        _themeStyle.value = style
        prefs.edit().putString(KEY_THEME_STYLE, style.name).apply()
    }

    fun setAppFont(font: AppFont) {
        _appFont.value = font
        prefs.edit().putString(KEY_APP_FONT, font.name).apply()
    }

    fun setFontSizeOption(size: FontSizeOption) {
        _fontSizeOption.value = size
        prefs.edit().putString(KEY_FONT_SIZE, size.name).apply()
    }

    fun setHasCompletedOnboarding(completed: Boolean) {
        _hasCompletedOnboarding.value = completed
        prefs.edit().putBoolean(KEY_HAS_COMPLETED_ONBOARDING, completed).apply()
    }

    fun setInitialShiftSetupDone(done: Boolean) {
        _isInitialShiftSetupDone.value = done
        prefs.edit().putBoolean(KEY_INITIAL_SHIFT_SETUP_DONE, done).apply()
    }

    fun setSelectedPresetId(id: String) {
        _selectedPresetId.value = id
        prefs.edit().putString(KEY_SELECTED_PRESET_ID, id).apply()
    }

    fun setMainShiftSchedule(type: com.example.core.shift.MainShiftType, group: com.example.core.shift.ShiftGroup) {
        _mainShiftType.value = type
        _shiftGroup.value = group
        _selectedPresetId.value = type.id
        prefs.edit()
            .putString(KEY_MAIN_SHIFT_TYPE, type.name)
            .putString(KEY_SHIFT_GROUP, group.name)
            .putString(KEY_SELECTED_PRESET_ID, type.id)
            .apply()
    }

    companion object {
        private const val KEY_THEME_MODE = "key_theme_mode"
        private const val KEY_THEME_STYLE = "key_theme_style"
        private const val KEY_APP_FONT = "key_app_font"
        private const val KEY_FONT_SIZE = "key_font_size"
        private const val KEY_HAS_COMPLETED_ONBOARDING = "key_has_completed_onboarding"
        private const val KEY_INITIAL_SHIFT_SETUP_DONE = "key_initial_shift_setup_done"
        private const val KEY_SELECTED_PRESET_ID = "key_selected_preset_id"
        private const val KEY_MAIN_SHIFT_TYPE = "key_main_shift_type"
        private const val KEY_SHIFT_GROUP = "key_shift_group"

        @Volatile
        private var INSTANCE: ThemePreferences? = null

        fun getInstance(context: Context): ThemePreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ThemePreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
