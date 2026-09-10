package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

@Composable
fun isAppInDarkTheme(): Boolean {
    return MaterialTheme.colorScheme.surface.luminance() < 0.5f
}

@Composable
fun MyShiftTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    themeStyle: AppThemeStyle = AppThemeStyle.CLASSIC,
    appFont: AppFont = AppFont.VAZIRMATN,
    fontSizeOption: FontSizeOption = FontSizeOption.MEDIUM,
    darkTheme: Boolean = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    },
    content: @Composable () -> Unit
) {
    val primaryColor = when (themeStyle) {
        AppThemeStyle.CLASSIC -> if (darkTheme) Color(0xFF34D399) else Color(0xFF0F6E5B)
        AppThemeStyle.LUXURY -> if (darkTheme) Color(0xFFF59E0B) else Color(0xFFB45309)
        AppThemeStyle.GLASSY -> if (darkTheme) Color(0xFFA78BFA) else Color(0xFF8B5CF6)
        AppThemeStyle.HEAVY -> if (darkTheme) Color(0xFFFB7185) else Color(0xFF9F1239)
    }

    val primaryContainerColor = when (themeStyle) {
        AppThemeStyle.CLASSIC -> if (darkTheme) Color(0xFF203830) else Color(0xFFE5F0EB)
        AppThemeStyle.LUXURY -> if (darkTheme) Color(0xFF3B2B15) else Color(0xFFFEF3C7)
        AppThemeStyle.GLASSY -> if (darkTheme) Color(0xFF2E2346) else Color(0xFFEDE9FE)
        AppThemeStyle.HEAVY -> if (darkTheme) Color(0xFF3D1520) else Color(0xFFFFE4E6)
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = Color(0xFF063326),
            primaryContainer = primaryContainerColor,
            onPrimaryContainer = TextDark,
            secondary = SecondarySageGreen,
            onSecondary = BgDark,
            secondaryContainer = Color(0xFF25332E),
            onSecondaryContainer = TextDark,
            background = BgDark,
            onBackground = TextDark,
            surface = SurfaceDark,
            onSurface = TextDark,
            surfaceVariant = SurfaceVariantDark,
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = CardBorderDark,
            outlineVariant = Color(0xFF2A3A34),
            error = Color(0xFFF87171),
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = primaryContainerColor,
            onPrimaryContainer = primaryColor,
            secondary = SecondarySageGreen,
            onSecondary = Color.White,
            secondaryContainer = primaryContainerColor,
            onSecondaryContainer = primaryColor,
            background = BgLight,
            onBackground = Color(0xFF26332F),
            surface = SurfaceLight,
            onSurface = Color(0xFF26332F),
            surfaceVariant = SurfaceVariantLight,
            onSurfaceVariant = Color(0xFF6E7773),
            outline = CardBorderLight,
            outlineVariant = Color(0xFFE2E8F0),
            error = ShiftHolidayColor,
            onError = Color.White
        )
    }

    val dynamicTypography = remember(appFont, fontSizeOption) {
        createAppTypography(appFont.family, fontSizeOption.scale)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = dynamicTypography,
        content = content
    )
}

// Alias for compatibility
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MyShiftTheme(content = content)
}
