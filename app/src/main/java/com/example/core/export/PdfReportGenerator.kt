package com.example.core.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.ShiftCategory
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

/**
 * High-performance, offline PDF Report Generator with native Persian/RTL support and Iran Yekan font styling.
 */
object PdfReportGenerator {

    private const val PAGE_WIDTH = 595 // A4 standard width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 standard height in points
    private const val MARGIN_X = 28f
    private const val PRINTABLE_WIDTH = PAGE_WIDTH - (MARGIN_X * 2) // 539 pt
    private const val BOTTOM_LIMIT = PAGE_HEIGHT - 48f // Leave room for page footer

    fun generatePdf(
        context: Context,
        data: ReportExportData,
        outputStream: OutputStream
    ) {
        val yekanTypeface = try {
            ResourcesCompat.getFont(context, R.font.yekan) ?: Typeface.DEFAULT
        } catch (e: Exception) {
            Typeface.DEFAULT
        }

        val yekanBoldTypeface = Typeface.create(yekanTypeface, Typeface.BOLD)

        val document = PdfDocument()
        var pageNumber = 1
        var currentPage: PdfDocument.Page? = null
        var canvas: Canvas? = null
        var currentY = MARGIN_X

        // Paints Setup
        val headerBgPaint = Paint().apply {
            color = Color.rgb(30, 41, 59) // #1E293B Slate 800
            isAntiAlias = true
        }

        val cardBgPaint = Paint().apply {
            color = Color.rgb(248, 250, 252) // #F8FAFC
            isAntiAlias = true
        }

        val cardBorderPaint = Paint().apply {
            color = Color.rgb(226, 232, 240) // #E2E8F0
            style = Paint.Style.STROKE
            strokeWidth = 1f
            isAntiAlias = true
        }

        val dividerPaint = Paint().apply {
            color = Color.rgb(203, 213, 225) // #CBD5E1
            strokeWidth = 0.8f
            isAntiAlias = true
        }

        val titlePaint = Paint().apply {
            color = Color.WHITE
            typeface = yekanBoldTypeface
            textSize = 15f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        val subtitlePaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            typeface = yekanTypeface
            textSize = 9.5f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        val sectionTitlePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            typeface = yekanBoldTypeface
            textSize = 11.5f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        val labelPaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            typeface = yekanTypeface
            textSize = 8.5f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        val boldValuePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            typeface = yekanBoldTypeface
            textSize = 9.5f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        val tableHeaderBgPaint = Paint().apply {
            color = Color.rgb(37, 99, 235) // #2563EB Blue
            isAntiAlias = true
        }

        val tableHeaderTextPaint = Paint().apply {
            color = Color.WHITE
            typeface = yekanBoldTypeface
            textSize = 8.5f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        val tableRowEvenPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
        }

        val tableRowOddPaint = Paint().apply {
            color = Color.rgb(248, 250, 252) // #F8FAFC
            isAntiAlias = true
        }

        val tableCellTextPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            typeface = yekanTypeface
            textSize = 8f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        val tableCellBoldTextPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            typeface = yekanBoldTypeface
            textSize = 8f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        val footerTextPaint = Paint().apply {
            color = Color.rgb(148, 163, 184)
            typeface = yekanTypeface
            textSize = 7.5f
            isAntiAlias = true
        }

        // Helper to finalize a page
        fun finishPage() {
            if (currentPage != null && canvas != null) {
                // Draw footer line
                canvas!!.drawLine(MARGIN_X, PAGE_HEIGHT - 36f, PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 36f, dividerPaint)
                
                // Right footer
                footerTextPaint.textAlign = Paint.Align.RIGHT
                canvas!!.drawText(
                    "اپلیکیشن شیفت‌نگار | گزارش جامع نوبت‌کاری و کارکرد",
                    PAGE_WIDTH - MARGIN_X,
                    PAGE_HEIGHT - 22f,
                    footerTextPaint
                )

                // Left footer (Page number)
                footerTextPaint.textAlign = Paint.Align.LEFT
                canvas!!.drawText(
                    "صفحه ${pageNumber.toPersianDigits()}",
                    MARGIN_X,
                    PAGE_HEIGHT - 22f,
                    footerTextPaint
                )

                document.finishPage(currentPage)
            }
        }

        // Helper to start a new page
        fun startNewPage() {
            finishPage()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            currentPage = document.startPage(pageInfo)
            canvas = currentPage!!.canvas
            currentY = MARGIN_X

            // If page > 1, draw a compact top mini-banner
            if (pageNumber > 1) {
                val miniHeaderRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + 32f)
                canvas!!.drawRoundRect(miniHeaderRect, 6f, 6f, headerBgPaint)

                val miniTitle = Paint().apply {
                    color = Color.WHITE
                    typeface = yekanBoldTypeface
                    textSize = 9.5f
                    textAlign = Paint.Align.RIGHT
                    isAntiAlias = true
                }
                canvas!!.drawText(
                    "گزارش شیفت: ${data.companyOrPatternName} (${data.shiftTypeName})",
                    PAGE_WIDTH - MARGIN_X - 10f,
                    currentY + 20f,
                    miniTitle
                )

                val miniDate = Paint().apply {
                    color = Color.rgb(226, 232, 240)
                    typeface = yekanTypeface
                    textSize = 8.5f
                    textAlign = Paint.Align.LEFT
                    isAntiAlias = true
                }
                canvas!!.drawText(
                    data.dateRangeText,
                    MARGIN_X + 10f,
                    currentY + 20f,
                    miniDate
                )

                currentY += 44f
            }

            pageNumber++
        }

        // Check if there is enough space on page, otherwise break page
        fun ensureSpace(neededHeight: Float) {
            if (currentY + neededHeight > BOTTOM_LIMIT) {
                startNewPage()
            }
        }

        // ─────────────────────────────────────────────────────────────────────────────
        // PAGE 1: START
        // ─────────────────────────────────────────────────────────────────────────────
        startNewPage()

        // 1. Top Hero Banner
        val headerHeight = 78f
        val headerRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + headerHeight)
        canvas!!.drawRoundRect(headerRect, 10f, 10f, headerBgPaint)

