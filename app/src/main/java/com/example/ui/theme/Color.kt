package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.core.shift.ShiftCategory

// Brand and Theme Colors - Medium-Dark Emerald Green Palette
val PrimaryForestGreen = Color(0xFF0F6E5B)       // Medium-Dark Emerald Green: Primary Color
val PrimaryForestGreenDark = Color(0xFF0A4F41)   // Dark Emerald Green: Primary Dark / Pressed
val SecondarySageGreen = Color(0xFF6E917F)      // Sage Green: Secondary Accent

// Shift Status Colors (Calm, low saturation natural tones)
val ShiftDayColor = Color(0xFF5F8A73)             // روزکار Morning Indicator
val ShiftDayColorBg = Color(0xFFE8F1EC)
val ShiftDayColorText = Color(0xFF183D35)

val ShiftEveningColor = Color(0xFFB08A52)         // عصرکار Evening Indicator
val ShiftEveningColorBg = Color(0xFFF1ECE2)
val ShiftEveningColorText = Color(0xFF6E5630)

val ShiftNightColor = Color(0xFF596875)           // شبکار Night Indicator
val ShiftNightColorBg = Color(0xFFE8EBEF)
val ShiftNightColorText = Color(0xFF2E3B46)

val ShiftRestColor = Color(0xFF8A928D)            // استراحت Rest Indicator
val ShiftRestColorBg = Color(0xFFF0F1EF)
val ShiftRestColorText = Color(0xFF484E4B)

val ShiftLeaveColor = Color(0xFFA87868)           // مرخصی Leave Indicator
val ShiftLeaveColorBg = Color(0xFFF4E9E6)
val ShiftLeaveColorText = Color(0xFF5D3F35)

val ShiftOvertimeColor = Color(0xFF806A8E)        // اضافه‌کاری Overtime Indicator
val ShiftOvertimeColorBg = Color(0xFFEEE9F2)
val ShiftOvertimeColorText = Color(0xFF4C3E56)

// Holiday / Friday color (remains a warm terracotta/red but very gentle)
val ShiftHolidayColor = Color(0xFFA85D52)
val ShiftHolidayColorBg = Color(0xFFF4EAE9)
val ShiftHolidayColorText = Color(0xFF5C2D27)

// Today highlighting (Clean, soft, elegant)
val TodayHighlightLight = Color(0xFFE5F0EB)       // BG of today
val TodayBorder = Color(0xFF245447)              // Border of today

// UI Backgrounds and Surfaces
val BgLight = Color(0xFFF7F6F2)                  // Warm Off White
val SurfaceLight = Color(0xFFFFFFFF)              // Soft White
val SurfaceVariantLight = Color(0xFFE5F0EB)       // Soft green-tinted variant (e.g. Selected item bg)
val CardBorderLight = Color(0xFFDDE2DE)           // Soft Gray Border

// Dark Mode Palette
val BgDark = Color(0xFF17211E)                   // Warm dark charcoal forest
val SurfaceDark = Color(0xFF202B27)               // Soft dark surface
val SurfaceVariantDark = Color(0xFF2C3B35)
val CardBorderDark = Color(0xFF2D3C36)
val PrimaryForestGreenLight = Color(0xFF78A995)  // Light forest green for primary action in dark mode
val TextDark = Color(0xFFE8EFEB)                 // Text color for dark mode

/**
 * Text colors for shifts according to category (distinct high-contrast colors without background card)
 */
fun getShiftCategoryTextColor(category: ShiftCategory, isDark: Boolean = false): Color = if (isDark) {
    when (category) {
        ShiftCategory.DAY -> Color(0xFF4ADE80)     // Bright Mint Green
        ShiftCategory.EVENING -> Color(0xFFFBBF24) // Bright Amber
        ShiftCategory.NIGHT -> Color(0xFFA5B4FC)   // Bright Indigo/Lavender
        ShiftCategory.REST -> Color(0xFF38BDF8)    // Bright Sky Blue
    }
} else {
    when (category) {
        ShiftCategory.DAY -> Color(0xFF047857)     // روزکار: سبز تیره زنده
        ShiftCategory.EVENING -> Color(0xFFC2410C) // عصرکار: نارنجی آجری گرم
        ShiftCategory.NIGHT -> Color(0xFF4338CA)   // شبکار: نیلی / سرمه‌ای پررنگ
        ShiftCategory.REST -> Color(0xFF0284C7)    // استراحت: آبی اقیانوسی شفاف
    }
}


