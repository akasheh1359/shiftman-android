package com.example.widget

import android.content.Context
import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate
import com.example.core.salary.SalaryCalculator
import com.example.core.salary.SalaryInput
import com.example.core.salary.SalaryPreferences
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftSchedule
import com.example.core.shift.ShiftType
import com.example.data.repository.ShiftRepository
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar

data class TodayWidgetData(
    val dateString: String,
    val dayOfWeekName: String,
    val shiftTitle: String,
    val shiftIcon: String,
    val shiftCategory: ShiftCategory,
    val shiftTimeRange: String,
    val isWorkDay: Boolean,
    val countdownText: String,
    val primaryColorHex: Long,
    val backgroundColorHex: Long
)

data class NextWidgetData(
    val nextShiftTitle: String,
    val nextShiftIcon: String,
    val nextShiftDayLabel: String,
    val timeRange: String,
    val countdownText: String
)

data class MultiDayItemData(
    val dayLabel: String,
    val shiftTitle: String,
    val shiftIcon: String,
    val isWorkDay: Boolean
)

data class CalendarWidgetData(
    val jalaliDateString: String,
    val holidayTitle: String?,
    val todayShiftTitle: String,
    val todayShiftIcon: String,
    val tomorrowShiftTitle: String,
    val tomorrowShiftIcon: String
)

data class SalaryWidgetData(
    val monthName: String,
    val workDaysCount: Int,
    val overtimeHours: Double,
    val nightShiftCount: Int,
    val estimatedSalaryFormatted: String
)

object WidgetDataHelper {

    suspend fun getTodayWidgetData(context: Context): TodayWidgetData {
        val repository = ShiftRepository.getInstance(context)
        val activePattern = repository.activePattern.firstOrNull()
        val (effectiveType, effectiveGroup) = ShiftCalculationEngine.detectMainShiftType(activePattern)

        val today = JalaliDate.today()
        val todayStatus = ShiftSchedule.getDayStatus(today, effectiveType, effectiveGroup)
        val shift = todayStatus.shiftType

        val dateString = "${today.day} ${today.monthName}".toPersianDigits()
        val dayOfWeekName = today.dayOfWeekName

        val countdown = calculateShiftCountdown(shift)

        val (primaryColor, bgColor) = getShiftColors(shift.category)

        return TodayWidgetData(
            dateString = dateString,
            dayOfWeekName = dayOfWeekName,
            shiftTitle = shift.title,
            shiftIcon = shift.icon,
            shiftCategory = shift.category,
            shiftTimeRange = if (shift.isWork) "${shift.startTime} تا ${shift.endTime}".toPersianDigits() else "تعطیل / استراحت",
            isWorkDay = shift.isWork,
            countdownText = countdown,
            primaryColorHex = primaryColor,
            backgroundColorHex = bgColor
        )
    }

    suspend fun getNextWidgetData(context: Context): NextWidgetData {
        val repository = ShiftRepository.getInstance(context)
        val activePattern = repository.activePattern.firstOrNull()
        val (effectiveType, effectiveGroup) = ShiftCalculationEngine.detectMainShiftType(activePattern)

        val today = JalaliDate.today()
        val todayStatus = ShiftSchedule.getDayStatus(today, effectiveType, effectiveGroup)

        // Find next work shift
        var targetDate = today.addDays(1)
        var targetStatus = ShiftSchedule.getDayStatus(targetDate, effectiveType, effectiveGroup)
        var daysDiff = 1

        if (!todayStatus.shiftType.isWork) {
            for (i in 1..30) {
                val d = today.addDays(i.toLong())
                val st = ShiftSchedule.getDayStatus(d, effectiveType, effectiveGroup)
                if (st.shiftType.isWork) {
                    targetDate = d
                    targetStatus = st
                    daysDiff = i
                    break
                }
            }
        }

        val dayLabel = when (daysDiff) {
            1 -> "فردا (${targetDate.dayOfWeekName})"
            2 -> "پس‌فردا (${targetDate.dayOfWeekName})"
            else -> "${daysDiff} روز دیگر (${targetDate.dayOfWeekName})".toPersianDigits()
        }

        return NextWidgetData(
            nextShiftTitle = targetStatus.shiftType.title,
            nextShiftIcon = targetStatus.shiftType.icon,
            nextShiftDayLabel = dayLabel,
            timeRange = if (targetStatus.shiftType.isWork) "${targetStatus.shiftType.startTime} تا ${targetStatus.shiftType.endTime}".toPersianDigits() else "—",
            countdownText = "مانده تا شروع: $dayLabel"
        )
    }

    suspend fun getMultiDayWidgetData(context: Context): List<MultiDayItemData> {
        val repository = ShiftRepository.getInstance(context)
        val activePattern = repository.activePattern.firstOrNull()
        val (effectiveType, effectiveGroup) = ShiftCalculationEngine.detectMainShiftType(activePattern)

        val today = JalaliDate.today()
        return (0..6).map { offset ->
            val date = today.addDays(offset.toLong())
            val status = ShiftSchedule.getDayStatus(date, effectiveType, effectiveGroup)
            val label = when (offset) {
                0 -> "امروز"
                1 -> "فردا"
                2 -> "پس‌فردا"
                else -> "${date.dayOfWeekName} ${date.day}".toPersianDigits()
            }
            MultiDayItemData(
                dayLabel = label,
                shiftTitle = status.shiftType.title,
                shiftIcon = status.shiftType.icon,
                isWorkDay = status.shiftType.isWork
            )
        }
    }

