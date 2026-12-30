package com.example.core.shift

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.calendar.JalaliDate

/**
 * Standard shift preset enum matching MainShiftType.
 * 1. سه نوبتی نامنظم (A, B, C, D)
 * 2. جنرال شیفت / روزکار دائم
 * 3. نوبتکاری ۲-۲-۲-۲
 * 4. نوبتکاری ۱۲-۲۴-۴۸
 */
enum class GenericPresetType(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val cycleLength: Int
) {
    ROTATION_2_2_1_2_1(
        id = "2_2_1_2_1",
        title = "سه نوبتی نامنظم",
        subtitle = "گروه‌های A / B / C / D",
        description = "الگوی نوبتکاری ۸ روزه (۲ روزکار، ۲ عصرکار، ۱ استراحت، ۲ شبکار، ۱ استراحت) با ۴ گروه کاری مطابق تقویم مرجع سال ۱۴۰۵",
        cycleLength = 8
    ),
    GENERAL_DAY_SHIFT(
        id = "general_day",
        title = "جنرال شیفت / روزکار دائم",
        subtitle = "روزکار دائم (بدون نوبت‌کاری)",
        description = "برنامه کاری روزکار دائم بدون چرخه نوبت‌کاری؛ روزهای عادی روزکار، جمعه‌ها و تعطیلات رسمی استراحت",
        cycleLength = 1
    ),
    ROTATION_2_2_2_2(
        id = "2_2_2_2",
        title = "نوبتکاری ۲-۲-۲-۲",
        subtitle = "۲ روزکار، ۲ عصرکار، ۲ شبکار، ۲ استراحت",
        description = "چرخه چرخشی ۸ روزه متوالی شامل دو روز کار، دو روز عصر، دو روز شب و دو روز استراحت",
        cycleLength = 8
    ),
    ROTATION_12_24_48(
        id = "12_24_48",
        title = "نوبتکاری ۱۲-۲۴-۴۸",
        subtitle = "۱۲ ساعت روز، ۱۲ ساعت شب، ۴۸ ساعت استراحت",
        description = "چرخه ۴ روزه مناسب شیفت‌های دوازده ساعته، حراست، خدمات و مراکز درمانی",
        cycleLength = 4
    );

    val icon: ImageVector
        get() = when (this) {
            ROTATION_2_2_1_2_1 -> Icons.Default.Repeat
            GENERAL_DAY_SHIFT -> Icons.Default.CalendarMonth
            ROTATION_2_2_2_2 -> Icons.Default.AllInclusive
            ROTATION_12_24_48 -> Icons.Default.Timelapse
        }

    fun toMainShiftType(): MainShiftType {
        return when (this) {
            ROTATION_2_2_1_2_1 -> MainShiftType.IRREGULAR_THREE_SHIFT
            GENERAL_DAY_SHIFT -> MainShiftType.GENERAL_PERMANENT_DAY
            ROTATION_2_2_2_2 -> MainShiftType.SHIFT_2_2_2_2
            ROTATION_12_24_48 -> MainShiftType.SHIFT_12_24_48
        }
    }

    companion object {
        fun fromId(id: String): GenericPresetType {
            return entries.firstOrNull {
                it.id.equals(id, ignoreCase = true) ||
                it.name.equals(id, ignoreCase = true) ||
                (id == "IRREGULAR_THREE_SHIFT" && it == ROTATION_2_2_1_2_1) ||
                (id == "GENERAL_PERMANENT_DAY" && it == GENERAL_DAY_SHIFT) ||
                (id == "SHIFT_2_2_2_2" && it == ROTATION_2_2_2_2) ||
                (id == "SHIFT_12_24_48" && it == ROTATION_12_24_48)
            } ?: ROTATION_2_2_1_2_1
        }

        fun fromMainShiftType(type: MainShiftType): GenericPresetType {
            return when (type) {
                MainShiftType.IRREGULAR_THREE_SHIFT -> ROTATION_2_2_1_2_1
                MainShiftType.GENERAL_PERMANENT_DAY -> GENERAL_DAY_SHIFT
                MainShiftType.SHIFT_2_2_2_2 -> ROTATION_2_2_2_2
                MainShiftType.SHIFT_12_24_48 -> ROTATION_12_24_48
            }
        }
    }
}

/**
 * Factory for creating shift patterns based on generic presets.
 */
object GenericShiftPresetsFactory {

