package com.example.core.export

import com.example.core.calendar.toPersianDigits
import com.example.core.shift.ShiftCategory
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Pure Kotlin, zero-dependency, ultra-fast OpenXML (.xlsx) Workbook Generator.
 * Generates standards-compliant Excel workbooks with RTL sheets, freeze panes, styled headers,
 * auto-column widths, and complete multi-sheet breakdowns for Shift Man reports.
 */
object ExcelReportGenerator {

    fun generateExcel(data: ReportExportData, outputStream: OutputStream) {
        val zip = ZipOutputStream(outputStream)

        // 1. [Content_Types].xml
        writeZipEntry(zip, "[Content_Types].xml", buildContentTypesXml())

        // 2. _rels/.rels
        writeZipEntry(zip, "_rels/.rels", buildRootRelsXml())

        // 3. xl/_rels/workbook.xml.rels
        writeZipEntry(zip, "xl/_rels/workbook.xml.rels", buildWorkbookRelsXml())

        // 4. xl/workbook.xml
        writeZipEntry(zip, "xl/workbook.xml", buildWorkbookXml())

        // 5. xl/styles.xml
        writeZipEntry(zip, "xl/styles.xml", buildStylesXml())

        // 6. Sheets:
        // Sheet 1: خلاصه (Summary)
        writeZipEntry(zip, "xl/worksheets/sheet1.xml", buildSummarySheetXml(data))

        // Sheet 2: شیفت‌ها (Shifts)
        writeZipEntry(zip, "xl/worksheets/sheet2.xml", buildShiftsSheetXml(data))

        // Sheet 3: اضافه‌کاری (Overtime)
        writeZipEntry(zip, "xl/worksheets/sheet3.xml", buildOvertimeSheetXml(data))

        // Sheet 4: مرخصی (Leaves)
        writeZipEntry(zip, "xl/worksheets/sheet4.xml", buildLeavesSheetXml(data))

        // Sheet 5: جابه‌جایی شیفت (Swaps)
        writeZipEntry(zip, "xl/worksheets/sheet5.xml", buildSwapsSheetXml(data))

        // Sheet 6: یادداشت‌ها و وظایف (Notes & Tasks)
        writeZipEntry(zip, "xl/worksheets/sheet6.xml", buildNotesTasksSheetXml(data))

        // Sheet 7: لاگ و گزارشات روزانه (Daily Logs)
        writeZipEntry(zip, "xl/worksheets/sheet7.xml", buildDailyLogsSheetXml(data))

        zip.finish()
        zip.flush()
    }

    private fun writeZipEntry(zip: ZipOutputStream, path: String, content: String) {
        val entry = ZipEntry(path)
        zip.putNextEntry(entry)
        val bytes = content.toByteArray(StandardCharsets.UTF_8)
        zip.write(bytes)
        zip.closeEntry()
    }