    suspend fun getCalendarWidgetData(context: Context): CalendarWidgetData {
        val repository = ShiftRepository.getInstance(context)
        val activePattern = repository.activePattern.firstOrNull()
        val (effectiveType, effectiveGroup) = ShiftCalculationEngine.detectMainShiftType(activePattern)

        val today = JalaliDate.today()
        val tomorrow = today.addDays(1)

        val todayStatus = ShiftSchedule.getDayStatus(today, effectiveType, effectiveGroup)
        val tomorrowStatus = ShiftSchedule.getDayStatus(tomorrow, effectiveType, effectiveGroup)
        val holiday = Holidays.getHoliday(today)

        return CalendarWidgetData(
            jalaliDateString = "${today.dayOfWeekName} ${today.day} ${today.monthName} ${today.year}".toPersianDigits(),
            holidayTitle = holiday?.title,
            todayShiftTitle = todayStatus.shiftType.title,
            todayShiftIcon = todayStatus.shiftType.icon,
            tomorrowShiftTitle = tomorrowStatus.shiftType.title,
            tomorrowShiftIcon = tomorrowStatus.shiftType.icon
        )
    }

    suspend fun getSalaryWidgetData(context: Context): SalaryWidgetData {
        val repository = ShiftRepository.getInstance(context)
        val salaryPrefs = SalaryPreferences.getInstance(context)
        val activePattern = repository.activePattern.firstOrNull()
        val (effectiveType, effectiveGroup) = ShiftCalculationEngine.detectMainShiftType(activePattern)

        val today = JalaliDate.today()
        val daysInMonth = JalaliDate.daysInMonth(today.year, today.month)
        val start = JalaliDate(today.year, today.month, 1)
        val end = JalaliDate(today.year, today.month, daysInMonth)

        val monthRange = ShiftSchedule.calculateRange(start, end, effectiveType, effectiveGroup)

        val salaryInput = SalaryInput(
            year = today.year,
            month = today.month,
            baseSalary = salaryPrefs.getSavedBaseSalary(),
            housingAllowance = salaryPrefs.getSavedHousingAllowance(),
            workerAllowance = salaryPrefs.getSavedWorkerAllowance(),
            marriageAllowance = salaryPrefs.getSavedMarriageAllowance(),
            childAllowance = salaryPrefs.getSavedChildAllowance(),
            otherAllowances = salaryPrefs.getSavedOtherAllowances(),
            shiftPremiumPercent = salaryPrefs.getSavedShiftPremiumPercent(),
            insurancePercent = salaryPrefs.getSavedInsurancePercent(),
            taxPercent = salaryPrefs.getSavedTaxPercent()
        )
        val calculatedSalary = SalaryCalculator.calculate(salaryInput)

        val formattedAmount = formatCurrency(calculatedSalary.netSalary)

        return SalaryWidgetData(
            monthName = today.monthName,
            workDaysCount = monthRange.totalWorkDays,
            overtimeHours = salaryInput.overtimeHours,
            nightShiftCount = monthRange.nightShiftCount,
            estimatedSalaryFormatted = "$formattedAmount تومان".toPersianDigits()
        )
    }

    private fun calculateShiftCountdown(shift: ShiftType): String {
        if (!shift.isWork) return "وضعیت: استراحت"

        val now = Calendar.getInstance()
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val currentMin = now.get(Calendar.MINUTE)
        val currentMinsFromMidnight = currentHour * 60 + currentMin

        val startHour = shift.startTime.split(":").firstOrNull()?.toIntOrNull() ?: 7
        val startMins = startHour * 60
        val endHour = shift.endTime.split(":").firstOrNull()?.toIntOrNull() ?: 15
        var endMins = endHour * 60
        if (endMins <= startMins) endMins += 24 * 60 // Overnight shift

        return if (currentMinsFromMidnight in startMins until endMins) {
            val remainingMins = endMins - currentMinsFromMidnight
            val hrs = remainingMins / 60
            val mins = remainingMins % 60
            "⏳ مانده تا پایان: ${String.format("%02d:%02d", hrs, mins)}".toPersianDigits()
        } else {
            var minsUntilStart = startMins - currentMinsFromMidnight
            if (minsUntilStart < 0) minsUntilStart += 24 * 60
            val hrs = minsUntilStart / 60
            val mins = minsUntilStart % 60
            "⏳ مانده تا شروع: ${String.format("%02d:%02d", hrs, mins)}".toPersianDigits()
        }
    }

    private fun getShiftColors(category: ShiftCategory): Pair<Long, Long> {
        return when (category) {
            ShiftCategory.DAY -> Pair(0xFF2563EBL, 0xFFEFF6FFL)  // Blue
            ShiftCategory.EVENING -> Pair(0xFFD97706L, 0xFFFFFBEBL)  // Orange
            ShiftCategory.NIGHT -> Pair(0xFF7C3AEDL, 0xFFF5F3FFL)    // Purple
            ShiftCategory.REST -> Pair(0xFF059669L, 0xFFECFDF5L)     // Green
        }
    }

    private fun formatCurrency(amount: Long): String {
        return String.format("%,d", amount)
    }

    private fun String.toPersianDigits(): String {
        val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        return this.map { ch ->
            if (ch in '0'..'9') persian[ch - '0'] else ch
        }.joinToString("")
    }
}