        // Accent decorative bar
        val accentBarPaint = Paint().apply {
            color = Color.rgb(59, 130, 246) // #3B82F6
            isAntiAlias = true
        }
        val accentRect = RectF(PAGE_WIDTH - MARGIN_X - 8f, currentY + 12f, PAGE_WIDTH - MARGIN_X - 4f, currentY + headerHeight - 12f)
        canvas!!.drawRoundRect(accentRect, 2f, 2f, accentBarPaint)

        canvas!!.drawText(
            "گزارش جامع نوبت‌کاری و کارکرد | شیفت‌نگار",
            PAGE_WIDTH - MARGIN_X - 18f,
            currentY + 28f,
            titlePaint
        )

        canvas!!.drawText(
            "الگو: ${data.companyOrPatternName} | نوع نوبت: ${data.shiftTypeName} (گروه ${data.shiftGroupCode})",
            PAGE_WIDTH - MARGIN_X - 18f,
            currentY + 48f,
            subtitlePaint
        )

        canvas!!.drawText(
            "بازه گزارش: ${data.dateRangeText}  |  تاریخ صدور: ${data.generatedAtJalali.toPersianDigits()}",
            PAGE_WIDTH - MARGIN_X - 18f,
            currentY + 65f,
            subtitlePaint
        )

        currentY += headerHeight + 14f

        // 2. Summary KPI Metric Boxes (6 Cards in 2 Rows)
        val kpiCardWidth = (PRINTABLE_WIDTH - 16f) / 3f
        val kpiCardHeight = 44f

        val kpiList = listOf(
            Pair("تعداد روزهای کاری", "${data.totalWorkDays.toPersianDigits()} روز"),
            Pair("تعداد روزهای استراحت", "${data.totalRestDays.toPersianDigits()} روز"),
            Pair("ساعات کاری محاسبه‌شده", "${"%.1f".format(data.totalWorkHours).toPersianDigits()} ساعت"),
            Pair("مجموع اضافه‌کاری", data.formattedOvertimeDuration),
            Pair("مجموع مرخصی‌ها", data.formattedLeaveDuration),
            Pair("جابه‌جایی‌های شیفت", "${data.totalSwapsCount.toPersianDigits()} مورد")
        )

        for (i in kpiList.indices) {
            val col = i % 3
            val row = i / 3
            // In RTL, col 0 is on the right
            val xLeft = PAGE_WIDTH - MARGIN_X - ((col + 1) * kpiCardWidth) - (col * 8f)
            val yTop = currentY + (row * (kpiCardHeight + 8f))

            val kpiRect = RectF(xLeft, yTop, xLeft + kpiCardWidth, yTop + kpiCardHeight)
            canvas!!.drawRoundRect(kpiRect, 6f, 6f, cardBgPaint)
            canvas!!.drawRoundRect(kpiRect, 6f, 6f, cardBorderPaint)

            // Right-aligned KPI Title & Value
            labelPaint.textAlign = Paint.Align.RIGHT
            canvas!!.drawText(kpiList[i].first, xLeft + kpiCardWidth - 10f, yTop + 17f, labelPaint)

            boldValuePaint.textAlign = Paint.Align.RIGHT
            canvas!!.drawText(kpiList[i].second, xLeft + kpiCardWidth - 10f, yTop + 34f, boldValuePaint)
        }

        currentY += (2 * (kpiCardHeight + 8f)) + 12f

        // 3. Section Title: Detailed Shifts Table
        ensureSpace(40f)
        canvas!!.drawText("📊 جدول تفصیلی شیفت‌های کاری", PAGE_WIDTH - MARGIN_X, currentY + 12f, sectionTitlePaint)
        currentY += 20f

        // Shifts Table Columns Definition (RTL from right to left)
        // Col 0: ردیف (30)
        // Col 1: تاریخ شمسی (65)
        // Col 2: روز هفته (55)
        // Col 3: عنوان شیفت (85)
        // Col 4: ساعات شروع و پایان (85)
        // Col 5: مدت (45)
        // Col 6: دسته‌بندی / وضعیت (84)
        // Col 7: رویدادها / یادداشت (90)
        // Total = 30 + 65 + 55 + 85 + 85 + 45 + 84 + 90 = 539 (Exact printable width)

        val colWidths = floatArrayOf(30f, 65f, 55f, 85f, 85f, 45f, 84f, 90f)
        val colHeaders = arrayOf("ردیف", "تاریخ", "روز هفته", "عنوان شیفت", "ساعت کاری", "مدت", "وضعیت", "رویداد / لاگ")

        fun drawShiftsTableHeader() {
            val headerH = 22f
            var curX = PAGE_WIDTH - MARGIN_X
            for (c in colWidths.indices) {
                val w = colWidths[c]
                val cellRect = RectF(curX - w, currentY, curX, currentY + headerH)
                canvas!!.drawRect(cellRect, tableHeaderBgPaint)
                canvas!!.drawRect(cellRect, cardBorderPaint)
                canvas!!.drawText(colHeaders[c], curX - (w / 2f), currentY + 14.5f, tableHeaderTextPaint)
                curX -= w
            }
            currentY += headerH
        }

        drawShiftsTableHeader()

