package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun isAppInDarkTheme(): Boolean {
    return MaterialTheme.colorScheme.surface.luminance() < 0.5f
}

object AppTheme {
    val colors: AppExtendedColors
        @Composable
        get() = LocalAppColors.current
}

@Composable
fun MyShiftTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    themeStyle: AppThemeStyle = AppThemeStyle.CLASSIC,
    appFont: AppFont = AppFont.VAZIRMATN,
    fontSizeOption: FontSizeOption = FontSizeOption.MEDIUM,
    fontWeightPreset: FontWeightPreset = FontWeightPreset.READABLE,
    darkTheme: Boolean = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    },
    content: @Composable () -> Unit
) {
    val extendedColors = remember(darkTheme, themeStyle) {
        createExtendedColors(darkTheme = darkTheme, themeStyle = themeStyle)
    }

    val colorScheme = remember(extendedColors) {
        if (extendedColors.isDark) {
            darkColorScheme(
                primary = extendedColors.primaryAccent,
                onPrimary = extendedColors.onPrimaryAccent,
                primaryContainer = extendedColors.primarySoftBg,
                onPrimaryContainer = extendedColors.textPrimary,
                secondary = extendedColors.secondaryAccent,
                onSecondary = extendedColors.onSecondaryAccent,
                secondaryContainer = extendedColors.secondarySoftBg,
                onSecondaryContainer = extendedColors.textPrimary,
                tertiary = extendedColors.tertiaryAccent,
                onTertiary = extendedColors.onTertiaryAccent,
                tertiaryContainer = extendedColors.tertiaryBg,
                onTertiaryContainer = extendedColors.textPrimary,
                background = extendedColors.screenBg,
                onBackground = extendedColors.textPrimary,
                surface = extendedColors.cardBg,
                onSurface = extendedColors.textPrimary,
                surfaceVariant = extendedColors.cardSubtleBg,
                onSurfaceVariant = extendedColors.textSecondary,
                surfaceContainerLowest = extendedColors.screenBg,
                surfaceContainerLow = extendedColors.cardBg,
                surfaceContainer = extendedColors.cardSubtleBg,
                surfaceContainerHigh = extendedColors.cardElevatedBg,
                surfaceContainerHighest = extendedColors.cardElevatedBg,
                outline = extendedColors.cardBorder,
                outlineVariant = extendedColors.divider,
                error = extendedColors.danger,
                onError = extendedColors.onDanger,
                errorContainer = extendedColors.dangerBg,
                onErrorContainer = extendedColors.onDangerBg,
                scrim = extendedColors.scrim
            )
        } else {
            lightColorScheme(
                primary = extendedColors.primaryAccent,
                onPrimary = extendedColors.onPrimaryAccent,
                primaryContainer = extendedColors.primarySoftBg,
                onPrimaryContainer = extendedColors.primaryAccent,
                secondary = extendedColors.secondaryAccent,
                onSecondary = extendedColors.onSecondaryAccent,
                secondaryContainer = extendedColors.secondarySoftBg,
                onSecondaryContainer = extendedColors.textPrimary,
                tertiary = extendedColors.tertiaryAccent,
                onTertiary = extendedColors.onTertiaryAccent,
                tertiaryContainer = extendedColors.tertiaryBg,
                onTertiaryContainer = extendedColors.textPrimary,
                background = extendedColors.screenBg,
                onBackground = extendedColors.textPrimary,
                surface = extendedColors.cardBg,
                onSurface = extendedColors.textPrimary,
                surfaceVariant = extendedColors.cardSubtleBg,
                onSurfaceVariant = extendedColors.textSecondary,
                surfaceContainerLowest = extendedColors.cardBg,
                surfaceContainerLow = extendedColors.cardBg,
                surfaceContainer = extendedColors.cardSubtleBg,
                surfaceContainerHigh = extendedColors.cardSubtleBg,
                surfaceContainerHighest = extendedColors.cardSubtleBg,
                outline = extendedColors.cardBorder,
                outlineVariant = extendedColors.divider,
                error = extendedColors.danger,
                onError = extendedColors.onDanger,
                errorContainer = extendedColors.dangerBg,
                onErrorContainer = extendedColors.onDangerBg,
                scrim = extendedColors.scrim
            )
        }
    }

    // Keep base typography at scale 1f and apply font scale through LocalDensity.fontScale
    // so every .sp declaration across the entire app scales uniformly without double scaling.
    val dynamicTypography = remember(appFont, fontWeightPreset) {
        createAppTypography(
            fontFamily = appFont.family,
            scale = 1.0f,
            weightPreset = fontWeightPreset
        )
    }

    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, fontSizeOption) {
        Density(
            density = baseDensity.density,
            fontScale = (baseDensity.fontScale * fontSizeOption.scale).coerceIn(0.80f, 1.45f)
        )
    }

    CompositionLocalProvider(
        LocalAppColors provides extendedColors,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = dynamicTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MyShiftTheme(darkTheme = darkTheme, content = content)
}
