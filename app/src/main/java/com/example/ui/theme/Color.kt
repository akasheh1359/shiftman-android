package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.example.core.shift.ShiftCategory

// Legacy / Baseline Brand Constants (preserved for backwards compatibility)
val PrimaryForestGreen = Color(0xFF0F6E5B)
val PrimaryForestGreenDark = Color(0xFF0A4F41)
val SecondarySageGreen = Color(0xFF5D8A76)

// Shift Status Colors (Calm, distinct natural tones — legacy fallbacks)
val ShiftDayColor = Color(0xFF0F766E)
val ShiftDayColorBg = Color(0xFFE6F4F1)
val ShiftDayColorText = Color(0xFF115E59)

val ShiftEveningColor = Color(0xFFD97706)
val ShiftEveningColorBg = Color(0xFFFEF3C7)
val ShiftEveningColorText = Color(0xFF92400E)

val ShiftNightColor = Color(0xFF4338CA)
val ShiftNightColorBg = Color(0xFFE0E7FF)
val ShiftNightColorText = Color(0xFF312E81)

val ShiftRestColor = Color(0xFF0284C7)
val ShiftRestColorBg = Color(0xFFE0F2FE)
val ShiftRestColorText = Color(0xFF075985)

val ShiftLeaveColor = Color(0xFFB45309)
val ShiftLeaveColorBg = Color(0xFFFFEDD5)
val ShiftLeaveColorText = Color(0xFF7C2D12)

val ShiftOvertimeColor = Color(0xFF7C3AED)
val ShiftOvertimeColorBg = Color(0xFFF3E8FF)
val ShiftOvertimeColorText = Color(0xFF5B21B6)

// Holiday / Friday color
val ShiftHolidayColor = Color(0xFFDC2626)
val ShiftHolidayColorBg = Color(0xFFFEE2E2)
val ShiftHolidayColorText = Color(0xFF991B1B)

// Today highlighting fallbacks
val TodayHighlightLight = Color(0xFFE4F2EC)
val TodayBorder = Color(0xFF0F6E5B)

// Default Neutral Surfaces
val BgLight = Color(0xFFF4F6F5)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFE9F0EC)
val CardBorderLight = Color(0xFFDCE3DF)

val BgDark = Color(0xFF0F1613)
val SurfaceDark = Color(0xFF17211D)
val SurfaceVariantDark = Color(0xFF212E28)
val CardBorderDark = Color(0xFF2B3A33)
val PrimaryForestGreenLight = Color(0xFF34D399)
val TextDark = Color(0xFFEDF3F0)

/**
 * Mini swatch specification for Theme Cards in PersonalizationScreen.
 */
@Immutable
data class ThemePreviewPalette(
    val primary: Color,
    val secondary: Color,
    val screenBg: Color,
    val cardBg: Color,
    val textPrimary: Color,
    val heroStart: Color,
    val heroEnd: Color
)

/**
 * Central Design System color tokens for consistent Light & Dark surfaces across every theme.
 *
 * Covers every Material 3 role (Primary, Secondary, Tertiary, Background, Surface containers,
 * Outline, Error, Scrim) plus semantic status colors (Success, Warning, Danger, Info),
 * disabled/interaction states, navigation bar tokens, calendar states, and chart series.
 */
@Immutable
data class AppExtendedColors(
    val isDark: Boolean,
    val themeStyle: AppThemeStyle,
    val screenBg: Color,
    val cardBg: Color,
    val cardSubtleBg: Color,
    val cardElevatedBg: Color,
    val cardBorder: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primaryAccent: Color,
    val onPrimaryAccent: Color,
    val secondaryAccent: Color,
    val onSecondaryAccent: Color,
    val primarySoftBg: Color,
    val onPrimarySoft: Color,
    val secondarySoftBg: Color,
    val onSecondarySoft: Color,
    val tertiaryAccent: Color,
    val onTertiaryAccent: Color,
    val tertiaryBg: Color,
    val onTertiaryBg: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val onHero: Color,
    val navBarBg: Color,
    val navActiveBg: Color,
    val navActiveIcon: Color,
    val navActiveText: Color,
    val navInactiveIcon: Color,
    val navInactiveText: Color,
    val todayBg: Color,
    val todayBorder: Color,
    val todayText: Color,
    val success: Color,
    val onSuccess: Color,
    val successBg: Color,
    val onSuccessBg: Color,
    val warning: Color,
    val onWarning: Color,
    val warningBg: Color,
    val onWarningBg: Color,
    val danger: Color,
    val onDanger: Color,
    val dangerBg: Color,
    val onDangerBg: Color,
    val info: Color,
    val onInfo: Color,
    val infoBg: Color,
    val onInfoBg: Color,
    val violet: Color,
    val violetBg: Color,
    val onVioletBg: Color,
    val holiday: Color,
    val holidayBg: Color,
    val holidayBorder: Color,
    val selectedBg: Color,
    val selectedBorder: Color,
    val calendarCellBg: Color,
    val calendarCellBorder: Color,
    val calendarSelectedBg: Color,
    val shiftDayPillBg: Color,
    val shiftDayPillText: Color,
    val shiftEveningPillBg: Color,
    val shiftEveningPillText: Color,
    val shiftNightPillBg: Color,
    val shiftNightPillText: Color,
    val shiftRestPillBg: Color,
    val shiftRestPillText: Color,
    val disabledBg: Color,
    val disabledContent: Color,
    val disabledBorder: Color,
    val scrim: Color,
    val hoverBg: Color,
    val pressedBg: Color,
    val chartDay: Color,
    val chartEvening: Color,
    val chartNight: Color,
    val chartRest: Color,
    val chartOvertime: Color,
    val chartLeave: Color
)

