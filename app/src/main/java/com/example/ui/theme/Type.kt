package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Authentic multi-weight Persian open-source font families bundled in res/font/
val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

val EstedadFontFamily = FontFamily(
    Font(R.font.estedad, FontWeight.Normal),
    Font(R.font.estedad_medium, FontWeight.Medium),
    Font(R.font.estedad_semibold, FontWeight.SemiBold),
    Font(R.font.estedad_bold, FontWeight.Bold)
)

val ShabnamFontFamily = FontFamily(
    Font(R.font.shabnam, FontWeight.Normal),
    Font(R.font.shabnam_medium, FontWeight.Medium),
    Font(R.font.shabnam_bold, FontWeight.Bold)
)

val IbmPlexArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

val SahelFontFamily = FontFamily(
    Font(R.font.sahel, FontWeight.Normal),
    Font(R.font.sahel_semibold, FontWeight.SemiBold),
    Font(R.font.sahel_bold, FontWeight.Bold)
)

val SamimFontFamily = FontFamily(
    Font(R.font.samim, FontWeight.Normal),
    Font(R.font.samim_medium, FontWeight.Medium),
    Font(R.font.samim_bold, FontWeight.Bold)
)

val ParastooFontFamily = FontFamily(
    Font(R.font.parastoo, FontWeight.Normal),
    Font(R.font.parastoo_bold, FontWeight.Bold)
)

// Single-weight classic typefaces: register Normal only so Android weight synthesis activates for SemiBold/Bold
val YekanFontFamily = FontFamily(
    Font(R.font.yekan, FontWeight.Normal)
)

val IranYekanFontFamily = YekanFontFamily

val LalezarFontFamily = FontFamily(
    Font(R.font.lalezar, FontWeight.Normal)
)

/**
 * Curated Persian fonts bundled locally in res/font/ with full Persian & digit glyphs.
 */
enum class AppFont(
    val title: String,
    val subtitle: String,
    val badge: String,
    val family: FontFamily
) {
    VAZIRMATN(
        title = "وزیرمتن (Vazirmatn)",
        subtitle = "مدرن، تمیز و استاندارد رابط کاربری فارسی",
        badge = "پیشنهادی",
        family = VazirmatnFontFamily
    ),
    ESTEDAD(
        title = "استعداد (Estedad)",
        subtitle = "هندسی، مدرن و بسیار شیک برای اعداد",
        badge = "مدرن",
        family = EstedadFontFamily
    ),
    SHABNAM(
        title = "شبنم (Shabnam)",
        subtitle = "متعادل، لطیف و بسیار خوانا برای استفاده روزمره",
        badge = "خوانا",
        family = ShabnamFontFamily
    ),
    IBM_PLEX(
        title = "آی‌بی‌ام پلکس (IBM Plex)",
        subtitle = "اداری، دقیق و فوق‌العاده واضح در گزارش‌ها",
        badge = "دقیق",
        family = IbmPlexArabicFontFamily
    ),
    SAHEL(
        title = "ساحل (Sahel)",
        subtitle = "حروف باز، شفاف و رسمی با کنتراست عالی",
        badge = "رسمی",
        family = SahelFontFamily
    ),
    SAMIM(
        title = "صمیم (Samim)",
        subtitle = "منظم، کلاسیک و راحت برای مطالعه طولانی",
        badge = "کلاسیک",
        family = SamimFontFamily
    ),
    YEKAN(
        title = "یکان (Yekan)",
        subtitle = "سنتی، آشنا و محبوب کاربران ایرانی",
        badge = "اصیل",
        family = YekanFontFamily
    ),
    PARASTOO(
        title = "پرستو (Parastoo)",
        subtitle = "ظریف، روان و خوش‌فرم",
        badge = "ظریف",
        family = ParastooFontFamily
    ),
    LALEZAR(
        title = "لاله‌زار (Lalezar)",
        subtitle = "تیترپسند، ضخیم و بسیار پررنگ",
        badge = "ضخیم",
        family = LalezarFontFamily
    );

    companion object {
        fun fromPrefName(raw: String?): AppFont {
            if (raw.isNullOrBlank()) return VAZIRMATN
            entries.firstOrNull { it.name == raw }?.let { return it }
            return when (raw) {
                "IRANSANSX", "NOTO_SANS" -> VAZIRMATN
                "READEX_PRO" -> ESTEDAD
                "RUBIK" -> SHABNAM
                else -> VAZIRMATN
            }
        }
    }
}

enum class FontSizeOption(
    val title: String,
    val subtitle: String,
    val scale: Float
) {
    SMALL("کوچک", "فشرده و جاگیرتر", 0.90f),
    MEDIUM("استاندارد", "تعادل بهینه و پیشنهادی", 1.00f),
    LARGE("بزرگ", "خوانایی بالاتر و راحت‌تر", 1.10f),
    EXTRA_LARGE("خیلی بزرگ", "حداکثر وضوح برای مطالعه", 1.20f);

    companion object {
        fun fromPrefName(raw: String?): FontSizeOption {
            if (raw.isNullOrBlank()) return MEDIUM
            return entries.firstOrNull { it.name == raw } ?: MEDIUM
        }
    }
}

