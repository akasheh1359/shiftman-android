package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.export.ReportExportHelper
import com.example.core.haptic.rememberHapticManager
import com.example.core.licensing.LicenseManager
import com.example.core.shift.*
import com.example.data.local.entities.*
import com.example.ui.components.*
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.launch

private enum class AnalyticsSectionView(
    val title: String,
    val icon: ImageVector
) {
    BREAKDOWN("تفکیک و نمودار", Icons.Default.PieChart),
    TIMELINE_NOTABLE("خط زمانی و شاخص", Icons.Default.Timeline),
    MONTHLY_ANNUAL("ماهانه و سالانه", Icons.Default.CalendarMonth),
    FORECAST("پیش‌بینی آینده", Icons.Default.QueryBuilder)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportsScreen(
    activePattern: ShiftPattern?,
    currentMainType: MainShiftType = MainShiftType.IRREGULAR_THREE_SHIFT,
    currentGroup: ShiftGroup = ShiftGroup.A,
    overtimeList: List<OvertimeEntity> = emptyList(),
    leavesList: List<LeaveEntity> = emptyList(),
    restList: List<RestEntity> = emptyList(),
    swapsList: List<ShiftSwapEntity> = emptyList(),
    notesList: List<NoteEntity> = emptyList(),
    tasksList: List<TaskEntity> = emptyList(),
    shiftReportsList: List<ShiftReportEntity> = emptyList(),
    onSaveShiftReport: ((ShiftReportEntity) -> Unit)? = null,
    onDeleteShiftReport: ((Long) -> Unit)? = null
) {
    val context = LocalContext.current
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    val scope = rememberCoroutineScope()
    val today = remember { JalaliDate.today() }

    var isExporting by remember { mutableStateOf(false) }

    val (effectiveMainType, effectiveGroup) = remember(activePattern, currentMainType, currentGroup) {
        if (activePattern != null) {
            ShiftCalculationEngine.detectMainShiftType(activePattern)
        } else {
            Pair(currentMainType, currentGroup)
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0: Analytics, 1: Logbook
    var selectedSectionView by rememberSaveable { mutableStateOf(AnalyticsSectionView.BREAKDOWN) }
    val reportsTabStateHolder = rememberSaveableStateHolder()

    var rangeStartDate by remember { mutableStateOf(JalaliDate(today.year, today.month, 1)) }
    var rangeEndDate by remember {
        mutableStateOf(JalaliDate(today.year, today.month, JalaliDate.daysInMonth(today.year, today.month)))
    }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    var futureDaysCount by rememberSaveable { mutableIntStateOf(14) }
    var monthlyReportMonth by rememberSaveable { mutableIntStateOf(today.month) }
    var monthlyReportYear by rememberSaveable { mutableIntStateOf(today.year) }
    var isAnnualExpanded by rememberSaveable { mutableStateOf(false) }
    var showFullSummaryDialog by remember { mutableStateOf(false) }

    var showShiftReportDialog by remember { mutableStateOf(false) }
    var reportToEdit by remember { mutableStateOf<ShiftReportEntity?>(null) }
    var showPurchaseDialog by remember { mutableStateOf(false) }

    var calculationError by remember { mutableStateOf<String?>(null) }

    val effectiveStart = remember(rangeStartDate, rangeEndDate) {
        if (rangeStartDate <= rangeEndDate) rangeStartDate else rangeEndDate
    }
    val effectiveEnd = remember(rangeStartDate, rangeEndDate) {
        if (rangeStartDate <= rangeEndDate) rangeEndDate else rangeStartDate
    }
    val startIso = remember(effectiveStart) { effectiveStart.toIsoString() }
    val endIso = remember(effectiveEnd) { effectiveEnd.toIsoString() }

    val rangeRecords = remember(
        startIso,
        endIso,
        overtimeList,
        leavesList,
        restList,
        swapsList,
        notesList,
        shiftReportsList
    ) {
        val ot = overtimeList.filter { normalizeIsoDate(it.date) in startIso..endIso }
        val lv = leavesList.filter { normalizeIsoDate(it.date) in startIso..endIso }
        val rst = restList.filter { normalizeIsoDate(it.date) in startIso..endIso }
        val swp = swapsList.filter { normalizeIsoDate(it.date) in startIso..endIso }
        val nts = notesList.filter { normalizeIsoDate(it.date) in startIso..endIso }
        val reps = shiftReportsList.filter { normalizeIsoDate(it.date) in startIso..endIso }
        RangeLoggedRecordsData(
            overtime = ot,
            leaves = lv,
            rests = rst,
            swaps = swp,
            notes = nts,
            shiftReports = reps
        )
    }

    var isRangeDetailsExpanded by rememberSaveable { mutableStateOf(false) }

    val rangeSummaryResult = remember(effectiveStart, effectiveEnd, effectiveMainType, effectiveGroup) {
        try {
            calculationError = null
            ShiftSchedule.calculateRange(effectiveStart, effectiveEnd, effectiveMainType, effectiveGroup)
        } catch (e: Exception) {
            calculationError = "محاسبه گزارش انجام نشد. دوباره تلاش کنید."
            null
        }
    }

    val daysInRange = remember(rangeStartDate, rangeEndDate, effectiveMainType, effectiveGroup) {
        try {
            val start = if (rangeStartDate <= rangeEndDate) rangeStartDate else rangeEndDate
            val end = if (rangeStartDate <= rangeEndDate) rangeEndDate else rangeStartDate
            val totalDays = (end.toJdn() - start.toJdn() + 1).toInt().coerceIn(1, 730)
            val list = ArrayList<DayShiftStatus>(totalDays)
            var cur = start
            for (i in 0 until totalDays) {
                list.add(ShiftSchedule.getDayStatus(cur, effectiveMainType, effectiveGroup))
                if (i < totalDays - 1) cur = cur.addDays(1)
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    val nearestShiftInfo = remember(today, effectiveMainType, effectiveGroup) {
        val todayStatus = ShiftSchedule.getDayStatus(today, effectiveMainType, effectiveGroup)
        if (todayStatus.shiftType.isWork) {
            Triple(todayStatus.shiftType, today, 0L)
        } else {
            var foundDate: JalaliDate? = null
            var foundShift: ShiftType? = null
            var diffDays = 0L
            for (i in 1..30) {
                val target = today.addDays(i.toLong())
                val st = ShiftSchedule.getDayStatus(target, effectiveMainType, effectiveGroup)
                if (st.shiftType.isWork) {
                    foundDate = target
                    foundShift = st.shiftType
                    diffDays = i.toLong()
                    break
                }
            }
            if (foundDate != null && foundShift != null) Triple(foundShift, foundDate, diffDays)
            else Triple(todayStatus.shiftType, today, 0L)
        }
    }

    val futureScheduleList = remember(today, futureDaysCount, effectiveMainType, effectiveGroup) {
        (0 until futureDaysCount).map { offset ->
            ShiftSchedule.getDayStatus(today.addDays(offset.toLong()), effectiveMainType, effectiveGroup)
        }
    }

    val monthlyReportResult = remember(monthlyReportYear, monthlyReportMonth, effectiveMainType, effectiveGroup) {
        val daysInMonth = JalaliDate.daysInMonth(monthlyReportYear, monthlyReportMonth)
        ShiftSchedule.calculateRange(
            JalaliDate(monthlyReportYear, monthlyReportMonth, 1),
            JalaliDate(monthlyReportYear, monthlyReportMonth, daysInMonth),
            effectiveMainType,
            effectiveGroup
        )
    }

    val annualSummary = remember(monthlyReportYear, effectiveMainType, effectiveGroup) {
        val monthResults = (1..12).map { m ->
            val daysInM = JalaliDate.daysInMonth(monthlyReportYear, m)
            val res = ShiftSchedule.calculateRange(
                JalaliDate(monthlyReportYear, m, 1),
                JalaliDate(monthlyReportYear, m, daysInM),
                effectiveMainType,
                effectiveGroup
            )
            Pair(JalaliDate.MONTH_NAMES[m - 1], res)
        }
        AnnualData(
            year = monthlyReportYear,
            totalWork = monthResults.sumOf { it.second.totalWorkDays },
            totalRest = monthResults.sumOf { it.second.restCount },
            totalDays = monthResults.sumOf { it.second.totalCalculatedDays },
            totalDay = monthResults.sumOf { it.second.dayShiftCount },
            totalEve = monthResults.sumOf { it.second.eveningShiftCount },
            totalNight = monthResults.sumOf { it.second.nightShiftCount },
            monthList = monthResults
        )
    }

    val notableDays = remember(daysInRange, today, effectiveMainType, effectiveGroup) {
        val firstWork = daysInRange.firstOrNull { it.shiftType.isWork }
        val lastWork = daysInRange.lastOrNull { it.shiftType.isWork }
        var nextRest: DayShiftStatus? = null
        for (i in 0..30) {
            val st = ShiftSchedule.getDayStatus(today.addDays(i.toLong()), effectiveMainType, effectiveGroup)
            if (!st.shiftType.isWork) {
                nextRest = st
                break
            }
        }
        var nextNight: DayShiftStatus? = null
        for (i in 0..60) {
            val st = ShiftSchedule.getDayStatus(today.addDays(i.toLong()), effectiveMainType, effectiveGroup)
            if (st.shiftType.category == ShiftCategory.NIGHT) {
                nextNight = st
                break
            }
        }
        var maxStreak = 0
        var curStreak = 0
        for (item in daysInRange) {
            if (item.shiftType.isWork) {
                curStreak++
                if (curStreak > maxStreak) maxStreak = curStreak
            } else {
                curStreak = 0
            }
        }
        NotableDaysData(firstWork, lastWork, nextRest, nextNight, maxStreak)
    }

    if (showShiftReportDialog) {
        ShiftReportDialog(
            initialDate = JalaliDate.today(),
            existingReport = reportToEdit,
            onSave = { report ->
                onSaveShiftReport?.invoke(report)
                showShiftReportDialog = false
                reportToEdit = null
            },
            onDelete = if (reportToEdit != null) {
                {
                    reportToEdit?.id?.let { id -> onDeleteShiftReport?.invoke(id) }
                    showShiftReportDialog = false
                    reportToEdit = null
                }
            } else null,
            onDismiss = {
                showShiftReportDialog = false
                reportToEdit = null
            }
        )
    }

    if (showStartPicker) {
        PersianDatePickerDialog(
            initialDate = rangeStartDate,
            onDateSelected = { rangeStartDate = it; showStartPicker = false },
            onDismiss = { showStartPicker = false }
        )
    }
    if (showEndPicker) {
        PersianDatePickerDialog(
            initialDate = rangeEndDate,
            onDateSelected = { rangeEndDate = it; showEndPicker = false },
            onDismiss = { showEndPicker = false }
        )
    }

    if (showFullSummaryDialog && rangeSummaryResult != null) {
        FullReportSummaryDialog(
            startDate = rangeStartDate,
            endDate = rangeEndDate,
            summary = rangeSummaryResult,
            notableDays = notableDays,
            shiftType = effectiveMainType,
            shiftGroup = effectiveGroup,
            onDismiss = { showFullSummaryDialog = false },
            onShare = { reportText ->
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, reportText)
                    type = "text/plain"
                }
                context.startActivity(Intent.createChooser(sendIntent, "اشتراک‌گذاری گزارش شیفت"))
            }
        )
    }

    if (showPurchaseDialog) {
        PurchaseDialog(
            onDismissRequest = { showPurchaseDialog = false },
            onPurchaseSuccess = {
                Toast.makeText(context, "ارتقا با موفقیت انجام شد. دسترسی به نسخه کامل فعال گردید.", Toast.LENGTH_SHORT).show()
            }
        )
    }

    val shiftBadgeText = when {
        activePattern != null && activePattern.shiftName.isNotBlank() -> activePattern.shiftName
        effectiveMainType == MainShiftType.IRREGULAR_THREE_SHIFT -> "سه نوبتی (${effectiveGroup.code})"
        effectiveMainType == MainShiftType.GENERAL_PERMANENT_DAY -> "روزکار دائم"
        effectiveMainType == MainShiftType.SHIFT_2_2_2_2 -> "۲-۲-۲-۲ (${effectiveGroup.code})"
        effectiveMainType == MainShiftType.SHIFT_12_24_48 -> "۱۲-۲۴-۴۸ (${effectiveGroup.code})"
        else -> "شیفت کاری"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBg)
    ) {
        AppCenteredScreenHeader(
            title = "گزارش کارکرد و سوابق",
            icon = Icons.Outlined.Analytics
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            AppSegmentedTabs(
                tabs = listOf(
                    "داشبورد تحلیلی" to Icons.Default.Assessment,
                    "ثبت گزارش شیفت" to Icons.Default.Assignment
                ),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                testTagPrefix = "reports_tab",
                modifier = Modifier.testTag("reports_tabs_header")
            )

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn(tween(170)) togetherWith fadeOut(tween(120)) },
                label = "reports_main_tab",
                modifier = Modifier.weight(1f)
            ) { activeMainTab ->
                reportsTabStateHolder.SaveableStateProvider(key = "reports_tab_$activeMainTab") {
                    if (activeMainTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (calculationError != null) {
                        ErrorStateCard(message = calculationError ?: "خطا در محاسبه")
                    } else if (rangeSummaryResult == null || rangeSummaryResult.totalCalculatedDays <= 0) {
                        AppEmptyState(
                            icon = Icons.Default.Info,
                            title = "گزارشی برای نمایش وجود ندارد",
                            subtitle = "بازه زمانی دیگری را انتخاب کنید."
                        )
                    } else {
                        // 1. Compact Date Range Selector
                        ReportDateRangeSection(
                            startDate = rangeStartDate,
                            endDate = rangeEndDate,
                            onOpenStartPicker = { showStartPicker = true },
                            onOpenEndPicker = { showEndPicker = true },
                            onPresetSelected = { start, end ->
                                haptic.performSelectionFeedback()
                                rangeStartDate = start
                                rangeEndDate = end
                            },
                            today = today
                        )

                        // 2. Hero KPI Summary + Nearest Work Shift
                        ReportHeroKpiCard(
                            summary = rangeSummaryResult,
                            nearestShift = nearestShiftInfo
                        )

                        // 2.5. Real Logged User Records Summary for Selected Range
                        RealRecordsSummaryCard(
                            records = rangeRecords,
                            startDate = effectiveStart,
                            endDate = effectiveEnd
                        )

                        // 3. Shared Animated Section Selector Strip (Matches Calculator Tabs)
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(AnalyticsSectionView.entries) { view ->
                                AppCompactChip(
                                    text = view.title,
                                    selected = selectedSectionView == view,
                                    icon = view.icon,
                                    solidActive = true,
                                    onClick = { selectedSectionView = view },
                                    modifier = Modifier.widthIn(min = 112.dp),
                                    testTag = "reports_section_${view.name.lowercase()}"
                                )
                            }
                        }

                        // 4. Active View Content
                        AnimatedContent(
                            targetState = selectedSectionView,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                            label = "reports_section_view"
                        ) { activeView ->
                            when (activeView) {
                                AnalyticsSectionView.BREAKDOWN -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        ShiftStatisticsCard(summary = rangeSummaryResult)
                                        RangeLoggedRecordsDetailCard(
                                            records = rangeRecords,
                                            isExpanded = isRangeDetailsExpanded,
                                            onToggleExpand = { isRangeDetailsExpanded = !isRangeDetailsExpanded }
                                        )
                                    }
                                }

                                AnalyticsSectionView.TIMELINE_NOTABLE -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        NotableDaysCard(notable = notableDays)
                                        ShiftCalendarTimelineCard(days = daysInRange)
                                    }
                                }

                                AnalyticsSectionView.MONTHLY_ANNUAL -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        MonthlyReportCard(
                                            year = monthlyReportYear,
                                            month = monthlyReportMonth,
                                            summary = monthlyReportResult,
                                            onMonthChange = { newYear, newMonth ->
                                                monthlyReportYear = newYear
                                                monthlyReportMonth = newMonth
                                            }
                                        )
                                        AnnualReportCard(
                                            annualData = annualSummary,
                                            isExpanded = isAnnualExpanded,
                                            onToggleExpand = { isAnnualExpanded = !isAnnualExpanded }
                                        )
                                    }
                                }

                                AnalyticsSectionView.FORECAST -> {
                                    FutureForecastCard(
                                        scheduleList = futureScheduleList,
                                        selectedDays = futureDaysCount,
                                        onSelectDays = { futureDaysCount = it }
                                    )
                                }
                            }
                        }

                        // 5. Export & Share Bar
                        ReportOutputCard(
                            isExporting = isExporting,
                            onExportPdf = {
                                if (!LicenseManager.isFeatureUnlocked(context)) {
                                    showPurchaseDialog = true
                                    return@ReportOutputCard
                                }
                                scope.launch {
                                    try {
                                        isExporting = true
                                        val data = ReportExportHelper.prepareReportData(
                                            startDate = rangeStartDate,
                                            endDate = rangeEndDate,
                                            activePattern = activePattern,
                                            currentMainType = effectiveMainType,
                                            currentGroup = effectiveGroup,
                                            overtimeList = overtimeList,
                                            leavesList = leavesList,
                                            restList = restList,
                                            swapsList = swapsList,
                                            notesList = notesList,
                                            tasksList = tasksList,
                                            shiftReportsList = shiftReportsList
                                        )
                                        val file = ReportExportHelper.exportToTempPdfFile(context, data)
                                        ReportExportHelper.shareFile(context, file, ReportExportHelper.MIME_PDF, "اشتراک‌گذاری گزارش PDF شیفت کاری")
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "خطا در ایجاد گزارش PDF: ${e.message}", Toast.LENGTH_SHORT).show()
                                    } finally {
                                        isExporting = false
                                    }
                                }
                            },
                            onExportExcel = {
                                if (!LicenseManager.isFeatureUnlocked(context)) {
                                    showPurchaseDialog = true
                                    return@ReportOutputCard
                                }
                                scope.launch {
                                    try {
                                        isExporting = true
                                        val data = ReportExportHelper.prepareReportData(
                                            startDate = rangeStartDate,
                                            endDate = rangeEndDate,
                                            activePattern = activePattern,
                                            currentMainType = effectiveMainType,
                                            currentGroup = effectiveGroup,
                                            overtimeList = overtimeList,
                                            leavesList = leavesList,
                                            restList = restList,
                                            swapsList = swapsList,
                                            notesList = notesList,
                                            tasksList = tasksList,
                                            shiftReportsList = shiftReportsList
                                        )
                                        val file = ReportExportHelper.exportToTempExcelFile(context, data)
                                        ReportExportHelper.shareFile(context, file, ReportExportHelper.MIME_EXCEL, "اشتراک‌گذاری فایل اکسل شیفت کاری")
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "خطا در ایجاد فایل اکسل: ${e.message}", Toast.LENGTH_SHORT).show()
                                    } finally {
                                        isExporting = false
                                    }
                                }
                            },
                            onOpenFullReport = { showFullSummaryDialog = true }
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            } else {
                ShiftLogbookTabContent(
                    overtimeList = overtimeList,
                    leavesList = leavesList,
                    restList = restList,
                    swapsList = swapsList,
                    notesList = notesList,
                    tasksList = tasksList,
                    shiftReportsList = shiftReportsList,
                    activePattern = activePattern,
                    effectiveMainType = effectiveMainType,
                    effectiveGroup = effectiveGroup,
                    onAddShiftReport = {
                        reportToEdit = null
                        showShiftReportDialog = true
                    },
                    onEditShiftReport = { report ->
                        reportToEdit = report
                        showShiftReportDialog = true
                    },
                    onDeleteShiftReport = onDeleteShiftReport
                )
            }
                }
            }
        }
    }
}

