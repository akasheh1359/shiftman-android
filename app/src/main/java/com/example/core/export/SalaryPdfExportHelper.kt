package com.example.core.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.salary.SalaryFormatter
import com.example.core.salary.SalaryInput
import com.example.core.salary.SalaryResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object SalaryPdfExportHelper {

    private const val PAGE_WIDTH = 595 // A4 width (points)
    private const val PAGE_HEIGHT = 842 // A4 height (points)
    private const val MARGIN_X = 28f

    suspend fun generateAndShareSalaryPdf(
        context: Context,
        year: Int,
        month: Int,
        input: SalaryInput,
        result: SalaryResult
    ) = withContext(Dispatchers.IO) {
        val pdfFile = generateSalaryPdfFile(context, year, month, input, result)
        sharePdfFile(context, pdfFile, "اشتراک‌گذاری فیش حقوقی PDF")
    }

    suspend fun generateSalaryPdfFile(
        context: Context,
        year: Int,
        month: Int,
        input: SalaryInput,
        result: SalaryResult
    ): File = withContext(Dispatchers.IO) {
        val reportsDir = File(context.cacheDir, "reports").apply { if (!exists()) mkdirs() }
        val file = File(reportsDir, "salary_payslip_${year}_${month}_${System.currentTimeMillis()}.pdf")

        val yekanTypeface = try {
            ResourcesCompat.getFont(context, R.font.yekan) ?: Typeface.DEFAULT
        } catch (e: Exception) {
            Typeface.DEFAULT
        }
        val yekanBold = Typeface.create(yekanTypeface, Typeface.BOLD)

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        var currentY = 0f

        // 1. Header Banner
        val headerHeight = 70f
        val headerBg = Paint().apply {
            color = Color.rgb(30, 41, 59) // Slate 800
            isAntiAlias = true
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), headerHeight, headerBg)

        val titlePaint = Paint().apply {
            color = Color.WHITE
            typeface = yekanBold
            textSize = 16f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            typeface = yekanTypeface
            textSize = 10f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        val monthName = JalaliDate(year, month, 1).monthName
        canvas.drawText("فیش حقوق و دستمزد ماهانه - ${monthName} ${year.toString().toPersianDigits()}", PAGE_WIDTH - MARGIN_X, 30f, titlePaint)
        canvas.drawText("سامانه مدیریت و محاسبات شیفت‌نگار (بر اساس قانون کار)", PAGE_WIDTH - MARGIN_X, 50f, subtitlePaint)

        currentY = headerHeight + 20f

        // Helper Paint objects
        val sectionTitlePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            typeface = yekanBold
            textSize = 12f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        val labelPaint = Paint().apply {
            color = Color.rgb(71, 85, 105)
            typeface = yekanTypeface
            textSize = 10f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }

        val valuePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            typeface = yekanBold
            textSize = 10f
            textAlign = Paint.Align.LEFT
            isAntiAlias = true
        }

        val borderPaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            style = Paint.Style.STROKE
            strokeWidth = 1f
            isAntiAlias = true
        }

        val bgCardPaint = Paint().apply {
            color = Color.rgb(248, 250, 252)
            isAntiAlias = true
        }

        fun drawSectionBox(
            title: String,
            items: List<Pair<String, String>>,
            startY: Float
        ): Float {
            val rowHeight = 22f
            val boxHeight = 30f + (items.size * rowHeight)
            val rect = RectF(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + boxHeight)

            canvas.drawRoundRect(rect, 8f, 8f, bgCardPaint)
            canvas.drawRoundRect(rect, 8f, 8f, borderPaint)

            canvas.drawText(title, PAGE_WIDTH - MARGIN_X - 12f, startY + 20f, sectionTitlePaint)

            var y = startY + 42f
            items.forEach { (label, value) ->
                canvas.drawText(label, PAGE_WIDTH - MARGIN_X - 16f, y, labelPaint)
                canvas.drawText(value, MARGIN_X + 16f, y, valuePaint)
                y += rowHeight
            }

            return startY + boxHeight + 14f
        }

        // Section 1: Allowances
        val allowancesItems = mutableListOf<Pair<String, String>>()
        allowancesItems.add("حقوق پایه ماهانه" to SalaryFormatter.formatToman(result.baseSalary))
        allowancesItems.add("حق مسکن" to SalaryFormatter.formatToman(input.housingAllowance))
        allowancesItems.add("بن کارگری" to SalaryFormatter.formatToman(input.workerAllowance))
        if (input.marriageAllowance > 0) allowancesItems.add("حق تأهل" to SalaryFormatter.formatToman(input.marriageAllowance))
        if (input.childAllowance > 0) allowancesItems.add("حق اولاد" to SalaryFormatter.formatToman(input.childAllowance))
        if (input.otherAllowances > 0) allowancesItems.add("سایر مزایا" to SalaryFormatter.formatToman(input.otherAllowances))
        input.customAllowances.forEach {
            allowancesItems.add(it.title to SalaryFormatter.formatToman(it.amount))
        }
        allowancesItems.add("مجموع مزایای جانبی" to SalaryFormatter.formatToman(result.totalAllowances))

        currentY = drawSectionBox("۱. حقوق پایه و مزایای قانونی", allowancesItems, currentY)

        // Section 2: Performance & Shifts
        val performanceItems = mutableListOf<Pair<String, String>>()
        performanceItems.add("نرخ پایه ساعتی (مبنا)" to SalaryFormatter.formatToman(result.hourlyRate))
        if (result.shiftPremiumAmount > 0) {
            performanceItems.add("فوق‌العاده نوبت کاری (${input.shiftPremiumPercent.toString().toPersianDigits()}٪)" to SalaryFormatter.formatToman(result.shiftPremiumAmount))
        }
        if (result.overtimeAmount > 0) {
            performanceItems.add("اضافه کاری (${input.overtimeHours.toString().toPersianDigits()} ساعت)" to SalaryFormatter.formatToman(result.overtimeAmount))
        }
        if (result.nightWorkAmount > 0) {
            performanceItems.add("شب‌کاری (${input.nightHours.toString().toPersianDigits()} ساعت)" to SalaryFormatter.formatToman(result.nightWorkAmount))
        }
        if (result.holidayWorkAmount > 0) {
            performanceItems.add("تعطیل‌کاری (${input.holidayWorkHours.toString().toPersianDigits()} ساعت)" to SalaryFormatter.formatToman(result.holidayWorkAmount))
        }
        performanceItems.add("جمع ناخالص پرداختی (حقوق ناخالص)" to SalaryFormatter.formatToman(result.grossSalary))

        currentY = drawSectionBox("۲. کارکرد، نوبت‌کاری و مزایای متغیر", performanceItems, currentY)

        // Section 3: Deductions
        val deductionsItems = mutableListOf<Pair<String, String>>()
        if (result.insuranceAmount > 0) deductionsItems.add("بیمه سهم کارگر (${input.insurancePercent.toString().toPersianDigits()}٪)" to "- ${SalaryFormatter.formatToman(result.insuranceAmount)}")
        if (result.taxAmount > 0) deductionsItems.add("مالیات حقوق (${input.taxPercent.toString().toPersianDigits()}٪)" to "- ${SalaryFormatter.formatToman(result.taxAmount)}")
        if (input.salaryAdvance > 0) deductionsItems.add("مساعده دریافتی" to "- ${SalaryFormatter.formatToman(input.salaryAdvance)}")
        if (input.loanDeduction > 0) deductionsItems.add("اقساط وام و صندوق" to "- ${SalaryFormatter.formatToman(input.loanDeduction)}")
        if (input.otherDeductions > 0) deductionsItems.add("سایر کسورات" to "- ${SalaryFormatter.formatToman(input.otherDeductions)}")
        deductionsItems.add("مجموع کل کسورات" to "- ${SalaryFormatter.formatToman(result.totalDeductions)}")

        currentY = drawSectionBox("۳. کسورات قانونی و اختیاری", deductionsItems, currentY)

        // Section 4: Highlight Net Payable Box
        val netBoxHeight = 50f
        val netRect = RectF(MARGIN_X, currentY, PAGE_WIDTH - MARGIN_X, currentY + netBoxHeight)
        val netBg = Paint().apply {
            color = Color.rgb(236, 253, 245) // Emerald 50
            isAntiAlias = true
        }
        val netBorder = Paint().apply {
            color = Color.rgb(16, 185, 129) // Emerald 500
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            isAntiAlias = true
        }
        val netTitlePaint = Paint().apply {
            color = Color.rgb(4, 120, 87)
            typeface = yekanBold
            textSize = 13f
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val netValuePaint = Paint().apply {
            color = Color.rgb(4, 120, 87)
            typeface = yekanBold
            textSize = 15f
            textAlign = Paint.Align.LEFT
            isAntiAlias = true
        }

        canvas.drawRoundRect(netRect, 10f, 10f, netBg)
        canvas.drawRoundRect(netRect, 10f, 10f, netBorder)
        canvas.drawText("حقوق خالص قابل دریافت:", PAGE_WIDTH - MARGIN_X - 16f, currentY + 31f, netTitlePaint)
        canvas.drawText(SalaryFormatter.formatToman(result.netSalary), MARGIN_X + 16f, currentY + 31f, netValuePaint)

        currentY += netBoxHeight + 20f

        // Footer Note
        val footerPaint = Paint().apply {
            color = Color.rgb(148, 163, 184)
            typeface = yekanTypeface
            textSize = 8.5f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText("این فیش به صورت هوشمند توسط اپلیکیشن شیفت‌نگار صادر گردیده است.", PAGE_WIDTH / 2f, PAGE_HEIGHT - 35f, footerPaint)

        document.finishPage(page)

        FileOutputStream(file).use { os ->
            document.writeTo(os)
        }
        document.close()

        file
    }

    private fun sharePdfFile(context: Context, file: File, title: String) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
