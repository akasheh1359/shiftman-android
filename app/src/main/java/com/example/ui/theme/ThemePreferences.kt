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
    CLASSIC("سبز زمردی", "اصیل و آرامش‌بخش"),
    OCEAN_BLUE("آبی اقیانوسی", "شفاف و حرفه‌ای"),
    ROYAL_PURPLE("بنفش سلطنتی", "شیک و متمایز"),
    MIDNIGHT_SLATE("سرمه‌ای شبانه", "رسمی و دقیق"),
    TEAL_FRESH("فیروزه‌ای مدرن", "تمیز و پرانرژی"),
    WARM_SAND("شنی و کهربایی", "گرم و لوکس"),
    GRAPHITE("گرافیتی مینیمال", "خنثی و ساده");

    companion object {
        fun fromPrefName(raw: String?): AppThemeStyle {
            if (raw.isNullOrBlank()) return CLASSIC
            entries.firstOrNull { it.name == raw }?.let { return it }
            return when (raw) {
                "GLASSY" -> OCEAN_BLUE
                "LUXURY" -> WARM_SAND
                "HEAVY" -> GRAPHITE
                else -> CLASSIC
            }
        }
    }
}

class ThemePreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_theme_prefs", Context.MODE_PRIVATE)

    private fun safeGetString(key: String, defaultValue: String): String =
        runCatching { prefs.getString(key, defaultValue) }.getOrNull() ?: defaultValue

    private fun safeGetBoolean(key: String, defaultValue: Boolean): Boolean =
        runCatching { prefs.getBoolean(key, defaultValue) }.getOrDefault(defaultValue)

    private val _themeMode = MutableStateFlow(
        runCatching {
            ThemeMode.valueOf(safeGetString(KEY_THEME_MODE, ThemeMode.LIGHT.name))
        }.getOrDefault(ThemeMode.LIGHT)
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _themeStyle = MutableStateFlow(
        runCatching {
            AppThemeStyle.fromPrefName(safeGetString(KEY_THEME_STYLE, AppThemeStyle.CLASSIC.name))
        }.getOrDefault(AppThemeStyle.CLASSIC)
    )
    val themeStyle: StateFlow<AppThemeStyle> = _themeStyle.asStateFlow()

    private val _appFont = MutableStateFlow(
        runCatching {
            if (prefs.contains(KEY_APP_FONT)) {
                AppFont.fromPrefName(safeGetString(KEY_APP_FONT, AppFont.VAZIRMATN.name))
            } else {
                AppFont.VAZIRMATN
            }
        }.getOrDefault(AppFont.VAZIRMATN)
    )
    val appFont: StateFlow<AppFont> = _appFont.asStateFlow()

    private val _fontSizeOption = MutableStateFlow(
        runCatching {
            FontSizeOption.fromPrefName(safeGetString(KEY_FONT_SIZE, FontSizeOption.MEDIUM.name))
        }.getOrDefault(FontSizeOption.MEDIUM)
    )
    val fontSizeOption: StateFlow<FontSizeOption> = _fontSizeOption.asStateFlow()

    private val _fontWeightPreset = MutableStateFlow(
        runCatching {
            FontWeightPreset.fromPrefName(safeGetString(KEY_FONT_WEIGHT_PRESET, FontWeightPreset.READABLE.name))
        }.getOrDefault(FontWeightPreset.READABLE)
    )
    val fontWeightPreset: StateFlow<FontWeightPreset> = _fontWeightPreset.asStateFlow()

    private val _hasCompletedOnboarding = MutableStateFlow(
        safeGetBoolean(KEY_HAS_COMPLETED_ONBOARDING, false)
    )
    val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding.asStateFlow()

    private val _isInitialShiftSetupDone = MutableStateFlow(
        safeGetBoolean(KEY_INITIAL_SHIFT_SETUP_DONE, false)
    )
    val isInitialShiftSetupDone: StateFlow<Boolean> = _isInitialShiftSetupDone.asStateFlow()

    private val _selectedPresetId = MutableStateFlow(
        safeGetString(KEY_SELECTED_PRESET_ID, "2_2_1_2_1")
    )
    val selectedPresetId: StateFlow<String> = _selectedPresetId.asStateFlow()

    private val _mainShiftType = MutableStateFlow(
        runCatching {
            com.example.core.shift.MainShiftType.valueOf(
                safeGetString(KEY_MAIN_SHIFT_TYPE, com.example.core.shift.MainShiftType.IRREGULAR_THREE_SHIFT.name)
            )
        }.getOrDefault(com.example.core.shift.MainShiftType.IRREGULAR_THREE_SHIFT)
    )
    val mainShiftType: StateFlow<com.example.core.shift.MainShiftType> = _mainShiftType.asStateFlow()

    private val _shiftGroup = MutableStateFlow(
        runCatching {
            com.example.core.shift.ShiftGroup.valueOf(
                safeGetString(KEY_SHIFT_GROUP, com.example.core.shift.ShiftGroup.A.name)
            )
        }.getOrDefault(com.example.core.shift.ShiftGroup.A)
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

    fun setFontWeightPreset(preset: FontWeightPreset) {
        _fontWeightPreset.value = preset
        prefs.edit().putString(KEY_FONT_WEIGHT_PRESET, preset.name).apply()
    }

    fun resetPersonalizationToDefaults() {
        setThemeMode(ThemeMode.LIGHT)
        setThemeStyle(AppThemeStyle.CLASSIC)
        setAppFont(AppFont.VAZIRMATN)
        setFontSizeOption(FontSizeOption.MEDIUM)
        setFontWeightPreset(FontWeightPreset.READABLE)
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
        private const val KEY_FONT_WEIGHT_PRESET = "key_font_weight_preset"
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
