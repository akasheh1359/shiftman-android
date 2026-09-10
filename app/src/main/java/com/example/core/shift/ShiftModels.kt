package com.example.core.shift

/**
 * 4 standard, pre-configured shift types supported by the application:
 * 1. سه نوبتی نامنظم (گروه‌های A, B, C, D)
 * 2. جنرال شیفت / روزکار دائم
 * 3. نوبتکاری ۲-۲-۲-۲
 * 4. نوبتکاری ۱۲-۲۴-۴۸
 *
 * Fully independent of any company, organization, or factory.
 */
enum class MainShiftType(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String
) {
    IRREGULAR_THREE_SHIFT(
        id = "IRREGULAR_THREE_SHIFT",
        title = "سه نوبتی نامنظم",
        subtitle = "گروه‌های A / B / C / D",
        description = "الگوی نوبتکاری ۸ روزه (۲ روزکار، ۲ عصرکار، ۱ استراحت، ۲ شبکار، ۱ استراحت) با ۴ گروه کاری مطابق تقویم مرجع سال ۱۴۰۵"
    ),
    GENERAL_PERMANENT_DAY(
        id = "GENERAL_PERMANENT_DAY",
        title = "جنرال شیفت / روزکار دائم",
        subtitle = "روزکار دائم (بدون نوبت‌کاری)",
        description = "برنامه کاری روزکار دائم بدون چرخه نوبت‌کاری؛ روزهای عادی روزکار، جمعه‌ها و تعطیلات رسمی استراحت"
    ),
    SHIFT_2_2_2_2(
        id = "SHIFT_2_2_2_2",
        title = "نوبتکاری ۲-۲-۲-۲",
        subtitle = "۲ روزکار، ۲ عصرکار، ۲ شبکار، ۲ استراحت",
        description = "چرخه چرخشی ۸ روزه متوالی شامل دو روز کار، دو روز عصر، دو روز شب و دو روز استراحت"
    ),
    SHIFT_12_24_48(
        id = "SHIFT_12_24_48",
        title = "نوبتکاری ۱۲-۲۴-۴۸",
        subtitle = "۱۲ ساعت روز، ۱۲ ساعت شب، ۴۸ ساعت استراحت",
        description = "چرخه ۴ روزه مناسب شیفت‌های دوازده ساعته، حراست، خدمات و کادر درمانی"
    );

    companion object {
        fun fromId(id: String): MainShiftType {
            return entries.find {
                it.id.equals(id, ignoreCase = true) ||
                it.name.equals(id, ignoreCase = true) ||
                (id == "2_2_1_2_1" && it == IRREGULAR_THREE_SHIFT) ||
                (id == "general_day" && it == GENERAL_PERMANENT_DAY) ||
                (id == "2_2_2_2" && it == SHIFT_2_2_2_2) ||
                (id == "12_24_48" && it == SHIFT_12_24_48)
            } ?: IRREGULAR_THREE_SHIFT
        }
    }
}

/**
 * 4 shift groups for "سه نوبتی نامنظم" (A, B, C, D)
 */
enum class ShiftGroup(
    val code: String,
    val titleFa: String,
    val letterFa: String,
    val colorHex: Long
) {
    A("A", "گروه A (الف)", "الف", 0xFF3F51B5),
    B("B", "گروه B (ب)", "ب", 0xFF059669),
    C("C", "گروه C (ج)", "ج", 0xFFD97706),
    D("D", "گروه D (د)", "د", 0xFF7C3AED);

    companion object {
        fun fromCode(code: String): ShiftGroup {
            val cleaned = code.trim().uppercase()
            return entries.find {
                it.code == cleaned ||
                it.letterFa == cleaned ||
                cleaned.contains(it.code) ||
                cleaned.contains(it.letterFa)
            } ?: A
        }
    }
}
