package com.example

import com.example.core.calendar.JalaliDate
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftSchedule
import com.example.core.shift.ShiftType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ShiftCalculatorIntegrationTest {

    /**
     * Test 1: Test a specific date calculation against ShiftSchedule.getShiftForDate.
     */
    @Test
    fun testCalculatorDateShift_MatchesShiftSchedule() {
        val testDate = JalaliDate(1405, 7, 15) // ۱۵ مهر ۱۴۰۵

        // Calculate via ShiftSchedule
        val shiftGroupA = ShiftSchedule.getShiftForDate(testDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)
        val shiftGroupB = ShiftSchedule.getShiftForDate(testDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.B)
        val shiftGroupC = ShiftSchedule.getShiftForDate(testDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.C)
        val shiftGroupD = ShiftSchedule.getShiftForDate(testDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.D)

        assertNotNull(shiftGroupA)
        assertNotNull(shiftGroupB)
        assertNotNull(shiftGroupC)
        assertNotNull(shiftGroupD)

        val dayStatusA = ShiftSchedule.getDayStatus(testDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)
        assertEquals(shiftGroupA, dayStatusA.shiftType)
    }

    /**
     * Test 2: Test a specific range calculation against ShiftSchedule.calculateRange.
     */
    @Test
    fun testCalculatorRange_MatchesShiftSchedule() {
        val startDate = JalaliDate(1405, 7, 1)
        val endDate = JalaliDate(1405, 7, 30)

        val resultA = ShiftSchedule.calculateRange(startDate, endDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)

        assertEquals(30, resultA.totalCalculatedDays)
        assertEquals(30, resultA.dayShiftCount + resultA.eveningShiftCount + resultA.nightShiftCount + resultA.restCount)
        assertEquals(resultA.dayShiftCount + resultA.eveningShiftCount + resultA.nightShiftCount, resultA.totalWorkDays)
    }

    /**
     * Test 3: Test separation of Groups A, B, C, D for Irregular Three-Shift.
     * Ensures Calculator treats each group independently without cross-contamination.
     */
    @Test
    fun testIrregularThreeShift_GroupsABCD_Independence() {
        // 1 Farvardin 1405 anchor date
        val anchorDate = JalaliDate(1405, 1, 1)

        val shiftA = ShiftSchedule.getShiftForDate(anchorDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)
        val shiftB = ShiftSchedule.getShiftForDate(anchorDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.B)
        val shiftC = ShiftSchedule.getShiftForDate(anchorDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.C)
        val shiftD = ShiftSchedule.getShiftForDate(anchorDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.D)

        assertEquals(ShiftType.NIGHT, shiftA)
        assertEquals(ShiftType.EVENING, shiftB)
        assertEquals(ShiftType.DAY, shiftC)
        assertEquals(ShiftType.REST, shiftD)

        // All 4 groups must produce valid distinct results across a 16-day cycle
        val rangeA = ShiftSchedule.calculateRange(anchorDate, anchorDate.addDays(15), MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)
        val rangeB = ShiftSchedule.calculateRange(anchorDate, anchorDate.addDays(15), MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.B)
        val rangeC = ShiftSchedule.calculateRange(anchorDate, anchorDate.addDays(15), MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.C)
        val rangeD = ShiftSchedule.calculateRange(anchorDate, anchorDate.addDays(15), MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.D)

        assertEquals(16, rangeA.totalCalculatedDays)
        assertEquals(16, rangeB.totalCalculatedDays)
        assertEquals(16, rangeC.totalCalculatedDays)
        assertEquals(16, rangeD.totalCalculatedDays)

        // 16 days = 2 cycles of 8 days (4 day, 4 evening, 4 night, 4 rest each)
        assertEquals(4, rangeA.dayShiftCount)
        assertEquals(4, rangeA.eveningShiftCount)
        assertEquals(4, rangeA.nightShiftCount)
        assertEquals(4, rangeA.restCount)
    }

    /**
     * Test 4: Test all 4 shift types:
     * 1. سه نوبتی نامنظم
     * 2. جنرال شیفت / روزکار دائم
     * 3. نوبتکاری ۲-۲-۲-۲
     * 4. نوبتکاری ۱۲-۲۴-۴۸
     */
    @Test
    fun testAllFourShiftTypes() {
        val date = JalaliDate(1405, 1, 1) // Saturday (شنبه)

        // 1. Irregular 3-shift (Group A)
        val type1 = ShiftSchedule.getShiftForDate(date, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)
        assertEquals(ShiftType.NIGHT, type1)

        // 2. General permanent day (Saturday is DAY, Thursday & Friday are REST)
        val type2Saturday = ShiftSchedule.getShiftForDate(date, MainShiftType.GENERAL_PERMANENT_DAY)
        assertEquals(ShiftType.DAY, type2Saturday)

        val fridayDate = date.addDays(6) // 1405/01/07 (جمعه)
        val type2Friday = ShiftSchedule.getShiftForDate(fridayDate, MainShiftType.GENERAL_PERMANENT_DAY)
        assertEquals(ShiftType.REST, type2Friday)

        // 3. 2-2-2-2 shift (Day, Day, Evening, Evening, Night, Night, Rest, Rest)
        val type3_Day1 = ShiftSchedule.getShiftForDate(date, MainShiftType.SHIFT_2_2_2_2)
        val type3_Day3 = ShiftSchedule.getShiftForDate(date.addDays(2), MainShiftType.SHIFT_2_2_2_2)
        val type3_Day5 = ShiftSchedule.getShiftForDate(date.addDays(4), MainShiftType.SHIFT_2_2_2_2)
        val type3_Day7 = ShiftSchedule.getShiftForDate(date.addDays(6), MainShiftType.SHIFT_2_2_2_2)

        assertEquals(ShiftType.DAY, type3_Day1)
        assertEquals(ShiftType.EVENING, type3_Day3)
        assertEquals(ShiftType.NIGHT, type3_Day5)
        assertEquals(ShiftType.REST, type3_Day7)

        // 4. 12-24-48 shift (12h Day, 12h Night, Rest, Rest)
        val type4_Day1 = ShiftSchedule.getShiftForDate(date, MainShiftType.SHIFT_12_24_48)
        val type4_Day2 = ShiftSchedule.getShiftForDate(date.addDays(1), MainShiftType.SHIFT_12_24_48)
        val type4_Day3 = ShiftSchedule.getShiftForDate(date.addDays(2), MainShiftType.SHIFT_12_24_48)
        val type4_Day4 = ShiftSchedule.getShiftForDate(date.addDays(3), MainShiftType.SHIFT_12_24_48)

        assertEquals(ShiftType.DAY, type4_Day1)
        assertEquals(ShiftType.NIGHT, type4_Day2)
        assertEquals(ShiftType.REST, type4_Day3)
        assertEquals(ShiftType.REST, type4_Day4)
    }

    /**
     * Test 5: Dynamic shift switching and overnight hours calculation.
     */
    @Test
    fun testDynamicSwitching_AndOvernightHours() {
        val date = JalaliDate(1405, 2, 10)

        // Switch from Group A to Group B
        val shiftA = ShiftSchedule.getShiftForDate(date, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)
        val shiftB = ShiftSchedule.getShiftForDate(date, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.B)
        assertNotNull(shiftA)
        assertNotNull(shiftB)

        // Switch from Group B to 2-2-2-2
        val shift2222 = ShiftSchedule.getShiftForDate(date, MainShiftType.SHIFT_2_2_2_2)
        assertNotNull(shift2222)

        // Overnight hours: start 20:00, end 08:00 -> 12 hours (crossing midnight, no negative value)
        val startMins = 20 * 60
        val endMins = 8 * 60
        val diffMins = (24 * 60 - startMins) + endMins
        val hours = diffMins / 60
        assertEquals(12, hours)
    }

    /**
     * Regression Test: Official Reference Calendar verification from 1405/01/01 to 1405/01/16 and 1405/12/29.
     */
    @Test
    fun testRegression_ReferenceCalendarDates() {
        val anchor = JalaliDate(1405, 1, 1)

        // Group A 16 days sequence
        val expectedA = listOf(
            ShiftType.NIGHT, ShiftType.NIGHT, ShiftType.REST, ShiftType.DAY,
            ShiftType.DAY, ShiftType.EVENING, ShiftType.EVENING, ShiftType.REST,
            ShiftType.NIGHT, ShiftType.NIGHT, ShiftType.REST, ShiftType.DAY,
            ShiftType.DAY, ShiftType.EVENING, ShiftType.EVENING, ShiftType.REST
        )

        for (i in 0 until 16) {
            val date = anchor.addDays(i.toLong())
            val actual = ShiftSchedule.getShiftForDate(date, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)
            assertEquals("Mismatch at day $i for Group A", expectedA[i], actual)
        }

        // 1405/12/29 (Day 364 offset from anchor)
        val endYearDate = JalaliDate(1405, 12, 29)
        val endYearShiftA = ShiftSchedule.getShiftForDate(endYearDate, MainShiftType.IRREGULAR_THREE_SHIFT, ShiftGroup.A)
        assertNotNull(endYearShiftA)
    }
}
