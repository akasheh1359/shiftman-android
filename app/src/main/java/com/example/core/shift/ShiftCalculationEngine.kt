package com.example.core.shift

import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate

/**
 * Result data class for calculated shift interval summary.
 */
data class ShiftCalculationResult(
    val dayShiftCount: Int = 0,
    val eveningShiftCount: Int = 0,
    val nightShiftCount: Int = 0,
    val restCount: Int = 0,
    val workingHolidaysCount: Int = 0,
    val totalWorkDays: Int = 0,
    val totalCalculatedDays: Int = 0
)

/**
 * Single day computed shift status.
 */
data class DayShiftStatus(
    val date: JalaliDate,
    val shiftType: ShiftType,
    val cycleIndex: Int,
    val isWorkDay: Boolean,
    val isOfficialHoliday: Boolean,
    val holidayTitle: String? = null
)

/**
 * Central calculation engine for rotational shift patterns and calendar projections.
 * Serves as the Single Source of Truth for the entire application, backed by [ShiftSchedule].
 *
 * Implements:
 * 1. سه نوبتی نامنظم (گروه‌های A, B, C, D) strictly based on the 1405 reference calendar.
 * 2. جنرال شیفت / روزکار دائم
 * 3. نوبتکاری ۲-۲-۲-۲
 * 4. نوبتکاری ۱۲-۲۴-۴۸
 */
object ShiftCalculationEngine {

    /**
     * Exact anchor date from the official 1405 reference calendar: 1 Farvardin 1405 (1405/01/01)
     */
    val ANCHOR_DATE_1405 = ShiftSchedule.ANCHOR_DATE_1405

    val CYCLE_IRREGULAR_THREE_SHIFT: List<ShiftType> = ShiftSchedule.SCHEDULE_GROUP_A

    val CYCLE_2_2_2_2: List<ShiftType> = ShiftSchedule.SCHEDULE_2_2_2_2

    val CYCLE_12_24_48: List<ShiftType> = ShiftSchedule.SCHEDULE_12_24_48

    /**
     * Universal single source of truth for calculating shift on any date.
     * Delegates directly to [ShiftSchedule.getShiftForDate].
     */
    fun getShiftForDate(
        date: JalaliDate,
        shiftType: MainShiftType,
        shiftGroup: ShiftGroup = ShiftGroup.A
    ): ShiftType {
        return ShiftSchedule.getShiftForDate(date, shiftType, shiftGroup)
    }

    /**
     * Detects MainShiftType and ShiftGroup from a ShiftPattern domain object.
     */
    fun detectMainShiftType(pattern: ShiftPattern?): Pair<MainShiftType, ShiftGroup> {
        if (pattern == null) return Pair(MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)
        val name = pattern.companyName.lowercase() + " " + pattern.shiftName.lowercase()
        val group = ShiftGroup.fromCode(pattern.groupCode)
        val mainType = when {
            name.contains("جنرال") || name.contains("روزکار دائم") || pattern.cycle.size <= 1 -> MainShiftType.GENERAL_PERMANENT_DAY
            name.contains("۲-۲-۲-۲") || name.contains("2_2_2_2") || name.contains("2-2-2-2") -> MainShiftType.SHIFT_2_2_2_2
            name.contains("۱۲-۲۴-۴۸") || name.contains("12_24_48") || name.contains("12-24-48") -> MainShiftType.SHIFT_12_24_48
            name.contains("سه نوبتی") || name.contains("نامنظم") || name.contains("2-2-1-2-1") || name.contains("۲-۲-۱-۲-۱") -> MainShiftType.IRREGULAR_THREE_SHIFT
            pattern.cycle == CYCLE_IRREGULAR_THREE_SHIFT -> MainShiftType.IRREGULAR_THREE_SHIFT
            pattern.cycle == CYCLE_2_2_2_2 -> MainShiftType.SHIFT_2_2_2_2
            pattern.cycle == CYCLE_12_24_48 -> MainShiftType.SHIFT_12_24_48
            else -> MainShiftType.IRREGULAR_THREE_SHIFT
        }
        return Pair(mainType, group)
    }

