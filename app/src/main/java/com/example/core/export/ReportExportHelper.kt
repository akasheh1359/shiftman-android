package com.example.core.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.DayShiftStatus
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftReportEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.data.local.entities.TaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ReportExportHelper {

    const val MIME_PDF = "application/pdf"
    const val MIME_EXCEL = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

    /**
     * Prepares report data by querying and filtering Room entities and using ShiftSchedule calculations.
     */
    suspend fun prepareReportData(
        startDate: JalaliDate,
        endDate: JalaliDate,
        activePattern: ShiftPattern?,
        currentMainType: MainShiftType = MainShiftType.IRREGULAR_THREE_SHIFT,
        currentGroup: ShiftGroup = ShiftGroup.A,
        overtimeList: List<OvertimeEntity> = emptyList(),
        leavesList: List<LeaveEntity> = emptyList(),
        restList: List<RestEntity> = emptyList(),
        swapsList: List<ShiftSwapEntity> = emptyList(),
        notesList: List<NoteEntity> = emptyList(),
        tasksList: List<TaskEntity> = emptyList(),
        shiftReportsList: List<ShiftReportEntity> = emptyList()
    ): ReportExportData = withContext(Dispatchers.Default) {
        val (effectiveType, effectiveGroup) = if (activePattern != null) {
            ShiftCalculationEngine.detectMainShiftType(activePattern)
        } else {
            Pair(currentMainType, currentGroup)
        }

        val shiftTypeName = when (effectiveType) {
            MainShiftType.IRREGULAR_THREE_SHIFT -> "سه نوبتی نامنظم"
            MainShiftType.GENERAL_PERMANENT_DAY -> "روزکار دائم (جنرال شیفت)"
            MainShiftType.SHIFT_2_2_2_2 -> "نوبت‌کاری ۲-۲-۲-۲"
            MainShiftType.SHIFT_12_24_48 -> "نوبت‌کاری ۱۲-۲۴-۴۸"
        }

        val patternName = if (activePattern != null) {
            "${activePattern.companyName} - ${activePattern.shiftName}".ifBlank { "الگوی پیش‌فرض" }
        } else {
            "الگوی کاری پیش‌فرض"
        }

        // Calculate range using the official single-source-of-truth calculation engine
        val summaryResult = ShiftSchedule.calculateRange(
            startDate = startDate,
            endDate = endDate,
            shiftType = effectiveType,
            shiftGroup = effectiveGroup
        )

        // Filter entities within [startDate, endDate]
        fun isDateInRange(dateStr: String): Boolean {
            return try {
                val d = JalaliDate.fromIsoString(dateStr)
                d in startDate..endDate
            } catch (e: Exception) {
                false
            }
        }

        val filteredOvertime = overtimeList.filter { isDateInRange(it.date) }.sortedBy { it.date }
        val filteredLeaves = leavesList.filter { isDateInRange(it.date) }.sortedBy { it.date }
        val filteredRest = restList.filter { isDateInRange(it.date) }.sortedBy { it.date }
        val filteredSwaps = swapsList.filter { isDateInRange(it.date) }.sortedBy { it.date }
        val filteredNotes = notesList.filter { isDateInRange(it.date) }.sortedBy { it.date }
        val filteredTasks = tasksList.filter { isDateInRange(it.dueDate) }.sortedBy { it.dueDate }
        val filteredShiftReports = shiftReportsList.filter { isDateInRange(it.date) }.sortedBy { it.date }

        val overtimeMap = filteredOvertime.groupBy { it.date }
        val leaveMap = filteredLeaves.groupBy { it.date }
        val swapMap = filteredSwaps.groupBy { it.date }
        val noteMap = filteredNotes.groupBy { it.date }

        // Build shift rows for every day in range
        val daysCount = (endDate.toJdn() - startDate.toJdn() + 1).toInt()
        val shiftRows = mutableListOf<ReportShiftRow>()

        for (i in 0 until daysCount) {
            val date = startDate.addDays(i.toLong())
            val dayStatus = ShiftSchedule.getDayStatus(date, effectiveType, effectiveGroup)

            val isHoliday = Holidays.isHoliday(date)
            val holidayTitle = Holidays.getHoliday(date)?.title
            val dateStr = date.toIsoString()

            val hasOt = overtimeMap.containsKey(dateStr)
            val hasLv = leaveMap.containsKey(dateStr)
            val hasSw = swapMap.containsKey(dateStr)
            val hasNt = noteMap.containsKey(dateStr)

            val shiftTitle = dayStatus.shiftType.title
            val isWork = dayStatus.isWorkDay
            val cat = dayStatus.shiftType.category
            val startTime = dayStatus.shiftType.startTime
            val endTime = dayStatus.shiftType.endTime
            val durationHours = if (isWork) {
                calculateHoursDuration(startTime, endTime)
            } else 0.0

            val statusText = when {
                isHoliday && isWork -> "${holidayTitle ?: "تعطیل رسمی"} (شیفت کاری)"
                isHoliday -> holidayTitle ?: "تعطیل رسمی"
                isWork -> "شیفت کاری ($shiftTitle)"
                else -> "استراحت"
            }

            val extraNotes = mutableListOf<String>()
            if (hasOt) extraNotes.add("اضافه‌کاری")
            if (hasLv) extraNotes.add("مرخصی")
            if (hasSw) extraNotes.add("جابه‌جایی")
            if (hasNt) extraNotes.add("یادداشت")

            shiftRows.add(
                ReportShiftRow(
                    date = date,
                    weekDayName = date.dayOfWeekName,
                    shiftTitle = shiftTitle,
                    startTime = startTime,
                    endTime = endTime,
                    durationHours = durationHours,
                    isWork = isWork,
                    isHoliday = isHoliday,
                    holidayTitle = holidayTitle,
                    category = cat,
                    statusText = statusText,
                    hasOvertime = hasOt,
                    hasLeave = hasLv,
                    hasSwap = hasSw,
                    hasNote = hasNt,
                    extraNote = extraNotes.joinToString("، ")
                )
            )
        }

        val today = JalaliDate.today()
        val generatedAtStr = today.formatPersian(includeDayName = true)

        ReportExportData(
            title = "گزارش شیفت کاری",
            startDate = startDate,
            endDate = endDate,
            shiftTypeName = shiftTypeName,
            shiftGroupCode = effectiveGroup.code,
            companyOrPatternName = patternName,
            summary = summaryResult,
            shifts = shiftRows,
            overtimeRecords = filteredOvertime,
            leaveRecords = filteredLeaves,
            restRecords = filteredRest,
            swapRecords = filteredSwaps,
            notes = filteredNotes,
            tasks = filteredTasks,
            shiftReports = filteredShiftReports,
            generatedAtJalali = generatedAtStr
        )
    }

    private fun calculateHoursDuration(start: String, end: String): Double {
        if (start.isBlank() || end.isBlank()) return 8.0
        return try {
            val sParts = start.split(":").map { it.trim().toInt() }
            val eParts = end.split(":").map { it.trim().toInt() }
            val sMinutes = sParts[0] * 60 + sParts[1]
            var eMinutes = eParts[0] * 60 + eParts[1]
            if (eMinutes <= sMinutes) eMinutes += 24 * 60
            (eMinutes - sMinutes) / 60.0
        } catch (e: Exception) {
            8.0
        }
    }

    fun getDefaultFileName(data: ReportExportData, extension: String): String {
        val cleanExt = extension.removePrefix(".")
        val monthName = data.startDate.monthName
        val year = data.startDate.year
        return "گزارش_شیفت_${monthName}_${year}.$cleanExt"
    }

    suspend fun exportToTempPdfFile(context: Context, data: ReportExportData): File = withContext(Dispatchers.IO) {
        val reportsDir = File(context.cacheDir, "reports").apply { if (!exists()) mkdirs() }
        val file = File(reportsDir, "shift_report_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { os ->
            PdfReportGenerator.generatePdf(context, data, os)
        }
        file
    }

    suspend fun exportToTempExcelFile(context: Context, data: ReportExportData): File = withContext(Dispatchers.IO) {
        val reportsDir = File(context.cacheDir, "reports").apply { if (!exists()) mkdirs() }
        val file = File(reportsDir, "shift_report_${System.currentTimeMillis()}.xlsx")
        FileOutputStream(file).use { os ->
            ExcelReportGenerator.generateExcel(data, os)
        }
        file
    }

    suspend fun exportSingleShiftReportToPdf(
        context: Context,
        report: ShiftReportEntity,
        patternName: String = "الگوی نوبت‌کاری"
    ): File = withContext(Dispatchers.IO) {
        val reportsDir = File(context.cacheDir, "reports").apply { if (!exists()) mkdirs() }
        val file = File(reportsDir, "shift_report_${report.id}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { os ->
            PdfReportGenerator.generateSingleShiftReportPdf(context, report, patternName, os)
        }
        file
    }

    suspend fun exportShiftReportsLogbookToPdf(
        context: Context,
        reports: List<ShiftReportEntity>,
        patternName: String = "الگوی نوبت‌کاری"
    ): File = withContext(Dispatchers.IO) {
        val reportsDir = File(context.cacheDir, "reports").apply { if (!exists()) mkdirs() }
        val file = File(reportsDir, "shift_logbook_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { os ->
            PdfReportGenerator.generateShiftReportsLogbookPdf(context, reports, patternName, os)
        }
        file
    }

    suspend fun writePdfToUri(context: Context, data: ReportExportData, uri: Uri) = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri)?.use { os ->
            PdfReportGenerator.generatePdf(context, data, os)
        } ?: throw IllegalStateException("Cannot open output stream for URI: $uri")
    }

    suspend fun writeExcelToUri(context: Context, data: ReportExportData, uri: Uri) = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri)?.use { os ->
            ExcelReportGenerator.generateExcel(data, os)
        } ?: throw IllegalStateException("Cannot open output stream for URI: $uri")
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun openFile(context: Context, file: File, mimeType: String): Boolean {
        return try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }
}
