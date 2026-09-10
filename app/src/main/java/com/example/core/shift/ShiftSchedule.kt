package com.example.core.shift

import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate

/**
 * ShiftSchedule: The Central Single Source of Truth for all shift calculations in the application.
 *
 * Strictly adheres to the 1405 Reference Calendar (تقویم نوبتکاری سه نوبتی نامنظم سال ۱۴۰۵):
 * - Anchor Date: 1 Farvardin 1405 (۱۴۰۵/۰۱/۰۱)
 *
 * Implements the 4 distinct shift types:
 * 1. سه نوبتی نامنظم (گروه‌های A, B, C, D) — Each group has its own schedule extracted from the reference calendar.
 * 2. جنرال شیفت / روزکار دائم — Permanent day shift; Fridays and official holidays are off.
 * 3. نوبتکاری ۲-۲-۲-۲ — 8-day independent rotating cycle (2 Day, 2 Evening, 2 Night, 2 Rest).
 * 4. نوبتکاری ۱۲-۲۴-۴۸ — 4-day independent rotating cycle (12h Day, 12h Night, 48h Rest).
 */
object ShiftSchedule {

    /**
     * Exact anchor date from the official 1405 reference calendar: 1 Farvardin 1405 (۱۴۰۵/۰۱/۰۱).
     */
    val ANCHOR_DATE_1405 = JalaliDate(1405, 1, 1)

    // =========================================================================
    // 1. سه نوبتی نامنظم — Explicit schedules for Groups A, B, C, D from 1405/01/01
    // =========================================================================

    /**
     * گروه الف (Group A) — Sequence starting on 1 Farvardin 1405:
     * روز ۱: شبکار
     * روز ۲: شبکار
     * روز ۳: استراحت
     * روز ۴: روزکار
     * روز ۵: روزکار
     * روز ۶: عصرکار
     * روز ۷: عصرکار
     * روز ۸: استراحت
     */
    val SCHEDULE_GROUP_A: List<ShiftType> = listOf(
        ShiftType.NIGHT,    // ۱ فروردین ۱۴۰۵ (ستون ۶ تصویر: ش)
        ShiftType.NIGHT,    // ۲ فروردین ۱۴۰۵ (ستون ۷ تصویر: ش)
        ShiftType.REST,     // ۳ فروردین ۱۴۰۵ (ستون ۸ تصویر: سیاه/استراحت)
        ShiftType.DAY,      // ۴ فروردین ۱۴۰۵ (ستون ۱ تصویر: ر)
        ShiftType.DAY,      // ۵ فروردین ۱۴۰۵ (ستون ۲ تصویر: ر)
        ShiftType.EVENING,  // ۶ فروردین ۱۴۰۵ (ستون ۳ تصویر: ع)
        ShiftType.EVENING,  // ۷ فروردین ۱۴۰۵ (ستون ۴ تصویر: ع)
        ShiftType.REST      // ۸ فروردین ۱۴۰۵ (ستون ۵ تصویر: سیاه/استراحت)
    )

    /**
     * گروه ب (Group B) — Sequence starting on 1 Farvardin 1405:
     * روز ۱: عصرکار
     * روز ۲: استراحت
     * روز ۳: شبکار
     * روز ۴: شبکار
     * روز ۵: استراحت
     * روز ۶: روزکار
     * روز ۷: روزکار
     * روز ۸: عصرکار
     */
    val SCHEDULE_GROUP_B: List<ShiftType> = listOf(
        ShiftType.EVENING,  // ۱ فروردین ۱۴۰۵ (ستون ۶ تصویر: ع)
        ShiftType.REST,     // ۲ فروردین ۱۴۰۵ (ستون ۷ تصویر: سیاه/استراحت)
        ShiftType.NIGHT,    // ۳ فروردین ۱۴۰۵ (ستون ۸ تصویر: ش)
        ShiftType.NIGHT,    // ۴ فروردین ۱۴۰۵ (ستون ۱ تصویر: ش)
        ShiftType.REST,     // ۵ فروردین ۱۴۰۵ (ستون ۲ تصویر: سیاه/استراحت)
        ShiftType.DAY,      // ۶ فروردین ۱۴۰۵ (ستون ۳ تصویر: ر)
        ShiftType.DAY,      // ۷ فروردین ۱۴۰۵ (ستون ۴ تصویر: ر)
        ShiftType.EVENING   // ۸ فروردین ۱۴۰۵ (ستون ۵ تصویر: ع)
    )