/**
 * Picks crisp readable foreground (near-black or white) for any solid button/badge background.
 */
fun readableOnColor(background: Color): Color =
    if (background.luminance() > 0.179f) Color(0xFF0A1412) else Color.White

private data class ThemeCoreSpec(
    val screenBg: Color,
    val cardBg: Color,
    val cardSubtleBg: Color,
    val cardElevatedBg: Color,
    val cardBorder: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val tertiaryAccent: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val onHero: Color,
    val todayBg: Color,
    val todayBorder: Color,
    val todayText: Color,
    val calendarCellBg: Color,
    val calendarCellBorder: Color,
    val chartDay: Color,
    val chartEvening: Color,
    val chartNight: Color,
    val chartRest: Color,
    val chartOvertime: Color,
    val chartLeave: Color
)

private fun getThemeCoreSpec(darkTheme: Boolean, themeStyle: AppThemeStyle): ThemeCoreSpec {
    return if (darkTheme) {
        when (themeStyle) {
            AppThemeStyle.CLASSIC -> ThemeCoreSpec(
                screenBg = Color(0xFF0D1512),
                cardBg = Color(0xFF15201B),
                cardSubtleBg = Color(0xFF1C2A24),
                cardElevatedBg = Color(0xFF21322B),
                cardBorder = Color(0xFF2A3D34),
                divider = Color(0xFF24342D),
                textPrimary = Color(0xFFECF4F0),
                textSecondary = Color(0xFFB3C7BE),
                textMuted = Color(0xFF869E93),
                primaryAccent = Color(0xFF34D399),
                secondaryAccent = Color(0xFF5EEAD4),
                tertiaryAccent = Color(0xFFFBBF24),
                heroStart = Color(0xFF0C3228),
                heroEnd = Color(0xFF144A3B),
                onHero = Color(0xFFF3F9F6),
                todayBg = Color(0xFF12362B),
                todayBorder = Color(0xFF34D399),
                todayText = Color(0xFF6EE7B7),
                calendarCellBg = Color(0xFF19242D),
                calendarCellBorder = Color(0xFF283744),
                chartDay = Color(0xFF34D399),
                chartEvening = Color(0xFFFBBF24),
                chartNight = Color(0xFF818CF8),
                chartRest = Color(0xFF38BDF8),
                chartOvertime = Color(0xFFA78BFA),
                chartLeave = Color(0xFFFB923C)
            )
            AppThemeStyle.OCEAN_BLUE -> ThemeCoreSpec(
                screenBg = Color(0xFF0A121C),
                cardBg = Color(0xFF121D2B),
                cardSubtleBg = Color(0xFF19273A),
                cardElevatedBg = Color(0xFF1F3047),
                cardBorder = Color(0xFF273B56),
                divider = Color(0xFF203148),
                textPrimary = Color(0xFFEDF4FB),
                textSecondary = Color(0xFFAEC2D9),
                textMuted = Color(0xFF8198B3),
                primaryAccent = Color(0xFF38BDF8),
                secondaryAccent = Color(0xFF60A5FA),
                tertiaryAccent = Color(0xFF2DD4BF),
                heroStart = Color(0xFF0C2E4A),
                heroEnd = Color(0xFF114973),
                onHero = Color(0xFFF2F8FD),
                todayBg = Color(0xFF112D47),
                todayBorder = Color(0xFF38BDF8),
                todayText = Color(0xFF7DD3FC),
                calendarCellBg = Color(0xFF152233),
                calendarCellBorder = Color(0xFF263B54),
                chartDay = Color(0xFF2DD4BF),
                chartEvening = Color(0xFFFCD34D),
                chartNight = Color(0xFF60A5FA),
                chartRest = Color(0xFF38BDF8),
                chartOvertime = Color(0xFF818CF8),
                chartLeave = Color(0xFFFB923C)
            )
            AppThemeStyle.ROYAL_PURPLE -> ThemeCoreSpec(
                screenBg = Color(0xFF110D1B),
                cardBg = Color(0xFF1A1429),
                cardSubtleBg = Color(0xFF241C38),
                cardElevatedBg = Color(0xFF2C2344),
                cardBorder = Color(0xFF362B54),
                divider = Color(0xFF2C2345),
                textPrimary = Color(0xFFF3EFFB),
                textSecondary = Color(0xFFC0B6D9),
                textMuted = Color(0xFF9387B3),
                primaryAccent = Color(0xFFA78BFA),
                secondaryAccent = Color(0xFFC084FC),
                tertiaryAccent = Color(0xFFF472B6),
                heroStart = Color(0xFF2E165C),
                heroEnd = Color(0xFF49228F),
                onHero = Color(0xFFF6F3FC),
                todayBg = Color(0xFF2B1C4F),
                todayBorder = Color(0xFFA78BFA),
                todayText = Color(0xFFDDD6FE),
                calendarCellBg = Color(0xFF1D1B30),
                calendarCellBorder = Color(0xFF333052),
                chartDay = Color(0xFF34D399),
                chartEvening = Color(0xFFFBBF24),
                chartNight = Color(0xFFA78BFA),
                chartRest = Color(0xFF60A5FA),
                chartOvertime = Color(0xFFE879F9),
                chartLeave = Color(0xFFFB7185)
            )
            AppThemeStyle.MIDNIGHT_SLATE -> ThemeCoreSpec(
                screenBg = Color(0xFF090E1A),
                cardBg = Color(0xFF111829),
                cardSubtleBg = Color(0xFF182238),
                cardElevatedBg = Color(0xFF1F2C47),
                cardBorder = Color(0xFF273657),
                divider = Color(0xFF202D48),
                textPrimary = Color(0xFFEEF2FB),
                textSecondary = Color(0xFFAAB7D4),
                textMuted = Color(0xFF7D8DB0),
                primaryAccent = Color(0xFF60A5FA),
                secondaryAccent = Color(0xFF818CF8),
                tertiaryAccent = Color(0xFF38BDF8),
                heroStart = Color(0xFF101D45),
                heroEnd = Color(0xFF1D3475),
                onHero = Color(0xFFF2F6FC),
                todayBg = Color(0xFF162752),
                todayBorder = Color(0xFF60A5FA),
                todayText = Color(0xFFBFDBFE),
                calendarCellBg = Color(0xFF151E32),
                calendarCellBorder = Color(0xFF273556),
                chartDay = Color(0xFF4ADE80),
                chartEvening = Color(0xFFFBBF24),
                chartNight = Color(0xFF818CF8),
                chartRest = Color(0xFF38BDF8),
                chartOvertime = Color(0xFF60A5FA),
                chartLeave = Color(0xFFFB923C)
            )
            AppThemeStyle.TEAL_FRESH -> ThemeCoreSpec(
                screenBg = Color(0xFF091516),
                cardBg = Color(0xFF112224),
                cardSubtleBg = Color(0xFF172E30),
                cardElevatedBg = Color(0xFF1E393C),
                cardBorder = Color(0xFF254549),
                divider = Color(0xFF1E383B),
                textPrimary = Color(0xFFECF7F7),
                textSecondary = Color(0xFFA7C7C9),
                textMuted = Color(0xFF7B9FA1),
                primaryAccent = Color(0xFF2DD4BF),
                secondaryAccent = Color(0xFF22D3EE),
                tertiaryAccent = Color(0xFF34D399),
                heroStart = Color(0xFF0E3B3B),
                heroEnd = Color(0xFF145959),
                onHero = Color(0xFFF1FAFA),
                todayBg = Color(0xFF113636),
                todayBorder = Color(0xFF2DD4BF),
                todayText = Color(0xFF99F6E4),
                calendarCellBg = Color(0xFF14272C),
                calendarCellBorder = Color(0xFF25424A),
                chartDay = Color(0xFF2DD4BF),
                chartEvening = Color(0xFFFBBF24),
                chartNight = Color(0xFF818CF8),
                chartRest = Color(0xFF22D3EE),
                chartOvertime = Color(0xFFA78BFA),
                chartLeave = Color(0xFFFB923C)
            )
            AppThemeStyle.WARM_SAND -> ThemeCoreSpec(
                screenBg = Color(0xFF16120D),
                cardBg = Color(0xFF211B13),
                cardSubtleBg = Color(0xFF2C241A),
                cardElevatedBg = Color(0xFF362C20),
                cardBorder = Color(0xFF423526),
                divider = Color(0xFF362B1E),
                textPrimary = Color(0xFFF8F3EC),
                textSecondary = Color(0xFFCCBEAF),
                textMuted = Color(0xFFA08F7D),
                primaryAccent = Color(0xFFFBBF24),
                secondaryAccent = Color(0xFFF59E0B),
                tertiaryAccent = Color(0xFFFB923C),
                heroStart = Color(0xFF422509),
                heroEnd = Color(0xFF6B3C0E),
                onHero = Color(0xFFFCF8F2),
                todayBg = Color(0xFF382912),
                todayBorder = Color(0xFFFBBF24),
                todayText = Color(0xFFFDE68A),
                calendarCellBg = Color(0xFF22201D),
                calendarCellBorder = Color(0xFF3A352E),
                chartDay = Color(0xFF4ADE80),
                chartEvening = Color(0xFFFBBF24),
                chartNight = Color(0xFFA78BFA),
                chartRest = Color(0xFF38BDF8),
                chartOvertime = Color(0xFFF59E0B),
                chartLeave = Color(0xFFFB923C)
            )
            AppThemeStyle.GRAPHITE -> ThemeCoreSpec(
                screenBg = Color(0xFF101216),
                cardBg = Color(0xFF181B21),
                cardSubtleBg = Color(0xFF22262E),
                cardElevatedBg = Color(0xFF2A2F38),
                cardBorder = Color(0xFF323845),
                divider = Color(0xFF282D37),
                textPrimary = Color(0xFFF2F4F7),
                textSecondary = Color(0xFFB3BAC7),
                textMuted = Color(0xFF848C9B),
                primaryAccent = Color(0xFFCBD5E1),
                secondaryAccent = Color(0xFF94A3B8),
                tertiaryAccent = Color(0xFF64748B),
                heroStart = Color(0xFF1E242E),
                heroEnd = Color(0xFF313B4A),
                onHero = Color(0xFFF8FAFC),
                todayBg = Color(0xFF272D38),
                todayBorder = Color(0xFFCBD5E1),
                todayText = Color(0xFFE2E8F0),
                calendarCellBg = Color(0xFF1B2029),
                calendarCellBorder = Color(0xFF2E3644),
                chartDay = Color(0xFF6EE7B7),
                chartEvening = Color(0xFFFCD34D),
                chartNight = Color(0xFF94A3B8),
                chartRest = Color(0xFF7DD3FC),
                chartOvertime = Color(0xFFC4B5FD),
                chartLeave = Color(0xFFFDBA74)
            )
        }
    } else {
        when (themeStyle) {
            AppThemeStyle.CLASSIC -> ThemeCoreSpec(
                screenBg = Color(0xFFF3F6F4),
                cardBg = Color(0xFFFFFFFF),
                cardSubtleBg = Color(0xFFEAF1ED),
                cardElevatedBg = Color(0xFFFFFFFF),
                cardBorder = Color(0xFFD5E1DB),
                divider = Color(0xFFE1EAE5),
                textPrimary = Color(0xFF14241F),
                textSecondary = Color(0xFF475B53),
                textMuted = Color(0xFF667A72),
                primaryAccent = Color(0xFF0F6E5B),
                secondaryAccent = Color(0xFF3D7A68),
                tertiaryAccent = Color(0xFFB45309),
                heroStart = Color(0xFF0B5A4A),
                heroEnd = Color(0xFF148069),
                onHero = Color.White,
                todayBg = Color(0xFFE4F2EC),
                todayBorder = Color(0xFF0F6E5B),
                todayText = Color(0xFF0A4F41),
                calendarCellBg = Color(0xFFE8EEF5),
                calendarCellBorder = Color(0xFFCFDCE7),
                chartDay = Color(0xFF059669),
                chartEvening = Color(0xFFD97706),
                chartNight = Color(0xFF4338CA),
                chartRest = Color(0xFF0284C7),
                chartOvertime = Color(0xFF7C3AED),
                chartLeave = Color(0xFFEA580C)
            )
            AppThemeStyle.OCEAN_BLUE -> ThemeCoreSpec(
                screenBg = Color(0xFFF2F6FA),
                cardBg = Color(0xFFFFFFFF),
                cardSubtleBg = Color(0xFFE8F1FA),
                cardElevatedBg = Color(0xFFFFFFFF),
                cardBorder = Color(0xFFD2E1EF),
                divider = Color(0xFFDFEAF4),
                textPrimary = Color(0xFF102033),
                textSecondary = Color(0xFF435973),
                textMuted = Color(0xFF627994),
                primaryAccent = Color(0xFF0369A1),
                secondaryAccent = Color(0xFF0284C7),
                tertiaryAccent = Color(0xFF0F766E),
                heroStart = Color(0xFF0C4A6E),
                heroEnd = Color(0xFF0284C7),
                onHero = Color.White,
                todayBg = Color(0xFFE0F2FE),
                todayBorder = Color(0xFF0284C7),
                todayText = Color(0xFF0C4A6E),
                calendarCellBg = Color(0xFFE7EFF7),
                calendarCellBorder = Color(0xFFCBDAE9),
                chartDay = Color(0xFF0F766E),
                chartEvening = Color(0xFFD97706),
                chartNight = Color(0xFF1D4ED8),
                chartRest = Color(0xFF0284C7),
                chartOvertime = Color(0xFF4F46E5),
                chartLeave = Color(0xFFEA580C)
            )
            AppThemeStyle.ROYAL_PURPLE -> ThemeCoreSpec(
                screenBg = Color(0xFFF6F4FA),
                cardBg = Color(0xFFFFFFFF),
                cardSubtleBg = Color(0xFFEFEAF8),
                cardElevatedBg = Color(0xFFFFFFFF),
                cardBorder = Color(0xFFDDD4EE),
                divider = Color(0xFFE8E1F4),
                textPrimary = Color(0xFF1C1430),
                textSecondary = Color(0xFF534770),
                textMuted = Color(0xFF70638E),
                primaryAccent = Color(0xFF6D28D9),
                secondaryAccent = Color(0xFF7C3AED),
                tertiaryAccent = Color(0xFFBE185D),
                heroStart = Color(0xFF4C1D95),
                heroEnd = Color(0xFF7C3AED),
                onHero = Color.White,
                todayBg = Color(0xFFEDE9FE),
                todayBorder = Color(0xFF6D28D9),
                todayText = Color(0xFF4C1D95),
                calendarCellBg = Color(0xFFE9ECF5),
                calendarCellBorder = Color(0xFFD2D6E9),
                chartDay = Color(0xFF059669),
                chartEvening = Color(0xFFD97706),
                chartNight = Color(0xFF6D28D9),
                chartRest = Color(0xFF2563EB),
                chartOvertime = Color(0xFFA21CAF),
                chartLeave = Color(0xFFE11D48)
            )
            AppThemeStyle.MIDNIGHT_SLATE -> ThemeCoreSpec(
                screenBg = Color(0xFFF2F4F9),
                cardBg = Color(0xFFFFFFFF),
                cardSubtleBg = Color(0xFFE8ECF7),
                cardElevatedBg = Color(0xFFFFFFFF),
                cardBorder = Color(0xFFD3DCF0),
                divider = Color(0xFFE1E7F4),
                textPrimary = Color(0xFF111A30),
                textSecondary = Color(0xFF455370),
                textMuted = Color(0xFF63718E),
                primaryAccent = Color(0xFF1E40AF),
                secondaryAccent = Color(0xFF2563EB),
                tertiaryAccent = Color(0xFF0369A1),
                heroStart = Color(0xFF172554),
                heroEnd = Color(0xFF1D4ED8),
                onHero = Color.White,
                todayBg = Color(0xFFDBEAFE),
                todayBorder = Color(0xFF1E40AF),
                todayText = Color(0xFF172554),
                calendarCellBg = Color(0xFFE6ECF5),
                calendarCellBorder = Color(0xFFCCD6E8),
                chartDay = Color(0xFF047857),
                chartEvening = Color(0xFFD97706),
                chartNight = Color(0xFF3730A3),
                chartRest = Color(0xFF0284C7),
                chartOvertime = Color(0xFF1D4ED8),
                chartLeave = Color(0xFFEA580C)
            )
            AppThemeStyle.TEAL_FRESH -> ThemeCoreSpec(
                screenBg = Color(0xFFF1F8F8),
                cardBg = Color(0xFFFFFFFF),
                cardSubtleBg = Color(0xFFE4F3F3),
                cardElevatedBg = Color(0xFFFFFFFF),
                cardBorder = Color(0xFFCCE3E3),
                divider = Color(0xFFDCECEC),
                textPrimary = Color(0xFF0E2425),
                textSecondary = Color(0xFF3E5C5E),
                textMuted = Color(0xFF5C7B7D),
                primaryAccent = Color(0xFF0F766E),
                secondaryAccent = Color(0xFF0891B2),
                tertiaryAccent = Color(0xFF047857),
                heroStart = Color(0xFF115E59),
                heroEnd = Color(0xFF0D9488),
                onHero = Color.White,
                todayBg = Color(0xFFCCFBF1),
                todayBorder = Color(0xFF0F766E),
                todayText = Color(0xFF115E59),
                calendarCellBg = Color(0xFFE5EFF2),
                calendarCellBorder = Color(0xFFCAE0E5),
                chartDay = Color(0xFF0F766E),
                chartEvening = Color(0xFFD97706),
                chartNight = Color(0xFF4338CA),
                chartRest = Color(0xFF0891B2),
                chartOvertime = Color(0xFF6D28D9),
                chartLeave = Color(0xFFEA580C)
            )
            AppThemeStyle.WARM_SAND -> ThemeCoreSpec(
                screenBg = Color(0xFFFAF7F2),
                cardBg = Color(0xFFFFFFFF),
                cardSubtleBg = Color(0xFFF4ECE0),
                cardElevatedBg = Color(0xFFFFFFFF),
                cardBorder = Color(0xFFE5D8C3),
                divider = Color(0xFFEEE4D5),
                textPrimary = Color(0xFF261C12),
                textSecondary = Color(0xFF63523F),
                textMuted = Color(0xFF7D6C58),
                primaryAccent = Color(0xFFB45309),
                secondaryAccent = Color(0xFFD97706),
                tertiaryAccent = Color(0xFF9A3412),
                heroStart = Color(0xFF78350F),
                heroEnd = Color(0xFFB45309),
                onHero = Color.White,
                todayBg = Color(0xFFFEF3C7),
                todayBorder = Color(0xFFB45309),
                todayText = Color(0xFF78350F),
                calendarCellBg = Color(0xFFECEFF3),
                calendarCellBorder = Color(0xFFD6DCE5),
                chartDay = Color(0xFF047857),
                chartEvening = Color(0xFFB45309),
                chartNight = Color(0xFF5B21B6),
                chartRest = Color(0xFF0369A1),
                chartOvertime = Color(0xFF9A3412),
                chartLeave = Color(0xFFC2410C)
            )
            AppThemeStyle.GRAPHITE -> ThemeCoreSpec(
                screenBg = Color(0xFFF4F5F7),
                cardBg = Color(0xFFFFFFFF),
                cardSubtleBg = Color(0xFFECEEF2),
                cardElevatedBg = Color(0xFFFFFFFF),
                cardBorder = Color(0xFFD8DDE6),
                divider = Color(0xFFE5E9F0),
                textPrimary = Color(0xFF181C24),
                textSecondary = Color(0xFF4E5666),
                textMuted = Color(0xFF687183),
                primaryAccent = Color(0xFF334155),
                secondaryAccent = Color(0xFF475569),
                tertiaryAccent = Color(0xFF475569),
                heroStart = Color(0xFF1E293B),
                heroEnd = Color(0xFF334155),
                onHero = Color.White,
                todayBg = Color(0xFFDAE2EC),
                todayBorder = Color(0xFF334155),
                todayText = Color(0xFF0F172A),
                calendarCellBg = Color(0xFFE9EDF3),
                calendarCellBorder = Color(0xFFD0D8E3),
                chartDay = Color(0xFF059669),
                chartEvening = Color(0xFFB45309),
                chartNight = Color(0xFF334155),
                chartRest = Color(0xFF0284C7),
                chartOvertime = Color(0xFF6D28D9),
                chartLeave = Color(0xFFC2410C)
            )
        }
    }
}

