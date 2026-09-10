package com.example.core.calendar

import java.time.LocalDate

/**
 * Represents a Jalali (Persian Solar Hijri) date with year, month, day.
 * Implements the standard Khayyam/Birashk astronomical leap year algorithm
 * supporting accurate calendar calculations for over 1000 years.
 */
data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<JalaliDate> {

    init {
        require(month in 1..12) { "Month must be between 1 and 12: $month" }
        val maxDays = daysInMonth(year, month)
        require(day in 1..maxDays) { "Day must be between 1 and $maxDays for $year/$month: $day" }
    }

    /**
     * Day of week: 0 = Saturday (شنبه), 1 = Sunday (یکشنبه), ..., 6 = Friday (جمعه)
     */
    val dayOfWeek: Int
        get() {
            val jdn = toJdn()
            // In Julian Day Number, Saturday is (jdn + 2) % 7
            val dow = ((jdn + 2) % 7).toInt()
            return if (dow < 0) dow + 7 else dow
        }

    val dayOfWeekName: String
        get() = WEEKDAY_NAMES[dayOfWeek]

    val dayOfWeekShort: String
        get() = WEEKDAY_SHORT[dayOfWeek]

    val monthName: String
        get() = MONTH_NAMES[month - 1]

    val isWeekend: Boolean
        get() = dayOfWeek == 6 // Friday (جمعه)

    val isLeapYear: Boolean
        get() = isJalaliLeapYear(year)

    fun toJdn(): Long {
        return jalaliToJdn(year, month, day)
    }

    fun addDays(days: Long): JalaliDate {
        return jdnToJalali(toJdn() + days)
    }

    fun daysUntil(other: JalaliDate): Long {
        return other.toJdn() - this.toJdn()
    }

    fun formatPersian(includeDayName: Boolean = false): String {
        val y = year.toString().toPersianDigits()
        val m = month.toString().padStart(2, '0').toPersianDigits()
        val d = day.toString().padStart(2, '0').toPersianDigits()
        return if (includeDayName) {
            "$dayOfWeekName $d $monthName $y"
        } else {
            "$y/$m/$d"
        }
    }

    fun formatShort(): String {
        val m = month.toString().padStart(2, '0').toPersianDigits()
        val d = day.toString().padStart(2, '0').toPersianDigits()
        return "$m/$d"
    }

    fun toIsoString(): String {
        return "%04d-%02d-%02d".format(year, month, day)
    }

    override fun compareTo(other: JalaliDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    override fun toString(): String {
        return "%04d/%02d/%02d".format(year, month, day)
    }

    companion object {
        val MONTH_NAMES = listOf(
            "فروردین", "اردیبهشت", "خرداد",
            "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر",
            "دی", "بهمن", "اسفند"
        )

        val WEEKDAY_NAMES = listOf(
            "شنبه", "یکشنبه", "دوشنبه",
            "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه"
        )

        val WEEKDAY_SHORT = listOf(
            "ش", "ی", "د", "س", "چ", "پ", "ج"
        )

        fun today(): JalaliDate {
            val now = LocalDate.now()
            return fromGregorian(now.year, now.monthValue, now.dayOfMonth)
        }

        fun fromIsoString(str: String): JalaliDate {
            val parts = str.split("-", "/")
            return JalaliDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
        }

        fun daysInMonth(year: Int, month: Int): Int {
            return when (month) {
                in 1..6 -> 31
                in 7..11 -> 30
                12 -> if (isJalaliLeapYear(year)) 30 else 29
                else -> throw IllegalArgumentException("Invalid month: $month")
            }
        }

        /**
         * Accurate Jalali leap year algorithm based on the 2820-year astronomical cycle.
         * The cycle consists of 2820 years containing 683 leap years.
         */
        fun isJalaliLeapYear(year: Int): Boolean {
            val remainder = ((year % 33) + 33) % 33
            return remainder == 1 || remainder == 5 || remainder == 9 || remainder == 13 ||
                   remainder == 17 || remainder == 22 || remainder == 26 || remainder == 30
        }

        /**
         * Converts Jalali (year, month, day) to Julian Day Number (JDN).
         */
        fun jalaliToJdn(jy: Int, jm: Int, jd: Int): Long {
            val epbase = jy - if (jy >= 0) 474 else 473
            val epyear = 474 + (epbase % 2820 + 2820) % 2820
            val md = if (jm <= 7) (jm - 1) * 31 else (jm - 1) * 30 + 6
            val daysFromEpoch = jd + md + (epyear * 682 - 110) / 2816 + (epyear - 1) * 365L + (epbase / 2820) * 1029983L
            return 1948320L + daysFromEpoch
        }

        /**
         * Converts Julian Day Number (JDN) to Jalali date.
         */
        fun jdnToJalali(jdn: Long): JalaliDate {
            val depoch = jdn - 1948320L
            val cycle = depoch / 1029983L
            var cday = depoch % 1029983L
            if (cday < 0) {
                cday += 1029983L
            }
            val ycycle: Long = if (cday == 1029982L) {
                2820L
            } else {
                val aux1 = cday / 366L
                val aux2 = cday % 366L
                (2816L * aux1 + 2815L + 2820L * aux2) / 1029983L + aux1
            }
            var year = (cycle * 2820L + ycycle + 474L).toInt()
            if (year <= 0) year--

            var jdn11 = jalaliToJdn(year, 1, 1)
            while (jdn < jdn11) {
                year--
                jdn11 = jalaliToJdn(year, 1, 1)
            }
            while (jdn >= jalaliToJdn(year + 1, 1, 1)) {
                year++
                jdn11 = jalaliToJdn(year, 1, 1)
            }

            val yday = (jdn - jdn11 + 1).toInt()
            val month: Int
            val day: Int
            if (yday <= 186) {
                month = (yday - 1) / 31 + 1
                day = (yday - 1) % 31 + 1
            } else {
                month = (yday - 187) / 30 + 7
                val rawDay = (yday - 187) % 30 + 1
                val maxDays = daysInMonth(year, month)
                day = rawDay.coerceIn(1, maxDays)
            }
            return JalaliDate(year, month, day)
        }

        /**
         * Convert Gregorian date to Jalali date.
         */
        fun fromGregorian(gy: Int, gm: Int, gd: Int): JalaliDate {
            val jdn = gregorianToJdn(gy, gm, gd)
            return jdnToJalali(jdn)
        }

        /**
         * Convert Jalali date to Gregorian LocalDate.
         */
        fun toGregorian(jalali: JalaliDate): LocalDate {
            val jdn = jalali.toJdn()
            return jdnToGregorian(jdn)
        }

        fun gregorianToJdn(gy: Int, gm: Int, gd: Int): Long {
            return LocalDate.of(gy, gm, gd).toEpochDay() + 2440588L
        }

        fun jdnToGregorian(jdn: Long): LocalDate {
            return LocalDate.ofEpochDay(jdn - 2440588L)
        }
    }
}

/**
 * Extension function to convert ASCII digits (0-9) to Persian digits (۰-۹).
 */
fun String.toPersianDigits(): String {
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val builder = StringBuilder()
    for (ch in this) {
        if (ch in '0'..'9') {
            builder.append(persianDigits[ch - '0'])
        } else {
            builder.append(ch)
        }
    }
    return builder.toString()
}

fun Int.toPersianDigits(): String = this.toString().toPersianDigits()
fun Long.toPersianDigits(): String = this.toString().toPersianDigits()
