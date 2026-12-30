package com.example.core.calendar

/**
 * Detailed calendar events for Persian calendar days (National, cultural, ancient, and historical).
 */
data class CalendarEventItem(
    val day: Int,
    val titles: List<String>,
    val isHoliday: Boolean = false
)

object CalendarEvents {

    /**
     * Gets all calendar events for a specific month, combining solar events and dynamic lunar holidays.
     */
    fun getEventsForMonth(year: Int, month: Int): List<CalendarEventItem> {
        return OfficialPersianCalendar.getEventsForMonth(year, month)
    }

    /**
     * Gets events for a specific date.
     */
    fun getEventsForDate(date: JalaliDate): List<String> {
        return OfficialPersianCalendar.getOccasionsForDate(date)
    }
}
