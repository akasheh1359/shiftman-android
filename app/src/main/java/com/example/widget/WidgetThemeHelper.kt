package com.example.widget

import android.content.Context
import android.content.res.Configuration
import androidx.glance.appwidget.updateAll
import com.example.ui.theme.AppExtendedColors
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.createExtendedColors

/**
 * Resolves the active central [AppExtendedColors] palette for Glance home-screen widgets
 * so widgets stay visually synchronized with the user's selected theme style and light/dark mode.
 */
object WidgetThemeHelper {
    fun getWidgetColors(context: Context): AppExtendedColors {
        val prefs = ThemePreferences(context)
        val isDark = when (prefs.themeMode.value) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM -> (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        }
        return createExtendedColors(
            darkTheme = isDark,
            themeStyle = prefs.themeStyle.value
        )
    }

    suspend fun refreshAllWidgets(context: Context) {
        val appContext = context.applicationContext
        runCatching { TodayShiftWidget().updateAll(appContext) }
        runCatching { NextShiftWidget().updateAll(appContext) }
        runCatching { MultiDayWidget().updateAll(appContext) }
        runCatching { CalendarWidget().updateAll(appContext) }
        runCatching { SalaryWidget().updateAll(appContext) }
    }
}