@Composable
private fun ReportHeroKpiCard(
    summary: ShiftCalculationResult,
    nearestShift: Triple<ShiftType, JalaliDate, Long>
) {
    val colors = AppTheme.colors
    val (shiftType, date, diffDays) = nearestShift
    val distanceText = when (diffDays) {
        0L -> "امروز"
        1L -> "فردا"
        else -> "${diffDays.toPersianDigits()} روز دیگر"
    }

    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppSectionHeader(
                title = "خلاصه بازه انتخابی",
                icon = Icons.Default.Assessment,
                accentColor = colors.primaryAccent,
                modifier = Modifier.weight(1f)
            )
            AppBadge(
                text = "${summary.totalCalculatedDays.toPersianDigits()} روز کل",
                color = colors.primaryAccent
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppKpiTile(
                title = "روزهای کاری",
                value = "${summary.totalWorkDays.toPersianDigits()} روز",
                icon = Icons.Default.WorkHistory,
                accentColor = colors.success,
                modifier = Modifier.weight(1f)
            )
            AppKpiTile(
                title = "استراحت",
                value = "${summary.restCount.toPersianDigits()} روز",
                icon = Icons.Default.LocalCafe,
                accentColor = colors.info,
                modifier = Modifier.weight(1f)
            )
            AppKpiTile(
                title = "ساعات کاری",
                value = "${(summary.totalWorkDays * 8).toPersianDigits()} س",
                icon = Icons.Default.AccessTime,
                accentColor = colors.violet,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
        Spacer(modifier = Modifier.height(8.dp))

        // Inline nearest upcoming work shift strip (no double card border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(shiftType.color.copy(alpha = if (colors.isDark) 0.14f else 0.07f))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                ShiftCategoryIcon(
                    category = shiftType.category,
                    tint = shiftType.color,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "شیفت بعدی: ${shiftType.title} (${date.formatPersian(includeDayName = true)})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            AppBadge(text = distanceText, color = shiftType.color)
        }
    }
}