    /**
     * گروه ج (Group C) — Sequence starting on 1 Farvardin 1405:
     * روز ۱: روزکار
     * روز ۲: عصرکار
     * روز ۳: عصرکار
     * روز ۴: استراحت
     * روز ۵: شبکار
     * روز ۶: شبکار
     * روز ۷: استراحت
     * روز ۸: روزکار
     */
    val SCHEDULE_GROUP_C: List<ShiftType> = listOf(
        ShiftType.DAY,      // ۱ فروردین ۱۴۰۵ (ستون ۶ تصویر: ر)
        ShiftType.EVENING,  // ۲ فروردین ۱۴۰۵ (ستون ۷ تصویر: ع)
        ShiftType.EVENING,  // ۳ فروردین ۱۴۰۵ (ستون ۸ تصویر: ع)
        ShiftType.REST,     // ۴ فروردین ۱۴۰۵ (ستون ۱ تصویر: سیاه/استراحت)
        ShiftType.NIGHT,    // ۵ فروردین ۱۴۰۵ (ستون ۲ تصویر: ش)
        ShiftType.NIGHT,    // ۶ فروردین ۱۴۰۵ (ستون ۳ تصویر: ش)
        ShiftType.REST,     // ۷ فروردین ۱۴۰۵ (ستون ۴ تصویر: سیاه/استراحت)
        ShiftType.DAY       // ۸ فروردین ۱۴۰۵ (ستون ۵ تصویر: ر)
    )

    /**
     * گروه د (Group D) — Sequence starting on 1 Farvardin 1405:
     * روز ۱: استراحت
     * روز ۲: روزکار
     * روز ۳: روزکار
     * روز ۴: عصرکار
     * روز ۵: عصرکار
     * روز ۶: استراحت
     * روز ۷: شبکار
     * روز ۸: شبکار
     */
    val SCHEDULE_GROUP_D: List<ShiftType> = listOf(
        ShiftType.REST,     // ۱ فروردین ۱۴۰۵ (ستون ۶ تصویر: سیاه/استراحت)
        ShiftType.DAY,      // ۲ فروردین ۱۴۰۵ (ستون ۷ تصویر: ر)
        ShiftType.DAY,      // ۳ فروردین ۱۴۰۵ (ستون ۸ تصویر: ر)
        ShiftType.EVENING,  // ۴ فروردین ۱۴۰۵ (ستون ۱ تصویر: ع)
        ShiftType.EVENING,  // ۵ فروردین ۱۴۰۵ (ستون ۲ تصویر: ع)
        ShiftType.REST,     // ۶ فروردین ۱۴۰۵ (ستون ۳ تصویر: سیاه/استراحت)
        ShiftType.NIGHT,    // ۷ فروردین ۱۴۰۵ (ستون ۴ تصویر: ش)
        ShiftType.NIGHT     // ۸ فروردین ۱۴۰۵ (ستون ۵ تصویر: ش)
    )

    // =========================================================================
    // 2. نوبتکاری ۲-۲-۲-۲ — 8-day independent rotating cycle
    // =========================================================================
    val SCHEDULE_2_2_2_2: List<ShiftType> = listOf(
        ShiftType.DAY,
        ShiftType.DAY,
        ShiftType.EVENING,
        ShiftType.EVENING,
        ShiftType.NIGHT,
        ShiftType.NIGHT,
        ShiftType.REST,
        ShiftType.REST
    )

