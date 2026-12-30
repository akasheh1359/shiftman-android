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

        private val BREAKS = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
            1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
        )

        private data class JalCalResult(val leap: Int, val gy: Int, val march: Int)

        /**
         * Kazimierz M. Borkowski / FarsiWeb exact Solar Hijri calendar calculation
         * matching the official Iranian calendar (e.g. 1399, 1403, 1408 are leap years).
         */
        private fun jalCal(jy: Int): JalCalResult {
            val gy = jy + 621
            var leapJ = -14
            var jp = BREAKS[0]
            var jump = 0
            for (i in 1 until BREAKS.size) {
                val jm = BREAKS[i]
                jump = jm - jp
                if (jy < jm) break
                leapJ += (jump / 33) * 8 + (jump % 33) / 4
                jp = jm
            }
            var n = jy - jp
            leapJ += (n / 33) * 8 + (n % 33 + 3) / 4
            if (jump % 33 == 4 && jump - n == 4) {
                leapJ += 1
            }
            val leapG = gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150
            val march = 20 + leapJ - leapG

            if (jump - n < 6) {
                n = n - jump + ((jump + 4) / 33) * 33
            }
            var leap = (((n + 1) % 33) - 1) % 4
            if (leap == -1) leap = 4
            return JalCalResult(leap = leap, gy = gy, march = march)
        }

        /**
         * Exact Jalali leap year check matching the official Iranian Solar Hijri calendar.
         * Falls back to the 33-year Birashk cycle outside [-61..3177].
         */
        fun isJalaliLeapYear(year: Int): Boolean {
            return if (year in -61..3177) {
                jalCal(year).leap == 0
            } else {
                val remainder = ((year % 33) + 33) % 33
                remainder == 1 || remainder == 5 || remainder == 9 || remainder == 13 ||
                    remainder == 17 || remainder == 22 || remainder == 26 || remainder == 30
            }
        }

        /**
         * Converts Jalali (year, month, day) to Julian Day Number (JDN).
         */
        fun jalaliToJdn(jy: Int, jm: Int, jd: Int): Long {
            val r = jalCal(jy)
            return gregorianToJdn(r.gy, 3, r.march) +
                (jm - 1) * 31L - (jm / 7) * (jm - 7).toLong() + jd - 1L
        }

        /**
         * Converts Julian Day Number (JDN) to Jalali date as the exact inverse of [jalaliToJdn].
         */
        fun jdnToJalali(jdn: Long): JalaliDate {
            val gy = jdnToGregorian(jdn).year
            var jy = gy - 621
            var jdn11 = jalaliToJdn(jy, 1, 1)
            while (jdn < jdn11) {
                jy--
                jdn11 = jalaliToJdn(jy, 1, 1)
            }
            while (jdn >= jalaliToJdn(jy + 1, 1, 1)) {
                jy++
                jdn11 = jalaliToJdn(jy, 1, 1)
            }

            val yday = (jdn - jdn11).toInt() // 0-indexed day of year
            val month: Int
            val day: Int
            if (yday < 186) {
                month = yday / 31 + 1
                day = yday % 31 + 1
            } else {
                val rem = yday - 186
                month = rem / 30 + 7
                day = rem % 30 + 1
            }
            return JalaliDate(jy, month, day)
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
