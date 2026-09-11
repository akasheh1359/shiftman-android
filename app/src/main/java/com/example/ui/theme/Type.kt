package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Supported Fonts
val YekanFontFamily = FontFamily(
    Font(R.font.yekan, FontWeight.Normal),
    Font(R.font.yekan, FontWeight.Medium),
    Font(R.font.yekan, FontWeight.Bold)
)

// Official App Font Alias
val IranYekanFontFamily = YekanFontFamily

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.Bold)
)

val ParastooFontFamily = FontFamily(
    Font(R.font.parastoo, FontWeight.Normal),
    Font(R.font.parastoo, FontWeight.Medium),
    Font(R.font.parastoo, FontWeight.Bold)
)

val SamimFontFamily = FontFamily(
    Font(R.font.samim, FontWeight.Normal),
    Font(R.font.samim, FontWeight.Medium),
    Font(R.font.samim, FontWeight.Bold)
)

enum class AppFont(val title: String, val family: FontFamily) {
    YEKAN("فونت ایران‌یکان (Iran Yekan)", YekanFontFamily),
    VAZIRMATN("فونت وزیر (Vazirmatn)", VazirmatnFontFamily),
    PARASTOO("فونت پرستو (Parastoo)", ParastooFontFamily),
    SAMIM("فونت صمیم (Samim)", SamimFontFamily)
}

enum class FontSizeOption(val title: String, val scale: Float) {
    SMALL("کوچک", 0.9f),
    MEDIUM("متوسط", 1.0f),
    LARGE("بزرگ", 1.15f)
}

/**
 * Standard Typography Hierarchy Tokens for Shift Man (شیفت من)
 * Prevents random font sizes and guarantees uniform scaling across all modules.
 */
object AppTypographyTokens {
    // Top headers & Page titles
    val HeaderMain = 20.sp
    val PageTitle = 18.sp
    val SectionHeader = 16.sp

    // Cards & Navigation
    val CardTitle = 15.sp
    val MenuItem = 14.sp

    // Body & Descriptions
    val BodyMain = 14.sp
    val BodySub = 13.sp
    val Caption = 12.sp
    val LabelSmall = 11.sp
    val BadgeSmall = 10.sp

    // KPI & Numerical stats
    val KpiLarge = 20.sp
    val KpiMedium = 18.sp
    val StatNumber = 16.sp
    val TableNumber = 14.sp
    val TableCell = 12.sp
}

fun createAppTypography(
    fontFamily: FontFamily = YekanFontFamily,
    scale: Float = 1.0f
): Typography {
    return Typography(
        displayLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (57 * scale).sp,
            lineHeight = (64 * scale).sp
        ),
        displayMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (45 * scale).sp,
            lineHeight = (52 * scale).sp
        ),
        displaySmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (36 * scale).sp,
            lineHeight = (44 * scale).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (30 * scale).sp,
            lineHeight = (38 * scale).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (26 * scale).sp,
            lineHeight = (34 * scale).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (22 * scale).sp,
            lineHeight = (30 * scale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (20 * scale).sp,
            lineHeight = (28 * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16 * scale).sp,
            lineHeight = (24 * scale).sp
        ),
        titleSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (14 * scale).sp,
            lineHeight = (20 * scale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (15 * scale).sp,
            lineHeight = (22 * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14 * scale).sp,
            lineHeight = (20 * scale).sp
        ),
        bodySmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12 * scale).sp,
            lineHeight = (18 * scale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14 * scale).sp,
            lineHeight = (20 * scale).sp
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12 * scale).sp,
            lineHeight = (16 * scale).sp
        ),
        labelSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11 * scale).sp,
            lineHeight = (15 * scale).sp
        )
    )
}

// Default Typography uses Iran Yekan font as the official app font
val Typography = createAppTypography(YekanFontFamily, 1.0f)