@Composable
private fun ReportDateRangeSection(
    startDate: JalaliDate,
    endDate: JalaliDate,
    onOpenStartPicker: () -> Unit,
    onOpenEndPicker: () -> Unit,
    onPresetSelected: (JalaliDate, JalaliDate) -> Unit,
    today: JalaliDate
) {
    val colors = AppTheme.colors
    val dow = today.dayOfWeek
    val thisWeekStart = today.addDays((-dow).toLong())
    val thisWeekEnd = today.addDays((6 - dow).toLong())
    val thisMonthStart = JalaliDate(today.year, today.month, 1)
    val thisMonthEnd = JalaliDate(today.year, today.month, JalaliDate.daysInMonth(today.year, today.month))
    val prevYear = if (today.month == 1) today.year - 1 else today.year
    val prevMonth = if (today.month == 1) 12 else today.month - 1
    val prevMonthStart = JalaliDate(prevYear, prevMonth, 1)
    val prevMonthEnd = JalaliDate(prevYear, prevMonth, JalaliDate.daysInMonth(prevYear, prevMonth))

    AppCard {
        AppSectionHeader(
            title = "بازه گزارش",
            icon = Icons.Default.DateRange,
            accentColor = colors.primaryAccent
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppSelectorField(
                label = "از تاریخ",
                value = startDate.formatPersian(),
                icon = Icons.Default.CalendarToday,
                onClick = onOpenStartPicker,
                modifier = Modifier.weight(1f)
            )
            AppSelectorField(
                label = "تا تاریخ",
                value = endDate.formatPersian(),
                icon = Icons.Default.CalendarToday,
                onClick = onOpenEndPicker,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val presets = listOf(
                Triple("امروز", today, today),
                Triple("این هفته", thisWeekStart, thisWeekEnd),
                Triple("این ماه", thisMonthStart, thisMonthEnd),
                Triple("ماه قبل", prevMonthStart, prevMonthEnd),
                Triple("۳۰ روز آینده", today, today.addDays(29))
            )
            items(presets) { (label, pStart, pEnd) ->
                AppCompactChip(
                    text = label,
                    selected = startDate == pStart && endDate == pEnd,
                    onClick = { onPresetSelected(pStart, pEnd) },
                    modifier = Modifier.widthIn(min = 78.dp)
                )
            }
        }
    }
}

@Composable
private fun ShiftStatisticsCard(summary: ShiftCalculationResult) {
    val colors = AppTheme.colors
    val total = summary.totalCalculatedDays.coerceAtLeast(1)
    val dayPct = (summary.dayShiftCount * 100f / total)
    val evePct = (summary.eveningShiftCount * 100f / total)
    val nightPct = (summary.nightShiftCount * 100f / total)
    val restPct = (summary.restCount * 100f / total)

    AppCard {
        AppSectionHeader(
            title = "نمودار توزیع شیفت‌ها",
            subtitle = "نسبت کاری به استراحت در بازه انتخابی",
            icon = Icons.Default.PieChart,
            accentColor = colors.primaryAccent
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Real Compose Canvas Donut Chart
        val chartDayColor = colors.chartDay
        val chartEveColor = colors.chartEvening
        val chartNightColor = colors.chartNight
        val chartRestColor = colors.chartRest
        val trackColor = colors.cardSubtleBg
        val workPct = (summary.totalWorkDays * 100f / total)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reports_donut_chart"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(116.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 15.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)
                    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)

                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke
                    )

                    val segments = listOf(
                        summary.dayShiftCount to chartDayColor,
                        summary.eveningShiftCount to chartEveColor,
                        summary.nightShiftCount to chartNightColor,
                        summary.restCount to chartRestColor
                    ).filter { it.first > 0 }

                    var startAngle = -90f
                    segments.forEach { (count, segColor) ->
                        val sweep = (count.toFloat() / total.toFloat()) * 360f
                        drawArc(
                            color = segColor,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = stroke
                        )
                        startAngle += sweep
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = summary.totalCalculatedDays.toPersianDigits(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "روز کل",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val workPctStr = String.format(java.util.Locale.US, "%.0f", workPct).toPersianDigits()
                val restPctStr = String.format(java.util.Locale.US, "%.0f", restPct).toPersianDigits()
                Text(
                    text = "سهم کار در برابر استراحت",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("کاری", style = MaterialTheme.typography.labelSmall, color = colors.success)
                    Text("${summary.totalWorkDays.toPersianDigits()} روز ($workPctStr٪)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.success)
                }
                LinearProgressIndicator(
                    progress = { (summary.totalWorkDays.toFloat() / total).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = colors.success,
                    trackColor = colors.cardSubtleBg
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("استراحت", style = MaterialTheme.typography.labelSmall, color = colors.info)
                    Text("${summary.restCount.toPersianDigits()} روز ($restPctStr٪)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.info)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Segmented Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colors.cardSubtleBg)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (summary.dayShiftCount > 0) {
                    Box(Modifier.weight(summary.dayShiftCount.toFloat()).fillMaxHeight().background(colors.chartDay))
                }
                if (summary.eveningShiftCount > 0) {
                    Box(Modifier.weight(summary.eveningShiftCount.toFloat()).fillMaxHeight().background(colors.chartEvening))
                }
                if (summary.nightShiftCount > 0) {
                    Box(Modifier.weight(summary.nightShiftCount.toFloat()).fillMaxHeight().background(colors.chartNight))
                }
                if (summary.restCount > 0) {
                    Box(Modifier.weight(summary.restCount.toFloat()).fillMaxHeight().background(colors.chartRest))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.cardSubtleBg,
            border = BorderStroke(0.85.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                StatBreakdownRow(Icons.Default.WbSunny, "روزکار", summary.dayShiftCount, dayPct, colors.chartDay)
                HorizontalDivider(color = colors.divider, thickness = 0.65.dp, modifier = Modifier.padding(horizontal = 10.dp))
                StatBreakdownRow(Icons.Default.WbTwilight, "عصرکار", summary.eveningShiftCount, evePct, colors.chartEvening)
                HorizontalDivider(color = colors.divider, thickness = 0.65.dp, modifier = Modifier.padding(horizontal = 10.dp))
                StatBreakdownRow(Icons.Default.NightsStay, "شبکار", summary.nightShiftCount, nightPct, colors.chartNight)
                HorizontalDivider(color = colors.divider, thickness = 0.65.dp, modifier = Modifier.padding(horizontal = 10.dp))
                StatBreakdownRow(Icons.Default.LocalCafe, "استراحت", summary.restCount, restPct, colors.chartRest)
            }
        }
    }
}

@Composable
private fun StatBreakdownRow(
    icon: ImageVector,
    title: String,
    count: Int,
    percent: Float,
    color: Color
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "${count.toPersianDigits()} روز",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
            val pctStr = String.format(java.util.Locale.US, "%.1f", percent).toPersianDigits()
            AppBadge(text = "$pctStr٪", color = color)
        }
    }
}

@Composable
private fun ShiftCalendarTimelineCard(days: List<DayShiftStatus>) {
    val colors = AppTheme.colors
    AppCard {
        AppSectionHeader(
            title = "خط زمانی بازه",
            icon = Icons.Default.CalendarMonth,
            accentColor = colors.primaryAccent,
            trailingContent = {
                AppBadge(text = "${days.size.toPersianDigits()} روز", color = colors.primaryAccent)
            }
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(days) { item ->
                TimelineDayItem(item = item)
            }
        }
    }
}

@Composable
private fun TimelineDayItem(item: DayShiftStatus) {
    val colors = AppTheme.colors
    val (badgeColor, badgeText) = when (item.shiftType.category) {
        ShiftCategory.DAY -> colors.chartDay to "روزکار"
        ShiftCategory.EVENING -> colors.chartEvening to "عصرکار"
        ShiftCategory.NIGHT -> colors.chartNight to "شبکار"
        ShiftCategory.REST -> colors.chartRest to "استراحت"
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = badgeColor.copy(alpha = if (colors.isDark) 0.14f else 0.06f),
        border = BorderStroke(
            width = 0.85.dp,
            color = if (item.isOfficialHoliday) colors.holidayBorder else badgeColor.copy(alpha = 0.24f)
        ),
        modifier = Modifier.width(88.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = item.date.dayOfWeekName,
                style = MaterialTheme.typography.labelSmall,
                color = if (item.isOfficialHoliday) colors.holiday else colors.textSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.date.formatShort(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(5.dp))
            Surface(shape = RoundedCornerShape(6.dp), color = badgeColor) {
                val fg = com.example.ui.theme.readableOnColor(badgeColor)
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = fg,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun MonthlyReportCard(
    year: Int,
    month: Int,
    summary: ShiftCalculationResult,
    onMonthChange: (Int, Int) -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    val approxHours = summary.totalWorkDays * 8
    val totalMonthDays = summary.totalCalculatedDays.coerceAtLeast(1)
    val workRatio = summary.totalWorkDays.toFloat() / totalMonthDays

    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppSectionHeader(
                title = "گزارش ماهانه",
                icon = Icons.Default.Event,
                accentColor = colors.primaryAccent,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        haptic.performSelectionFeedback()
                        val newM = if (month == 1) 12 else month - 1
                        val newY = if (month == 1) year - 1 else year
                        onMonthChange(newY, newM)
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "ماه قبل", tint = colors.textPrimary, modifier = Modifier.size(19.dp))
                }
                Text(
                    text = "${JalaliDate.MONTH_NAMES[month - 1]} ${year.toPersianDigits()}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primaryAccent
                )
                IconButton(
                    onClick = {
                        haptic.performSelectionFeedback()
                        val newM = if (month == 12) 1 else month + 1
                        val newY = if (month == 12) year + 1 else year
                        onMonthChange(newY, newM)
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ماه بعد", tint = colors.textPrimary, modifier = Modifier.size(19.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("کاری: ${summary.totalWorkDays.toPersianDigits()} روز", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = colors.success)
            Text("استراحت: ${summary.restCount.toPersianDigits()} روز", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = colors.info)
        }
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colors.infoBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(workRatio)
                    .fillMaxHeight()
                    .background(colors.success)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MonthMiniStat("روزکار", summary.dayShiftCount, "روز", colors.chartDay, Modifier.weight(1f))
            MonthMiniStat("عصرکار", summary.eveningShiftCount, "روز", colors.chartEvening, Modifier.weight(1f))
            MonthMiniStat("شبکار", summary.nightShiftCount, "روز", colors.chartNight, Modifier.weight(1f))
            MonthMiniStat("ساعات", approxHours, "ساعت", colors.primaryAccent, Modifier.weight(1.1f))
        }
    }
}

@Composable
private fun MonthMiniStat(
    title: String,
    count: Int,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = if (colors.isDark) 0.12f else 0.06f),
        border = BorderStroke(0.85.dp, color.copy(alpha = 0.20f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary, maxLines = 1)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "${count.toPersianDigits()} $unit", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        }
    }
}

@Composable
private fun FutureForecastCard(
    scheduleList: List<DayShiftStatus>,
    selectedDays: Int,
    onSelectDays: (Int) -> Unit
) {
    val colors = AppTheme.colors
    AppCard {
        AppSectionHeader(
            title = "برنامه پیش‌رو",
            icon = Icons.Default.QueryBuilder,
            accentColor = colors.primaryAccent
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(7, 14, 30).forEach { days ->
                AppCompactChip(
                    text = "${days.toPersianDigits()} روز",
                    selected = selectedDays == days,
                    onClick = { onSelectDays(days) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            items(scheduleList) { item -> TimelineDayItem(item = item) }
        }
    }
}

private data class NotableDaysData(
    val firstWorkDay: DayShiftStatus?,
    val lastWorkDay: DayShiftStatus?,
    val nearestRest: DayShiftStatus?,
    val nearestNight: DayShiftStatus?,
    val maxConsecutiveWork: Int
)

@Composable
private fun NotableDaysCard(notable: NotableDaysData) {
    val colors = AppTheme.colors
    val rows = buildList {
        notable.firstWorkDay?.let { add("اولین روز کاری بازه" to "${it.date.dayOfWeekName} ${it.date.formatPersian()}") }
        notable.lastWorkDay?.let { add("آخرین روز کاری بازه" to "${it.date.dayOfWeekName} ${it.date.formatPersian()}") }
        notable.nearestRest?.let { add("نزدیک‌ترین استراحت" to "${it.date.dayOfWeekName} ${it.date.formatPersian()}") }
        notable.nearestNight?.let { add("نزدیک‌ترین شیفت شب" to "${it.date.dayOfWeekName} ${it.date.formatPersian()}") }
        if (notable.maxConsecutiveWork > 0) {
            add("بیشترین کار متوالی" to "${notable.maxConsecutiveWork.toPersianDigits()} روز پشت سر هم")
        }
    }

    AppCard {
        AppSectionHeader(
            title = "روزهای شاخص بازه",
            icon = Icons.Default.Info,
            accentColor = colors.primaryAccent
        )
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.cardSubtleBg,
            border = BorderStroke(0.85.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                rows.forEachIndexed { idx, (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = label, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        Text(text = value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                    }
                    if (idx < rows.lastIndex) {
                        HorizontalDivider(color = colors.divider, thickness = 0.65.dp, modifier = Modifier.padding(horizontal = 10.dp))
                    }
                }
            }
        }
    }
}

private data class AnnualData(
    val year: Int,
    val totalWork: Int,
    val totalRest: Int,
    val totalDays: Int,
    val totalDay: Int,
    val totalEve: Int,
    val totalNight: Int,
    val monthList: List<Pair<String, ShiftCalculationResult>>
)

@Composable
private fun AnnualReportCard(
    annualData: AnnualData,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    val totalDays = annualData.totalDays.coerceAtLeast(1)
    val workPct = (annualData.totalWork * 100) / totalDays
    val restPct = (annualData.totalRest * 100) / totalDays

    AppCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    haptic.performSelectionFeedback()
                    onToggleExpand()
                }
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppSectionHeader(
                title = "گزارش سالانه (${annualData.year.toPersianDigits()})",
                icon = Icons.Default.Assessment,
                accentColor = colors.primaryAccent,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "بستن" else "مشاهده ماه‌ها",
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppKpiTile(
                title = "روزهای کاری سال",
                value = "${annualData.totalWork.toPersianDigits()} روز",
                subtitle = "${workPct.toPersianDigits()}٪ کل سال",
                icon = Icons.Default.WorkHistory,
                accentColor = colors.success,
                modifier = Modifier.weight(1f)
            )
            AppKpiTile(
                title = "استراحت سال",
                value = "${annualData.totalRest.toPersianDigits()} روز",
                subtitle = "${restPct.toPersianDigits()}٪ کل سال",
                icon = Icons.Default.LocalCafe,
                accentColor = colors.info,
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("تفکیک ۱۲ ماه سال", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.cardSubtleBg,
                    border = BorderStroke(0.85.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        annualData.monthList.forEachIndexed { idx, (mName, res) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = mName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("${res.totalWorkDays.toPersianDigits()} کاری", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = colors.success)
                                    Text("${res.restCount.toPersianDigits()} استراحت", style = MaterialTheme.typography.labelMedium, color = colors.info)
                                }
                            }
                            if (idx < annualData.monthList.lastIndex) {
                                HorizontalDivider(color = colors.divider, thickness = 0.65.dp, modifier = Modifier.padding(horizontal = 10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportOutputCard(
    isExporting: Boolean,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit,
    onOpenFullReport: () -> Unit
) {
    val colors = AppTheme.colors
    AppCard {
        AppSectionHeader(
            title = "خروجی و اشتراک‌گذاری",
            icon = Icons.Default.Description,
            accentColor = colors.primaryAccent
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppPrimaryButton(
                text = if (isExporting) "در حال ساخت..." else "خروجی PDF",
                icon = Icons.Default.PictureAsPdf,
                enabled = !isExporting,
                onClick = onExportPdf,
                modifier = Modifier.weight(1f),
                testTag = "btn_export_pdf"
            )
            AppPrimaryButton(
                text = if (isExporting) "در حال ساخت..." else "فایل اکسل",
                icon = Icons.Default.TableChart,
                enabled = !isExporting,
                containerColor = colors.success,
                onClick = onExportExcel,
                modifier = Modifier.weight(1f),
                testTag = "btn_export_excel"
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        AppOutlinedButton(
            text = "مشاهده متن گزارش و اشتراک متنی",
            icon = Icons.Default.Visibility,
            onClick = onOpenFullReport,
            modifier = Modifier.fillMaxWidth(),
            testTag = "btn_view_full_report"
        )
    }
}

@Composable
private fun FullReportSummaryDialog(
    startDate: JalaliDate,
    endDate: JalaliDate,
    summary: ShiftCalculationResult,
    notableDays: NotableDaysData,
    shiftType: MainShiftType,
    shiftGroup: ShiftGroup,
    onDismiss: () -> Unit,
    onShare: (String) -> Unit
) {
    val colors = AppTheme.colors
    val shiftTypeName = when (shiftType) {
        MainShiftType.IRREGULAR_THREE_SHIFT -> "سه نوبتی نامنظم (گروه ${shiftGroup.code})"
        MainShiftType.GENERAL_PERMANENT_DAY -> "جنرال شیفت (روزکار دائم)"
        MainShiftType.SHIFT_2_2_2_2 -> "نوبت‌کاری ۲-۲-۲-۲ (گروه ${shiftGroup.code})"
        MainShiftType.SHIFT_12_24_48 -> "نوبت‌کاری ۱۲-۲۴-۴۸ (گروه ${shiftGroup.code})"
    }

    val reportText = buildString {
        appendLine("گزارش تحلیلی شیفت کاری")
        appendLine("نوع شیفت: $shiftTypeName")
        appendLine("بازه زمانی: ${startDate.formatPersian()} تا ${endDate.formatPersian()} (${summary.totalCalculatedDays.toPersianDigits()} روز)")
        appendLine("─────────────────")
        appendLine("• روزهای کاری: ${summary.totalWorkDays.toPersianDigits()} روز")
        appendLine("• روزهای استراحت: ${summary.restCount.toPersianDigits()} روز")
        appendLine("• شیفت روز: ${summary.dayShiftCount.toPersianDigits()} روز")
        appendLine("• شیفت عصر: ${summary.eveningShiftCount.toPersianDigits()} روز")
        appendLine("• شیفت شب: ${summary.nightShiftCount.toPersianDigits()} روز")
        if (summary.workingHolidaysCount > 0) {
            appendLine("• شیفت در تعطیلات رسمی: ${summary.workingHolidaysCount.toPersianDigits()} روز")
        }
        if (notableDays.maxConsecutiveWork > 0) {
            appendLine("• بیشترین روز کاری متوالی: ${notableDays.maxConsecutiveWork.toPersianDigits()} روز")
        }
        appendLine("─────────────────")
        appendLine("تهیه شده توسط برنامه تقویم و شیفت کاری شیفت‌نگار")
    }

    AppModalDialog(onDismissRequest = onDismiss) {
        AppModalHeader(
            title = "گزارش جامع نوبت کاری",
            icon = Icons.Default.Description,
            accentColor = colors.primaryAccent
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.cardSubtleBg,
            border = BorderStroke(0.85.dp, colors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 320.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = reportText,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 20.sp,
                color = colors.textPrimary,
                modifier = Modifier.padding(12.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppOutlinedButton(text = "بستن", onClick = onDismiss, modifier = Modifier.weight(1f))
            AppPrimaryButton(text = "اشتراک‌گذاری", icon = Icons.Default.Share, onClick = { onShare(reportText) }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ErrorStateCard(message: String) {
    val colors = AppTheme.colors
    AppTonalCard(accentColor = colors.danger) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = colors.danger, modifier = Modifier.size(24.dp))
            Text(text = message, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = colors.onDangerBg)
        }
    }
}

@Composable
private fun ShiftLogbookTabContent(
    overtimeList: List<OvertimeEntity>,
    leavesList: List<LeaveEntity>,
    restList: List<RestEntity>,
    swapsList: List<ShiftSwapEntity>,
    notesList: List<NoteEntity> = emptyList(),
    tasksList: List<TaskEntity> = emptyList(),
    shiftReportsList: List<ShiftReportEntity>,
    activePattern: ShiftPattern?,
    effectiveMainType: MainShiftType,
    effectiveGroup: ShiftGroup,
    onAddShiftReport: () -> Unit,
    onEditShiftReport: (ShiftReportEntity) -> Unit,
    onDeleteShiftReport: ((Long) -> Unit)? = null
) {
    val context = LocalContext.current
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var reportToDelete by remember { mutableStateOf<ShiftReportEntity?>(null) }
    var isExportingAll by remember { mutableStateOf(false) }
    var exportingSingleId by remember { mutableStateOf<Long?>(null) }

    val patternName = activePattern?.shiftName ?: effectiveMainType.title

    if (reportToDelete != null) {
        val target = reportToDelete!!
        AppModalDialog(onDismissRequest = { reportToDelete = null }) {
            AppModalHeader(
                title = "حذف گزارش شیفت",
                subtitle = "این عملیات غیرقابل بازگشت است.",
                icon = Icons.Default.Delete,
                accentColor = colors.danger
            )
            Text(
                text = "آیا از حذف گزارش «${target.title.ifBlank { "گزارش شیفت" }}» در تاریخ ${target.date.toPersianDigits()} اطمینان دارید؟",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppOutlinedButton(text = "انصراف", onClick = { reportToDelete = null }, modifier = Modifier.weight(1f))
                AppPrimaryButton(
                    text = "حذف گزارش",
                    containerColor = colors.danger,
                    onClick = {
                        target.id?.let { onDeleteShiftReport?.invoke(it) }
                        reportToDelete = null
                        Toast.makeText(context, "گزارش شیفت با موفقیت حذف شد.", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showPurchaseDialog) {
        PurchaseDialog(
            onDismissRequest = { showPurchaseDialog = false },
            onPurchaseSuccess = {
                Toast.makeText(context, "ارتقا با موفقیت انجام شد. می‌توانید خروجی دریافت کنید.", Toast.LENGTH_SHORT).show()
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AppCard {
            AppSectionHeader(
                title = "دفترچه ثبت رویداد و حوادث شیفت",
                subtitle = "ثبت وقایع کاری، تحویل نوبت و مستندسازی حوادث",
                icon = Icons.Default.Assignment,
                accentColor = colors.primaryAccent
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppPrimaryButton(
                    text = "ثبت گزارش جدید",
                    icon = Icons.Default.Add,
                    onClick = onAddShiftReport,
                    modifier = Modifier.weight(1f)
                )
                if (shiftReportsList.isNotEmpty()) {
                    AppOutlinedButton(
                        text = if (isExportingAll) "در حال ساخت..." else "PDF دفترچه",
                        icon = Icons.Default.PictureAsPdf,
                        enabled = !isExportingAll,
                        onClick = {
                            if (!LicenseManager.isFeatureUnlocked(context)) {
                                showPurchaseDialog = true
                                return@AppOutlinedButton
                            }
                            isExportingAll = true
                            scope.launch {
                                try {
                                    val file = ReportExportHelper.exportShiftReportsLogbookToPdf(
                                        context = context,
                                        reports = shiftReportsList,
                                        patternName = patternName
                                    )
                                    ReportExportHelper.shareFile(
                                        context = context,
                                        file = file,
                                        mimeType = "application/pdf",
                                        chooserTitle = "اشتراک دفترچه گزارش‌های شیفت"
                                    )
                                } catch (e: Exception) {
                                    Toast.makeText(context, "خطا در تولید PDF: ${e.message}", Toast.LENGTH_LONG).show()
                                } finally {
                                    isExportingAll = false
                                }
                            }
                        },
                        modifier = Modifier.weight(0.95f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppSectionHeader(
                title = "گزارش‌های ثبت‌شده",
                icon = Icons.Default.EventNote,
                accentColor = colors.primaryAccent,
                modifier = Modifier.weight(1f)
            )
            AppBadge(
                text = "${shiftReportsList.size}".toPersianDigits() + " گزارش",
                color = colors.primaryAccent
            )
        }

        if (shiftReportsList.isEmpty()) {
            AppEmptyState(
                icon = Icons.Default.AssignmentLate,
                title = "هنوز هیچ گزارش شیفتی ثبت نشده است",
                subtitle = "وقایع کاری، تحویل نوبت و حوادث را ثبت کرده و خروجی چاپی PDF دریافت کنید.",
                actionText = "ثبت اولین گزارش شیفت",
                onAction = onAddShiftReport
            )
        } else {
            val sortedReports = remember(shiftReportsList) { shiftReportsList.sortedByDescending { it.date } }
            sortedReports.forEach { report ->
                AppCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = report.title.ifBlank { "گزارش شیفت" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        AppBadge(
                            text = report.date.toPersianDigits(),
                            color = colors.primaryAccent,
                            icon = Icons.Default.CalendarToday
                        )
                    }

                    if (report.colleagues.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Group, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "همکاران / تحویل‌گیرنده: ${report.colleagues}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (report.eventsDescription.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = colors.cardSubtleBg,
                            border = BorderStroke(0.85.dp, colors.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(9.dp)) {
                                Text("شرح وقایع و اقدامات شیفت", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = colors.primaryAccent)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = report.eventsDescription, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                            }
                        }
                    }

                    if (report.incidentsDescription.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = colors.dangerBg,
                            border = BorderStroke(0.85.dp, colors.danger.copy(alpha = 0.28f))
                        ) {
                            Row(modifier = Modifier.padding(9.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = colors.danger, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text("گزارش حوادث / معایب فنی", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = colors.danger)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = report.incidentsDescription, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = colors.divider, thickness = 0.75.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { onEditShiftReport(report) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ویرایش", style = MaterialTheme.typography.labelMedium)
                            }
                            val isSingleExporting = exportingSingleId == report.id
                            TextButton(
                                onClick = {
                                    if (!LicenseManager.isFeatureUnlocked(context)) {
                                        showPurchaseDialog = true
                                        return@TextButton
                                    }
                                    if (isSingleExporting) return@TextButton
                                    exportingSingleId = report.id
                                    scope.launch {
                                        try {
                                            val file = ReportExportHelper.exportSingleShiftReportToPdf(context, report, patternName)
                                            ReportExportHelper.shareFile(context, file, "application/pdf", "اشتراک برگه گزارش شیفت")
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "خطا در تولید PDF: ${e.message}", Toast.LENGTH_LONG).show()
                                        } finally {
                                            exportingSingleId = null
                                        }
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                if (isSingleExporting) {
                                    CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PDF", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        TextButton(
                            onClick = { reportToDelete = report },
                            colors = ButtonDefaults.textButtonColors(contentColor = colors.danger),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("حذف", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Event Statistics Card
        AppCard {
            AppSectionHeader(
                title = "آمار رویدادهای ثبت‌شده",
                icon = Icons.Default.Analytics,
                accentColor = colors.primaryAccent
            )
            Spacer(modifier = Modifier.height(10.dp))

            val otMins = overtimeList.sumOf { it.durationMinutes }
            val lvMins = leavesList.sumOf { it.durationMinutes }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppKpiTile("اضافه‌کاری", "${(otMins / 60).toPersianDigits()} س", Icons.Default.MoreTime, colors.primaryAccent, Modifier.weight(1f))
                AppKpiTile("مرخصی", "${(lvMins / 60).toPersianDigits()} س", Icons.Default.FlightTakeoff, colors.warning, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppKpiTile("استراحت ثبت‌شده", restList.size.toPersianDigits(), Icons.Default.Bedtime, colors.info, Modifier.weight(1f))
                AppKpiTile("تعویض شیفت", swapsList.size.toPersianDigits(), Icons.Default.SwapHoriz, colors.violet, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppKpiTile("یادداشت", notesList.size.toPersianDigits(), Icons.Default.EditNote, colors.primaryAccent, Modifier.weight(1f))
                AppKpiTile("گزارش", shiftReportsList.size.toPersianDigits(), Icons.Default.Assignment, colors.success, Modifier.weight(1f))
                AppKpiTile("وظایف", tasksList.size.toPersianDigits(), Icons.Default.TaskAlt, colors.danger, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private data class RangeLoggedRecordsData(
    val overtime: List<OvertimeEntity>,
    val leaves: List<LeaveEntity>,
    val rests: List<RestEntity>,
    val swaps: List<ShiftSwapEntity>,
    val notes: List<NoteEntity>,
    val shiftReports: List<ShiftReportEntity>
) {
    val overtimeMinutes: Int get() = overtime.sumOf { it.durationMinutes }
    val leaveMinutes: Int get() = leaves.sumOf { it.durationMinutes }
    val totalCount: Int
        get() = overtime.size + leaves.size + rests.size + swaps.size + notes.size + shiftReports.size
}

private fun normalizeIsoDate(raw: String): String = raw.trim().replace("/", "-")

private fun formatMinutesToHoursFa(totalMinutes: Int): String {
    val safe = totalMinutes.coerceAtLeast(0)
    val h = safe / 60
    val m = safe % 60
    return if (m == 0) {
        "${h.toPersianDigits()} س"
    } else {
        "${h.toPersianDigits()}:${m.toString().padStart(2, '0').toPersianDigits()} س"
    }
}

@Composable
private fun RealRecordsSummaryCard(
    records: RangeLoggedRecordsData,
    startDate: JalaliDate,
    endDate: JalaliDate
) {
    val colors = AppTheme.colors
    AppCard(modifier = Modifier.testTag("reports_real_records_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppSectionHeader(
                title = "سوابق واقعی ثبت‌شده در بازه",
                subtitle = "${startDate.formatPersian()} تا ${endDate.formatPersian()}",
                icon = Icons.Default.FactCheck,
                accentColor = colors.success,
                modifier = Modifier.weight(1f)
            )
            AppBadge(
                text = "${records.totalCount.toPersianDigits()} مورد",
                color = if (records.totalCount > 0) colors.success else colors.textMuted
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppKpiTile(
                title = "اضافه‌کاری واقعی",
                value = formatMinutesToHoursFa(records.overtimeMinutes),
                icon = Icons.Default.MoreTime,
                accentColor = colors.primaryAccent,
                modifier = Modifier.weight(1f)
            )
            AppKpiTile(
                title = "مرخصی ثبت‌شده",
                value = if (records.leaveMinutes > 0) {
                    formatMinutesToHoursFa(records.leaveMinutes)
                } else {
                    "${records.leaves.size.toPersianDigits()} مورد"
                },
                icon = Icons.Default.FlightTakeoff,
                accentColor = colors.warning,
                modifier = Modifier.weight(1f)
            )
            AppKpiTile(
                title = "استراحت/جابه‌جایی",
                value = "${(records.rests.size + records.swaps.size).toPersianDigits()} مورد",
                icon = Icons.Default.SwapHoriz,
                accentColor = colors.info,
                modifier = Modifier.weight(1f)
            )
        }

        if (records.totalCount == 0) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "هیچ سابقه ثبت‌شده‌ای در این بازه وجود ندارد.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RangeLoggedRecordsDetailCard(
    records: RangeLoggedRecordsData,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()

    AppCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    haptic.performSelectionFeedback()
                    onToggleExpand()
                }
                .testTag("reports_range_details_toggle")
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppSectionHeader(
                title = "جزئیات سوابق ثبت‌شده بازه",
                subtitle = "${records.totalCount.toPersianDigits()} رکورد واقعی",
                icon = Icons.Default.ListAlt,
                accentColor = colors.primaryAccent,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "بستن جزئیات" else "نمایش جزئیات",
                tint = colors.textSecondary
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn(tween(180)) + expandVertically(),
            exit = fadeOut(tween(140)) + shrinkVertically()
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (records.totalCount == 0) {
                    Text(
                        text = "در بازه انتخابی هیچ اضافه‌کاری، مرخصی، استراحت، تعویض شیفت، یادداشت یا گزارشی ثبت نشده است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )
                } else {
                    data class RecordRowItem(
                        val date: String,
                        val type: String,
                        val detail: String,
                        val color: Color
                    )

                    val rows = buildList {
                        records.overtime.forEach {
                            add(
                                RecordRowItem(
                                    date = it.date,
                                    type = "اضافه‌کاری",
                                    detail = buildString {
                                        append(formatMinutesToHoursFa(it.durationMinutes))
                                        if (it.description.isNotBlank()) append(" • ${it.description}")
                                    },
                                    color = colors.primaryAccent
                                )
                            )
                        }
                        records.leaves.forEach {
                            add(
                                RecordRowItem(
                                    date = it.date,
                                    type = "مرخصی",
                                    detail = buildString {
                                        append(if (it.isHourly) formatMinutesToHoursFa(it.durationMinutes) else "روزانه")
                                        if (it.description.isNotBlank()) append(" • ${it.description}")
                                    },
                                    color = colors.warning
                                )
                            )
                        }
                        records.rests.forEach {
                            add(
                                RecordRowItem(
                                    date = it.date,
                                    type = "استراحت/مأموریت",
                                    detail = it.description.ifBlank { formatMinutesToHoursFa(it.durationMinutes) },
                                    color = colors.info
                                )
                            )
                        }
                        records.swaps.forEach {
                            add(
                                RecordRowItem(
                                    date = it.date,
                                    type = "تعویض شیفت",
                                    detail = "${it.originalShift} ← ${it.newShift}" +
                                        if (it.coworkerName.isNotBlank()) " (${it.coworkerName})" else "",
                                    color = colors.violet
                                )
                            )
                        }
                        records.notes.forEach {
                            add(
                                RecordRowItem(
                                    date = it.date,
                                    type = "یادداشت",
                                    detail = it.text,
                                    color = colors.textSecondary
                                )
                            )
                        }
                        records.shiftReports.forEach {
                            add(
                                RecordRowItem(
                                    date = it.date,
                                    type = "گزارش شیفت",
                                    detail = it.title.ifBlank { "گزارش ثبت‌شده" },
                                    color = colors.success
                                )
                            )
                        }
                    }.sortedByDescending { normalizeIsoDate(it.date) }

                    rows.take(50).forEach { row ->
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = colors.cardSubtleBg,
                            border = BorderStroke(0.75.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = row.type,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = row.color
                                    )
                                    if (row.detail.isNotBlank()) {
                                        Text(
                                            text = row.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = row.date.toPersianDigits(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )
                            }
                        }
                    }
                    if (rows.size > 50) {
                        Text(
                            text = "و ${(rows.size - 50).toPersianDigits()} مورد دیگر (برای مشاهده کامل خروجی PDF/Excel بگیرید).",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                    }
                }
            }
        }
    }
}