    val anchor1405: JalaliDate = ShiftCalculationEngine.ANCHOR_DATE_1405

    /**
     * Generates a list of 4 group patterns for "سه نوبتی نامنظم" (A, B, C, D)
     * strictly based on the 1405 reference calendar. Each group has its own distinct schedule.
     */
    fun generateIrregularThreeShiftPatterns(selectedGroup: String = "A"): List<ShiftPattern> {
        val groups = ShiftGroup.entries
        val targetGrp = ShiftGroup.fromCode(selectedGroup)

        return groups.map { group ->
            val groupSchedule = ShiftSchedule.getScheduleForGroup(group)
            ShiftPattern(
                companyName = "سه نوبتی نامنظم",
                shiftName = group.titleFa,
                groupCode = group.code,
                startDate = anchor1405,
                cycle = groupSchedule,
                description = "برنامه کاری ${group.titleFa} نوبت‌کاری سه نوبتی نامنظم بر اساس تقویم مرجع سال ۱۴۰۵",
                colorHex = group.colorHex,
                isActive = (group == targetGrp)
            )
        }
    }

    /**
     * Generates pattern for "جنرال شیفت / روزکار دائم"
     */
    fun generateGeneralDayPatterns(): List<ShiftPattern> {
        return listOf(
            ShiftPattern(
                companyName = "جنرال شیفت / روزکار دائم",
                shiftName = "روزکار دائم",
                groupCode = "G",
                startDate = anchor1405,
                cycle = listOf(ShiftType.DAY),
                description = "برنامه کاری روزکار دائم؛ شنبه تا چهارشنبه روزکار، پنجشنبه و جمعه استراحت",
                colorHex = 0xFF059669L,
                isActive = true
            )
        )
    }

    /**
     * Generates pattern for "نوبتکاری ۲-۲-۲-۲"
     */
    fun generate2222Patterns(): List<ShiftPattern> {
        return listOf(
            ShiftPattern(
                companyName = "نوبتکاری ۲-۲-۲-۲",
                shiftName = "چرخه ۲-۲-۲-۲",
                groupCode = "A",
                startDate = anchor1405,
                cycle = ShiftCalculationEngine.CYCLE_2_2_2_2,
                description = "چرخه چرخشی ۸ روزه متوالی شامل دو روز کار، دو روز عصر، دو روز شب و دو روز استراحت",
                colorHex = 0xFF3F51B5L,
                isActive = true
            )
        )
    }

    /**
     * Generates pattern for "نوبتکاری ۱۲-۲۴-۴۸"
     */
    fun generate122448Patterns(): List<ShiftPattern> {
        return listOf(
            ShiftPattern(
                companyName = "نوبتکاری ۱۲-۲۴-۴۸",
                shiftName = "چرخه ۱۲-۲۴-۴۸",
                groupCode = "A",
                startDate = anchor1405,
                cycle = ShiftCalculationEngine.CYCLE_12_24_48,
                description = "چرخه ۴ روزه مناسب شیفت‌های دوازده ساعته، حراست، خدمات و کادر درمانی",
                colorHex = 0xFF9C27B0L,
                isActive = true
            )
        )
    }

    /**
     * Generates the pattern list according to the chosen preset.
     */
    fun generatePatternsForPreset(preset: GenericPresetType, selectedGroup: String = "A"): List<ShiftPattern> {
        return when (preset) {
            GenericPresetType.ROTATION_2_2_1_2_1 -> generateIrregularThreeShiftPatterns(selectedGroup)
            GenericPresetType.GENERAL_DAY_SHIFT -> generateGeneralDayPatterns()
            GenericPresetType.ROTATION_2_2_2_2 -> generate2222Patterns()
            GenericPresetType.ROTATION_12_24_48 -> generate122448Patterns()
        }
    }

    /**
     * Generates the pattern list according to MainShiftType and ShiftGroup.
     */
    fun generatePatternsForMainType(type: MainShiftType, selectedGroup: ShiftGroup = ShiftGroup.A): List<ShiftPattern> {
        return when (type) {
            MainShiftType.IRREGULAR_THREE_SHIFT -> generateIrregularThreeShiftPatterns(selectedGroup.code)
            MainShiftType.GENERAL_PERMANENT_DAY -> generateGeneralDayPatterns()
            MainShiftType.SHIFT_2_2_2_2 -> generate2222Patterns()
            MainShiftType.SHIFT_12_24_48 -> generate122448Patterns()
        }
    }
}
