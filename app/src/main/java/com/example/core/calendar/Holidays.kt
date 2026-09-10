package com.example.core.calendar

data class Holiday(
    val title: String,
    val isOfficialHoliday: Boolean = true,
    val description: String = ""
)

object Holidays {
    fun getHoliday(date: JalaliDate): Holiday? {
        val official = OfficialPersianCalendar.getOfficialHoliday(date) ?: return null
        return Holiday(
            title = official.title,
            isOfficialHoliday = official.isOfficialHoliday,
            description = official.description
        )
    }

    fun isHoliday(date: JalaliDate): Boolean {
        return OfficialPersianCalendar.isHoliday(date)
    }
}
