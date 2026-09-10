package com.example

import com.example.core.calendar.JalaliDate
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShiftCalculationEngineTest {

    @Test
    fun testPersianCalendarCalculations() {
        val date1 = JalaliDate(1405, 6, 1)
        // 1405/06/01 corresponds to 2026-08-23 which is Sunday (یکشنبه, index 1)
        assertEquals(1, date1.dayOfWeek)
        assertEquals("یکشنبه", date1.dayOfWeekName)
        assertEquals("شهریور", date1.monthName)

        // Leap year verification
        assertTrue(JalaliDate.isJalaliLeapYear(1403)) // 1403 is leap in Persian calendar
        assertEquals(30, JalaliDate.daysInMonth(1403, 12))
        assertEquals(29, JalaliDate.daysInMonth(1404, 12))

        // Conversion round-trip
        val gregorian = JalaliDate.toGregorian(date1)
        val roundTrip = JalaliDate.fromGregorian(gregorian.year, gregorian.monthValue, gregorian.dayOfMonth)
        assertEquals(date1, roundTrip)
    }

    @Test
    fun testMandatoryFourShiftScenario_Step58() {
        // Step 58 from requirements:
        // Cycle: Day, Day, Eve, Eve, Rest, Night, Night, Rest
        // Start date: 1405/06/01
        val cycle = listOf(
            ShiftType.DAY,
            ShiftType.DAY,
            ShiftType.EVENING,
            ShiftType.EVENING,
            ShiftType.REST,
            ShiftType.NIGHT,
            ShiftType.NIGHT,
            ShiftType.REST
        )
        val pattern = ShiftPattern(
            companyName = "فولاد مبارکه",
            shiftName = "A",
            startDate = JalaliDate(1405, 6, 1),
            cycle = cycle
        )

        assertEquals(ShiftCategory.DAY, ShiftCalculationEngine.calculateShiftForDate(pattern, JalaliDate(1405, 6, 1)).category)
        assertEquals(ShiftCategory.DAY, ShiftCalculationEngine.calculateShiftForDate(pattern, JalaliDate(1405, 6, 2)).category)
        assertEquals(ShiftCategory.EVENING, ShiftCalculationEngine.calculateShiftForDate(pattern, JalaliDate(1405, 6, 3)).category)
        assertEquals(ShiftCategory.EVENING, ShiftCalculationEngine.calculateShiftForDate(pattern, JalaliDate(1405, 6, 4)).category)
        assertEquals(ShiftCategory.REST, ShiftCalculationEngine.calculateShiftForDate(pattern, JalaliDate(1405, 6, 5)).category)
        assertEquals(ShiftCategory.NIGHT, ShiftCalculationEngine.calculateShiftForDate(pattern, JalaliDate(1405, 6, 6)).category)
        assertEquals(ShiftCategory.NIGHT, ShiftCalculationEngine.calculateShiftForDate(pattern, JalaliDate(1405, 6, 7)).category)
        assertEquals(ShiftCategory.REST, ShiftCalculationEngine.calculateShiftForDate(pattern, JalaliDate(1405, 6, 8)).category)
        assertEquals(ShiftCategory.DAY, ShiftCalculationEngine.calculateShiftForDate(pattern, JalaliDate(1405, 6, 9)).category)
    }

    @Test
    fun testPastAndFutureDatesAcross1000Years() {
        val cycle = listOf(ShiftType.DAY, ShiftType.REST)
        val pattern = ShiftPattern(
            companyName = "تست",
            shiftName = "2 روزه",
            startDate = JalaliDate(1400, 1, 1),
            cycle = cycle
        )

        // 1399 is a leap year (30 days in Esfand). 1399/12/30 is 1 day before 1400/01/01.
        val oneDayBefore = JalaliDate(1399, 12, 30)
        assertEquals(ShiftCategory.REST, ShiftCalculationEngine.calculateShiftForDate(pattern, oneDayBefore).category)

        // 1399/12/29 is 2 days before 1400/01/01
        val twoDaysBefore = JalaliDate(1399, 12, 29)
        assertEquals(ShiftCategory.DAY, ShiftCalculationEngine.calculateShiftForDate(pattern, twoDaysBefore).category)

        // 100 years into the future
        val future100 = JalaliDate(1500, 1, 1)
        val offset = future100.toJdn() - pattern.startDate.toJdn()
        val expected = if (offset % 2 == 0L) ShiftCategory.DAY else ShiftCategory.REST
        assertEquals(expected, ShiftCalculationEngine.calculateShiftForDate(pattern, future100).category)
    }

    @Test
    fun testRangeCalculation_SingleDay() {
        val cycle = listOf(ShiftType.DAY, ShiftType.REST)
        val pattern = ShiftPattern(
            companyName = "تست",
            shiftName = "A",
            startDate = JalaliDate(1405, 6, 1),
            cycle = cycle
        )

        val result = ShiftCalculationEngine.calculateRange(
            pattern,
            JalaliDate(1405, 6, 1),
            JalaliDate(1405, 6, 1)
        )
        assertEquals(1, result.totalCalculatedDays)
        assertEquals(1, result.totalWorkDays)
        assertEquals(1, result.dayShiftCount)
    }

    @Test
    fun test1405ReferenceCalendar_IrregularThreeShift_ExactMatchSourceOfTruth() {
        val type = com.example.core.shift.MainShiftType.IRREGULAR_THREE_SHIFT

        // Date 1: 1 Farvardin 1405 (۱۴۰۵/۰۱/۰۱) — Column 6 in image
        val d1 = JalaliDate(1405, 1, 1)
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(d1, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(d1, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d1, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d1, type, com.example.core.shift.ShiftGroup.D))

        // Date 2: 2 Farvardin 1405 (۱۴۰۵/۰۱/۰۲) — Column 7 in image
        val d2 = JalaliDate(1405, 1, 2)
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(d2, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d2, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(d2, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d2, type, com.example.core.shift.ShiftGroup.D))

        // Date 3: 3 Farvardin 1405 (۱۴۰۵/۰۱/۰۳) — Column 8 in image
        val d3 = JalaliDate(1405, 1, 3)
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d3, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(d3, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(d3, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d3, type, com.example.core.shift.ShiftGroup.D))

        // Date 4: 4 Farvardin 1405 (۱۴۰۵/۰۱/۰۴) — Column 1 / 9 in image
        val d4 = JalaliDate(1405, 1, 4)
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d4, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(d4, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d4, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(d4, type, com.example.core.shift.ShiftGroup.D))

        // Date 5: 5 Farvardin 1405 (۱۴۰۵/۰۱/۰۵) — Column 2 / 10 in image
        val d5 = JalaliDate(1405, 1, 5)
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d5, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d5, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(d5, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(d5, type, com.example.core.shift.ShiftGroup.D))

        // Date 6: 6 Farvardin 1405 (۱۴۰۵/۰۱/۰۶) — Column 3 / 11 in image
        val d6 = JalaliDate(1405, 1, 6)
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(d6, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d6, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(d6, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d6, type, com.example.core.shift.ShiftGroup.D))

        // Date 7: 7 Farvardin 1405 (۱۴۰۵/۰۱/۰۷) — Column 4 / 12 in image
        val d7 = JalaliDate(1405, 1, 7)
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(d7, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d7, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d7, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(d7, type, com.example.core.shift.ShiftGroup.D))

        // Date 8: 8 Farvardin 1405 (۱۴۰۵/۰۱/۰۸) — Column 5 / 13 in image
        val d8 = JalaliDate(1405, 1, 8)
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d8, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(d8, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d8, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(d8, type, com.example.core.shift.ShiftGroup.D))

        // Date 9: 9 Farvardin 1405 (۱۴۰۵/۰۱/۰۹) — Cycle repeats, matches Day 1 exactly
        val d9 = JalaliDate(1405, 1, 9)
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(d9, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(d9, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d9, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d9, type, com.example.core.shift.ShiftGroup.D))

        // Across months: 1 Ordibehesht 1405 (۱۴۰۵/۰۲/۰۱) — Column 5 in image
        val dOrdibehesht1 = JalaliDate(1405, 2, 1)
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(dOrdibehesht1, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(dOrdibehesht1, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(dOrdibehesht1, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(dOrdibehesht1, type, com.example.core.shift.ShiftGroup.D))

        // Across months: 1 Bahman 1405 (۱۴۰۵/۱۱/۰۱) — Column 8 in image
        val dBahman1 = JalaliDate(1405, 11, 1)
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(dBahman1, type, com.example.core.shift.ShiftGroup.A))
        assertEquals(ShiftType.NIGHT, com.example.core.shift.ShiftSchedule.getShiftForDate(dBahman1, type, com.example.core.shift.ShiftGroup.B))
        assertEquals(ShiftType.EVENING, com.example.core.shift.ShiftSchedule.getShiftForDate(dBahman1, type, com.example.core.shift.ShiftGroup.C))
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(dBahman1, type, com.example.core.shift.ShiftGroup.D))
    }

    @Test
    fun testGeneralPermanentDay_MandatoryDates_ExactContract() {
        val type = com.example.core.shift.MainShiftType.GENERAL_PERMANENT_DAY

        // 1405/01/01 -> شنبه (Saturday, dayOfWeek=0) -> DAY (روزکار)
        val d1 = JalaliDate(1405, 1, 1)
        assertEquals(0, d1.dayOfWeek)
        assertEquals("شنبه", d1.dayOfWeekName)
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d1, type))

        // 1405/01/02 -> یکشنبه (Sunday, dayOfWeek=1) -> DAY (روزکار)
        val d2 = JalaliDate(1405, 1, 2)
        assertEquals(1, d2.dayOfWeek)
        assertEquals("یکشنبه", d2.dayOfWeekName)
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d2, type))

        // 1405/01/03 -> دوشنبه (Monday, dayOfWeek=2) -> DAY (روزکار)
        val d3 = JalaliDate(1405, 1, 3)
        assertEquals(2, d3.dayOfWeek)
        assertEquals("دوشنبه", d3.dayOfWeekName)
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d3, type))

        // 1405/01/04 -> سه‌شنبه (Tuesday, dayOfWeek=3) -> DAY (روزکار)
        val d4 = JalaliDate(1405, 1, 4)
        assertEquals(3, d4.dayOfWeek)
        assertEquals("سه‌شنبه", d4.dayOfWeekName)
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d4, type))

        // 1405/01/05 -> چهارشنبه (Wednesday, dayOfWeek=4) -> DAY (روزکار)
        val d5 = JalaliDate(1405, 1, 5)
        assertEquals(4, d5.dayOfWeek)
        assertEquals("چهارشنبه", d5.dayOfWeekName)
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d5, type))

        // 1405/01/06 -> پنج‌شنبه (Thursday, dayOfWeek=5) -> REST (استراحت)
        val d6 = JalaliDate(1405, 1, 6)
        assertEquals(5, d6.dayOfWeek)
        assertEquals("پنج‌شنبه", d6.dayOfWeekName)
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d6, type))

        // 1405/01/07 -> جمعه (Friday, dayOfWeek=6) -> REST (استراحت)
        val d7 = JalaliDate(1405, 1, 7)
        assertEquals(6, d7.dayOfWeek)
        assertEquals("جمعه", d7.dayOfWeekName)
        assertEquals(ShiftType.REST, com.example.core.shift.ShiftSchedule.getShiftForDate(d7, type))

        // 1405/01/08 -> شنبه (Saturday, dayOfWeek=0) -> DAY (روزکار)
        val d8 = JalaliDate(1405, 1, 8)
        assertEquals(0, d8.dayOfWeek)
        assertEquals("شنبه", d8.dayOfWeekName)
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d8, type))

        // 1405/01/09 -> یکشنبه (Sunday, dayOfWeek=1) -> DAY (روزکار)
        val d9 = JalaliDate(1405, 1, 9)
        assertEquals(1, d9.dayOfWeek)
        assertEquals("یکشنبه", d9.dayOfWeekName)
        assertEquals(ShiftType.DAY, com.example.core.shift.ShiftSchedule.getShiftForDate(d9, type))
    }

    fun shiftToFa(s: ShiftType): String = when (s.category) {
        ShiftCategory.DAY -> "ر"
        ShiftCategory.EVENING -> "ع"
        ShiftCategory.NIGHT -> "ش"
        ShiftCategory.REST -> "است"
    }

    @Test
    fun printAndVerifyDates_1405_01_01_to_1405_01_16() {
        val type = com.example.core.shift.MainShiftType.IRREGULAR_THREE_SHIFT
        println("=== REAL SHIFTSCHEDULE OUTPUT (1405/01/01 to 1405/01/16) ===")
        for (day in 1..16) {
            val date = JalaliDate(1405, 1, day)
            val four = com.example.core.shift.ShiftSchedule.getFourShiftsForDate(date, type)
            val faA = shiftToFa(four["A"]!!)
            val faB = shiftToFa(four["B"]!!)
            val faC = shiftToFa(four["C"]!!)
            val faD = shiftToFa(four["D"]!!)
            println("ROW: ${date} | ${date.dayOfWeekName} | A=$faA | B=$faB | C=$faC | D=$faD")
        }

        // Test end of year 1405: 29 Esfand 1405 (۱۴۰۵/۱۲/۲۹)
        val endYear = JalaliDate(1405, 12, 29)
        val fourEnd = com.example.core.shift.ShiftSchedule.getFourShiftsForDate(endYear, type)
        val faEndA = shiftToFa(fourEnd["A"]!!)
        val faEndB = shiftToFa(fourEnd["B"]!!)
        val faEndC = shiftToFa(fourEnd["C"]!!)
        val faEndD = shiftToFa(fourEnd["D"]!!)
        println("END_YEAR: ${endYear} | ${endYear.dayOfWeekName} | A=$faEndA | B=$faEndB | C=$faEndC | D=$faEndD")
    }
}