        // Rows
        val rowHeight = 20f
        val pillBgPaint = Paint().apply { isAntiAlias = true }
        val pillTextPaint = Paint().apply {
            typeface = yekanBoldTypeface
            textSize = 7f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        for (idx in data.shifts.indices) {
            ensureSpace(rowHeight + 4f)
            // If page break happened, redraw table header
            if (currentY == MARGIN_X + 44f || (pageNumber > 1 && currentY <= MARGIN_X + 50f)) {
                drawShiftsTableHeader()
            }

            val row = data.shifts[idx]
            val isEven = idx % 2 == 0
            val bgPaint = if (isEven) tableRowEvenPaint else tableRowOddPaint

            var curX = PAGE_WIDTH - MARGIN_X
            val rowRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + rowHeight)
            canvas!!.drawRect(rowRect, bgPaint)

            for (c in colWidths.indices) {
                val w = colWidths[c]
                val cellRect = RectF(curX - w, currentY, curX, currentY + rowHeight)
                canvas!!.drawRect(cellRect, cardBorderPaint)

                when (c) {
                    0 -> { // ردیف
                        canvas!!.drawText((idx + 1).toPersianDigits(), curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                    }
                    1 -> { // تاریخ
                        val dateStr = row.date.formatShort()
                        canvas!!.drawText(dateStr, curX - (w / 2f), currentY + 13.5f, tableCellBoldTextPaint)
                    }
                    2 -> { // روز هفته
                        val dayColor = if (row.date.isWeekend) Color.rgb(220, 38, 38) else Color.rgb(30, 41, 59)
                        tableCellTextPaint.color = dayColor
                        canvas!!.drawText(row.weekDayName, curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                        tableCellTextPaint.color = Color.rgb(30, 41, 59)
                    }
                    3 -> { // عنوان شیفت
                        canvas!!.drawText(row.shiftTitle, curX - (w / 2f), currentY + 13.5f, tableCellBoldTextPaint)
                    }
                    4 -> { // ساعت کاری
                        val timeStr = if (row.startTime.isNotEmpty() && row.endTime.isNotEmpty()) {
                            "${row.startTime.toPersianDigits()} - ${row.endTime.toPersianDigits()}"
                        } else {
                            "—"
                        }
                        canvas!!.drawText(timeStr, curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                    }
                    5 -> { // مدت
                        val durStr = if (row.durationHours > 0) "${row.durationHours.toInt().toPersianDigits()}س" else "—"
                        canvas!!.drawText(durStr, curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                    }
                    6 -> { // وضعیت / Badge
                        val (bgColor, txtColor, text) = when {
                            row.isHoliday -> Triple(Color.rgb(254, 242, 242), Color.rgb(220, 38, 38), "تعطیل رسمی")
                            row.category == ShiftCategory.DAY -> Triple(Color.rgb(224, 242, 254), Color.rgb(3, 105, 161), "شیفت روز")
                            row.category == ShiftCategory.EVENING -> Triple(Color.rgb(254, 243, 199), Color.rgb(180, 83, 9), "شیفت عصر")
                            row.category == ShiftCategory.NIGHT -> Triple(Color.rgb(237, 233, 254), Color.rgb(109, 40, 217), "شیفت شب")
                            else -> Triple(Color.rgb(241, 245, 249), Color.rgb(100, 116, 139), "استراحت")
                        }

                        pillBgPaint.color = bgColor
                        pillTextPaint.color = txtColor

                        val badgeW = w - 12f
                        val badgeH = 13f
                        val badgeRect = RectF(curX - w + 6f, currentY + 3.5f, curX - 6f, currentY + 3.5f + badgeH)
                        canvas!!.drawRoundRect(badgeRect, 4f, 4f, pillBgPaint)
                        canvas!!.drawText(text, curX - (w / 2f), currentY + 12.5f, pillTextPaint)
                    }
                    7 -> { // رویداد / لاگ
                        val eventText = when {
                            row.hasOvertime -> "اضافه‌کاری"
                            row.hasLeave -> "مرخصی"
                            row.hasSwap -> "جابه‌جایی"
                            row.hasNote -> "دارای یادداشت"
                            row.extraNote.isNotEmpty() -> row.extraNote
                            else -> "—"
                        }
                        canvas!!.drawText(eventText, curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                    }
                }

                curX -= w
            }

            currentY += rowHeight
        }

        currentY += 16f

        // ─────────────────────────────────────────────────────────────────────────────
        // SECTION 4: OVERTIME RECORDS (If present)
        // ─────────────────────────────────────────────────────────────────────────────
        if (data.overtimeRecords.isNotEmpty()) {
            ensureSpace(80f)
            canvas!!.drawText("⏱ جدول اضافهکاری‌های ثبت‌شده", PAGE_WIDTH - MARGIN_X, currentY + 12f, sectionTitlePaint)
            currentY += 20f

            val otColWidths = floatArrayOf(35f, 85f, 75f, 75f, 75f, 194f)
            val otHeaders = arrayOf("ردیف", "تاریخ", "ساعت شروع", "ساعت پایان", "مدت", "توضیحات")

            // Header
            val hHeight = 20f
            var curX = PAGE_WIDTH - MARGIN_X
            for (c in otColWidths.indices) {
                val w = otColWidths[c]
                val r = RectF(curX - w, currentY, curX, currentY + hHeight)
                canvas!!.drawRect(r, tableHeaderBgPaint)
                canvas!!.drawRect(r, cardBorderPaint)
                canvas!!.drawText(otHeaders[c], curX - (w / 2f), currentY + 13.5f, tableHeaderTextPaint)
                curX -= w
            }
            currentY += hHeight

            for (idx in data.overtimeRecords.indices) {
                ensureSpace(rowHeight + 4f)
                val item = data.overtimeRecords[idx]
                val isEven = idx % 2 == 0
                val bg = if (isEven) tableRowEvenPaint else tableRowOddPaint

                val rRow = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + rowHeight)
                canvas!!.drawRect(rRow, bg)

                curX = PAGE_WIDTH - MARGIN_X
                for (c in otColWidths.indices) {
                    val w = otColWidths[c]
                    val cellR = RectF(curX - w, currentY, curX, currentY + rowHeight)
                    canvas!!.drawRect(cellR, cardBorderPaint)

                    val text = when (c) {
                        0 -> (idx + 1).toPersianDigits()
                        1 -> item.date.toPersianDigits()
                        2 -> item.startTime.toPersianDigits()
                        3 -> item.endTime.toPersianDigits()
                        4 -> "${(item.durationMinutes / 60).toPersianDigits()}س و ${(item.durationMinutes % 60).toPersianDigits()}د"
                        5 -> if (item.description.isNotBlank()) item.description else "—"
                        else -> ""
                    }
                    canvas!!.drawText(text, curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                    curX -= w
                }
                currentY += rowHeight
            }

            // Summary row
            val sumRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + 22f)
            canvas!!.drawRect(sumRect, cardBgPaint)
            canvas!!.drawRect(sumRect, cardBorderPaint)
            boldValuePaint.textAlign = Paint.Align.RIGHT
            canvas!!.drawText("مجموع اضافه‌کاری: ${data.formattedOvertimeDuration}", PAGE_WIDTH - MARGIN_X - 12f, currentY + 15f, boldValuePaint)
            currentY += 34f
        }

        // ─────────────────────────────────────────────────────────────────────────────
        // SECTION 5: LEAVE RECORDS (If present)
        // ─────────────────────────────────────────────────────────────────────────────
        if (data.leaveRecords.isNotEmpty()) {
            ensureSpace(80f)
            canvas!!.drawText("🌴 جدول مرخصی‌های ثبت‌شده", PAGE_WIDTH - MARGIN_X, currentY + 12f, sectionTitlePaint)
            currentY += 20f

            val lvColWidths = floatArrayOf(35f, 85f, 75f, 85f, 75f, 184f)
            val lvHeaders = arrayOf("ردیف", "تاریخ", "نوع مرخصی", "ساعت / بازه", "مدت", "توضیحات")

            val hHeight = 20f
            var curX = PAGE_WIDTH - MARGIN_X
            for (c in lvColWidths.indices) {
                val w = lvColWidths[c]
                val r = RectF(curX - w, currentY, curX, currentY + hHeight)
                canvas!!.drawRect(r, tableHeaderBgPaint)
                canvas!!.drawRect(r, cardBorderPaint)
                canvas!!.drawText(lvHeaders[c], curX - (w / 2f), currentY + 13.5f, tableHeaderTextPaint)
                curX -= w
            }
            currentY += hHeight

            for (idx in data.leaveRecords.indices) {
                ensureSpace(rowHeight + 4f)
                val item = data.leaveRecords[idx]
                val isEven = idx % 2 == 0
                val bg = if (isEven) tableRowEvenPaint else tableRowOddPaint

                val rRow = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + rowHeight)
                canvas!!.drawRect(rRow, bg)

                curX = PAGE_WIDTH - MARGIN_X
                for (c in lvColWidths.indices) {
                    val w = lvColWidths[c]
                    val cellR = RectF(curX - w, currentY, curX, currentY + rowHeight)
                    canvas!!.drawRect(cellR, cardBorderPaint)

                    val text = when (c) {
                        0 -> (idx + 1).toPersianDigits()
                        1 -> item.date.toPersianDigits()
                        2 -> if (item.isHourly) "ساعتی" else "روزانه"
                        3 -> if (item.startTime.isNotBlank()) "${item.startTime.toPersianDigits()} - ${item.endTime.toPersianDigits()}" else "تمام وقت"
                        4 -> if (item.isHourly) "${(item.durationMinutes / 60).toPersianDigits()}س و ${(item.durationMinutes % 60).toPersianDigits()}د" else "۱ روز"
                        5 -> if (item.description.isNotBlank()) item.description else "—"
                        else -> ""
                    }
                    canvas!!.drawText(text, curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                    curX -= w
                }
                currentY += rowHeight
            }

            val sumRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + 22f)
            canvas!!.drawRect(sumRect, cardBgPaint)
            canvas!!.drawRect(sumRect, cardBorderPaint)
            boldValuePaint.textAlign = Paint.Align.RIGHT
            canvas!!.drawText("مجموع مرخصی‌ها: ${data.formattedLeaveDuration}", PAGE_WIDTH - MARGIN_X - 12f, currentY + 15f, boldValuePaint)
            currentY += 34f
        }

        // ─────────────────────────────────────────────────────────────────────────────
        // SECTION 6: SHIFT SWAP RECORDS (If present)
        // ─────────────────────────────────────────────────────────────────────────────
        if (data.swapRecords.isNotEmpty()) {
            ensureSpace(80f)
            canvas!!.drawText("🔄 جدول جابه‌جایی‌های شیفت", PAGE_WIDTH - MARGIN_X, currentY + 12f, sectionTitlePaint)
            currentY += 20f

            val swColWidths = floatArrayOf(35f, 80f, 75f, 75f, 85f, 189f)
            val swHeaders = arrayOf("ردیف", "تاریخ", "شیفت اصلی", "شیفت جدید", "همکار", "توضیحات")

            val hHeight = 20f
            var curX = PAGE_WIDTH - MARGIN_X
            for (c in swColWidths.indices) {
                val w = swColWidths[c]
                val r = RectF(curX - w, currentY, curX, currentY + hHeight)
                canvas!!.drawRect(r, tableHeaderBgPaint)
                canvas!!.drawRect(r, cardBorderPaint)
                canvas!!.drawText(swHeaders[c], curX - (w / 2f), currentY + 13.5f, tableHeaderTextPaint)
                curX -= w
            }
            currentY += hHeight

            for (idx in data.swapRecords.indices) {
                ensureSpace(rowHeight + 4f)
                val item = data.swapRecords[idx]
                val isEven = idx % 2 == 0
                val bg = if (isEven) tableRowEvenPaint else tableRowOddPaint

                val rRow = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + rowHeight)
                canvas!!.drawRect(rRow, bg)

                curX = PAGE_WIDTH - MARGIN_X
                for (c in swColWidths.indices) {
                    val w = swColWidths[c]
                    val cellR = RectF(curX - w, currentY, curX, currentY + rowHeight)
                    canvas!!.drawRect(cellR, cardBorderPaint)

                    val text = when (c) {
                        0 -> (idx + 1).toPersianDigits()
                        1 -> item.date.toPersianDigits()
                        2 -> item.originalShift
                        3 -> item.newShift
                        4 -> item.coworkerName
                        5 -> if (item.description.isNotBlank()) item.description else "—"
                        else -> ""
                    }
                    canvas!!.drawText(text, curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                    curX -= w
                }
                currentY += rowHeight
            }
            currentY += 16f
        }

        // ─────────────────────────────────────────────────────────────────────────────
        // SECTION 7: TASKS & NOTES (If present)
        // ─────────────────────────────────────────────────────────────────────────────
        if (data.tasks.isNotEmpty() || data.notes.isNotEmpty()) {
            ensureSpace(80f)
            canvas!!.drawText("📝 یادداشت‌ها و وظایف ثبت‌شده در بازه", PAGE_WIDTH - MARGIN_X, currentY + 12f, sectionTitlePaint)
            currentY += 20f

            val tnColWidths = floatArrayOf(35f, 75f, 65f, 110f, 65f, 189f)
            val tnHeaders = arrayOf("ردیف", "تاریخ", "نوع", "عنوان", "وضعیت", "توضیحات و متن")

            val hHeight = 20f
            var curX = PAGE_WIDTH - MARGIN_X
            for (c in tnColWidths.indices) {
                val w = tnColWidths[c]
                val r = RectF(curX - w, currentY, curX, currentY + hHeight)
                canvas!!.drawRect(r, tableHeaderBgPaint)
                canvas!!.drawRect(r, cardBorderPaint)
                canvas!!.drawText(tnHeaders[c], curX - (w / 2f), currentY + 13.5f, tableHeaderTextPaint)
                curX -= w
            }
            currentY += hHeight

            var counter = 1
            for (task in data.tasks) {
                ensureSpace(rowHeight + 4f)
                val bg = if (counter % 2 == 0) tableRowEvenPaint else tableRowOddPaint
                val rRow = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + rowHeight)
                canvas!!.drawRect(rRow, bg)

                curX = PAGE_WIDTH - MARGIN_X
                for (c in tnColWidths.indices) {
                    val w = tnColWidths[c]
                    val cellR = RectF(curX - w, currentY, curX, currentY + rowHeight)
                    canvas!!.drawRect(cellR, cardBorderPaint)

                    val text = when (c) {
                        0 -> counter.toPersianDigits()
                        1 -> task.dueDate.toPersianDigits()
                        2 -> "وظیفه (${task.category})"
                        3 -> task.title
                        4 -> if (task.isCompleted) "انجام شده" else "در انتظار"
                        5 -> if (task.description.isNotBlank()) task.description else "—"
                        else -> ""
                    }
                    canvas!!.drawText(text, curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                    curX -= w
                }
                currentY += rowHeight
                counter++
            }

            for (note in data.notes) {
                ensureSpace(rowHeight + 4f)
                val bg = if (counter % 2 == 0) tableRowEvenPaint else tableRowOddPaint
                val rRow = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + rowHeight)
                canvas!!.drawRect(rRow, bg)

                curX = PAGE_WIDTH - MARGIN_X
                for (c in tnColWidths.indices) {
                    val w = tnColWidths[c]
                    val cellR = RectF(curX - w, currentY, curX, currentY + rowHeight)
                    canvas!!.drawRect(cellR, cardBorderPaint)

                    val text = when (c) {
                        0 -> counter.toPersianDigits()
                        1 -> note.date.toPersianDigits()
                        2 -> "یادداشت"
                        3 -> "یادداشت روز"
                        4 -> "ثبت شده"
                        5 -> note.text
                        else -> ""
                    }
                    canvas!!.drawText(text, curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                    curX -= w
                }
                currentY += rowHeight
                counter++
            }
            currentY += 16f
        }

        // ─────────────────────────────────────────────────────────────────────────────
        // SECTION 7.5: SHIFT LOGBOOK & REPORTS (If present)
        // ─────────────────────────────────────────────────────────────────────────────
        if (data.shiftReports.isNotEmpty()) {
            ensureSpace(80f)
            canvas!!.drawText("📋 دفترچه گزارش‌های ثبت‌شده شیفت", PAGE_WIDTH - MARGIN_X, currentY + 12f, sectionTitlePaint)
            currentY += 20f

            val repColWidths = floatArrayOf(35f, 75f, 100f, 110f, 219f)
            val repHeaders = arrayOf("ردیف", "تاریخ", "عنوان گزارش", "همکاران / شیفت", "شرح وقایع و اقدامات")

            val hHeight = 20f
            var curX = PAGE_WIDTH - MARGIN_X
            for (c in repColWidths.indices) {
                val w = repColWidths[c]
                val r = RectF(curX - w, currentY, curX, currentY + hHeight)
                canvas!!.drawRect(r, tableHeaderBgPaint)
                canvas!!.drawRect(r, cardBorderPaint)
                canvas!!.drawText(repHeaders[c], curX - (w / 2f), currentY + 13.5f, tableHeaderTextPaint)
                curX -= w
            }
            currentY += hHeight

            var counter = 1
            for (report in data.shiftReports) {
                ensureSpace(rowHeight + 4f)
                val bg = if (counter % 2 == 0) tableRowEvenPaint else tableRowOddPaint
                val rRow = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + rowHeight)
                canvas!!.drawRect(rRow, bg)

                curX = PAGE_WIDTH - MARGIN_X
                for (c in repColWidths.indices) {
                    val w = repColWidths[c]
                    val cellR = RectF(curX - w, currentY, curX, currentY + rowHeight)
                    canvas!!.drawRect(cellR, cardBorderPaint)

                    val text = when (c) {
                        0 -> counter.toPersianDigits()
                        1 -> report.date.toPersianDigits()
                        2 -> report.title.ifBlank { "گزارش شیفت" }
                        3 -> if (report.colleagues.isNotBlank()) report.colleagues else "—"
                        4 -> if (report.eventsDescription.isNotBlank()) report.eventsDescription else "—"
                        else -> ""
                    }
                    canvas!!.drawText(text, curX - (w / 2f), currentY + 13.5f, tableCellTextPaint)
                    curX -= w
                }
                currentY += rowHeight
                counter++
            }
            currentY += 16f
        }

        // ─────────────────────────────────────────────────────────────────────────────
        // SECTION 8: FINAL SUMMARY & APPROVAL BOX
        // ─────────────────────────────────────────────────────────────────────────────
        ensureSpace(120f)
        val summaryCardH = 100f
        val summaryCardRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + summaryCardH)
        canvas!!.drawRoundRect(summaryCardRect, 8f, 8f, cardBgPaint)
        canvas!!.drawRoundRect(summaryCardRect, 8f, 8f, cardBorderPaint)

        boldValuePaint.textAlign = Paint.Align.RIGHT
        canvas!!.drawText("📋 خلاصه نهایی و گواهی گزارش کارکرد", PAGE_WIDTH - MARGIN_X - 14f, currentY + 22f, boldValuePaint)

        labelPaint.textAlign = Paint.Align.RIGHT
        val summaryDesc = "این گزارش به صورت کاملاً آفلاین بر اساس تنظیمات نوبت‌کاری، تقویم شمسی و رویدادهای ثبت‌شده تولید گردیده است."
        canvas!!.drawText(summaryDesc, PAGE_WIDTH - MARGIN_X - 14f, currentY + 40f, labelPaint)

        // Signatures area
        val signatureY = currentY + 68f
        val sigLinePaint = Paint().apply {
            color = Color.rgb(148, 163, 184)
            strokeWidth = 1f
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(4f, 4f), 0f)
            isAntiAlias = true
        }

