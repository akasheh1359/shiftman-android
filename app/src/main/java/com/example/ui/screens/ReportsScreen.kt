package com.example.ui.screens

import com.example.core.licensing.LicenseManager
import com.example.ui.components.PurchaseDialog
import com.example.ui.theme.isAppInDarkTheme

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AssignmentLate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QueryBuilder
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.export.ReportExportHelper
import com.example.core.shift.DayShiftStatus
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCalculationResult
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.core.shift.ShiftType
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftReportEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.data.local.entities.TaskEntity
import com.example.ui.components.PersianDatePickerDialog
import com.example.ui.components.ShiftCategoryIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import com.example.ui.components.ShiftReportDialog
import com.example.ui.theme.AppIcons
import com.example.ui.theme.ShiftDayColor
import com.example.ui.theme.ShiftDayColorBg
import com.example.ui.theme.ShiftEveningColor
import com.example.ui.theme.ShiftEveningColorBg
import com.example.ui.theme.ShiftHolidayColor
import com.example.ui.theme.ShiftHolidayColorBg
import com.example.ui.theme.ShiftNightColor
import com.example.ui.theme.ShiftNightColorBg
import com.example.ui.theme.ShiftRestColor
import com.example.ui.theme.ShiftRestColorBg

/**
 * Redesigned, professional and analytical Reports Screen.
 * Strictly uses [ShiftSchedule] and [ShiftCalculationEngine] as the Single Source of Truth.
 */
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
    val scope = rememberCoroutineScope()
    val today = remember { JalaliDate.today() }

    var isExporting by remember { mutableStateOf(false) }
    var exportStatusMessage by remember { mutableStateOf<String?>(null) }

    // Resolve effective shift configuration
    val (effectiveMainType, effectiveGroup) = remember(activePattern, currentMainType, currentGroup) {
        if (activePattern != null) {
            ShiftCalculationEngine.detectMainShiftType(activePattern)
        } else {
            Pair(currentMainType, currentGroup)
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: داشبورد تحلیلی و آماری, 1: دفترچه گزارش و یادداشت

    // Range selector state (defaults to current month: 1st to last day of current Jalali month)
    var rangeStartDate by remember {
        mutableStateOf(JalaliDate(today.year, today.month, 1))
    }
    var rangeEndDate by remember {
        mutableStateOf(JalaliDate(today.year, today.month, JalaliDate.daysInMonth(today.year, today.month)))
    }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    // Future forecast chip state (7, 14, 30 days)
    var futureDaysCount by remember { mutableIntStateOf(14) }

    // Monthly report selected month
    var monthlyReportMonth by remember { mutableIntStateOf(today.month) }
    var monthlyReportYear by remember { mutableIntStateOf(today.year) }

    // Annual report expandable state
    var isAnnualExpanded by remember { mutableStateOf(false) }

    // Full Report Summary Dialog
    var showFullSummaryDialog by remember { mutableStateOf(false) }

    // Shift report dialog states (Tab 1)
    var showShiftReportDialog by remember { mutableStateOf(false) }
    var reportToEdit by remember { mutableStateOf<ShiftReportEntity?>(null) }
    var showPurchaseDialog by remember { mutableStateOf(false) }

    // Primary calculation state for the selected range (Safe & Robust)
    var calculationError by remember { mutableStateOf<String?>(null) }

    val rangeSummaryResult = remember(rangeStartDate, rangeEndDate, effectiveMainType, effectiveGroup) {
        try {
            calculationError = null
            val start = if (rangeStartDate <= rangeEndDate) rangeStartDate else rangeEndDate
            val end = if (rangeStartDate <= rangeEndDate) rangeEndDate else rangeStartDate
            ShiftSchedule.calculateRange(start, end, effectiveMainType, effectiveGroup)
        } catch (e: Exception) {
            calculationError = "محاسبه گزارش انجام نشد. دوباره تلاش کنید."
            null
        }
    }

    // Days in selected range for the timeline / list
    val daysInRange = remember(rangeStartDate, rangeEndDate, effectiveMainType, effectiveGroup) {
        try {
            val start = if (rangeStartDate <= rangeEndDate) rangeStartDate else rangeEndDate
            val end = if (rangeStartDate <= rangeEndDate) rangeEndDate else rangeStartDate
            val totalDays = (end.toJdn() - start.toJdn() + 1).toInt().coerceIn(1, 730)
            val list = ArrayList<DayShiftStatus>(totalDays)
            var cur = start
            for (i in 0 until totalDays) {
                list.add(ShiftSchedule.getDayStatus(cur, effectiveMainType, effectiveGroup))
                if (i < totalDays - 1) {
                    cur = cur.addDays(1)
                }
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Nearest Upcoming Work Shift from today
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
            if (foundDate != null && foundShift != null) {
                Triple(foundShift, foundDate, diffDays)
            } else {
                Triple(todayStatus.shiftType, today, 0L)
            }
        }
    }

    // Future schedule projection
    val futureScheduleList = remember(today, futureDaysCount, effectiveMainType, effectiveGroup) {
        (0 until futureDaysCount).map { offset ->
            val d = today.addDays(offset.toLong())
            ShiftSchedule.getDayStatus(d, effectiveMainType, effectiveGroup)
        }
    }

    // Monthly Report Result for selected month
    val monthlyReportResult = remember(monthlyReportYear, monthlyReportMonth, effectiveMainType, effectiveGroup) {
        val daysInMonth = JalaliDate.daysInMonth(monthlyReportYear, monthlyReportMonth)
        val start = JalaliDate(monthlyReportYear, monthlyReportMonth, 1)
        val end = JalaliDate(monthlyReportYear, monthlyReportMonth, daysInMonth)
        ShiftSchedule.calculateRange(start, end, effectiveMainType, effectiveGroup)
    }

    // Annual Summary (12 months breakdown)
    val annualSummary = remember(monthlyReportYear, effectiveMainType, effectiveGroup) {
        val monthResults = (1..12).map { m ->
            val daysInM = JalaliDate.daysInMonth(monthlyReportYear, m)
            val st = JalaliDate(monthlyReportYear, m, 1)
            val en = JalaliDate(monthlyReportYear, m, daysInM)
            val res = ShiftSchedule.calculateRange(st, en, effectiveMainType, effectiveGroup)
            Pair(JalaliDate.MONTH_NAMES[m - 1], res)
        }
        val totalWork = monthResults.sumOf { it.second.totalWorkDays }
        val totalRest = monthResults.sumOf { it.second.restCount }
        val totalDays = monthResults.sumOf { it.second.totalCalculatedDays }
        val totalDay = monthResults.sumOf { it.second.dayShiftCount }
        val totalEve = monthResults.sumOf { it.second.eveningShiftCount }
        val totalNight = monthResults.sumOf { it.second.nightShiftCount }
        AnnualData(
            year = monthlyReportYear,
            totalWork = totalWork,
            totalRest = totalRest,
            totalDays = totalDays,
            totalDay = totalDay,
            totalEve = totalEve,
            totalNight = totalNight,
            monthList = monthResults
        )
    }

    // Notable Days in range
    val notableDays = remember(daysInRange, today, effectiveMainType, effectiveGroup) {
        val firstWork = daysInRange.firstOrNull { it.shiftType.isWork }
        val lastWork = daysInRange.lastOrNull { it.shiftType.isWork }

        // Nearest rest from today
        var nextRest: DayShiftStatus? = null
        for (i in 0..30) {
            val d = today.addDays(i.toLong())
            val st = ShiftSchedule.getDayStatus(d, effectiveMainType, effectiveGroup)
            if (!st.shiftType.isWork) {
                nextRest = st
                break
            }
        }

        // Nearest night shift from today
        var nextNight: DayShiftStatus? = null
        for (i in 0..60) {
            val d = today.addDays(i.toLong())
            val st = ShiftSchedule.getDayStatus(d, effectiveMainType, effectiveGroup)
            if (st.shiftType.category == ShiftCategory.NIGHT) {
                nextNight = st
                break
            }
        }

        // Max consecutive work days
        var maxStreak = 0
        var currentStreak = 0
        for (item in daysInRange) {
            if (item.shiftType.isWork) {
                currentStreak++
                if (currentStreak > maxStreak) maxStreak = currentStreak
            } else {
                currentStreak = 0
            }
        }

        NotableDaysData(
            firstWorkDay = firstWork,
            lastWorkDay = lastWork,
            nearestRest = nextRest,
            nearestNight = nextNight,
            maxConsecutiveWork = maxStreak
        )
    }

    // Shift report dialog (Tab 1)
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

    // Persian Date Pickers
    if (showStartPicker) {
        PersianDatePickerDialog(
            initialDate = rangeStartDate,
            onDateSelected = {
                rangeStartDate = it
                showStartPicker = false
            },
            onDismiss = { showStartPicker = false }
        )
    }

    if (showEndPicker) {
        PersianDatePickerDialog(
            initialDate = rangeEndDate,
            onDateSelected = {
                rangeEndDate = it
                showEndPicker = false
            },
            onDismiss = { showEndPicker = false }
        )
    }

    // Full Report Summary Dialog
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

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Section 1: Professional Header
        ReportHeaderSection(
            effectiveMainType = effectiveMainType,
            effectiveGroup = effectiveGroup,
            activePattern = activePattern
        )

        // =========================================================================
        // Tab Bar: [ داشبورد تحلیلی ]   [ ثبت گزارش شیفت ]
        // =========================================================================
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            shape = CircleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("reports_tabs_header")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabSelectedColor = Color(0xFF10B981) // Light bright green (Emerald)

                // تب 1: داشبورد تحلیلی و آماری
                Surface(
                    shape = CircleShape,
                    color = if (selectedTab == 0) tabSelectedColor else Color.Transparent,
                    shadowElevation = if (selectedTab == 0) 3.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable { selectedTab = 0 }
                        .testTag("tab_analytics_dashboard")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = if (selectedTab == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "داشبورد تحلیلی",
                            fontSize = 13.5.sp,
                            fontWeight = if (selectedTab == 0) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (selectedTab == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // تب 2: دفترچه ثبت گزارش شیفت
                Surface(
                    shape = CircleShape,
                    color = if (selectedTab == 1) tabSelectedColor else Color.Transparent,
                    shadowElevation = if (selectedTab == 1) 3.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable { selectedTab = 1 }
                        .testTag("tab_shift_logbook")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = null,
                            tint = if (selectedTab == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ثبت گزارش شیفت",
                            fontSize = 13.5.sp,
                            fontWeight = if (selectedTab == 1) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (selectedTab == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        if (selectedTab == 0) {
            // Tab 0: Analytical Dashboard
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (calculationError != null) {
                    // Error State
                    ErrorStateCard(message = calculationError ?: "خطا در محاسبه")
                } else if (rangeSummaryResult == null || rangeSummaryResult.totalCalculatedDays <= 0) {
                    // Empty State
                    EmptyStateCard()
                } else {
                    // Section 3: Range Selector
                    ReportDateRangeSection(
                        startDate = rangeStartDate,
                        endDate = rangeEndDate,
                        onOpenStartPicker = { showStartPicker = true },
                        onOpenEndPicker = { showEndPicker = true },
                        onPresetSelected = { start, end ->
                            rangeStartDate = start
                            rangeEndDate = end
                        },
                        today = today
                    )

                    // Section 2: Summary Status Card
                    ReportSummaryStatusCard(
                        summary = rangeSummaryResult,
                        effectiveMainType = effectiveMainType
                    )

                    // Section 8: Nearest Shift Card
                    NearestShiftCard(
                        shiftType = nearestShiftInfo.first,
                        date = nearestShiftInfo.second,
                        diffDays = nearestShiftInfo.third
                    )

                    // Section 4: Statistical Breakdown
                    ShiftStatisticsCard(
                        summary = rangeSummaryResult
                    )

                    // Section 9: Notable Days
                    NotableDaysCard(
                        notable = notableDays
                    )

                    // Section 5: Summary Shift Calendar / Timeline
                    ShiftCalendarTimelineCard(
                        days = daysInRange
                    )

                    // Section 7: Future Forecast
                    FutureForecastCard(
                        scheduleList = futureScheduleList,
                        selectedDays = futureDaysCount,
                        onSelectDays = { futureDaysCount = it }
                    )

                    // Section 6: Monthly Report
                    MonthlyReportCard(
                        year = monthlyReportYear,
                        month = monthlyReportMonth,
                        summary = monthlyReportResult,
                        onMonthChange = { newYear, newMonth ->
                            monthlyReportYear = newYear
                            monthlyReportMonth = newMonth
                        }
                    )

                    // Section 10: Annual Report (Expandable)
                    AnnualReportCard(
                        annualData = annualSummary,
                        isExpanded = isAnnualExpanded,
                        onToggleExpand = { isAnnualExpanded = !isAnnualExpanded }
                    )

                    // Section 11: Report Output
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

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        } else {
            // Tab 1: Shift Logbook & Custom Event Lists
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

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 1 — Professional Header
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@Composable
private fun ReportHeaderSection(
    effectiveMainType: MainShiftType,
    effectiveGroup: ShiftGroup,
    activePattern: ShiftPattern?
) {
    val shiftBadgeText = when {
        activePattern != null && activePattern.shiftName.isNotBlank() -> activePattern.shiftName
        effectiveMainType == MainShiftType.IRREGULAR_THREE_SHIFT -> "سه نوبتی (گروه ${effectiveGroup.code})"
        effectiveMainType == MainShiftType.GENERAL_PERMANENT_DAY -> "روزکار دائم"
        effectiveMainType == MainShiftType.SHIFT_2_2_2_2 -> "۲-۲-۲-۲ (گروه ${effectiveGroup.code})"
        effectiveMainType == MainShiftType.SHIFT_12_24_48 -> "۱۲-۲۴-۴۸ (گروه ${effectiveGroup.code})"
        else -> "شیفت کاری"
    }

    val isDark = isAppInDarkTheme()
    Surface(
        color = if (isDark) Color(0xFF142921) else MaterialTheme.colorScheme.primary,
        border = if (isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Surface(
                    color = if (isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isDark) MaterialTheme.colorScheme.outlineVariant else Color.White.copy(alpha = 0.3f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = if (isDark) MaterialTheme.colorScheme.primary else Color.White,
                        modifier = Modifier
                            .padding(9.dp)
                            .size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "گزارش‌ها و تحلیل شیفت",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "تحلیل و بررسی جامع وضعیت نوبت کاری و کاردکس",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Shift Badge
            Surface(
                color = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.22f),
                shape = CircleShape,
                border = BorderStroke(1.dp, if (isDark) MaterialTheme.colorScheme.outlineVariant else Color.White.copy(alpha = 0.4f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isDark) MaterialTheme.colorScheme.primary else Color.White)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = shiftBadgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 2 — Summary Status Card
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@Composable
private fun ReportSummaryStatusCard(
    summary: ShiftCalculationResult,
    effectiveMainType: MainShiftType
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Assessment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "خلاصه وضعیت بازه",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${summary.totalCalculatedDays.toPersianDigits()} روز کل",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3x2 Grid of Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricItemBox(
                    title = "روزهای کاری",
                    value = summary.totalWorkDays.toPersianDigits(),
                    unit = "روز",
                    color = MaterialTheme.colorScheme.primary,
                    bgColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.weight(1f)
                )
                MetricItemBox(
                    title = "روزهای استراحت",
                    value = summary.restCount.toPersianDigits(),
                    unit = "روز",
                    color = ShiftRestColor,
                    bgColor = ShiftRestColorBg,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricItemBox(
                    title = "شیفت روز",
                    value = summary.dayShiftCount.toPersianDigits(),
                    unit = "روز",
                    color = ShiftDayColor,
                    bgColor = ShiftDayColorBg,
                    modifier = Modifier.weight(1f)
                )
                MetricItemBox(
                    title = "شیفت عصر",
                    value = summary.eveningShiftCount.toPersianDigits(),
                    unit = "روز",
                    color = ShiftEveningColor,
                    bgColor = ShiftEveningColorBg,
                    modifier = Modifier.weight(1f)
                )
                MetricItemBox(
                    title = "شیفت شب",
                    value = summary.nightShiftCount.toPersianDigits(),
                    unit = "روز",
                    color = ShiftNightColor,
                    bgColor = ShiftNightColorBg,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricItemBox(
    title: String,
    value: String,
    unit: String,
    color: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    val isDark = isAppInDarkTheme()
    val effectiveBg = if (isDark) color.copy(alpha = 0.18f) else bgColor
    val effectiveBorder = if (isDark) color.copy(alpha = 0.35f) else color.copy(alpha = 0.2f)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = effectiveBg,
        border = BorderStroke(1.dp, effectiveBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = color,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = unit,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 3 — Range Selector
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReportDateRangeSection(
    startDate: JalaliDate,
    endDate: JalaliDate,
    onOpenStartPicker: () -> Unit,
    onOpenEndPicker: () -> Unit,
    onPresetSelected: (JalaliDate, JalaliDate) -> Unit,
    today: JalaliDate
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "بازه گزارش",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Two Date Pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // From Date
                DatePickerField(
                    label = "از تاریخ",
                    date = startDate,
                    onClick = onOpenStartPicker,
                    modifier = Modifier.weight(1f)
                )

                // To Date
                DatePickerField(
                    label = "تا تاریخ",
                    date = endDate,
                    onClick = onOpenEndPicker,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Preset Chips
            Text(
                text = "انتخاب سریع بازه:",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Today
                PresetPill(
                    text = "امروز",
                    onClick = { onPresetSelected(today, today) }
                )

                // This Week (Saturday to Friday)
                PresetPill(
                    text = "این هفته",
                    onClick = {
                        val dow = today.dayOfWeek
                        val start = today.addDays((-dow).toLong())
                        val end = today.addDays((6 - dow).toLong())
                        onPresetSelected(start, end)
                    }
                )

                // This Month
                PresetPill(
                    text = "این ماه",
                    onClick = {
                        val daysInMonth = JalaliDate.daysInMonth(today.year, today.month)
                        onPresetSelected(
                            JalaliDate(today.year, today.month, 1),
                            JalaliDate(today.year, today.month, daysInMonth)
                        )
                    }
                )

                // Previous Month
                PresetPill(
                    text = "ماه قبل",
                    onClick = {
                        val prevYear = if (today.month == 1) today.year - 1 else today.year
                        val prevMonth = if (today.month == 1) 12 else today.month - 1
                        val daysInPrev = JalaliDate.daysInMonth(prevYear, prevMonth)
                        onPresetSelected(
                            JalaliDate(prevYear, prevMonth, 1),
                            JalaliDate(prevYear, prevMonth, daysInPrev)
                        )
                    }
                )

                // Next 30 Days
                PresetPill(
                    text = "۳۰ روز آینده",
                    onClick = {
                        onPresetSelected(today, today.addDays(29))
                    }
                )
            }
        }
    }
}

@Composable
private fun DatePickerField(
    label: String,
    date: JalaliDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = label,
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = date.formatPersian(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun PresetPill(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 4 — Statistical Breakdown Card
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@Composable
private fun ShiftStatisticsCard(
    summary: ShiftCalculationResult
) {
    val total = summary.totalCalculatedDays.coerceAtLeast(1)
    val dayPct = (summary.dayShiftCount * 100f / total)
    val evePct = (summary.eveningShiftCount * 100f / total)
    val nightPct = (summary.nightShiftCount * 100f / total)
    val restPct = (summary.restCount * 100f / total)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Timeline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "آمار نوبت کاری",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Multi-segment Horizontal Visual Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (summary.dayShiftCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(summary.dayShiftCount.toFloat())
                                .fillMaxSize()
                                .background(ShiftDayColor)
                        )
                    }
                    if (summary.eveningShiftCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(summary.eveningShiftCount.toFloat())
                                .fillMaxSize()
                                .background(ShiftEveningColor)
                        )
                    }
                    if (summary.nightShiftCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(summary.nightShiftCount.toFloat())
                                .fillMaxSize()
                                .background(ShiftNightColor)
                        )
                    }
                    if (summary.restCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(summary.restCount.toFloat())
                                .fillMaxSize()
                                .background(ShiftRestColor)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Items breakdown
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StatBreakdownRow(
                    icon = Icons.Default.WbSunny,
                    title = "روزکار",
                    count = summary.dayShiftCount,
                    percent = dayPct,
                    color = ShiftDayColor
                )
                StatBreakdownRow(
                    icon = Icons.Default.WbTwilight,
                    title = "عصرکار",
                    count = summary.eveningShiftCount,
                    percent = evePct,
                    color = ShiftEveningColor
                )
                StatBreakdownRow(
                    icon = Icons.Default.NightsStay,
                    title = "شبکار",
                    count = summary.nightShiftCount,
                    percent = nightPct,
                    color = ShiftNightColor
                )
                StatBreakdownRow(
                    icon = Icons.Default.CheckCircle,
                    title = "استراحت",
                    count = summary.restCount,
                    percent = restPct,
                    color = ShiftRestColor
                )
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
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${count.toPersianDigits()} روز",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    color = color.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50)
                ) {
                    val pctStr = String.format(java.util.Locale.US, "%.1f", percent).toPersianDigits()
                    Text(
                        text = "$pctStr٪",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = color,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 5 — Summary Shift Calendar / Timeline Card
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@Composable
private fun ShiftCalendarTimelineCard(
    days: List<DayShiftStatus>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تقویم شیفت",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${days.size.toPersianDigits()} روز در لیست",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Horizontal Scrollable Day Badges
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(days) { item ->
                    TimelineDayItem(item = item)
                }
            }
        }
    }
}

@Composable
private fun TimelineDayItem(item: DayShiftStatus) {
    val (badgeBg, badgeColor, badgeText) = when (item.shiftType.category) {
        ShiftCategory.DAY -> Triple(ShiftDayColorBg, ShiftDayColor, "روزکار")
        ShiftCategory.EVENING -> Triple(ShiftEveningColorBg, ShiftEveningColor, "عصرکار")
        ShiftCategory.NIGHT -> Triple(ShiftNightColorBg, ShiftNightColor, "شبکار")
        ShiftCategory.REST -> Triple(ShiftRestColorBg, ShiftRestColor, "استراحت")
    }

    val isDark = isAppInDarkTheme()
    val effectiveBg = if (isDark) badgeColor.copy(alpha = 0.18f) else badgeBg
    val effectiveBorder = if (isDark) {
        if (item.isOfficialHoliday) ShiftHolidayColor.copy(alpha = 0.5f) else badgeColor.copy(alpha = 0.35f)
    } else {
        if (item.isOfficialHoliday) ShiftHolidayColor.copy(alpha = 0.4f) else badgeColor.copy(alpha = 0.25f)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = effectiveBg,
        border = BorderStroke(1.dp, effectiveBorder),
        modifier = Modifier.width(92.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = item.date.dayOfWeekName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (item.isOfficialHoliday) ShiftHolidayColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.date.formatShort(),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeColor
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 6 — Monthly Report Card
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@Composable
private fun MonthlyReportCard(
    year: Int,
    month: Int,
    summary: ShiftCalculationResult,
    onMonthChange: (Int, Int) -> Unit
) {
    // Approximate hours calculation (8h standard or 12h)
    val approxHours = summary.totalWorkDays * 8

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header with month navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "گزارش ماهانه",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Month selector stepper
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val newM = if (month == 1) 12 else month - 1
                            val newY = if (month == 1) year - 1 else year
                            onMonthChange(newY, newM)
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "ماه قبل",
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = "${JalaliDate.MONTH_NAMES[month - 1]} ${year.toPersianDigits()}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )

                    IconButton(
                        onClick = {
                            val newM = if (month == 12) 1 else month + 1
                            val newY = if (month == 12) year + 1 else year
                            onMonthChange(newY, newM)
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ماه بعد",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Work vs Rest bar
            val totalMonthDays = summary.totalCalculatedDays.coerceAtLeast(1)
            val workRatio = summary.totalWorkDays.toFloat() / totalMonthDays

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "کاری: ${summary.totalWorkDays.toPersianDigits()} روز",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "استراحت: ${summary.restCount.toPersianDigits()} روز",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ShiftRestColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                val isDark = isAppInDarkTheme()
                val trackBg = if (isDark) ShiftRestColor.copy(alpha = 0.22f) else ShiftRestColorBg

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(trackBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(workRatio)
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Month Shift Detail Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MonthMiniStat(
                    title = "روزکار",
                    count = summary.dayShiftCount,
                    color = ShiftDayColor,
                    modifier = Modifier.weight(1f)
                )
                MonthMiniStat(
                    title = "عصرکار",
                    count = summary.eveningShiftCount,
                    color = ShiftEveningColor,
                    modifier = Modifier.weight(1f)
                )
                MonthMiniStat(
                    title = "شبکار",
                    count = summary.nightShiftCount,
                    color = ShiftNightColor,
                    modifier = Modifier.weight(1f)
                )
                MonthMiniStat(
                    title = "ساعات کار",
                    count = approxHours,
                    unit = "ساعت",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1.2f)
                )
            }
        }
    }
}

@Composable
private fun MonthMiniStat(
    title: String,
    count: Int,
    unit: String = "روز",
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${count.toPersianDigits()} $unit",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 7 — Future Forecast Card
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@Composable
private fun FutureForecastCard(
    scheduleList: List<DayShiftStatus>,
    selectedDays: Int,
    onSelectDays: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.QueryBuilder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "برنامه پیش‌رو",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                // 7, 14, 30 days pills
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(7, 14, 30).forEach { days ->
                        val isSel = selectedDays == days
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectDays(days) },
                            shape = RoundedCornerShape(50),
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = "${days.toPersianDigits()} روز",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Forecast items list
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(scheduleList) { item ->
                    TimelineDayItem(item = item)
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 8 — Nearest Shift Card
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@Composable
private fun NearestShiftCard(
    shiftType: ShiftType,
    date: JalaliDate,
    diffDays: Long
) {
    val distanceText = when (diffDays) {
        0L -> "امروز"
        1L -> "فردا"
        else -> "${diffDays.toPersianDigits()} روز دیگر"
    }

    val (badgeBg, badgeColor, badgeName) = when (shiftType.category) {
        ShiftCategory.DAY -> Triple(ShiftDayColorBg, ShiftDayColor, "روزکار")
        ShiftCategory.EVENING -> Triple(ShiftEveningColorBg, ShiftEveningColor, "عصرکار")
        ShiftCategory.NIGHT -> Triple(ShiftNightColorBg, ShiftNightColor, "شبکار")
        ShiftCategory.REST -> Triple(ShiftRestColorBg, ShiftRestColor, "استراحت")
    }

    val isDark = isAppInDarkTheme()
    val effectiveBg = if (isDark) badgeColor.copy(alpha = 0.18f) else badgeBg
    val effectiveBorder = if (isDark) badgeColor.copy(alpha = 0.35f) else badgeColor.copy(alpha = 0.35f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = effectiveBg,
        border = BorderStroke(1.dp, effectiveBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeColor
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "نزدیک‌ترین شیفت کاری",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$badgeName (${date.formatPersian(includeDayName = true)})",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = badgeColor
            ) {
                Text(
                    text = distanceText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 9 — Notable Days Card
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

private data class NotableDaysData(
    val firstWorkDay: DayShiftStatus?,
    val lastWorkDay: DayShiftStatus?,
    val nearestRest: DayShiftStatus?,
    val nearestNight: DayShiftStatus?,
    val maxConsecutiveWork: Int
)

@Composable
private fun NotableDaysCard(
    notable: NotableDaysData
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "روزهای قابل توجه",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                notable.firstWorkDay?.let { f ->
                    NotableRow(
                        title = "اولین روز کاری بازه",
                        value = "${f.date.dayOfWeekName} ${f.date.formatPersian()}"
                    )
                }
                notable.lastWorkDay?.let { l ->
                    NotableRow(
                        title = "آخرین روز کاری بازه",
                        value = "${l.date.dayOfWeekName} ${l.date.formatPersian()}"
                    )
                }
                notable.nearestRest?.let { r ->
                    NotableRow(
                        title = "نزدیک‌ترین استراحت",
                        value = "${r.date.dayOfWeekName} ${r.date.formatPersian()}"
                    )
                }
                notable.nearestNight?.let { n ->
                    NotableRow(
                        title = "نزدیک‌ترین شیفت شب",
                        value = "${n.date.dayOfWeekName} ${n.date.formatPersian()}"
                    )
                }
                if (notable.maxConsecutiveWork > 0) {
                    NotableRow(
                        title = "بیشترین روز کاری متوالی",
                        value = "${notable.maxConsecutiveWork.toPersianDigits()} روز پشت سر هم"
                    )
                }
            }
        }
    }
}

@Composable
private fun NotableRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 10 — Annual Report Card (Expandable)
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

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
    val totalDays = annualData.totalDays.coerceAtLeast(1)
    val workPct = (annualData.totalWork * 100) / totalDays
    val restPct = (annualData.totalRest * 100) / totalDays

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleExpand),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Assessment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "گزارش سالانه (سال ${annualData.year.toPersianDigits()})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Year summary metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("روزهای کاری سال", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("${annualData.totalWork.toPersianDigits()} روز ($workPct٪)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                val isDark = isAppInDarkTheme()
                val restSurfaceBg = if (isDark) ShiftRestColor.copy(alpha = 0.18f) else ShiftRestColorBg

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = restSurfaceBg,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("استراحت سال", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("${annualData.totalRest.toPersianDigits()} روز ($restPct٪)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = ShiftRestColor)
                    }
                }
            }

            // Expandable 12-month table
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Text(
                        text = "نمای تفکیک ماه به ماه:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    annualData.monthList.forEach { (mName, res) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = mName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "${res.totalWorkDays.toPersianDigits()} کاری",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${res.restCount.toPersianDigits()} استراحت",
                                    fontSize = 11.5.sp,
                                    color = ShiftRestColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Section 11 — Report Output Card & Dialog
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@Composable
private fun ReportOutputCard(
    isExporting: Boolean,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit,
    onOpenFullReport: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "خروجی و اشتراک‌گذاری گزارش",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // PDF Export Button
            Button(
                onClick = onExportPdf,
                enabled = !isExporting,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_export_pdf"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isExporting) "در حال ایجاد فایل PDF..." else "دریافت خروجی PDF (رسمی)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Excel Export Button
            Button(
                onClick = onExportExcel,
                enabled = !isExporting,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_export_excel"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32) // Forest Green for Excel
                )
            ) {
                Icon(
                    imageVector = Icons.Default.TableChart,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isExporting) "در حال ایجاد فایل اکسل..." else "دریافت خروجی اکسل (Excel)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Full Summary Text / Dialog Button
            OutlinedButton(
                onClick = onOpenFullReport,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("btn_view_full_report")
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "مشاهده متن گزارش و اشتراک متنی",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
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
    val shiftTypeName = when (shiftType) {
        MainShiftType.IRREGULAR_THREE_SHIFT -> "سه نوبتی نامنظم (گروه ${shiftGroup.code})"
        MainShiftType.GENERAL_PERMANENT_DAY -> "جنرال شیفت (روزکار دائم)"
        MainShiftType.SHIFT_2_2_2_2 -> "نوبت‌کاری ۲-۲-۲-۲ (گروه ${shiftGroup.code})"
        MainShiftType.SHIFT_12_24_48 -> "نوبت‌کاری ۱۲-۲۴-۴۸ (گروه ${shiftGroup.code})"
    }

    val reportText = buildString {
        appendLine("📊 گزارش تحلیلی شیفت کاری")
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
        appendLine("تهیه شده توسط برنامه تقویم و شیفت کاری")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("گزارش جامع نوبت کاری", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = reportText,
                            fontSize = 12.5.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onShare(reportText) },
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(40.dp)
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("اشتراک‌گذاری", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(40.dp)
            ) {
                Text("بستن", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    )
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Empty & Error State Cards
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

@Composable
private fun EmptyStateCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "گزارشی برای نمایش وجود ندارد",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "بازه زمانی دیگری را انتخاب کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
// Tab 1: Shift Logbook & Custom Event Lists
// ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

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
    val scope = rememberCoroutineScope()
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var reportToDelete by remember { mutableStateOf<ShiftReportEntity?>(null) }
    var isExportingAll by remember { mutableStateOf(false) }
    var exportingSingleId by remember { mutableStateOf<Long?>(null) }

    val patternName = activePattern?.shiftName ?: effectiveMainType.title

    // Delete Confirmation Dialog
    if (reportToDelete != null) {
        val target = reportToDelete!!
        AlertDialog(
            onDismissRequest = { reportToDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "حذف گزارش شیفت",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "آیا از حذف گزارش شیفت «${target.title.ifBlank { "گزارش شیفت" }}» در تاریخ ${target.date.toPersianDigits()} اطمینان دارید؟ این عملیات غیرقابل بازگشت است.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        target.id?.let { onDeleteShiftReport?.invoke(it) }
                        reportToDelete = null
                        Toast.makeText(context, "گزارش شیفت با موفقیت حذف شد.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف گزارش", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { reportToDelete = null }) {
                    Text("انصراف")
                }
            }
        )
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
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Shift Logbook Header & Action Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "دفترچه ثبت رویداد و حوادث شیفت",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "ثبت وقایع کاری، تحویل نوبت و مستندسازی حوادث",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onAddShiftReport,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(42.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ثبت گزارش جدید", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }

                    if (shiftReportsList.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                if (!LicenseManager.isFeatureUnlocked(context)) {
                                    showPurchaseDialog = true
                                    return@OutlinedButton
                                }
                                if (isExportingAll) return@OutlinedButton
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
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(42.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        ) {
                            if (isExportingAll) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("خروجی PDF دفترچه", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // 2. Shift Reports List Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.EventNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "گزارش‌های ثبت‌شده",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Text(
                    text = "${shiftReportsList.size}".toPersianDigits() + " گزارش",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        if (shiftReportsList.isEmpty()) {
            // Empty State Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AssignmentLate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "هنوز هیچ گزارش شیفتی ثبت نشده است",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "با ثبت گزارش شیفت، وقایع کاری، حوادث، مشخصات همکاران و تحویل نوبت را مستندسازی کرده و نسخه چاپی PDF دریافت کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onAddShiftReport,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ثبت اولین گزارش شیفت", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Reports list cards
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val sortedReports = remember(shiftReportsList) {
                    shiftReportsList.sortedByDescending { it.date }
                }

                sortedReports.forEach { report ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Header Row: Title & Date Pill
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = report.title.ifBlank { "گزارش شیفت" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarToday,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = report.date.toPersianDigits(),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            // Colleagues / Receiver info
                            if (report.colleagues.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Group,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "همکاران / تحویل‌گیرنده: ${report.colleagues}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Events & Actions description
                            if (report.eventsDescription.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "شرح وقایع و اقدامات شیفت:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = report.eventsDescription,
                                            fontSize = 12.5.sp,
                                            lineHeight = 19.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            // Incidents & Issues description (if present)
                            if (report.incidentsDescription.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp).padding(top = 1.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text(
                                                text = "گزارش حوادث / معایب فنی:",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = report.incidentsDescription,
                                                fontSize = 12.sp,
                                                lineHeight = 18.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            Spacer(modifier = Modifier.height(6.dp))

                            // Action buttons row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(
                                        onClick = { onEditShiftReport(report) },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("ویرایش", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                                                    val file = ReportExportHelper.exportSingleShiftReportToPdf(
                                                        context = context,
                                                        report = report,
                                                        patternName = patternName
                                                    )
                                                    ReportExportHelper.shareFile(
                                                        context = context,
                                                        file = file,
                                                        mimeType = "application/pdf",
                                                        chooserTitle = "اشتراک برگه گزارش شیفت"
                                                    )
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "خطا در تولید PDF: ${e.message}", Toast.LENGTH_LONG).show()
                                                } finally {
                                                    exportingSingleId = null
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        if (isSingleExporting) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.PictureAsPdf,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("خروجی PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                TextButton(
                                    onClick = { reportToDelete = report },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("حذف", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Comprehensive Event Statistics Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "آمار رویدادهای ثبت‌شده",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Row 1: Overtime & Leaves
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val otMins = overtimeList.sumOf { it.durationMinutes }
                    MetricItemBox(
                        title = "اضافه‌کاری",
                        value = "${otMins / 60}".toPersianDigits(),
                        unit = "ساعت",
                        color = MaterialTheme.colorScheme.primary,
                        bgColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier.weight(1f)
                    )

                    val lvMins = leavesList.sumOf { it.durationMinutes }
                    MetricItemBox(
                        title = "مرخصی",
                        value = "${lvMins / 60}".toPersianDigits(),
                        unit = "ساعت",
                        color = ShiftEveningColor,
                        bgColor = ShiftEveningColorBg,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Row 2: Rest & Swaps
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricItemBox(
                        title = "استراحت ثبت‌شده",
                        value = restList.size.toPersianDigits(),
                        unit = "مورد",
                        color = ShiftRestColor,
                        bgColor = ShiftRestColorBg,
                        modifier = Modifier.weight(1f)
                    )
                    MetricItemBox(
                        title = "تعویض شیفت",
                        value = swapsList.size.toPersianDigits(),
                        unit = "مورد",
                        color = ShiftNightColor,
                        bgColor = ShiftNightColorBg,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Row 3: Notes, Shift Reports & Tasks
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricItemBox(
                        title = "یادداشت‌ها",
                        value = notesList.size.toPersianDigits(),
                        unit = "مورد",
                        color = MaterialTheme.colorScheme.tertiary,
                        bgColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier.weight(1f)
                    )
                    MetricItemBox(
                        title = "گزارش شیفت",
                        value = shiftReportsList.size.toPersianDigits(),
                        unit = "مورد",
                        color = MaterialTheme.colorScheme.secondary,
                        bgColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier.weight(1f)
                    )
                    MetricItemBox(
                        title = "وظایف کاری",
                        value = tasksList.size.toPersianDigits(),
                        unit = "مورد",
                        color = ShiftHolidayColor,
                        bgColor = ShiftHolidayColorBg,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
