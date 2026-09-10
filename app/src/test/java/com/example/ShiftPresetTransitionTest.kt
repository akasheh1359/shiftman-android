package com.example

import com.example.core.calendar.JalaliDate
import com.example.core.shift.GenericPresetType
import com.example.core.shift.GenericShiftPresetsFactory
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShiftPresetTransitionTest {

    @Test
    fun testGeneralDayShiftIsPermanentDay() {
        val patterns = GenericShiftPresetsFactory.generateGeneralDayPatterns()
        assertEquals(1, patterns.size)
        val pattern = patterns.first()
        assertTrue(pattern.isActive)

        // In General Day mode: Saturday to Wednesday are DAY, Thursday & Friday are REST
        val start = JalaliDate(1405, 6, 1)
        for (i in 0..30) {
            val date = start.addDays(i.toLong())
            val shift = ShiftCalculationEngine.calculateShiftForDate(pattern, date)
            val expected = if (date.dayOfWeek == 5 || date.dayOfWeek == 6) ShiftType.REST else ShiftType.DAY
            assertEquals("Day $date should match General Day contract", expected, shift)
        }
    }

    @Test
    fun testRotation22121CycleAndGroups() {
        val patterns = GenericShiftPresetsFactory.generateIrregularThreeShiftPatterns("B")
        assertEquals(4, patterns.size)
        val groupB = patterns.find { it.groupCode == "B" }
        assertNotNull(groupB)
        assertTrue(groupB!!.isActive)

        val groupA = patterns.find { it.groupCode == "A" }
        assertNotNull(groupA)
        assertEquals(false, groupA!!.isActive)

        // Group A cycle check based on 1405 reference schedule
        val baseStart = groupA.startDate
        val expected = com.example.core.shift.ShiftSchedule.SCHEDULE_GROUP_A
        for (i in expected.indices) {
            val date = baseStart.addDays(i.toLong())
            assertEquals(expected[i], ShiftCalculationEngine.calculateShiftForDate(groupA, date))
        }
    }

    @Test
    fun testRotation122448CycleAndGroups() {
        val patterns = GenericShiftPresetsFactory.generate122448Patterns()
        assertEquals(1, patterns.size)
        val pattern = patterns.first()
        assertTrue(pattern.isActive)

        // 1 Day, 1 Night, 2 Rest
        val expected = listOf(ShiftType.DAY, ShiftType.NIGHT, ShiftType.REST, ShiftType.REST)
        val baseStart = pattern.startDate
        for (i in expected.indices) {
            val date = baseStart.addDays(i.toLong())
            assertEquals(expected[i], ShiftCalculationEngine.calculateShiftForDate(pattern, date))
        }
    }

    @Test
    fun testPresetTransitionTransitions() {
        // 1. General Day
        val generalPatterns = GenericShiftPresetsFactory.generatePatternsForPreset(GenericPresetType.GENERAL_DAY_SHIFT)
        assertEquals(1, generalPatterns.size)
        assertEquals(ShiftType.DAY, ShiftCalculationEngine.calculateShiftForDate(generalPatterns[0], JalaliDate(1405, 6, 15)))

        // 2. Change to 2-2-1-2-1 Group A
        val rot22121 = GenericShiftPresetsFactory.generatePatternsForPreset(GenericPresetType.ROTATION_2_2_1_2_1, "A")
        assertEquals(4, rot22121.size)
        val activeA = rot22121.first { it.isActive }
        assertEquals("A", activeA.groupCode)

        // 3. Change to 12-24-48
        val rot12 = GenericShiftPresetsFactory.generatePatternsForPreset(GenericPresetType.ROTATION_12_24_48)
        assertEquals(1, rot12.size)
        assertTrue(rot12.first().isActive)

        // 4. Return to General Day
        val generalReturned = GenericShiftPresetsFactory.generatePatternsForPreset(GenericPresetType.GENERAL_DAY_SHIFT)
        assertEquals(1, generalReturned.size)
        for (i in 0..15) {
            val date = JalaliDate(1405, 7, 1).addDays(i.toLong())
            val expected = if (date.dayOfWeek == 5 || date.dayOfWeek == 6) ShiftType.REST else ShiftType.DAY
            assertEquals(
                expected,
                ShiftCalculationEngine.calculateShiftForDate(generalReturned[0], date)
            )
        }
    }
}