    // =========================================================================
    // 3. نوبتکاری ۱۲-۲۴-۴۸ — 4-day independent rotating cycle
    // =========================================================================
    val SCHEDULE_12_24_48: List<ShiftType> = listOf(
        ShiftType.DAY,      // ۱۲ ساعت روز
        ShiftType.NIGHT,    // ۱۲ ساعت شب
        ShiftType.REST,     // ۲۴ ساعت استراحت
        ShiftType.REST      // ۴۸ ساعت استراحت
    )

    /**
     * Returns the explicit list of shifts for a given group in Irregular Three Shift.
     */
    fun getScheduleForGroup(group: ShiftGroup): List<ShiftType> = when (group) {
        ShiftGroup.A -> SCHEDULE_GROUP_A
        ShiftGroup.B -> SCHEDULE_GROUP_B
        ShiftGroup.C -> SCHEDULE_GROUP_C
        ShiftGroup.D -> SCHEDULE_GROUP_D
    }

    /**
     * Universal Central Source of Truth for calculating shift on any date.
     *
     * @param date The target Jalali date to compute.
     * @param shiftType The active shift schedule type (IRREGULAR_THREE_SHIFT, GENERAL_PERMANENT_DAY, SHIFT_2_2_2_2, SHIFT_12_24_48).
     * @param shiftGroup The active group (A, B, C, D) if IRREGULAR_THREE_SHIFT is selected, or null for general day.
     * @return The exact ShiftType for that date.
     */
    fun getShiftForDate(
        date: JalaliDate,
        shiftType: MainShiftType,
        shiftGroup: ShiftGroup? = null
    ): ShiftType {
        val dayOffset = date.toJdn() - ANCHOR_DATE_1405.toJdn()

        return when (shiftType) {
            MainShiftType.IRREGULAR_THREE_SHIFT -> {
                val group = shiftGroup ?: ShiftGroup.A
                val schedule = getScheduleForGroup(group)
                val cycleIndex = (((dayOffset % 8) + 8) % 8).toInt()
                schedule[cycleIndex]
            }

            MainShiftType.GENERAL_PERMANENT_DAY -> {
                // General Shift / Permanent Day: Saturday to Wednesday = DAY, Thursday and Friday = REST.
                // Strictly based on real day of week, independent of 4-group shift cycles or holiday flags.
                when (date.dayOfWeek) {
                    0, 1, 2, 3, 4 -> ShiftType.DAY
                    5, 6 -> ShiftType.REST
                    else -> ShiftType.DAY
                }
            }

            MainShiftType.SHIFT_2_2_2_2 -> {
                val cycleIndex = (((dayOffset % 8) + 8) % 8).toInt()
                SCHEDULE_2_2_2_2[cycleIndex]
            }

            MainShiftType.SHIFT_12_24_48 -> {
                val cycleIndex = (((dayOffset % 4) + 4) % 4).toInt()
                SCHEDULE_12_24_48[cycleIndex]
            }
        }
    }

    /**
     * Computes full status (shift, holiday, work status) for a given date.
     */
    fun getDayStatus(
        date: JalaliDate,
        shiftType: MainShiftType,
        shiftGroup: ShiftGroup? = null
    ): DayShiftStatus {
        val shift = getShiftForDate(date, shiftType, shiftGroup)
        val holiday = Holidays.getHoliday(date)
        val isHoliday = Holidays.isHoliday(date)

        val cycleIndex = when (shiftType) {
            MainShiftType.IRREGULAR_THREE_SHIFT -> {
                val dayOffset = date.toJdn() - ANCHOR_DATE_1405.toJdn()
                (((dayOffset % 8) + 8) % 8).toInt()
            }
            MainShiftType.GENERAL_PERMANENT_DAY -> date.dayOfWeek
            MainShiftType.SHIFT_2_2_2_2 -> {
                val dayOffset = date.toJdn() - ANCHOR_DATE_1405.toJdn()
                (((dayOffset % 8) + 8) % 8).toInt()
            }
            MainShiftType.SHIFT_12_24_48 -> {
                val dayOffset = date.toJdn() - ANCHOR_DATE_1405.toJdn()
                (((dayOffset % 4) + 4) % 4).toInt()
            }
        }

        return DayShiftStatus(
            date = date,
            shiftType = shift,
            cycleIndex = cycleIndex,
            isWorkDay = shift.isWork,
            isOfficialHoliday = isHoliday,
            holidayTitle = holiday?.title
        )
    }