fun AppThemeStyle.previewPalette(isDark: Boolean): ThemePreviewPalette {
    val core = getThemeCoreSpec(darkTheme = isDark, themeStyle = this)
    return ThemePreviewPalette(
        primary = core.primaryAccent,
        secondary = core.secondaryAccent,
        screenBg = core.screenBg,
        cardBg = core.cardBg,
        textPrimary = core.textPrimary,
        heroStart = core.heroStart,
        heroEnd = core.heroEnd
    )
}

fun createExtendedColors(
    darkTheme: Boolean,
    themeStyle: AppThemeStyle
): AppExtendedColors {
    val core = getThemeCoreSpec(darkTheme = darkTheme, themeStyle = themeStyle)
    val onPrimary = readableOnColor(core.primaryAccent)
    val onSecondary = readableOnColor(core.secondaryAccent)
    val onTertiary = readableOnColor(core.tertiaryAccent)

    return if (darkTheme) {
        val successColor = Color(0xFF34D399)
        val warningColor = Color(0xFFFBBF24)
        val dangerColor = Color(0xFFF87171)
        val infoColor = Color(0xFF38BDF8)
        AppExtendedColors(
            isDark = true,
            themeStyle = themeStyle,
            screenBg = core.screenBg,
            cardBg = core.cardBg,
            cardSubtleBg = core.cardSubtleBg,
            cardElevatedBg = core.cardElevatedBg,
            cardBorder = core.cardBorder,
            divider = core.divider,
            textPrimary = core.textPrimary,
            textSecondary = core.textSecondary,
            textMuted = core.textMuted,
            primaryAccent = core.primaryAccent,
            onPrimaryAccent = onPrimary,
            secondaryAccent = core.secondaryAccent,
            onSecondaryAccent = onSecondary,
            primarySoftBg = core.primaryAccent.copy(alpha = 0.16f),
            onPrimarySoft = core.primaryAccent,
            secondarySoftBg = core.secondaryAccent.copy(alpha = 0.16f),
            onSecondarySoft = core.secondaryAccent,
            tertiaryAccent = core.tertiaryAccent,
            onTertiaryAccent = onTertiary,
            tertiaryBg = core.tertiaryAccent.copy(alpha = 0.16f),
            onTertiaryBg = core.tertiaryAccent,
            heroStart = core.heroStart,
            heroEnd = core.heroEnd,
            onHero = core.onHero,
            navBarBg = core.cardBg,
            navActiveBg = core.primaryAccent.copy(alpha = 0.16f),
            navActiveIcon = core.primaryAccent,
            navActiveText = core.primaryAccent,
            navInactiveIcon = core.textPrimary.copy(alpha = 0.78f),
            navInactiveText = core.textSecondary,
            todayBg = core.todayBg,
            todayBorder = core.todayBorder,
            todayText = core.todayText,
            success = successColor,
            onSuccess = readableOnColor(successColor),
            successBg = Color(0xFF123328),
            onSuccessBg = Color(0xFF6EE7B7),
            warning = warningColor,
            onWarning = readableOnColor(warningColor),
            warningBg = Color(0xFF382910),
            onWarningBg = Color(0xFFFDE68A),
            danger = dangerColor,
            onDanger = readableOnColor(dangerColor),
            dangerBg = Color(0xFF3B191B),
            onDangerBg = Color(0xFFFECACA),
            info = infoColor,
            onInfo = readableOnColor(infoColor),
            infoBg = Color(0xFF112C3D),
            onInfoBg = Color(0xFFBAE6FD),
            violet = Color(0xFFA78BFA),
            violetBg = Color(0xFF291F45),
            onVioletBg = Color(0xFFDDD6FE),
            holiday = Color(0xFFFB7185),
            holidayBg = Color(0xFF3B1921),
            holidayBorder = Color(0xFF7F293B),
            selectedBg = core.primaryAccent.copy(alpha = 0.18f),
            selectedBorder = core.primaryAccent.copy(alpha = 0.85f),
            calendarCellBg = core.calendarCellBg,
            calendarCellBorder = core.calendarCellBorder,
            calendarSelectedBg = core.primaryAccent.copy(alpha = 0.18f).compositeOver(core.calendarCellBg),
            shiftDayPillBg = Color(0xFF143B2B),
            shiftDayPillText = Color(0xFF6EE7B7),
            shiftEveningPillBg = Color(0xFF422711),
            shiftEveningPillText = Color(0xFFFDBA74),
            shiftNightPillBg = Color(0xFF172E52),
            shiftNightPillText = Color(0xFF93C5FD),
            shiftRestPillBg = Color(0xFF283343),
            shiftRestPillText = Color(0xFFCBD5E1),
            disabledBg = core.cardSubtleBg.copy(alpha = 0.65f),
            disabledContent = core.textMuted.copy(alpha = 0.60f),
            disabledBorder = core.cardBorder.copy(alpha = 0.55f),
            scrim = Color(0xFF000000).copy(alpha = 0.60f),
            hoverBg = core.primaryAccent.copy(alpha = 0.08f),
            pressedBg = core.primaryAccent.copy(alpha = 0.16f),
            chartDay = core.chartDay,
            chartEvening = core.chartEvening,
            chartNight = core.chartNight,
            chartRest = core.chartRest,
            chartOvertime = core.chartOvertime,
            chartLeave = core.chartLeave
        )
    } else {
        val successColor = Color(0xFF059669)
        val warningColor = Color(0xFFD97706)
        val dangerColor = Color(0xFFDC2626)
        val infoColor = Color(0xFF0284C7)
        AppExtendedColors(
            isDark = false,
            themeStyle = themeStyle,
            screenBg = core.screenBg,
            cardBg = core.cardBg,
            cardSubtleBg = core.cardSubtleBg,
            cardElevatedBg = core.cardElevatedBg,
            cardBorder = core.cardBorder,
            divider = core.divider,
            textPrimary = core.textPrimary,
            textSecondary = core.textSecondary,
            textMuted = core.textMuted,
            primaryAccent = core.primaryAccent,
            onPrimaryAccent = onPrimary,
            secondaryAccent = core.secondaryAccent,
            onSecondaryAccent = onSecondary,
            primarySoftBg = core.primaryAccent.copy(alpha = 0.11f),
            onPrimarySoft = core.primaryAccent,
            secondarySoftBg = core.secondaryAccent.copy(alpha = 0.11f),
            onSecondarySoft = core.secondaryAccent,
            tertiaryAccent = core.tertiaryAccent,
            onTertiaryAccent = onTertiary,
            tertiaryBg = core.tertiaryAccent.copy(alpha = 0.10f),
            onTertiaryBg = core.tertiaryAccent,
            heroStart = core.heroStart,
            heroEnd = core.heroEnd,
            onHero = core.onHero,
            navBarBg = core.cardBg,
            navActiveBg = core.primaryAccent.copy(alpha = 0.12f),
            navActiveIcon = core.primaryAccent,
            navActiveText = core.primaryAccent,
            navInactiveIcon = core.textPrimary.copy(alpha = 0.80f),
            navInactiveText = core.textSecondary,
            todayBg = core.todayBg,
            todayBorder = core.todayBorder,
            todayText = core.todayText,
            success = successColor,
            onSuccess = readableOnColor(successColor),
            successBg = Color(0xFFECFDF5),
            onSuccessBg = Color(0xFF065F46),
            warning = warningColor,
            onWarning = readableOnColor(warningColor),
            warningBg = Color(0xFFFFFBEB),
            onWarningBg = Color(0xFF92400E),
            danger = dangerColor,
            onDanger = readableOnColor(dangerColor),
            dangerBg = Color(0xFFFEF2F2),
            onDangerBg = Color(0xFF991B1B),
            info = infoColor,
            onInfo = readableOnColor(infoColor),
            infoBg = Color(0xFFF0F9FF),
            onInfoBg = Color(0xFF075985),
            violet = Color(0xFF7C3AED),
            violetBg = Color(0xFFF5F3FF),
            onVioletBg = Color(0xFF5B21B6),
            holiday = Color(0xFFDC2626),
            holidayBg = Color(0xFFFEF2F2),
            holidayBorder = Color(0xFFFECACA),
            selectedBg = core.primaryAccent.copy(alpha = 0.10f),
            selectedBorder = core.primaryAccent,
            calendarCellBg = core.calendarCellBg,
            calendarCellBorder = core.calendarCellBorder,
            calendarSelectedBg = core.primaryAccent.copy(alpha = 0.12f).compositeOver(core.calendarCellBg),
            shiftDayPillBg = Color(0xFFD5F5E3),
            shiftDayPillText = Color(0xFF146C3B),
            shiftEveningPillBg = Color(0xFFFDE8CF),
            shiftEveningPillText = Color(0xFFB44708),
            shiftNightPillBg = Color(0xFFD7E8FF),
            shiftNightPillText = Color(0xFF1A4AC2),
            shiftRestPillBg = Color(0xFFD4DDE8),
            shiftRestPillText = Color(0xFF334155),
            disabledBg = core.cardSubtleBg,
            disabledContent = core.textMuted.copy(alpha = 0.65f),
            disabledBorder = core.cardBorder,
            scrim = Color(0xFF0A1018).copy(alpha = 0.48f),
            hoverBg = core.primaryAccent.copy(alpha = 0.06f),
            pressedBg = core.primaryAccent.copy(alpha = 0.13f),
            chartDay = core.chartDay,
            chartEvening = core.chartEvening,
            chartNight = core.chartNight,
            chartRest = core.chartRest,
            chartOvertime = core.chartOvertime,
            chartLeave = core.chartLeave
        )
    }
}