        // Right signature: Employee
        canvas!!.drawLine(PAGE_WIDTH - MARGIN_X - 180f, signatureY + 15f, PAGE_WIDTH - MARGIN_X - 20f, signatureY + 15f, sigLinePaint)
        labelPaint.textAlign = Paint.Align.CENTER
        canvas!!.drawText("امضای کارمند / ثبت‌کننده", PAGE_WIDTH - MARGIN_X - 100f, signatureY + 26f, labelPaint)

        // Left signature: Supervisor
        canvas!!.drawLine(MARGIN_X + 20f, signatureY + 15f, MARGIN_X + 180f, signatureY + 15f, sigLinePaint)
        canvas!!.drawText("تأیید سرپرست / امور اداری", MARGIN_X + 100f, signatureY + 26f, labelPaint)

        // Finalize last page
        finishPage()

        // Write document to stream
        document.writeTo(outputStream)
        document.close()
    }

    /**
     * Generates a dedicated single Shift Report document as an official printable A4 sheet.
     */
    fun generateSingleShiftReportPdf(
        context: Context,
        report: com.example.data.local.entities.ShiftReportEntity,
        patternName: String,
        outputStream: OutputStream
    ) {
        val yekanTypeface = try {
            ResourcesCompat.getFont(context, R.font.yekan) ?: Typeface.DEFAULT
        } catch (e: Exception) {
            Typeface.DEFAULT
        }
        val yekanBoldTypeface = Typeface.create(yekanTypeface, Typeface.BOLD)

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        // Header Paints
        val headerBgPaint = Paint().apply {
            color = Color.rgb(15, 23, 42) // Slate 900
            isAntiAlias = true
        }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            typeface = yekanBoldTypeface
            textSize = 15f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val subTitlePaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            typeface = yekanTypeface
            textSize = 9.5f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val cardBgPaint = Paint().apply {
            color = Color.rgb(248, 250, 252)
            isAntiAlias = true
        }
        val cardBorderPaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            style = Paint.Style.STROKE
            strokeWidth = 1f
            isAntiAlias = true
        }
        val labelPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            typeface = yekanTypeface
            textSize = 9.5f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val valuePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            typeface = yekanBoldTypeface
            textSize = 10.5f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val textPaint = TextPaint().apply {
            color = Color.rgb(30, 41, 59)
            typeface = yekanTypeface
            textSize = 10f
            isAntiAlias = true
        }

        // Header Background
        val headerRect = RectF(MARGIN_X, MARGIN_X, PAGE_WIDTH - MARGIN_X, MARGIN_X + 60f)
        canvas.drawRoundRect(headerRect, 10f, 10f, headerBgPaint)
        canvas.drawText("برگه رسمی گزارش و رویدادهای شیفت کاری", PAGE_WIDTH - MARGIN_X - 16f, MARGIN_X + 25f, titlePaint)
        canvas.drawText("اپلیکیشن نوبت‌کاری شیفت‌نگار • الگوی کاری: $patternName", PAGE_WIDTH - MARGIN_X - 16f, MARGIN_X + 44f, subTitlePaint)

        var curY = MARGIN_X + 75f

        // Info Card (Date, Title, Colleagues)
        val infoCardH = 75f
        val infoRect = RectF(MARGIN_X, curY, PAGE_WIDTH - MARGIN_X, curY + infoCardH)
        canvas.drawRoundRect(infoRect, 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(infoRect, 8f, 8f, cardBorderPaint)

        // Row 1: Title & Date
        canvas.drawText("عنوان گزارش:", PAGE_WIDTH - MARGIN_X - 14f, curY + 20f, labelPaint)
        canvas.drawText(report.title.ifBlank { "گزارش شیفت" }, PAGE_WIDTH - MARGIN_X - 80f, curY + 20f, valuePaint)

        canvas.drawText("تاریخ شیفت:", PAGE_WIDTH - MARGIN_X - 300f, curY + 20f, labelPaint)
        canvas.drawText(report.date.toPersianDigits(), PAGE_WIDTH - MARGIN_X - 365f, curY + 20f, valuePaint)

        // Row 2: Colleagues
        canvas.drawText("همکاران / تحویل‌گیرنده:", PAGE_WIDTH - MARGIN_X - 14f, curY + 48f, labelPaint)
        val collText = if (report.colleagues.isNotBlank()) report.colleagues else "ثبت نشده"
        canvas.drawText(collText, PAGE_WIDTH - MARGIN_X - 120f, curY + 48f, valuePaint)

        curY += infoCardH + 15f

        // Events & Actions Card
        val eventsTitlePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            typeface = yekanBoldTypeface
            textSize = 11.5f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        canvas.drawText("📝 شرح وقایع، وظایف و اقدامات شیفت:", PAGE_WIDTH - MARGIN_X, curY + 12f, eventsTitlePaint)
        curY += 20f

        val eventsText = if (report.eventsDescription.isNotBlank()) report.eventsDescription else "موردی ثبت نشده است."
        val eventsLayout = StaticLayout.Builder.obtain(eventsText, 0, eventsText.length, textPaint, PRINTABLE_WIDTH.toInt() - 28)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(3f, 1.15f)
            .build()

        val eventsBoxH = (eventsLayout.height + 24f).coerceAtLeast(80f)
        val eventsRect = RectF(MARGIN_X, curY, PAGE_WIDTH - MARGIN_X, curY + eventsBoxH)
        canvas.drawRoundRect(eventsRect, 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(eventsRect, 8f, 8f, cardBorderPaint)

        canvas.save()
        canvas.translate(MARGIN_X + 14f, curY + 12f)
        eventsLayout.draw(canvas)
        canvas.restore()

        curY += eventsBoxH + 15f

        // Incidents Card (if present or empty box)
        if (report.incidentsDescription.isNotBlank()) {
            val incidentTitlePaint = Paint().apply {
                color = Color.rgb(185, 28, 28)
                typeface = yekanBoldTypeface
                textSize = 11.5f
                textAlign = Paint.Align.RIGHT
                isAntiAlias = true
            }
            canvas.drawText("⚠️ گزارش حوادث، خرابی یا معایب:", PAGE_WIDTH - MARGIN_X, curY + 12f, incidentTitlePaint)
            curY += 20f

            val incPaint = TextPaint().apply {
                color = Color.rgb(153, 27, 27)
                typeface = yekanTypeface
                textSize = 10f
                isAntiAlias = true
            }
            val incLayout = StaticLayout.Builder.obtain(report.incidentsDescription, 0, report.incidentsDescription.length, incPaint, PRINTABLE_WIDTH.toInt() - 28)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(3f, 1.15f)
                .build()

            val incBoxH = (incLayout.height + 24f).coerceAtLeast(60f)
            val incBgPaint = Paint().apply {
                color = Color.rgb(254, 242, 242) // Light Red
                isAntiAlias = true
            }
            val incBorderPaint = Paint().apply {
                color = Color.rgb(254, 202, 202)
                style = Paint.Style.STROKE
                strokeWidth = 1f
                isAntiAlias = true
            }
            val incRect = RectF(MARGIN_X, curY, PAGE_WIDTH - MARGIN_X, curY + incBoxH)
            canvas.drawRoundRect(incRect, 8f, 8f, incBgPaint)
            canvas.drawRoundRect(incRect, 8f, 8f, incBorderPaint)

            canvas.save()
            canvas.translate(MARGIN_X + 14f, curY + 12f)
            incLayout.draw(canvas)
            canvas.restore()

            curY += incBoxH + 20f
        }

        // Signatures Box at bottom
        val sigCardH = 80f
        val sigCardY = PAGE_HEIGHT - MARGIN_X - sigCardH
        val sigRect = RectF(MARGIN_X, sigCardY, PAGE_WIDTH - MARGIN_X, sigCardY + sigCardH)
        canvas.drawRoundRect(sigRect, 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(sigRect, 8f, 8f, cardBorderPaint)

        val sigLinePaint = Paint().apply {
            color = Color.rgb(148, 163, 184)
            strokeWidth = 1f
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(4f, 4f), 0f)
            isAntiAlias = true
        }

        // Right signature: Submitter
        canvas.drawLine(PAGE_WIDTH - MARGIN_X - 180f, sigCardY + 45f, PAGE_WIDTH - MARGIN_X - 20f, sigCardY + 45f, sigLinePaint)
        labelPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("امضای تحویل‌دهنده شیفت", PAGE_WIDTH - MARGIN_X - 100f, sigCardY + 58f, labelPaint)

        // Left signature: Receiver
        canvas.drawLine(MARGIN_X + 20f, sigCardY + 45f, MARGIN_X + 180f, sigCardY + 45f, sigLinePaint)
        canvas.drawText("امضای تحویل‌گیرنده / سرپرست", MARGIN_X + 100f, sigCardY + 58f, labelPaint)

        document.finishPage(page)
        document.writeTo(outputStream)
        document.close()
    }

    /**
     * Generates a complete Shift Reports Logbook booklet containing all recorded reports.
     */
    fun generateShiftReportsLogbookPdf(
        context: Context,
        reports: List<com.example.data.local.entities.ShiftReportEntity>,
        patternName: String,
        outputStream: OutputStream
    ) {
        val yekanTypeface = try {
            ResourcesCompat.getFont(context, R.font.yekan) ?: Typeface.DEFAULT
        } catch (e: Exception) {
            Typeface.DEFAULT
        }
        val yekanBoldTypeface = Typeface.create(yekanTypeface, Typeface.BOLD)

        val document = PdfDocument()
        var pageNumber = 1
        var currentPage: PdfDocument.Page? = null
        var canvas: Canvas? = null
        var currentY = MARGIN_X

        fun finishCurrentPage() {
            currentPage?.let { document.finishPage(it) }
            currentPage = null
            canvas = null
        }

        fun startNewPage() {
            finishCurrentPage()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            currentPage = document.startPage(pageInfo)
            canvas = currentPage!!.canvas
            currentY = MARGIN_X

            // Header bar
            val headerBg = Paint().apply {
                color = Color.rgb(15, 23, 42)
                isAntiAlias = true
            }
            val r = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + 42f)
            canvas!!.drawRoundRect(r, 8f, 8f, headerBg)

            val tPaint = Paint().apply {
                color = Color.WHITE
                typeface = yekanBoldTypeface
                textSize = 13f
                textAlign = Paint.Align.RIGHT
                isAntiAlias = true
            }
            canvas!!.drawText("دفترچه جامع گزارش‌ها و رویدادهای شیفت کاری", PAGE_WIDTH - MARGIN_X - 14f, currentY + 24f, tPaint)

            val pPaint = Paint().apply {
                color = Color.rgb(203, 213, 225)
                typeface = yekanTypeface
                textSize = 9f
                textAlign = Paint.Align.LEFT
                isAntiAlias = true
            }
            canvas!!.drawText("صفحه ${pageNumber.toPersianDigits()}", MARGIN_X + 14f, currentY + 24f, pPaint)

            currentY += 56f
            pageNumber++
        }

        fun ensureSpace(needed: Float) {
            if (canvas == null || currentY + needed > BOTTOM_LIMIT) {
                startNewPage()
            }
        }

        val cardBgPaint = Paint().apply {
            color = Color.rgb(248, 250, 252)
            isAntiAlias = true
        }
        val cardBorderPaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            style = Paint.Style.STROKE
            strokeWidth = 1f
            isAntiAlias = true
        }
        val reportTitlePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            typeface = yekanBoldTypeface
            textSize = 11.5f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val metaPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            typeface = yekanTypeface
            textSize = 9.5f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val textPaint = TextPaint().apply {
            color = Color.rgb(30, 41, 59)
            typeface = yekanTypeface
            textSize = 9.5f
            isAntiAlias = true
        }

        startNewPage()

        val sortedReports = reports.sortedByDescending { it.date }
        for ((idx, report) in sortedReports.withIndex()) {
            val eventsText = if (report.eventsDescription.isNotBlank()) report.eventsDescription else "بدون شرح وقایع"
            val eventsLayout = StaticLayout.Builder.obtain(eventsText, 0, eventsText.length, textPaint, PRINTABLE_WIDTH.toInt() - 24)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(2f, 1.1f)
                .build()

            val estimatedHeight = 50f + eventsLayout.height + (if (report.incidentsDescription.isNotBlank()) 45f else 0f) + 12f
            ensureSpace(estimatedHeight)

            val boxRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + estimatedHeight)
            canvas!!.drawRoundRect(boxRect, 8f, 8f, cardBgPaint)
            canvas!!.drawRoundRect(boxRect, 8f, 8f, cardBorderPaint)

            // Title & Index & Date
            val numStr = (idx + 1).toPersianDigits()
            val headerText = "$numStr. ${report.title.ifBlank { "گزارش شیفت" }} • تاریخ: ${report.date.toPersianDigits()}"
            canvas!!.drawText(headerText, PAGE_WIDTH - MARGIN_X - 12f, currentY + 18f, reportTitlePaint)

            if (report.colleagues.isNotBlank()) {
                canvas!!.drawText("همکاران: ${report.colleagues}", PAGE_WIDTH - MARGIN_X - 12f, currentY + 34f, metaPaint)
            }

            var innerY = currentY + (if (report.colleagues.isNotBlank()) 42f else 28f)
            canvas!!.save()
            canvas!!.translate(MARGIN_X + 12f, innerY)
            eventsLayout.draw(canvas!!)
            canvas!!.restore()

            innerY += eventsLayout.height + 6f
            if (report.incidentsDescription.isNotBlank()) {
                val incPaint = Paint().apply {
                    color = Color.rgb(185, 28, 28)
                    typeface = yekanTypeface
                    textSize = 9f
                    textAlign = Paint.Align.RIGHT
                    isAntiAlias = true
                }
                canvas!!.drawText("⚠️ حوادث/معایب: ${report.incidentsDescription}", PAGE_WIDTH - MARGIN_X - 12f, innerY + 12f, incPaint)
            }

            currentY += estimatedHeight + 10f
        }

        finishCurrentPage()
        document.writeTo(outputStream)
        document.close()
    }
}