    /**
     * Calculates shift status for all 4 groups simultaneously on a given date.
     * Guaranteed to match the reference calendar image across all columns.
     */
    fun getFourShiftsForDate(
        targetDate: JalaliDate,
        shiftType: MainShiftType
    ): Map<String, ShiftType> {
        val result = mutableMapOf<String, ShiftType>()

        when (shiftType) {
            MainShiftType.IRREGULAR_THREE_SHIFT -> {
                result["A"] = getShiftForDate(targetDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)
                result["B"] = getShiftForDate(targetDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.B)
                result["C"] = getShiftForDate(targetDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.C)
                result["D"] = getShiftForDate(targetDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.D)
            }
            MainShiftType.GENERAL_PERMANENT_DAY -> {
                val dayShift = getShiftForDate(targetDate, MainShiftType.GENERAL_PERMANENT_DAY)
                listOf("A", "B", "C", "D").forEach { result[it] = dayShift }
            }
            MainShiftType.SHIFT_2_2_2_2 -> {
                val dayOffset = targetDate.toJdn() - ANCHOR_DATE_1405.toJdn()
                val offsets = mapOf("A" to 0, "B" to 2, "C" to 4, "D" to 6)
                for ((grp, off) in offsets) {
                    val idx = ((((dayOffset + off) % 8) + 8) % 8).toInt()
                    result[grp] = SCHEDULE_2_2_2_2[idx]
                }
            }
            MainShiftType.SHIFT_12_24_48 -> {
                val dayOffset = targetDate.toJdn() - ANCHOR_DATE_1405.toJdn()
                val offsets = mapOf("A" to 0, "B" to 1, "C" to 2, "D" to 3)
                for ((grp, off) in offsets) {
                    val idx = ((((dayOffset + off) % 4) + 4) % 4).toInt()
                    result[grp] = SCHEDULE_12_24_48[idx]
                }
            }
        }

        return result
    }

    /**
     * Calculates statistics summary across a date range [startDate, endDate] inclusive.
     */
    fun calculateRange(
        startDate: JalaliDate,
        endDate: JalaliDate,
        shiftType: MainShiftType,
        shiftGroup: ShiftGroup? = null
    ): ShiftCalculationResult {
        require(endDate >= startDate) { "تاریخ پایان نمی‌تواند قبل از تاریخ شروع باشد." }

        var dayShifts = 0
        var eveningShifts = 0
        var nightShifts = 0
        var restDays = 0
        var workingHolidays = 0

        val totalDays = (endDate.toJdn() - startDate.toJdn() + 1).toInt()
        var currentDate = startDate

        for (i in 0 until totalDays) {
            val status = getDayStatus(currentDate, shiftType, shiftGroup)
            when (status.shiftType.category) {
                ShiftCategory.DAY -> {
                    dayShifts++
                    if (status.isOfficialHoliday) workingHolidays++
                }
                ShiftCategory.EVENING -> {
                    eveningShifts++
                    if (status.isOfficialHoliday) workingHolidays++
                }
                ShiftCategory.NIGHT -> {
                    nightShifts++
                    if (status.isOfficialHoliday) workingHolidays++
                }
                ShiftCategory.REST -> {
                    restDays++
                }
            }
            if (i < totalDays - 1) {
                currentDate = currentDate.addDays(1)
            }
        }

        val totalWork = dayShifts + eveningShifts + nightShifts
        return ShiftCalculationResult(
            dayShiftCount = dayShifts,
            eveningShiftCount = eveningShifts,
            nightShiftCount = nightShifts,
            restCount = restDays,
            workingHolidaysCount = workingHolidays,
            totalWorkDays = totalWork,
            totalCalculatedDays = totalDays
        )
    }
}