val LocalAppColors = staticCompositionLocalOf {
    createExtendedColors(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC)
}

/**
 * Theme-aware foreground color for shifts according to category.
 */
fun AppExtendedColors.shiftCategoryTextColor(category: ShiftCategory): Color = when (category) {
    ShiftCategory.DAY -> chartDay
    ShiftCategory.EVENING -> chartEvening
    ShiftCategory.NIGHT -> chartNight
    ShiftCategory.REST -> chartRest
}

/**
 * Returns the (pillBackground, pillText) color pair for rounded shift badges inside calendar cells.
 * Keeps unmistakable shift identity (soft green/orange/blue/gray) across all 7 Light & Dark themes.
 */
fun AppExtendedColors.shiftPillColors(category: ShiftCategory): Pair<Color, Color> = when (category) {
    ShiftCategory.DAY -> Pair(shiftDayPillBg, shiftDayPillText)
    ShiftCategory.EVENING -> Pair(shiftEveningPillBg, shiftEveningPillText)
    ShiftCategory.NIGHT -> Pair(shiftNightPillBg, shiftNightPillText)
    ShiftCategory.REST -> Pair(shiftRestPillBg, shiftRestPillText)
}

/**
 * Theme-aware background + foreground color pair for shift badges and calendar cells.
 */