    /**
     * Calculates the exact shift type for a given target date based on a pattern.
     * Direct bridge to getShiftForDate, with fallback for arbitrary custom cycles.
     */
    fun calculateShiftForDate(pattern: ShiftPattern, targetDate: JalaliDate): ShiftType {
        val (mainType, group) = detectMainShiftType(pattern)
        val name = pattern.companyName.lowercase() + " " + pattern.shiftName.lowercase()
        val isStandard = name.contains("سه نوبتی") || name.contains("نامنظم") ||
                name.contains("جنرال") || name.contains("روزکار دائم") ||
                name.contains("۲-۲-۲-۲") || name.contains("2-2-2-2") ||
                name.contains("۱۲-۲۴-۴۸") || name.contains("12-24-48") ||
                pattern.cycle == ShiftSchedule.SCHEDULE_GROUP_A ||
                pattern.cycle == ShiftSchedule.SCHEDULE_GROUP_B ||
                pattern.cycle == ShiftSchedule.SCHEDULE_GROUP_C ||
                pattern.cycle == ShiftSchedule.SCHEDULE_GROUP_D ||
                pattern.cycle == ShiftSchedule.SCHEDULE_2_2_2_2 ||
                pattern.cycle == ShiftSchedule.SCHEDULE_12_24_48 ||
                pattern.cycle.size <= 1

        if (!isStandard && pattern.cycle.isNotEmpty()) {
            val offset = targetDate.toJdn() - pattern.startDate.toJdn()
            val cycleLength = pattern.cycle.size
            val index = ((((offset % cycleLength) + cycleLength) % cycleLength)).toInt()
            return pattern.cycle[index]
        }

        return getShiftForDate(targetDate, mainType, group)
    }

    /**
     * Gets the full day shift status including holiday status from single source of truth.
     */
    fun getDayStatus(date: JalaliDate, shiftType: MainShiftType, shiftGroup: ShiftGroup = ShiftGroup.A): DayShiftStatus {
        return ShiftSchedule.getDayStatus(date, shiftType, shiftGroup)
    }

    /**
     * Gets the full day shift status from a ShiftPattern.
     */
    fun getDayStatus(pattern: ShiftPattern, date: JalaliDate): DayShiftStatus {
        val (mainType, group) = detectMainShiftType(pattern)
        return ShiftSchedule.getDayStatus(date, mainType, group)
    }

    /**
     * Computes shift statuses for an entire Jalali month.
     */
    fun getDaysForMonth(pattern: ShiftPattern, year: Int, month: Int): List<DayShiftStatus> {
        val daysCount = JalaliDate.daysInMonth(year, month)
        val list = ArrayList<DayShiftStatus>(daysCount)
        val (mainType, group) = detectMainShiftType(pattern)
        for (day in 1..daysCount) {
            val date = JalaliDate(year, month, day)
            list.add(ShiftSchedule.getDayStatus(date, mainType, group))
        }
        return list
    }

    /**
     * Calculates summary over a date range [startDate, endDate] inclusive.
     */
    fun calculateRange(pattern: ShiftPattern, startDate: JalaliDate, endDate: JalaliDate): ShiftCalculationResult {
        val (mainType, group) = detectMainShiftType(pattern)
        return ShiftSchedule.calculateRange(startDate, endDate, mainType, group)
    }

    /**
     * Calculates shifts for all 4 groups (A, B, C, D) for a given date.
     */
    fun getFourShiftsForDate(
        targetDate: JalaliDate,
        activePattern: ShiftPattern?,
        allPatterns: List<ShiftPattern> = emptyList()
    ): Map<String, ShiftType> {
        val (mainType, _) = detectMainShiftType(activePattern)
        return ShiftSchedule.getFourShiftsForDate(targetDate, mainType)
    }
}