    private fun escapeXml(str: String?): String {
        if (str == null) return ""
        val sb = StringBuilder()
        for (c in str) {
            when (c) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&apos;")
                else -> {
                    if (c.code < 0x20 && c != '\t' && c != '\r' && c != '\n') {
                        // ignore control characters
                    } else {
                        sb.append(c)
                    }
                }
            }
        }
        return sb.toString()
    }

    private fun buildContentTypesXml(): String {
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet3.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet4.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet5.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet6.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet7.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""
    }

    private fun buildRootRelsXml(): String {
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
    }

    private fun buildWorkbookRelsXml(): String {
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rIdStyles" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet3.xml"/>
  <Relationship Id="rId4" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet4.xml"/>
  <Relationship Id="rId5" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet5.xml"/>
  <Relationship Id="rId6" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet6.xml"/>
  <Relationship Id="rId7" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet7.xml"/>
</Relationships>"""
    }

    private fun buildWorkbookXml(): String {
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="خلاصه" sheetId="1" r:id="rId1"/>
    <sheet name="شیفت‌ها" sheetId="2" r:id="rId2"/>
    <sheet name="اضافه‌کاری" sheetId="3" r:id="rId3"/>
    <sheet name="مرخصی" sheetId="4" r:id="rId4"/>
    <sheet name="جابه‌جایی شیفت" sheetId="5" r:id="rId5"/>
    <sheet name="یادداشت‌ها و وظایف" sheetId="6" r:id="rId6"/>
    <sheet name="لاگ و حوادث شیفت" sheetId="7" r:id="rId7"/>
  </sheets>
</workbook>"""
    }

    private fun buildStylesXml(): String {
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="4">
    <font><sz val="11"/><name val="Segoe UI"/></font>
    <font><b/><sz val="11"/><name val="Segoe UI"/></font>
    <font><b/><sz val="14"/><color rgb="FF1E293B"/><name val="Segoe UI"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Segoe UI"/></font>
  </fonts>
  <fills count="9">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF1E293B"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFF8FAFC"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFE0F2FE"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFFEF3C7"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFEDE9FE"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFFEE2E2"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFE2E8F0"/></patternFill></fill>
  </fills>
  <borders count="2">
    <border><left/><right/><top/><bottom/><diagonal/></border>
    <border>
      <left style="thin"><color rgb="FFCBD5E1"/></left>
      <right style="thin"><color rgb="FFCBD5E1"/></right>
      <top style="thin"><color rgb="FFCBD5E1"/></top>
      <bottom style="thin"><color rgb="FFCBD5E1"/></bottom>
      <diagonal/>
    </border>
  </borders>
  <cellStyleXfs count="1">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="13">
    <!-- 0: Default -->
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <!-- 1: Title (Bold 14pt, Centered, Fill 8) -->
    <xf numFmtId="0" fontId="2" fillId="8" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center"/>
    </xf>
    <!-- 2: Header (White Bold, Dark Slate Fill, Centered) -->
    <xf numFmtId="0" fontId="3" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center"/>
    </xf>
    <!-- 3: Standard Cell Right -->
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1" applyAlignment="1">
      <alignment horizontal="right" vertical="center"/>
    </xf>
    <!-- 4: Centered Cell -->
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center"/>
    </xf>
    <!-- 5: Bold Centered Cell -->
    <xf numFmtId="0" fontId="1" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center"/>
    </xf>
    <!-- 6: Zebra Alternate Cell -->
    <xf numFmtId="0" fontId="0" fillId="3" borderId="1" xfId="0" applyFill="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center"/>
    </xf>
    <!-- 7: Day Shift Pill Cell -->
    <xf numFmtId="0" fontId="1" fillId="4" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center"/>
    </xf>
    <!-- 8: Evening Shift Pill Cell -->
    <xf numFmtId="0" fontId="1" fillId="5" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center"/>
    </xf>
    <!-- 9: Night Shift Pill Cell -->
    <xf numFmtId="0" fontId="1" fillId="6" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center"/>
    </xf>
    <!-- 10: Rest Pill Cell -->
    <xf numFmtId="0" fontId="1" fillId="7" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center"/>
    </xf>
    <!-- 11: Summary Key Cell -->
    <xf numFmtId="0" fontId="1" fillId="8" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="right" vertical="center"/>
    </xf>
    <!-- 12: Summary Value Cell -->
    <xf numFmtId="0" fontId="1" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center"/>
    </xf>
  </cellXfs>
</styleSheet>"""
    }

    private fun buildSummarySheetXml(data: ReportExportData): String {
        val rows = StringBuilder()
        var r = 1

        // Title row
        rows.append("""<row r="$r" ht="30" customHeight="1">
  <c r="A$r" s="1" t="inlineStr"><is><t>${escapeXml("گزارش جامع نوبت‌کاری و کارکرد - اپلیکیشن شیفت‌نگار")}</t></is></c>
  <c r="B$r" s="1" t="inlineStr"><is><t></t></is></c>
</row>""")
        r++

        fun addSummaryPair(key: String, value: String) {
            rows.append("""<row r="$r" ht="22" customHeight="1">
  <c r="A$r" s="11" t="inlineStr"><is><t>${escapeXml(key)}</t></is></c>
  <c r="B$r" s="12" t="inlineStr"><is><t>${escapeXml(value)}</t></is></c>
</row>""")
            r++
        }

        addSummaryPair("نام الگو / شرکت", data.companyOrPatternName)
        addSummaryPair("نوع نوبت‌کاری", "${data.shiftTypeName} (گروه ${data.shiftGroupCode})")
        addSummaryPair("بازه گزارش", data.dateRangeText)
        addSummaryPair("تاریخ صدور گزارش", data.generatedAtJalali.toPersianDigits())
        addSummaryPair("کل روزهای دوره", "${data.totalCalculatedDays.toPersianDigits()} روز")
        addSummaryPair("تعداد روزهای کاری", "${data.totalWorkDays.toPersianDigits()} روز")
        addSummaryPair("تعداد روزهای استراحت", "${data.totalRestDays.toPersianDays()} روز")
        addSummaryPair("شیفت روز (صبح)", "${data.summary.dayShiftCount.toPersianDigits()} روز")
        addSummaryPair("شیفت عصر", "${data.summary.eveningShiftCount.toPersianDigits()} روز")
        addSummaryPair("شیفت شب", "${data.summary.nightShiftCount.toPersianDigits()} روز")
        addSummaryPair("شیفت در تعطیلات رسمی", "${data.summary.workingHolidaysCount.toPersianDigits()} روز")
        addSummaryPair("مجموع ساعات کاری محاسبه‌شده", "${"%.1f".format(data.totalWorkHours).toPersianDigits()} ساعت")
        addSummaryPair("مجموع اضافه‌کاری ثبت‌شده", data.formattedOvertimeDuration)
        addSummaryPair("مجموع مرخصی‌های ثبت‌شده", data.formattedLeaveDuration)
        addSummaryPair("تعداد جابه‌جایی‌های شیفت", "${data.totalSwapsCount.toPersianDigits()} مورد")
        addSummaryPair("تعداد یادداشت‌ها و وظایف", "${(data.totalNotesCount + data.totalTasksCount).toPersianDigits()} مورد")

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetViews>
    <sheetView rightToLeft="1" workbookViewId="0"/>
  </sheetViews>
  <cols>
    <col min="1" max="1" width="34" customWidth="1"/>
    <col min="2" max="2" width="34" customWidth="1"/>
  </cols>
  <sheetData>
$rows
  </sheetData>
</worksheet>"""
    }

    private fun Int.toPersianDays(): String = this.toPersianDigits()

    private fun buildShiftsSheetXml(data: ReportExportData): String {
        val rows = StringBuilder()
        var r = 1

        // Header
        rows.append("""<row r="$r" ht="26" customHeight="1">
  <c r="A$r" s="2" t="inlineStr"><is><t>ردیف</t></is></c>
  <c r="B$r" s="2" t="inlineStr"><is><t>تاریخ</t></is></c>
  <c r="C$r" s="2" t="inlineStr"><is><t>روز هفته</t></is></c>
  <c r="D$r" s="2" t="inlineStr"><is><t>نوع شیفت</t></is></c>
  <c r="E$r" s="2" t="inlineStr"><is><t>ساعت شروع</t></is></c>
  <c r="F$r" s="2" t="inlineStr"><is><t>ساعت پایان</t></is></c>
  <c r="G$r" s="2" t="inlineStr"><is><t>مدت (ساعت)</t></is></c>
  <c r="H$r" s="2" t="inlineStr"><is><t>دسته‌بندی</t></is></c>
  <c r="I$r" s="2" t="inlineStr"><is><t>وضعیت و رویداد</t></is></c>
</row>""")
        r++

        for (idx in data.shifts.indices) {
            val s = data.shifts[idx]
            val styleIdx = when {
                s.isHoliday -> 10 // Reddish
                s.category == ShiftCategory.DAY -> 7
                s.category == ShiftCategory.EVENING -> 8
                s.category == ShiftCategory.NIGHT -> 9
                !s.isWork -> 10
                idx % 2 == 1 -> 6
                else -> 4
            }

            val catText = when {
                s.isHoliday -> "تعطیل رسمی"
                s.category == ShiftCategory.DAY -> "روزکار"
                s.category == ShiftCategory.EVENING -> "عصرکار"
                s.category == ShiftCategory.NIGHT -> "شب‌کار"
                else -> "استراحت"
            }

            val statusText = when {
                s.hasOvertime -> "اضافه‌کاری"
                s.hasLeave -> "مرخصی"
                s.hasSwap -> "جابه‌جایی"
                s.hasNote -> "یادداشت"
                s.isHoliday -> s.holidayTitle ?: "تعطیل"
                else -> "عادی"
            }

            rows.append("""<row r="$r" ht="20" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>${(idx + 1).toPersianDigits()}</t></is></c>
  <c r="B$r" s="5" t="inlineStr"><is><t>${escapeXml(s.date.formatPersian())}</t></is></c>
  <c r="C$r" s="4" t="inlineStr"><is><t>${escapeXml(s.weekDayName)}</t></is></c>
  <c r="D$r" s="5" t="inlineStr"><is><t>${escapeXml(s.shiftTitle)}</t></is></c>
  <c r="E$r" s="4" t="inlineStr"><is><t>${escapeXml(s.startTime.toPersianDigits())}</t></is></c>
  <c r="F$r" s="4" t="inlineStr"><is><t>${escapeXml(s.endTime.toPersianDigits())}</t></is></c>
  <c r="G$r" s="4" t="inlineStr"><is><t>${if (s.durationHours > 0) s.durationHours.toInt().toPersianDigits() else "۰"}</t></is></c>
  <c r="H$r" s="$styleIdx" t="inlineStr"><is><t>${escapeXml(catText)}</t></is></c>
  <c r="I$r" s="3" t="inlineStr"><is><t>${escapeXml(statusText)}</t></is></c>
</row>""")
            r++
        }

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetViews>
    <sheetView rightToLeft="1" workbookViewId="0">
      <pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/>
    </sheetView>
  </sheetViews>
  <cols>
    <col min="1" max="1" width="8" customWidth="1"/>
    <col min="2" max="2" width="16" customWidth="1"/>
    <col min="3" max="3" width="14" customWidth="1"/>
    <col min="4" max="4" width="22" customWidth="1"/>
    <col min="5" max="5" width="14" customWidth="1"/>
    <col min="6" max="6" width="14" customWidth="1"/>
    <col min="7" max="7" width="14" customWidth="1"/>
    <col min="8" max="8" width="16" customWidth="1"/>
    <col min="9" max="9" width="24" customWidth="1"/>
  </cols>
  <sheetData>
$rows
  </sheetData>
</worksheet>"""
    }

    private fun buildOvertimeSheetXml(data: ReportExportData): String {
        val rows = StringBuilder()
        var r = 1

        rows.append("""<row r="$r" ht="26" customHeight="1">
  <c r="A$r" s="2" t="inlineStr"><is><t>ردیف</t></is></c>
  <c r="B$r" s="2" t="inlineStr"><is><t>تاریخ</t></is></c>
  <c r="C$r" s="2" t="inlineStr"><is><t>ساعت شروع</t></is></c>
  <c r="D$r" s="2" t="inlineStr"><is><t>ساعت پایان</t></is></c>
  <c r="E$r" s="2" t="inlineStr"><is><t>مدت (دقیقه)</t></is></c>
  <c r="F$r" s="2" t="inlineStr"><is><t>مدت (ساعت و دقیقه)</t></is></c>
  <c r="G$r" s="2" t="inlineStr"><is><t>توضیحات</t></is></c>
</row>""")
        r++

        if (data.overtimeRecords.isEmpty()) {
            rows.append("""<row r="$r" ht="22" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>-</t></is></c>
  <c r="B$r" s="3" t="inlineStr"><is><t>هیچ رکوردی برای اضافه‌کاری در این بازه ثبت نشده است.</t></is></c>
</row>""")
            r++
        } else {
            for (idx in data.overtimeRecords.indices) {
                val ot = data.overtimeRecords[idx]
                val style = if (idx % 2 == 1) 6 else 4
                val hours = ot.durationMinutes / 60
                val mins = ot.durationMinutes % 60
                val formatted = "${hours.toPersianDigits()}س و ${mins.toPersianDigits()}د"

                rows.append("""<row r="$r" ht="20" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>${(idx + 1).toPersianDigits()}</t></is></c>
  <c r="B$r" s="5" t="inlineStr"><is><t>${escapeXml(ot.date.toPersianDigits())}</t></is></c>
  <c r="C$r" s="$style" t="inlineStr"><is><t>${escapeXml(ot.startTime.toPersianDigits())}</t></is></c>
  <c r="D$r" s="$style" t="inlineStr"><is><t>${escapeXml(ot.endTime.toPersianDigits())}</t></is></c>
  <c r="E$r" s="5" t="inlineStr"><is><t>${ot.durationMinutes.toPersianDigits()}</t></is></c>
  <c r="F$r" s="5" t="inlineStr"><is><t>${escapeXml(formatted)}</t></is></c>
  <c r="G$r" s="3" t="inlineStr"><is><t>${escapeXml(ot.description)}</t></is></c>
</row>""")
                r++
            }

            // Total footer
            rows.append("""<row r="$r" ht="24" customHeight="1">
  <c r="A$r" s="11" t="inlineStr"><is><t>مجموع</t></is></c>
  <c r="B$r" s="11" t="inlineStr"><is><t></t></is></c>
  <c r="C$r" s="11" t="inlineStr"><is><t></t></is></c>
  <c r="D$r" s="11" t="inlineStr"><is><t></t></is></c>
  <c r="E$r" s="12" t="inlineStr"><is><t>${data.totalOvertimeMinutes.toPersianDigits()}</t></is></c>
  <c r="F$r" s="12" t="inlineStr"><is><t>${escapeXml(data.formattedOvertimeDuration)}</t></is></c>
  <c r="G$r" s="11" t="inlineStr"><is><t></t></is></c>
</row>""")
        }

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetViews>
    <sheetView rightToLeft="1" workbookViewId="0">
      <pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/>
    </sheetView>
  </sheetViews>
  <cols>
    <col min="1" max="1" width="8" customWidth="1"/>
    <col min="2" max="2" width="16" customWidth="1"/>
    <col min="3" max="3" width="14" customWidth="1"/>
    <col min="4" max="4" width="14" customWidth="1"/>
    <col min="5" max="5" width="14" customWidth="1"/>
    <col min="6" max="6" width="20" customWidth="1"/>
    <col min="7" max="7" width="30" customWidth="1"/>
  </cols>
  <sheetData>
$rows
  </sheetData>
</worksheet>"""
    }

    private fun buildLeavesSheetXml(data: ReportExportData): String {
        val rows = StringBuilder()
        var r = 1

        rows.append("""<row r="$r" ht="26" customHeight="1">
  <c r="A$r" s="2" t="inlineStr"><is><t>ردیف</t></is></c>
  <c r="B$r" s="2" t="inlineStr"><is><t>تاریخ</t></is></c>
  <c r="C$r" s="2" t="inlineStr"><is><t>نوع مرخصی</t></is></c>
  <c r="D$r" s="2" t="inlineStr"><is><t>ساعت شروع</t></is></c>
  <c r="E$r" s="2" t="inlineStr"><is><t>ساعت پایان</t></is></c>
  <c r="F$r" s="2" t="inlineStr"><is><t>مدت</t></is></c>
  <c r="G$r" s="2" t="inlineStr"><is><t>توضیحات</t></is></c>
</row>""")
        r++

        if (data.leaveRecords.isEmpty()) {
            rows.append("""<row r="$r" ht="22" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>-</t></is></c>
  <c r="B$r" s="3" t="inlineStr"><is><t>هیچ رکوردی برای مرخصی در این بازه ثبت نشده است.</t></is></c>
</row>""")
            r++
        } else {
            for (idx in data.leaveRecords.indices) {
                val lv = data.leaveRecords[idx]
                val typeName = if (lv.isHourly) "ساعتی" else "روزانه"
                val durText = if (lv.isHourly) {
                    "${(lv.durationMinutes / 60).toPersianDigits()}س و ${(lv.durationMinutes % 60).toPersianDigits()}د"
                } else {
                    "۱ روز"
                }

                rows.append("""<row r="$r" ht="20" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>${(idx + 1).toPersianDigits()}</t></is></c>
  <c r="B$r" s="5" t="inlineStr"><is><t>${escapeXml(lv.date.toPersianDigits())}</t></is></c>
  <c r="C$r" s="5" t="inlineStr"><is><t>${escapeXml(typeName)}</t></is></c>
  <c r="D$r" s="4" t="inlineStr"><is><t>${escapeXml(lv.startTime.toPersianDigits())}</t></is></c>
  <c r="E$r" s="4" t="inlineStr"><is><t>${escapeXml(lv.endTime.toPersianDigits())}</t></is></c>
  <c r="F$r" s="5" t="inlineStr"><is><t>${escapeXml(durText)}</t></is></c>
  <c r="G$r" s="3" t="inlineStr"><is><t>${escapeXml(lv.description)}</t></is></c>
</row>""")
                r++
            }

            rows.append("""<row r="$r" ht="24" customHeight="1">
  <c r="A$r" s="11" t="inlineStr"><is><t>مجموع</t></is></c>
  <c r="B$r" s="11" t="inlineStr"><is><t></t></is></c>
  <c r="C$r" s="11" t="inlineStr"><is><t></t></is></c>
  <c r="D$r" s="11" t="inlineStr"><is><t></t></is></c>
  <c r="E$r" s="11" t="inlineStr"><is><t></t></is></c>
  <c r="F$r" s="12" t="inlineStr"><is><t>${escapeXml(data.formattedLeaveDuration)}</t></is></c>
  <c r="G$r" s="11" t="inlineStr"><is><t></t></is></c>
</row>""")
        }

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetViews>
    <sheetView rightToLeft="1" workbookViewId="0">
      <pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/>
    </sheetView>
  </sheetViews>
  <cols>
    <col min="1" max="1" width="8" customWidth="1"/>
    <col min="2" max="2" width="16" customWidth="1"/>
    <col min="3" max="3" width="14" customWidth="1"/>
    <col min="4" max="4" width="14" customWidth="1"/>
    <col min="5" max="5" width="14" customWidth="1"/>
    <col min="6" max="6" width="18" customWidth="1"/>
    <col min="7" max="7" width="30" customWidth="1"/>
  </cols>
  <sheetData>
$rows
  </sheetData>
</worksheet>"""
    }

    private fun buildSwapsSheetXml(data: ReportExportData): String {
        val rows = StringBuilder()
        var r = 1

        rows.append("""<row r="$r" ht="26" customHeight="1">
  <c r="A$r" s="2" t="inlineStr"><is><t>ردیف</t></is></c>
  <c r="B$r" s="2" t="inlineStr"><is><t>تاریخ</t></is></c>
  <c r="C$r" s="2" t="inlineStr"><is><t>شیفت اصلی</t></is></c>
  <c r="D$r" s="2" t="inlineStr"><is><t>شیفت جایگزین</t></is></c>
  <c r="E$r" s="2" t="inlineStr"><is><t>نام همکار</t></is></c>
  <c r="F$r" s="2" t="inlineStr"><is><t>شماره تماس</t></is></c>
  <c r="G$r" s="2" t="inlineStr"><is><t>توضیحات</t></is></c>
</row>""")
        r++

        if (data.swapRecords.isEmpty()) {
            rows.append("""<row r="$r" ht="22" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>-</t></is></c>
  <c r="B$r" s="3" t="inlineStr"><is><t>هیچ رکوردی برای جابه‌جایی شیفت در این بازه ثبت نشده است.</t></is></c>
</row>""")
            r++
        } else {
            for (idx in data.swapRecords.indices) {
                val sw = data.swapRecords[idx]
                rows.append("""<row r="$r" ht="20" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>${(idx + 1).toPersianDigits()}</t></is></c>
  <c r="B$r" s="5" t="inlineStr"><is><t>${escapeXml(sw.date.toPersianDigits())}</t></is></c>
  <c r="C$r" s="4" t="inlineStr"><is><t>${escapeXml(sw.originalShift)}</t></is></c>
  <c r="D$r" s="4" t="inlineStr"><is><t>${escapeXml(sw.newShift)}</t></is></c>
  <c r="E$r" s="5" t="inlineStr"><is><t>${escapeXml(sw.coworkerName)}</t></is></c>
  <c r="F$r" s="4" t="inlineStr"><is><t>${escapeXml(sw.coworkerPhone.toPersianDigits())}</t></is></c>
  <c r="G$r" s="3" t="inlineStr"><is><t>${escapeXml(sw.description)}</t></is></c>
</row>""")
                r++
            }
        }

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetViews>
    <sheetView rightToLeft="1" workbookViewId="0">
      <pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/>
    </sheetView>
  </sheetViews>
  <cols>
    <col min="1" max="1" width="8" customWidth="1"/>
    <col min="2" max="2" width="16" customWidth="1"/>
    <col min="3" max="3" width="16" customWidth="1"/>
    <col min="4" max="4" width="16" customWidth="1"/>
    <col min="5" max="5" width="20" customWidth="1"/>
    <col min="6" max="6" width="16" customWidth="1"/>
    <col min="7" max="7" width="30" customWidth="1"/>
  </cols>
  <sheetData>
$rows
  </sheetData>
</worksheet>"""
    }

    private fun buildNotesTasksSheetXml(data: ReportExportData): String {
        val rows = StringBuilder()
        var r = 1

        rows.append("""<row r="$r" ht="26" customHeight="1">
  <c r="A$r" s="2" t="inlineStr"><is><t>ردیف</t></is></c>
  <c r="B$r" s="2" t="inlineStr"><is><t>تاریخ</t></is></c>
  <c r="C$r" s="2" t="inlineStr"><is><t>نوع</t></is></c>
  <c r="D$r" s="2" t="inlineStr"><is><t>عنوان / موضوع</t></is></c>
  <c r="E$r" s="2" t="inlineStr"><is><t>وضعیت</t></is></c>
  <c r="F$r" s="2" t="inlineStr"><is><t>متن و توضیحات</t></is></c>
</row>""")
        r++

        var counter = 1
        for (t in data.tasks) {
            val status = if (t.isCompleted) "انجام شده" else "در انتظار انجام"
            rows.append("""<row r="$r" ht="20" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>${counter.toPersianDigits()}</t></is></c>
  <c r="B$r" s="5" t="inlineStr"><is><t>${escapeXml(t.dueDate.toPersianDigits())}</t></is></c>
  <c r="C$r" s="4" t="inlineStr"><is><t>وظیفه (${escapeXml(t.category)})</t></is></c>
  <c r="D$r" s="5" t="inlineStr"><is><t>${escapeXml(t.title)}</t></is></c>
  <c r="E$r" s="4" t="inlineStr"><is><t>${escapeXml(status)}</t></is></c>
  <c r="F$r" s="3" t="inlineStr"><is><t>${escapeXml(t.description)}</t></is></c>
</row>""")
            r++
            counter++
        }

        for (n in data.notes) {
            rows.append("""<row r="$r" ht="20" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>${counter.toPersianDigits()}</t></is></c>
  <c r="B$r" s="5" t="inlineStr"><is><t>${escapeXml(n.date.toPersianDigits())}</t></is></c>
  <c r="C$r" s="4" t="inlineStr"><is><t>یادداشت روزانه</t></is></c>
  <c r="D$r" s="5" t="inlineStr"><is><t>یادداشت</t></is></c>
  <c r="E$r" s="4" t="inlineStr"><is><t>ثبت شده</t></is></c>
  <c r="F$r" s="3" t="inlineStr"><is><t>${escapeXml(n.text)}</t></is></c>
</row>""")
            r++
            counter++
        }

        if (counter == 1) {
            rows.append("""<row r="$r" ht="22" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>-</t></is></c>
  <c r="B$r" s="3" t="inlineStr"><is><t>هیچ یادداشت یا وظیفه‌ای در این بازه ثبت نشده است.</t></is></c>
</row>""")
        }

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetViews>
    <sheetView rightToLeft="1" workbookViewId="0">
      <pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/>
    </sheetView>
  </sheetViews>
  <cols>
    <col min="1" max="1" width="8" customWidth="1"/>
    <col min="2" max="2" width="16" customWidth="1"/>
    <col min="3" max="3" width="18" customWidth="1"/>
    <col min="4" max="4" width="24" customWidth="1"/>
    <col min="5" max="5" width="18" customWidth="1"/>
    <col min="6" max="6" width="36" customWidth="1"/>
  </cols>
  <sheetData>
$rows
  </sheetData>
</worksheet>"""
    }

    private fun buildDailyLogsSheetXml(data: ReportExportData): String {
        val rows = StringBuilder()
        var r = 1

        rows.append("""<row r="$r" ht="26" customHeight="1">
  <c r="A$r" s="2" t="inlineStr"><is><t>ردیف</t></is></c>
  <c r="B$r" s="2" t="inlineStr"><is><t>تاریخ</t></is></c>
  <c r="C$r" s="2" t="inlineStr"><is><t>عنوان گزارش</t></is></c>
  <c r="D$r" s="2" t="inlineStr"><is><t>همکاران حاضر</t></is></c>
  <c r="E$r" s="2" t="inlineStr"><is><t>رویدادها و وقایع کاری</t></is></c>
  <c r="F$r" s="2" t="inlineStr"><is><t>حوادث و موارد خاص</t></is></c>
</row>""")
        r++

        if (data.shiftReports.isEmpty()) {
            rows.append("""<row r="$r" ht="22" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>-</t></is></c>
  <c r="B$r" s="3" t="inlineStr"><is><t>هیچ گزارش و لاگی در این بازه ثبت نشده است.</t></is></c>
</row>""")
        } else {
            for (idx in data.shiftReports.indices) {
                val rep = data.shiftReports[idx]
                rows.append("""<row r="$r" ht="20" customHeight="1">
  <c r="A$r" s="4" t="inlineStr"><is><t>${(idx + 1).toPersianDigits()}</t></is></c>
  <c r="B$r" s="5" t="inlineStr"><is><t>${escapeXml(rep.date.toPersianDigits())}</t></is></c>
  <c r="C$r" s="5" t="inlineStr"><is><t>${escapeXml(rep.title)}</t></is></c>
  <c r="D$r" s="3" t="inlineStr"><is><t>${escapeXml(rep.colleagues)}</t></is></c>
  <c r="E$r" s="3" t="inlineStr"><is><t>${escapeXml(rep.eventsDescription)}</t></is></c>
  <c r="F$r" s="3" t="inlineStr"><is><t>${escapeXml(rep.incidentsDescription)}</t></is></c>
</row>""")
                r++
            }
        }

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetViews>
    <sheetView rightToLeft="1" workbookViewId="0">
      <pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/>
    </sheetView>
  </sheetViews>
  <cols>
    <col min="1" max="1" width="8" customWidth="1"/>
    <col min="2" max="2" width="16" customWidth="1"/>
    <col min="3" max="3" width="22" customWidth="1"/>
    <col min="4" max="4" width="24" customWidth="1"/>
    <col min="5" max="5" width="34" customWidth="1"/>
    <col min="6" max="6" width="34" customWidth="1"/>
  </cols>
  <sheetData>
$rows
  </sheetData>
</worksheet>"""
    }
}