fun AppExtendedColors.shiftCellColors(category: ShiftCategory): Pair<Color, Color> {
    val accent = shiftCategoryTextColor(category)
    val bgAlpha = if (isDark) 0.18f else 0.12f
    val fg = if (isDark) accent else when (category) {
        ShiftCategory.DAY -> onSuccessBg
        ShiftCategory.EVENING -> onWarningBg
        ShiftCategory.NIGHT -> accent
        ShiftCategory.REST -> onInfoBg
    }
    return Pair(accent.copy(alpha = bgAlpha), fg)
}

/**
 * Text colors for shifts according to category (distinct high-contrast colors).
 */
fun getShiftCategoryTextColor(category: ShiftCategory, isDark: Boolean = false): Color = if (isDark) {
    when (category) {
        ShiftCategory.DAY -> Color(0xFF4ADE80)
        ShiftCategory.EVENING -> Color(0xFFFBBF24)
        ShiftCategory.NIGHT -> Color(0xFFA5B4FC)
        ShiftCategory.REST -> Color(0xFF38BDF8)
    }
} else {
    when (category) {
        ShiftCategory.DAY -> Color(0xFF047857)
        ShiftCategory.EVENING -> Color(0xFFC2410C)
        ShiftCategory.NIGHT -> Color(0xFF4338CA)
        ShiftCategory.REST -> Color(0xFF0284C7)
    }
}

/**
 * Background + foreground color pair for shift badges and calendar cells,
 * keeping crisp contrast in both Light and Dark themes.
 */
fun getShiftCellColors(category: ShiftCategory, isDark: Boolean): Pair<Color, Color> = if (isDark) {
    when (category) {
        ShiftCategory.DAY -> Pair(Color(0xFF103329), Color(0xFF6EE7B7))
        ShiftCategory.EVENING -> Pair(Color(0xFF3A280E), Color(0xFFFDE68A))
        ShiftCategory.NIGHT -> Pair(Color(0xFF1E224A), Color(0xFFC7D2FE))
        ShiftCategory.REST -> Pair(Color(0xFF0F2D42), Color(0xFF7DD3FC))
    }
} else {
    when (category) {
        ShiftCategory.DAY -> Pair(ShiftDayColorBg, ShiftDayColorText)
        ShiftCategory.EVENING -> Pair(ShiftEveningColorBg, ShiftEveningColorText)
        ShiftCategory.NIGHT -> Pair(ShiftNightColorBg, ShiftNightColorText)
        ShiftCategory.REST -> Pair(ShiftRestColorBg, ShiftRestColorText)
    }
}
