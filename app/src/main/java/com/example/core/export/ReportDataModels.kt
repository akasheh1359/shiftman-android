package com.example.core.export

import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.DayShiftStatus
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCalculationResult
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftGroup
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftReportEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.data.local.entities.TaskEntity

/**
 * Clean data model representing one day in the shift report table.
 */
data class ReportShiftRow(
    val date: JalaliDate,
    val weekDayName: String,
    val shiftTitle: String,
    val startTime: String,
    val endTime: String,
    val durationHours: Double,
    val isWork: Boolean,
    val isHoliday: Boolean,
    val holidayTitle: String?,
    val category: ShiftCategory,
    val statusText: String,
    val hasOvertime: Boolean = false,
    val hasLeave: Boolean = false,
    val hasSwap: Boolean = false,
    val hasNote: Boolean = false,
    val extraNote: String = ""
)

/**
 * Consolidated data bundle containing all real Room database and calculated shift information
 * for the selected date range.
 */
data class ReportExportData(
    val title: String,
    val startDate: JalaliDate,
    val endDate: JalaliDate,
    val shiftTypeName: String,
    val shiftGroupCode: String,
    val companyOrPatternName: String,
    val summary: ShiftCalculationResult,
    val shifts: List<ReportShiftRow>,
    val overtimeRecords: List<OvertimeEntity>,
    val leaveRecords: List<LeaveEntity>,
    val restRecords: List<RestEntity>,
    val swapRecords: List<ShiftSwapEntity>,
    val notes: List<NoteEntity>,
    val tasks: List<TaskEntity>,
    val shiftReports: List<ShiftReportEntity>,
    val generatedAtJalali: String
) {
    val totalCalculatedDays: Int get() = summary.totalCalculatedDays
    val totalWorkDays: Int get() = summary.totalWorkDays
    val totalRestDays: Int get() = summary.restCount
    val totalWorkHours: Double get() = shifts.filter { it.isWork }.sumOf { it.durationHours }
    val totalOvertimeMinutes: Int get() = overtimeRecords.sumOf { it.durationMinutes }
    val totalLeaveMinutes: Int get() = leaveRecords.sumOf {
        if (it.isHourly) it.durationMinutes else 480
    }
    val totalSwapsCount: Int get() = swapRecords.size
    val totalNotesCount: Int get() = notes.size
    val totalTasksCount: Int get() = tasks.size
    val completedTasksCount: Int get() = tasks.count { it.isCompleted }
    val totalShiftReportsCount: Int get() = shiftReports.size

    val formattedOvertimeDuration: String get() {
        val total = totalOvertimeMinutes
        val hours = total / 60
        val mins = total % 60
        return if (hours > 0 && mins > 0) {
            "${hours.toPersianDigits()} ساعت و ${mins.toPersianDigits()} دقیقه"
        } else if (hours > 0) {
            "${hours.toPersianDigits()} ساعت"
        } else if (mins > 0) {
            "${mins.toPersianDigits()} دقیقه"
        } else {
            "۰ ساعت"
        }
    }

    val formattedLeaveDuration: String get() {
        val total = totalLeaveMinutes
        val hours = total / 60
        val mins = total % 60
        return if (hours > 0 && mins > 0) {
            "${hours.toPersianDigits()} ساعت و ${mins.toPersianDigits()} دقیقه"
        } else if (hours > 0) {
            "${hours.toPersianDigits()} ساعت"
        } else if (mins > 0) {
            "${mins.toPersianDigits()} دقیقه"
        } else {
            "۰ ساعت"
        }
    }

    val dateRangeText: String get() {
        return "از ${startDate.formatPersian()} تا ${endDate.formatPersian()} (${totalCalculatedDays.toPersianDigits()} روز)"
    }
}
