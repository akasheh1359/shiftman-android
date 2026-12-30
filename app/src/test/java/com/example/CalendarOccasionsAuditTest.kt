package com.example

import com.example.core.calendar.CalendarEvents
import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.OfficialPersianCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class CalendarOccasionsAuditTest {

    @Test
    fun `1405 Dey 2 is Wednesday Father Day and official holiday and NOT Dey 3`() {
        val dey2 = JalaliDate(1405, 10, 2)
        val dey3 = JalaliDate(1405, 10, 3)

        assertEquals("چهارشنبه", dey2.dayOfWeekName)
        assertEquals(LocalDate.of(2026, 12, 23), JalaliDate.toGregorian(dey2))
        assertTrue("2 Dey 1405 must be an official holiday", Holidays.isHoliday(dey2))

        val hol2 = Holidays.getHoliday(dey2)
        assertNotNull(hol2)
        assertTrue("Holiday title should mention حضرت علی / پدر: ${hol2?.title}", hol2!!.title.contains("حضرت علی"))
        assertTrue("Holiday title should mention روز پدر: ${hol2.title}", hol2.title.contains("روز پدر"))

        val events2 = CalendarEvents.getEventsForDate(dey2)
        assertTrue("Events on 2 Dey 1405 must contain ولادت حضرت علی / روز پدر: $events2",
            events2.any { it.contains("ولادت حضرت علی") && it.contains("روز پدر") })

        val events3 = CalendarEvents.getEventsForDate(dey3)
        assertFalse("3 Dey 1405 must NOT contain ولادت حضرت علی or روز پدر: $events3",
            events3.any { it.contains("حضرت علی") || it.contains("روز پدر") })
        assertFalse("3 Dey 1405 must NOT be an official holiday", Holidays.isHoliday(dey3))
    }

    @Test
    fun `1405 Dey weekdays strictly increment modulo 7 with no gaps`() {
        var prevDow = JalaliDate(1405, 10, 1).dayOfWeek
        assertEquals(3, prevDow) // سه‌شنبه ۱ دی ۱۴۰۵ (0=شنبه، 1=یکشنبه، 2=دوشنبه، 3=سه‌شنبه)
        for (day in 2..30) {
            val d = JalaliDate(1405, 10, day)
            assertEquals("Weekday mismatch on $d", (prevDow + 1) % 7, d.dayOfWeek)
            prevDow = d.dayOfWeek
        }
    }

    @Test
    fun `key verified lunar and solar dates across 1402 to 1406 match official references`() {
        // 1405 start and end including double Eid al-Fitr and colliding Nowruz
        val nowruz1405 = JalaliDate(1405, 1, 1)
        assertTrue(Holidays.isHoliday(nowruz1405))
        val nowruzTitle = Holidays.getHoliday(nowruz1405)!!.title
        assertTrue("1 Farvardin 1405 should include نوروز: $nowruzTitle", nowruzTitle.contains("نوروز"))
        assertTrue("1 Farvardin 1405 should include عید سعید فطر: $nowruzTitle", nowruzTitle.contains("عید سعید فطر"))

        assertTrue(Holidays.isHoliday(JalaliDate(1405, 12, 19)))
        assertTrue(Holidays.getHoliday(JalaliDate(1405, 12, 19))!!.title.contains("عید سعید فطر"))
        assertTrue(Holidays.isHoliday(JalaliDate(1405, 12, 20)))
        assertTrue(Holidays.isHoliday(JalaliDate(1405, 12, 29)))
        assertTrue(Holidays.getHoliday(JalaliDate(1405, 12, 29))!!.title.contains("صنعت نفت"))

        // 1404 colliding Islamic Republic Day + Eid al-Fitr
        val far12_1404 = JalaliDate(1404, 1, 12)
        val hol1404 = Holidays.getHoliday(far12_1404)!!.title
        assertTrue("12 Farvardin 1404 should include جمهوری اسلامی: $hol1404", hol1404.contains("جمهوری اسلامی"))
        assertTrue("12 Farvardin 1404 should include عید سعید فطر: $hol1404", hol1404.contains("عید سعید فطر"))

        // 1403 leap year colliding Sizdah Bedar + Martyrdom of Imam Ali
        val far13_1403 = JalaliDate(1403, 1, 13)
        val hol1403 = Holidays.getHoliday(far13_1403)!!.title
        assertTrue("13 Farvardin 1403 should include روز طبیعت: $hol1403", hol1403.contains("طبیعت"))
        assertTrue("13 Farvardin 1403 should include شهادت حضرت علی: $hol1403", hol1403.contains("شهادت حضرت علی"))

        // 1402 Martyrdom of Imam Ali moved to true date 1402-01-23
        assertTrue(Holidays.getHoliday(JalaliDate(1402, 1, 23))?.title?.contains("شهادت حضرت علی") == true)

        // 1406 verified key lunar dates
        assertTrue(Holidays.isHoliday(JalaliDate(1406, 1, 14)))
        assertTrue(Holidays.isHoliday(JalaliDate(1406, 3, 24)))
        assertTrue(Holidays.isHoliday(JalaliDate(1406, 3, 25)))
        assertTrue(Holidays.isHoliday(JalaliDate(1406, 9, 21)))
        assertTrue(Holidays.getHoliday(JalaliDate(1406, 9, 21))?.title?.contains("حضرت علی") == true)
    }

    @Test
    fun `leap year 1403 Esfand 30 transitions cleanly to 1404 Farvardin 1`() {
        assertTrue(JalaliDate.isJalaliLeapYear(1403))
        assertFalse(JalaliDate.isJalaliLeapYear(1404))
        assertFalse(JalaliDate.isJalaliLeapYear(1405))
        assertEquals(30, JalaliDate.daysInMonth(1403, 12))
        assertEquals(29, JalaliDate.daysInMonth(1404, 12))
        assertEquals(29, JalaliDate.daysInMonth(1405, 12))

        val esf30 = JalaliDate(1403, 12, 30)
        val far1 = JalaliDate(1404, 1, 1)
        assertEquals(1L, esf30.daysUntil(far1))
        assertEquals(far1, esf30.addDays(1))
        assertEquals(LocalDate.of(2024, 3, 20), JalaliDate.toGregorian(JalaliDate(1403, 1, 1)))
        assertEquals(LocalDate.of(2025, 3, 20), JalaliDate.toGregorian(esf30))
        assertEquals(LocalDate.of(2025, 3, 21), JalaliDate.toGregorian(far1))
        assertEquals(LocalDate.of(2026, 3, 21), JalaliDate.toGregorian(JalaliDate(1405, 1, 1)))
        assertEquals(LocalDate.of(2027, 3, 21), JalaliDate.toGregorian(JalaliDate(1406, 1, 1)))
        assertEquals(LocalDate.of(2028, 3, 20), JalaliDate.toGregorian(JalaliDate(1407, 1, 1)))
        assertEquals(LocalDate.of(2029, 3, 20), JalaliDate.toGregorian(JalaliDate(1408, 1, 1)))
        assertEquals(LocalDate.of(2030, 3, 21), JalaliDate.toGregorian(JalaliDate(1409, 1, 1)))
        assertTrue("30 Esfand 1403 leap day must be a holiday", Holidays.isHoliday(esf30))
        assertEquals((esf30.dayOfWeek + 1) % 7, far1.dayOfWeek)
    }

    @Test
    fun `full round trip Jalali Gregorian and weekday for every day in 1400 to 1410`() {
        var prevJdn: Long? = null
        for (year in 1400..1410) {
            for (month in 1..12) {
                val maxDays = JalaliDate.daysInMonth(year, month)
                for (day in 1..maxDays) {
                    val jalali = JalaliDate(year, month, day)
                    val jdn = jalali.toJdn()
                    if (prevJdn != null) {
                        assertEquals("Non-consecutive JDN at $jalali", prevJdn + 1L, jdn)
                    }
                    prevJdn = jdn

                    val greg = JalaliDate.toGregorian(jalali)
                    val roundTrip = JalaliDate.fromGregorian(greg.year, greg.monthValue, greg.dayOfMonth)
                    assertEquals("Round-trip mismatch at $jalali", jalali, roundTrip)

                    val expectedDow = when (greg.dayOfWeek) {
                        DayOfWeek.SATURDAY -> 0
                        DayOfWeek.SUNDAY -> 1
                        DayOfWeek.MONDAY -> 2
                        DayOfWeek.TUESDAY -> 3
                        DayOfWeek.WEDNESDAY -> 4
                        DayOfWeek.THURSDAY -> 5
                        DayOfWeek.FRIDAY -> 6
                    }
                    assertEquals("Weekday mismatch at $jalali ($greg)", expectedDow, jalali.dayOfWeek)
                }
            }
        }
    }

    @Test
    fun `no duplicate titles and strict consistency between month events day events and holidays in 1403 to 1406`() {
        for (year in 1403..1406) {
            for (month in 1..12) {
                val monthEvents = CalendarEvents.getEventsForMonth(year, month)
                val maxDays = JalaliDate.daysInMonth(year, month)
                for (day in 1..maxDays) {
                    val date = JalaliDate(year, month, day)
                    val occasions = OfficialPersianCalendar.getOccasionsForDate(date)
                    val normalized = occasions.map {
                        it.replace("(تعطیل رسمی)", "").replace(" ", "").trim()
                    }
                    assertEquals(
                        "Duplicate occasion titles on $date: $occasions",
                        normalized.size,
                        normalized.toSet().size
                    )

                    val dayEv = CalendarEvents.getEventsForDate(date)
                    val monthItem = monthEvents.find { it.day == day }
                    val isHol = Holidays.isHoliday(date)
                    if (monthItem != null) {
                        assertEquals("Holiday flag mismatch on $date", isHol, monthItem.isHoliday)
                        assertEquals("Month vs day event mismatch on $date", dayEv, monthItem.titles)
                    } else {
                        assertFalse("Holiday missing from month events on $date", isHol)
                        assertTrue("Occasion missing from month events on $date: $dayEv", dayEv.isEmpty())
                    }
                }
            }
        }
    }

    @Test
    fun `misplaced solar occasions are removed`() {
        assertFalse(
            OfficialPersianCalendar.getOccasionsForDate(JalaliDate(1405, 10, 14))
                .any { it.contains("جهاد کشاورزی") }
        )
        assertFalse(
            OfficialPersianCalendar.getOccasionsForDate(JalaliDate(1405, 6, 25))
                .any { it.contains("شهریار") }
        )
        assertFalse(
            OfficialPersianCalendar.getOccasionsForDate(JalaliDate(1405, 5, 22))
                .any { it.contains("روز جوان") }
        )
    }
}