enum class FontWeightPreset(
    val title: String,
    val subtitle: String
) {
    STANDARD("استاندارد", "تیترهای مشخص با متن متعادل"),
    READABLE("خوانا و پررنگ", "تقویت وزن نوشته‌ها و اعداد برای وضوح بیشتر");

    companion object {
        fun fromPrefName(raw: String?): FontWeightPreset {
            if (raw.isNullOrBlank()) return READABLE
            return entries.firstOrNull { it.name == raw } ?: READABLE
        }
    }
}

/**
 * Standard Typography Hierarchy Tokens for ShiftNeghar (شیفت‌نگار)
 */
object AppTypographyTokens {
    val HeaderMain = 18.sp
    val PageTitle = 16.5.sp
    val SectionHeader = 14.5.sp

    val CardTitle = 14.sp
    val MenuItem = 13.5.sp

    val BodyMain = 13.5.sp
    val BodySub = 12.5.sp
    val Caption = 11.5.sp
    val LabelSmall = 10.5.sp
    val BadgeSmall = 9.5.sp

    val KpiLarge = 19.sp
    val KpiMedium = 16.sp
    val StatNumber = 15.sp
    val TableNumber = 13.sp
    val TableCell = 11.5.sp
}

fun createAppTypography(
    fontFamily: FontFamily = VazirmatnFontFamily,
    scale: Float = 1.0f,
    weightPreset: FontWeightPreset = FontWeightPreset.READABLE
): Typography {
    val isCrisp = weightPreset == FontWeightPreset.READABLE
    val displayWeight = if (isCrisp) FontWeight.SemiBold else FontWeight.Medium
    val headlineWeight = if (isCrisp) FontWeight.Bold else FontWeight.Bold
    val titleLargeWeight = FontWeight.Bold
    val titleMediumWeight = if (isCrisp) FontWeight.Bold else FontWeight.SemiBold
    val titleSmallWeight = if (isCrisp) FontWeight.SemiBold else FontWeight.Medium
    val bodyLargeWeight = if (isCrisp) FontWeight.Medium else FontWeight.Normal
    val bodyMediumWeight = if (isCrisp) FontWeight.Medium else FontWeight.Normal
    val bodySmallWeight = if (isCrisp) FontWeight.Normal else FontWeight.Normal
    val labelLargeWeight = if (isCrisp) FontWeight.Bold else FontWeight.SemiBold
    val labelMediumWeight = if (isCrisp) FontWeight.SemiBold else FontWeight.Medium
    val labelSmallWeight = if (isCrisp) FontWeight.SemiBold else FontWeight.Medium

    return Typography(
        displayLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = displayWeight,
            fontSize = (48 * scale).sp,
            lineHeight = (56 * scale).sp
        ),
        displayMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = displayWeight,
            fontSize = (38 * scale).sp,
            lineHeight = (46 * scale).sp
        ),
        displaySmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = displayWeight,
            fontSize = (30 * scale).sp,
            lineHeight = (38 * scale).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = headlineWeight,
            fontSize = (25 * scale).sp,
            lineHeight = (33 * scale).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = headlineWeight,
            fontSize = (21 * scale).sp,
            lineHeight = (28 * scale).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = titleLargeWeight,
            fontSize = (18.5 * scale).sp,
            lineHeight = (25 * scale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = titleLargeWeight,
            fontSize = (17 * scale).sp,
            lineHeight = (24 * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = titleMediumWeight,
            fontSize = (15 * scale).sp,
            lineHeight = (22 * scale).sp
        ),
        titleSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = titleSmallWeight,
            fontSize = (13.5 * scale).sp,
            lineHeight = (20 * scale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = bodyLargeWeight,
            fontSize = (14 * scale).sp,
            lineHeight = (21 * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = bodyMediumWeight,
            fontSize = (13 * scale).sp,
            lineHeight = (19.5 * scale).sp
        ),
        bodySmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = bodySmallWeight,
            fontSize = (12 * scale).sp,
            lineHeight = (17.5 * scale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = labelLargeWeight,
            fontSize = (13 * scale).sp,
            lineHeight = (18 * scale).sp
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = labelMediumWeight,
            fontSize = (11.5 * scale).sp,
            lineHeight = (16 * scale).sp
        ),
        labelSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = labelSmallWeight,
            fontSize = (10.5 * scale).sp,
            lineHeight = (14.5 * scale).sp
        )
    )
}

val Typography = createAppTypography(VazirmatnFontFamily, 1.0f, FontWeightPreset.READABLE)
