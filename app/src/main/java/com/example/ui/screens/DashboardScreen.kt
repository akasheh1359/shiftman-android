package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.collectAsState
import coil.compose.AsyncImage
import com.example.core.security.SecurityPreferences
import com.example.core.company.PredefinedCompanies
import java.io.File
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Send
import com.example.core.update.AppUpdateManager
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.ThemeMode
import com.example.core.haptic.rememberHapticManager
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import com.example.ui.theme.AppTheme
import com.example.ui.theme.isAppInDarkTheme
import com.example.ui.components.QuickAccessDuotoneIcon
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.DayShiftStatus
import com.example.core.shift.GenericPresetType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftType
import com.example.data.local.entities.CoworkerEntity
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.ui.components.DailyNoteDialog
import com.example.ui.components.DayActionMenuDialog
import com.example.ui.components.DayDetailsBottomSheet
import com.example.ui.components.DayEventDot
import com.example.ui.components.DayEventSummaryPills
import com.example.ui.components.EventChip
import com.example.ui.components.EventChipType
import com.example.ui.components.FourShiftsTableView
import com.example.ui.components.GraphicalShiftCalendar
import com.example.ui.components.LeaveDialog
import com.example.ui.components.LeaveEditDialog
import com.example.ui.components.Modern3DIcon
import com.example.ui.components.Modern3DIcons
import com.example.ui.components.OvertimeDialog
import com.example.ui.components.OvertimeEditDialog
import com.example.ui.components.PersianDatePickerDialog
import com.example.ui.components.RestDialog
import com.example.ui.components.RestEditDialog
import com.example.ui.components.ShiftSwapDialog
import com.example.ui.components.ShiftSwapEditDialog
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.DailyNoteEditDialog
import com.example.ui.components.DashboardMonthSwitcherBar
import com.example.ui.components.HomeUserInfoHeaderCard
import com.example.ui.components.ShiftTypeBadge
import com.example.ui.components.SmartNextShiftCard
import com.example.ui.components.WelcomeShiftDialog
import com.example.ui.components.getShiftCategoryIcon
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.delay
import com.example.ui.theme.AppIcons
import com.example.ui.theme.ShiftHolidayColor
import com.example.ui.theme.TodayHighlightLight
import com.example.ui.theme.getShiftCategoryTextColor

@Composable
fun DashboardScreen(
    activePattern: ShiftPattern?,
    allPatterns: List<ShiftPattern>,
    overtimeList: List<OvertimeEntity>,
    leavesList: List<LeaveEntity>,
    restList: List<RestEntity>,
    swapsList: List<ShiftSwapEntity>,
    notesList: List<NoteEntity>,
    onSelectPattern: (Long) -> Unit,
    onSelectPreset: (GenericPresetType, String) -> Unit = { _, _ -> },
    onSaveOvertime: (OvertimeEntity) -> Unit,
    onDeleteOvertime: (Long) -> Unit,
    onSaveLeave: (LeaveEntity) -> Unit,
    onDeleteLeave: (Long) -> Unit,
    onSaveRest: (RestEntity) -> Unit,
    onDeleteRest: (Long) -> Unit,
    onSaveSwap: (ShiftSwapEntity) -> Unit,
    onDeleteSwap: (Long) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onNavigateToShiftBuilder: () -> Unit,
    onNavigateToTasks: () -> Unit = {},
    onNavigateToCalendar: () -> Unit = {},
    onNavigateToReports: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onOpenShiftPatternSettings: () -> Unit = onNavigateToSettings,
    onOpenBackupHub: () -> Unit = onNavigateToSettings,
    coworkersList: List<CoworkerEntity> = emptyList(),
    onSaveCoworkerAndReturn: (CoworkerEntity, (CoworkerEntity) -> Unit) -> Unit = { c, cb -> cb(c) },
    onPerformBackup: suspend (android.content.Context) -> Result<String> = { Result.success("ShiftMan_Backup.json") }
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var today by remember { mutableStateOf(JalaliDate.today()) }
    val hapticManager = rememberHapticManager()
    var currentYear by remember { mutableIntStateOf(today.year) }
    var currentMonth by remember { mutableIntStateOf(today.month) }

    fun syncTodayAndMaybeMonth() {
        val latest = JalaliDate.today()
        if (latest != today) {
            val wasViewingOldTodayMonth = currentYear == today.year && currentMonth == today.month
            today = latest
            if (wasViewingOldTodayMonth) {
                currentYear = latest.year
                currentMonth = latest.month
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                syncTodayAndMaybeMonth()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        while (true) {
            val now = LocalDateTime.now()
            val nextMidnight = LocalDateTime.of(now.toLocalDate().plusDays(1), LocalTime.MIDNIGHT)
            val delayMs = (Duration.between(now, nextMidnight).toMillis() + 1_000L).coerceAtLeast(1_000L)
            delay(delayMs)
            syncTodayAndMaybeMonth()
        }
    }

    // 0: کاردکس (Cardex), 1: چهارشیفت (Four Shifts)
    var selectedTab by remember { mutableIntStateOf(0) }

    var showDatePickerJump by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showShiftSelectorModal by remember { mutableStateOf(false) }
    var showWelcomePresetDialog by remember { mutableStateOf(false) }

    // Selected day for action menu
    var activeDayForAction by remember { mutableStateOf<JalaliDate?>(null) }
    var showActionMenu by remember { mutableStateOf(false) }
    var showOvertimeModal by remember { mutableStateOf(false) }
    var showOvertimeEditModal by remember { mutableStateOf(false) }
    var showLeaveModal by remember { mutableStateOf(false) }
    var showLeaveEditModal by remember { mutableStateOf(false) }
    var showRestModal by remember { mutableStateOf(false) }
    var showRestEditModal by remember { mutableStateOf(false) }
    var showSwapModal by remember { mutableStateOf(false) }
    var showSwapEditModal by remember { mutableStateOf(false) }
    var showNoteModal by remember { mutableStateOf(false) }
    var showNoteEditModal by remember { mutableStateOf(false) }

    var editingOvertime by remember { mutableStateOf<OvertimeEntity?>(null) }
    var editingLeave by remember { mutableStateOf<LeaveEntity?>(null) }
    var editingRest by remember { mutableStateOf<RestEntity?>(null) }
    var editingSwap by remember { mutableStateOf<ShiftSwapEntity?>(null) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var isModalDateEditable by remember { mutableStateOf(true) }
    var selectedQuickAccessItem by remember { mutableStateOf<String?>(null) }

    // Principled state reset upon screen entry/navigation to prevent stuck dialogs
    LaunchedEffect(Unit) {
        showDatePickerJump = false
        showMoreMenu = false
        showShiftSelectorModal = false
        showWelcomePresetDialog = false
        showActionMenu = false
        showOvertimeModal = false
        showOvertimeEditModal = false
        showLeaveModal = false
        showLeaveEditModal = false
        showRestModal = false
        showRestEditModal = false
        showSwapModal = false
        showSwapEditModal = false
        showNoteModal = false
        showNoteEditModal = false
        activeDayForAction = null
    }

    // Days list for current month
    val daysInCurrentMonth = remember(currentYear, currentMonth, activePattern) {
        if (activePattern != null) {
            ShiftCalculationEngine.getDaysForMonth(activePattern, currentYear, currentMonth)
        } else {
            emptyList()
        }
    }

    // Month prefix for query matching "YYYY-MM"
    val monthPrefix = remember(currentYear, currentMonth) {
        "%04d-%02d".format(currentYear, currentMonth)
    }

    val yearPrefix = remember(currentYear) {
        "%04d".format(currentYear)
    }

    // Pattern-filtered records
    val activePatternId = activePattern?.id
    val patternOvertime = remember(overtimeList, activePatternId) {
        if (activePatternId == null) overtimeList
        else overtimeList.filter { it.patternId == 0L || it.patternId == activePatternId }
    }
    val patternLeaves = remember(leavesList, activePatternId) {
        if (activePatternId == null) leavesList
        else leavesList.filter { it.patternId == 0L || it.patternId == activePatternId }
    }
    val patternRest = remember(restList, activePatternId) {
        if (activePatternId == null) restList
        else restList.filter { it.patternId == 0L || it.patternId == activePatternId }
    }
    val patternSwaps = remember(swapsList, activePatternId) {
        if (activePatternId == null) swapsList
        else swapsList.filter { it.patternId == 0L || it.patternId == activePatternId }
    }
    val patternNotes = remember(notesList, activePatternId) {
        if (activePatternId == null) notesList
        else notesList.filter { it.patternId == 0L || it.patternId == activePatternId }
    }

    // Summary calculations
    val monthOvertime = remember(patternOvertime, monthPrefix) {
        patternOvertime.filter { it.date.startsWith(monthPrefix) }
    }
    val yearOvertime = remember(patternOvertime, yearPrefix) {
        patternOvertime.filter { it.date.startsWith(yearPrefix) }
    }
    val monthLeaves = remember(patternLeaves, monthPrefix) {
        patternLeaves.filter { it.date.startsWith(monthPrefix) }
    }
    val yearLeaves = remember(patternLeaves, yearPrefix) {
        patternLeaves.filter { it.date.startsWith(yearPrefix) }
    }
    val monthRest = remember(patternRest, monthPrefix) {
        patternRest.filter { it.date.startsWith(monthPrefix) }
    }
    val yearRest = remember(patternRest, yearPrefix) {
        patternRest.filter { it.date.startsWith(yearPrefix) }
    }
    val monthSwaps = remember(patternSwaps, monthPrefix) {
        patternSwaps.filter { it.date.startsWith(monthPrefix) }
    }
    val yearSwaps = remember(patternSwaps, yearPrefix) {
        patternSwaps.filter { it.date.startsWith(yearPrefix) }
    }
    val monthNotes = remember(patternNotes, monthPrefix) {
        patternNotes.filter { it.date.startsWith(monthPrefix) }
    }
    val yearNotes = remember(patternNotes, yearPrefix) {
        patternNotes.filter { it.date.startsWith(yearPrefix) }
    }

    // Today & Tomorrow Shift Calculations for Smart Home Status
    val todayShift = remember(activePattern, today) {
        if (activePattern != null) {
            ShiftCalculationEngine.calculateShiftForDate(activePattern, today)
        } else {
            ShiftType.REST
        }
    }
    val tomorrow = remember(today) { today.addDays(1) }
    val tomorrowShift = remember(activePattern, tomorrow) {
        if (activePattern != null) {
            ShiftCalculationEngine.calculateShiftForDate(activePattern, tomorrow)
        } else {
            ShiftType.REST
        }
    }
    val todayHolidayTitle = remember(today) {
        Holidays.getHoliday(today)?.title
    }
    val isTodayHoliday = remember(today) {
        Holidays.isHoliday(today)
    }

    val shiftButtonLabel = activePattern?.shiftName ?: "انتخاب شیفت"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.screenBg)
    ) {
        // 1. Compact Static Header: Fixed Today's Date + Integrated Date Picker Pill + Overflow Menu
        HomeUserInfoHeaderCard(
            today = today,
            selectedYear = currentYear,
            selectedMonth = currentMonth,
            holidayTitle = todayHolidayTitle,
            isOfficialHoliday = isTodayHoliday,
            showMenu = showMoreMenu,
            onToggleMenu = { showMoreMenu = it },
            onGoToToday = {
                val latest = JalaliDate.today()
                today = latest
                currentYear = latest.year
                currentMonth = latest.month
            },
            onJumpToDate = { showDatePickerJump = true },
            onQuickShiftSwitch = { showShiftSelectorModal = true },
            onNavigateToTasks = onNavigateToTasks,
            onAddNewShift = onNavigateToShiftBuilder
        )

        // 2. Smart Next Shift card (or empty shift prompt when no active pattern)
        if (activePattern == null) {
            EmptyShiftStateBanner(onAddNewShift = onNavigateToShiftBuilder)
        } else {
            SmartNextShiftCard(
                activePattern = activePattern,
                onClick = onNavigateToCalendar
            )
        }

        // 3. Unified Cardex & Four-Shifts Tabs Bar directly under SmartNextShiftCard
        //    (flanked by slim prev/next month arrows so no separate month switcher row steals vertical space)
        CardexTabsBar(
            selectedTab = selectedTab,
            onSelectTab = {
                hapticManager.performSelectionFeedback()
                selectedTab = it
            },
            onPrevMonth = {
                if (currentMonth > 1) {
                    currentMonth--
                } else {
                    currentMonth = 12
                    currentYear--
                }
            },
            onNextMonth = {
                if (currentMonth < 12) {
                    currentMonth++
                } else {
                    currentMonth = 1
                    currentYear++
                }
            }
        )

        // 4. Main Content Area (Cardex / Four-Shifts) — now claims maximum vertical screen space
        val pagerState = rememberPagerState(initialPage = 0) { 2 }
        val coroutineScope = rememberCoroutineScope()

        // Synchronize selectedTab and pagerState currentPage
        LaunchedEffect(pagerState.currentPage) {
            if (selectedTab != pagerState.currentPage) {
                selectedTab = pagerState.currentPage
            }
        }

        LaunchedEffect(selectedTab) {
            if (pagerState.currentPage != selectedTab) {
                pagerState.animateScrollToPage(selectedTab)
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                0 -> {
                    // Cardex View with Edge-to-Edge Date bars and bottom summary
                    CardexView(
                        days = daysInCurrentMonth,
                        today = today,
                        todayShift = todayShift,
                        tomorrow = tomorrow,
                        tomorrowShift = tomorrowShift,
                        todayHolidayTitle = todayHolidayTitle,
                        isTodayHoliday = isTodayHoliday,
                        overtimes = monthOvertime,
                        leaves = monthLeaves,
                        rests = monthRest,
                        swaps = monthSwaps,
                        notes = monthNotes,
                        monthOvertimeMinutes = monthOvertime.sumOf { it.durationMinutes },
                        yearOvertimeMinutes = yearOvertime.sumOf { it.durationMinutes },
                        monthLeaveMinutes = monthLeaves.sumOf { it.durationMinutes },
                        yearLeaveMinutes = yearLeaves.sumOf { it.durationMinutes },
                        monthRestCount = monthRest.size,
                        yearRestCount = yearRest.size,
                        monthSwapCount = monthSwaps.size,
                        yearSwapCount = yearSwaps.size,
                        monthNotesCount = monthNotes.size,
                        yearNotesCount = yearNotes.size,
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it },
                        onAddOvertimeToday = {
                            activeDayForAction = today
                            editingOvertime = null
                            isModalDateEditable = true
                            showOvertimeModal = true
                        },
                        onAddLeaveToday = {
                            activeDayForAction = today
                            editingLeave = null
                            isModalDateEditable = true
                            showLeaveModal = true
                        },
                        onAddRestToday = {
                            activeDayForAction = today
                            editingRest = null
                            isModalDateEditable = true
                            showRestModal = true
                        },
                        onAddNoteToday = {
                            activeDayForAction = today
                            editingNote = null
                            isModalDateEditable = true
                            showNoteModal = true
                        },
                        onAddSwapToday = {
                            activeDayForAction = today
                            editingSwap = null
                            isModalDateEditable = true
                            showSwapModal = true
                        },
                        onOpenFullDayAction = {
                            activeDayForAction = today
                            showActionMenu = true
                        },
                        onDayClick = { day ->
                            activeDayForAction = day.date
                            isModalDateEditable = false
                            showActionMenu = true
                        },
                        onEditOvertime = { date, ot ->
                            activeDayForAction = date
                            editingOvertime = ot
                            showOvertimeEditModal = true
                        },
                        onEditLeave = { date, lv ->
                            activeDayForAction = date
                            editingLeave = lv
                            showLeaveEditModal = true
                        },
                        onEditRest = { date, rst ->
                            activeDayForAction = date
                            editingRest = rst
                            showRestEditModal = true
                        },
                        onEditSwap = { date, swp ->
                            activeDayForAction = date
                            editingSwap = swp
                            showSwapEditModal = true
                        },
                        onEditNote = { date, nt ->
                            activeDayForAction = date
                            editingNote = nt
                            showNoteEditModal = true
                        },
                        onNavigateToCalendar = onNavigateToCalendar,
                        onOpenShiftReports = onNavigateToReports,
                        onNavigateToTasks = onNavigateToTasks,
                        onManagePatterns = onOpenShiftPatternSettings,
                        onPerformBackup = onOpenBackupHub
                    )
                }
                1 -> {
                    // Four Shifts Monthly View
                    FourShiftsTableView(
                        days = daysInCurrentMonth,
                        today = today,
                        activePattern = activePattern,
                        allPatterns = allPatterns,
                        onDayClick = { day ->
                            activeDayForAction = day.date
                            isModalDateEditable = false
                            showActionMenu = true
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // 5. Compact Quick Access Dock docked below main content and above Navigation Bar
        val activeQuickAccessId = when {
            showLeaveModal || showLeaveEditModal -> "leave"
            showOvertimeModal || showOvertimeEditModal -> "overtime"
            showRestModal || showRestEditModal -> "rest"
            showSwapModal || showSwapEditModal -> "swap"
            showNoteModal || showNoteEditModal -> "note"
            showShiftSelectorModal -> "pattern"
            else -> selectedQuickAccessItem
        }

        QuickAccessSection(
            activeMenuId = activeQuickAccessId,
            onSelectMenu = { clickedId ->
                selectedQuickAccessItem = if (selectedQuickAccessItem == clickedId) null else clickedId
            },
            onAddLeaveToday = {
                activeDayForAction = today
                editingLeave = null
                isModalDateEditable = true
                showLeaveModal = true
            },
            onAddOvertimeToday = {
                activeDayForAction = today
                editingOvertime = null
                isModalDateEditable = true
                showOvertimeModal = true
            },
            onAddRestToday = {
                activeDayForAction = today
                editingRest = null
                isModalDateEditable = true
                showRestModal = true
            },
            onAddSwapToday = {
                activeDayForAction = today
                editingSwap = null
                isModalDateEditable = true
                showSwapModal = true
            },
            onAddNoteToday = {
                activeDayForAction = today
                editingNote = null
                isModalDateEditable = true
                showNoteModal = true
            },
            onOpenShiftReports = onNavigateToReports,
            onNavigateToTasks = onNavigateToTasks,
            onManagePatterns = {
                selectedQuickAccessItem = null
                onOpenShiftPatternSettings()
            },
            onPerformBackup = {
                selectedQuickAccessItem = null
                onOpenBackupHub()
            }
        )
    }

    // Modals
    if (showDatePickerJump) {
        PersianDatePickerDialog(
            initialDate = JalaliDate(currentYear, currentMonth, 1),
            onDateSelected = { date ->
                currentYear = date.year
                currentMonth = date.month
                showDatePickerJump = false
            },
            onDismiss = { showDatePickerJump = false }
        )
    }

    val targetDialogDate = activeDayForAction ?: today

    if (showActionMenu) {
        activeDayForAction?.let { date ->
            val dateIso = date.toIsoString()
            val currentShift = if (activePattern != null) {
                ShiftCalculationEngine.calculateShiftForDate(activePattern, date)
            } else {
                ShiftType.REST
            }
            val holiday = Holidays.getHoliday(date)
            DayDetailsBottomSheet(
                date = date,
                isToday = date == today,
                shiftType = currentShift,
                holidayTitle = holiday?.title,
                isOfficialHoliday = Holidays.isHoliday(date),
                overtimes = patternOvertime.filter { it.date == dateIso },
                leaves = patternLeaves.filter { it.date == dateIso },
                rests = patternRest.filter { it.date == dateIso },
                swaps = patternSwaps.filter { it.date == dateIso },
                notes = patternNotes.filter { it.date == dateIso },
                onAddOvertime = {
                    showActionMenu = false
                    editingOvertime = null
                    isModalDateEditable = false
                    showOvertimeModal = true
                },
                onAddLeave = {
                    showActionMenu = false
                    editingLeave = null
                    isModalDateEditable = false
                    showLeaveModal = true
                },
                onAddRest = {
                    showActionMenu = false
                    editingRest = null
                    isModalDateEditable = false
                    showRestModal = true
                },
                onAddSwap = {
                    showActionMenu = false
                    editingSwap = null
                    isModalDateEditable = false
                    showSwapModal = true
                },
                onAddNote = {
                    showActionMenu = false
                    editingNote = null
                    isModalDateEditable = false
                    showNoteModal = true
                },
                onEditOvertime = { ot ->
                    showActionMenu = false
                    editingOvertime = ot
                    showOvertimeEditModal = true
                },
                onDeleteOvertime = onDeleteOvertime,
                onEditLeave = { lv ->
                    showActionMenu = false
                    editingLeave = lv
                    showLeaveEditModal = true
                },
                onDeleteLeave = onDeleteLeave,
                onEditRest = { rst ->
                    showActionMenu = false
                    editingRest = rst
                    showRestEditModal = true
                },
                onDeleteRest = onDeleteRest,
                onEditSwap = { sw ->
                    showActionMenu = false
                    editingSwap = sw
                    showSwapEditModal = true
                },
                onDeleteSwap = onDeleteSwap,
                onEditNote = { nt ->
                    showActionMenu = false
                    editingNote = nt
                    showNoteEditModal = true
                },
                onDeleteNote = {
                    onSaveNote(dateIso, "")
                },
                onDismiss = { showActionMenu = false }
            )
        }
    }

    if (showOvertimeModal) {
        OvertimeDialog(
            date = targetDialogDate,
            isDateEditable = isModalDateEditable,
            onSave = {
                hapticManager.performSuccessFeedback()
                onSaveOvertime(it)
                showOvertimeModal = false
                selectedQuickAccessItem = null
            },
            onDismiss = {
                showOvertimeModal = false
                selectedQuickAccessItem = null
            }
        )
    }

    if (showOvertimeEditModal) {
        editingOvertime?.let { existing ->
            OvertimeEditDialog(
                date = targetDialogDate,
                existing = existing,
                onSave = {
                    hapticManager.performSuccessFeedback()
                    onSaveOvertime(it)
                    editingOvertime = null
                    showOvertimeEditModal = false
                    selectedQuickAccessItem = null
                },
                onDelete = {
                    onDeleteOvertime(existing.id)
                    editingOvertime = null
                    showOvertimeEditModal = false
                    selectedQuickAccessItem = null
                },
                onDismiss = {
                    editingOvertime = null
                    showOvertimeEditModal = false
                    selectedQuickAccessItem = null
                }
            )
        }
    }

    if (showLeaveModal) {
        LeaveDialog(
            date = targetDialogDate,
            isDateEditable = isModalDateEditable,
            onSave = {
                hapticManager.performSuccessFeedback()
                onSaveLeave(it)
                showLeaveModal = false
                selectedQuickAccessItem = null
            },
            onDismiss = {
                showLeaveModal = false
                selectedQuickAccessItem = null
            }
        )
    }

    if (showLeaveEditModal) {
        editingLeave?.let { existing ->
            LeaveEditDialog(
                date = targetDialogDate,
                existing = existing,
                onSave = {
                    onSaveLeave(it)
                    editingLeave = null
                    showLeaveEditModal = false
                    selectedQuickAccessItem = null
                },
                onDelete = {
                    onDeleteLeave(existing.id)
                    editingLeave = null
                    showLeaveEditModal = false
                    selectedQuickAccessItem = null
                },
                onDismiss = {
                    editingLeave = null
                    showLeaveEditModal = false
                    selectedQuickAccessItem = null
                }
            )
        }
    }

    if (showRestModal) {
        RestDialog(
            date = targetDialogDate,
            isDateEditable = isModalDateEditable,
            onSave = {
                hapticManager.performSuccessFeedback()
                onSaveRest(it)
                showRestModal = false
                selectedQuickAccessItem = null
            },
            onDismiss = {
                showRestModal = false
                selectedQuickAccessItem = null
            }
        )
    }

    if (showRestEditModal) {
        editingRest?.let { existing ->
            RestEditDialog(
                date = targetDialogDate,
                existing = existing,
                onSave = {
                    hapticManager.performSuccessFeedback()
                    onSaveRest(it)
                    editingRest = null
                    showRestEditModal = false
                    selectedQuickAccessItem = null
                },
                onDelete = {
                    onDeleteRest(existing.id)
                    editingRest = null
                    showRestEditModal = false
                    selectedQuickAccessItem = null
                },
                onDismiss = {
                    editingRest = null
                    showRestEditModal = false
                    selectedQuickAccessItem = null
                }
            )
        }
    }

    val currentShiftForTarget = if (activePattern != null) {
        ShiftCalculationEngine.calculateShiftForDate(activePattern, targetDialogDate)
    } else {
        ShiftType.REST
    }

    if (showSwapModal) {
        ShiftSwapDialog(
            date = targetDialogDate,
            currentShift = currentShiftForTarget,
            isDateEditable = isModalDateEditable,
            coworkers = coworkersList,
            onQuickAddCoworker = onSaveCoworkerAndReturn,
            onSave = {
                hapticManager.performSuccessFeedback()
                onSaveSwap(it)
                showSwapModal = false
                selectedQuickAccessItem = null
            },
            onDismiss = {
                showSwapModal = false
                selectedQuickAccessItem = null
            }
        )
    }

    if (showSwapEditModal) {
        editingSwap?.let { existing ->
            ShiftSwapEditDialog(
                date = targetDialogDate,
                currentShift = currentShiftForTarget,
                existing = existing,
                coworkers = coworkersList,
                onQuickAddCoworker = onSaveCoworkerAndReturn,
                onSave = {
                    hapticManager.performSuccessFeedback()
                    onSaveSwap(it)
                    editingSwap = null
                    showSwapEditModal = false
                    selectedQuickAccessItem = null
                },
                onDelete = {
                    onDeleteSwap(existing.id)
                    editingSwap = null
                    showSwapEditModal = false
                    selectedQuickAccessItem = null
                },
                onDismiss = {
                    editingSwap = null
                    showSwapEditModal = false
                    selectedQuickAccessItem = null
                }
            )
        }
    }

    if (showNoteModal) {
        DailyNoteDialog(
            date = targetDialogDate,
            isDateEditable = isModalDateEditable,
            onSave = { selectedDateIso, text ->
                hapticManager.performSuccessFeedback()
                onSaveNote(selectedDateIso, text)
                showNoteModal = false
                selectedQuickAccessItem = null
            },
            onDismiss = {
                showNoteModal = false
                selectedQuickAccessItem = null
            }
        )
    }

    if (showNoteEditModal) {
        editingNote?.let { existing ->
            DailyNoteEditDialog(
                date = targetDialogDate,
                existingNote = existing.text,
                onSave = { text ->
                    onSaveNote(targetDialogDate.toIsoString(), text)
                    editingNote = null
                    showNoteEditModal = false
                    selectedQuickAccessItem = null
                },
                onDelete = {
                    onSaveNote(targetDialogDate.toIsoString(), "")
                    editingNote = null
                    showNoteEditModal = false
                    selectedQuickAccessItem = null
                },
                onDismiss = {
                    editingNote = null
                    showNoteEditModal = false
                    selectedQuickAccessItem = null
                }
            )
        }
    }

    if (showShiftSelectorModal) {
        ShiftSelectorModalDialog(
            allPatterns = allPatterns,
            activePattern = activePattern,
            onSelectPattern = { patternId ->
                onSelectPattern(patternId)
                showShiftSelectorModal = false
            },
            onOpenPresets = {
                showShiftSelectorModal = false
                showWelcomePresetDialog = true
            },
            onNavigateToShiftBuilder = {
                showShiftSelectorModal = false
                onNavigateToShiftBuilder()
            },
            onDismiss = {
                showShiftSelectorModal = false
                selectedQuickAccessItem = null
            }
        )
    }

    if (showWelcomePresetDialog) {
        WelcomeShiftDialog(
            isInitialOnboarding = false,
            currentPresetId = activePattern?.let { pattern ->
                when {
                    pattern.cycle.size == 8 && pattern.cycle.count { it == ShiftType.NIGHT } == 2 && pattern.cycle.count { it == ShiftType.REST } == 2 -> "2_2_1_2_1"
                    pattern.cycle.size == 4 -> "12_24_48"
                    pattern.cycle.size <= 1 -> "general_day"
                    else -> "2_2_1_2_1"
                }
            } ?: "general_day",
            onConfirmSelection = { preset, group ->
                showWelcomePresetDialog = false
                onSelectPreset(preset, group)
            },
            onCreateCustomPattern = {
                showWelcomePresetDialog = false
                onNavigateToShiftBuilder()
            },
            onDismiss = { showWelcomePresetDialog = false }
        )
    }
}

// Old collapsible DashboardHeader removed and replaced with static HomeUserInfoHeaderCard.

/**
 * Unified Tab Navigation Bar ("کاردکس" | "چهارشیفت") using shared AppSegmentedTabs
 * flanked cleanly by compact previous/next month navigation buttons.
 */
@Composable
fun CardexTabsBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onPrevMonth: () -> Unit = {},
    onNextMonth: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        IconButton(
            onClick = onPrevMonth,
            modifier = Modifier.testTag("dashboard_prev_month_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "ماه قبل",
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }

        com.example.ui.components.AppSegmentedTabs(
            tabs = listOf(
                "کاردکس" to null,
                "چهارشیفت" to null
            ),
            selectedIndex = selectedTab,
            onSelect = onSelectTab,
            modifier = Modifier.weight(1f),
            testTagPrefix = "home_cardex_tab",
            itemTestTags = listOf("tab_cardex", "tab_four_shifts"),
            visualTabHeight = 36.dp
        )

        IconButton(
            onClick = onNextMonth,
            modifier = Modifier.testTag("dashboard_next_month_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "ماه بعد",
                tint = colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Quick Access Section for Daily Operations & Tools
 */
/**
 * Quick Access Section for Daily Operations & Tools
 */
@Composable
fun QuickAccessSection(
    onAddLeaveToday: () -> Unit,
    onAddOvertimeToday: () -> Unit,
    onAddRestToday: () -> Unit,
    onAddSwapToday: () -> Unit,
    onAddNoteToday: () -> Unit,
    onOpenShiftReports: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onManagePatterns: () -> Unit,
    onPerformBackup: () -> Unit,
    activeMenuId: String? = null,
    onSelectMenu: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val listState = rememberLazyListState()

    val items = listOf(
        QuickAccessItemSpec(
            id = "leave",
            title = "مرخصی",
            outlinedIcon = Icons.Outlined.EventBusy,
            filledIcon = Icons.Filled.EventBusy,
            iconColor = colors.chartLeave,
            testTag = "quick_access_leave",
            onClick = onAddLeaveToday
        ),
        QuickAccessItemSpec(
            id = "overtime",
            title = "اضافه‌کاری",
            outlinedIcon = Icons.Outlined.MoreTime,
            filledIcon = Icons.Filled.MoreTime,
            iconColor = colors.success,
            testTag = "quick_access_overtime",
            onClick = onAddOvertimeToday
        ),
        QuickAccessItemSpec(
            id = "rest",
            title = "استراحت",
            outlinedIcon = Icons.Outlined.Bedtime,
            filledIcon = Icons.Filled.Bedtime,
            iconColor = colors.secondaryAccent,
            testTag = "quick_access_rest",
            onClick = onAddRestToday
        ),
        QuickAccessItemSpec(
            id = "swap",
            title = "تعویض شیفت",
            outlinedIcon = Icons.Outlined.SwapHorizontalCircle,
            filledIcon = Icons.Filled.SwapHorizontalCircle,
            iconColor = colors.violet,
            testTag = "quick_access_swap",
            onClick = onAddSwapToday
        ),
        QuickAccessItemSpec(
            id = "note",
            title = "یادداشت",
            outlinedIcon = Icons.Outlined.EditNote,
            filledIcon = Icons.Filled.EditNote,
            iconColor = colors.warning,
            testTag = "quick_access_note",
            onClick = onAddNoteToday
        ),
        QuickAccessItemSpec(
            id = "reports",
            title = "گزارش کارکرد",
            outlinedIcon = Icons.Outlined.AssignmentTurnedIn,
            filledIcon = Icons.Filled.AssignmentTurnedIn,
            iconColor = colors.primaryAccent,
            testTag = "quick_access_reports",
            onClick = onOpenShiftReports
        ),
        QuickAccessItemSpec(
            id = "tasks",
            title = "مدیریت کارها",
            outlinedIcon = Icons.Outlined.CheckCircle,
            filledIcon = Icons.Filled.CheckCircle,
            iconColor = colors.info,
            testTag = "quick_access_tasks",
            onClick = onNavigateToTasks
        ),
        QuickAccessItemSpec(
            id = "pattern",
            title = "الگوی نوبت‌کاری",
            outlinedIcon = Icons.Outlined.Schedule,
            filledIcon = Icons.Filled.Schedule,
            iconColor = colors.tertiaryAccent,
            testTag = "quick_access_pattern",
            onClick = onManagePatterns
        ),
        QuickAccessItemSpec(
            id = "backup",
            title = "پشتیبان‌گیری",
            outlinedIcon = Icons.Outlined.CloudSync,
            filledIcon = Icons.Filled.CloudSync,
            iconColor = colors.chartRest,
            testTag = "quick_access_backup",
            onClick = onPerformBackup
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quick_access_section")
    ) {
        HorizontalDivider(
            color = colors.divider.copy(alpha = 0.65f),
            thickness = 0.6.dp
        )

        Text(
            text = "دسترسی سریع",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .padding(top = 6.dp, bottom = 2.dp)
                .testTag("quick_access_title")
        )

        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quick_access_row"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(items = items, key = { it.id }) { item ->
                CompactQuickAccessButton(
                    id = item.id,
                    title = item.title,
                    isSelected = activeMenuId == item.id,
                    iconColor = item.iconColor,
                    onClick = {
                        onSelectMenu(item.id)
                        item.onClick()
                    },
                    testTag = item.testTag
                )
            }
        }

        // Clean breathing space above the single theme-matched divider at the top of ModernBottomNavigationBar
        Spacer(modifier = Modifier.height(6.dp))
    }
}

private data class QuickAccessItemSpec(
    val id: String,
    val title: String,
    val outlinedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val filledIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val iconColor: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
private fun CompactQuickAccessButton(
    id: String,
    title: String,
    isSelected: Boolean,
    iconColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val hapticManager = rememberHapticManager()
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "quick_access_press_scale"
    )

    val buttonElevation = when {
        isPressed -> if (colors.isDark) 0.5.dp else 1.dp
        isSelected -> if (colors.isDark) 1.dp else 1.5.dp
        else -> if (colors.isDark) 2.5.dp else 3.5.dp
    }

    val shadowAmbient = if (colors.isDark) colors.scrim.copy(alpha = 0.42f) else colors.scrim.copy(alpha = 0.14f)
    val shadowSpot = if (colors.isDark) colors.scrim.copy(alpha = 0.52f) else colors.scrim.copy(alpha = 0.22f)

    // 100% opaque theme-matched surfaces so elevation shadow never bleeds through as a pale inner rectangle
    val baseTopColor = if (colors.isDark) {
        colors.cardElevatedBg
    } else {
        colors.cardBg
    }
    val baseBottomColor = if (colors.isDark) {
        colors.cardSubtleBg
    } else {
        colors.cardSubtleBg.copy(alpha = 0.52f).compositeOver(colors.cardBg)
    }

    val selectedTopColor = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.16f).compositeOver(baseTopColor)
    val selectedBottomColor = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.10f).compositeOver(baseBottomColor)

    val backgroundBrush = remember(
        isSelected,
        baseTopColor,
        baseBottomColor,
        selectedTopColor,
        selectedBottomColor
    ) {
        Brush.verticalGradient(
            colors = if (isSelected) {
                listOf(selectedTopColor, selectedBottomColor)
            } else {
                listOf(baseTopColor, baseBottomColor)
            }
        )
    }

    val borderStroke = if (isSelected) {
        BorderStroke(
            width = 0.9.dp,
            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.52f else 0.36f)
        )
    } else {
        BorderStroke(
            width = 0.85.dp,
            brush = Brush.verticalGradient(
                colors = if (colors.isDark) {
                    listOf(
                        colors.textPrimary.copy(alpha = 0.16f),
                        colors.cardBorder.copy(alpha = 0.60f)
                    )
                } else {
                    listOf(
                        colors.cardBg,
                        colors.cardBorder.copy(alpha = 0.88f)
                    )
                }
            )
        )
    }

    Box(
        modifier = modifier
            .size(74.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = buttonElevation,
                shape = shape,
                clip = false,
                ambientColor = shadowAmbient,
                spotColor = shadowSpot
            )
            .clip(shape)
            .background(brush = backgroundBrush)
            .border(border = borderStroke, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    color = colors.primaryAccent.copy(alpha = 0.16f)
                ),
                onClick = {
                    hapticManager.performQuickAccessFeedback()
                    onClick()
                }
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            QuickAccessDuotoneIcon(
                id = id,
                accentColor = if (isSelected) colors.primaryAccent else iconColor,
                isDark = colors.isDark,
                contentDescription = title,
                size = 25.dp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                lineHeight = 11.5.sp,
                textAlign = TextAlign.Center,
                color = if (isSelected) colors.primaryAccent else colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// 1. CARDEX VIEW
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun CardexView(
    days: List<DayShiftStatus>,
    today: JalaliDate,
    todayShift: ShiftType?,
    tomorrow: JalaliDate?,
    tomorrowShift: ShiftType?,
    todayHolidayTitle: String?,
    isTodayHoliday: Boolean,
    overtimes: List<OvertimeEntity>,
    leaves: List<LeaveEntity>,
    rests: List<RestEntity>,
    swaps: List<ShiftSwapEntity>,
    notes: List<NoteEntity>,
    monthOvertimeMinutes: Int,
    yearOvertimeMinutes: Int,
    monthLeaveMinutes: Int,
    yearLeaveMinutes: Int,
    monthRestCount: Int,
    yearRestCount: Int,
    monthSwapCount: Int,
    yearSwapCount: Int,
    monthNotesCount: Int,
    yearNotesCount: Int,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onAddOvertimeToday: () -> Unit,
    onAddLeaveToday: () -> Unit,
    onAddRestToday: () -> Unit = {},
    onAddNoteToday: () -> Unit,
    onAddSwapToday: () -> Unit,
    onOpenFullDayAction: () -> Unit,
    onDayClick: (DayShiftStatus) -> Unit,
    onEditOvertime: (JalaliDate, OvertimeEntity) -> Unit = { _, _ -> },
    onEditLeave: (JalaliDate, LeaveEntity) -> Unit = { _, _ -> },
    onEditRest: (JalaliDate, RestEntity) -> Unit = { _, _ -> },
    onEditSwap: (JalaliDate, ShiftSwapEntity) -> Unit = { _, _ -> },
    onEditNote: (JalaliDate, NoteEntity) -> Unit = { _, _ -> },
    onNavigateToCalendar: () -> Unit = {},
    onOpenShiftReports: () -> Unit = {},
    onNavigateToTasks: () -> Unit = {},
    onManagePatterns: () -> Unit = {},
    onPerformBackup: () -> Unit = {}
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 0)

    // Auto-scroll to today
    LaunchedEffect(days, today) {
        val index = days.indexOfFirst { it.date == today }
        if (index != -1) {
            listState.scrollToItem(index)
        }
    }

    val isDark = isAppInDarkTheme()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        // Middle Items: Full-width Edge-to-Edge Date Bars
        items(days) { dayStatus ->
            val isToday = dayStatus.date == today
            val dateIso = dayStatus.date.toIsoString()

            val dayOvertime = overtimes.find { it.date == dateIso }
            val dayLeave = leaves.find { it.date == dateIso }
            val dayRest = rests.find { it.date == dateIso }
            val daySwap = swaps.find { it.date == dateIso }
            val dayNote = notes.find { it.date == dateIso }

            val colors = AppTheme.colors
            Surface(
                onClick = { onDayClick(dayStatus) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.5.dp),
                shape = RoundedCornerShape(11.dp),
                border = BorderStroke(
                    width = if (isToday) 1.25.dp else 0.85.dp,
                    color = if (isToday) colors.todayBorder else colors.cardBorder
                ),
                color = if (isToday) colors.todayBg else colors.cardBg,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    // Top row: Date title + "امروز" badge on right, ShiftTypeBadge on left
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = "${dayStatus.date.dayOfWeekName} ${dayStatus.date.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[dayStatus.date.month - 1]}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isToday) colors.todayText else if (dayStatus.isOfficialHoliday) colors.holiday else colors.textPrimary
                            )
                            if (isToday) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = colors.primaryAccent,
                                    shape = RoundedCornerShape(5.dp)
                                ) {
                                    Text(
                                        text = "امروز",
                                        color = colors.onPrimaryAccent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = dayStatus.shiftType.title,
                            color = getShiftCategoryTextColor(dayStatus.shiftType.category, isDark),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }

                    // Holiday text with clean vector dot (no emojis)
                    if (dayStatus.holidayTitle != null || dayStatus.isOfficialHoliday) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.holiday)
                            )
                            Text(
                                text = dayStatus.holidayTitle ?: "تعطیل رسمی (جمعه)",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.holiday,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Compact event indicators (max 2 summary pills + "+N" count); tapping the day card opens full Bottom Sheet
                    val dayEventDots = buildList {
                        overtimes.filter { it.date == dateIso }.forEach { ot ->
                            add(DayEventDot("${formatHours(ot.durationMinutes)} اضافه‌کاری", colors.success))
                        }
                        leaves.filter { it.date == dateIso }.forEach { lv ->
                            val lbl = if (lv.isHourly) "${formatHours(lv.durationMinutes)} مرخصی" else "مرخصی"
                            add(DayEventDot(lbl, colors.warning))
                        }
                        rests.filter { it.date == dateIso }.forEach { _ ->
                            add(DayEventDot("استراحت", colors.info))
                        }
                        swaps.filter { it.date == dateIso }.forEach { _ ->
                            add(DayEventDot("تعویض شیفت", colors.violet))
                        }
                        notes.filter { it.date == dateIso }.forEach { _ ->
                            add(DayEventDot("یادداشت", colors.chartEvening))
                        }
                    }
                    if (dayEventDots.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        DayEventSummaryPills(
                            eventDots = dayEventDots,
                            totalCount = dayEventDots.size
                        )
                    }
                }
            }
        }

        // Bottom Item: Monthly Summary Section
        item {
            MonthlySummarySection(
                monthOvertimeMinutes = monthOvertimeMinutes,
                yearOvertimeMinutes = yearOvertimeMinutes,
                monthLeaveMinutes = monthLeaveMinutes,
                yearLeaveMinutes = yearLeaveMinutes,
                monthRestCount = monthRestCount,
                yearRestCount = yearRestCount,
                monthSwapCount = monthSwapCount,
                yearSwapCount = yearSwapCount,
                monthNotesCount = monthNotesCount,
                yearNotesCount = yearNotesCount
            )
        }
    }
}

// 2. GRAPHICAL MATRIX VIEW
@Composable
private fun GraphicalCalendarView(
    days: List<DayShiftStatus>,
    today: JalaliDate,
    onDayClick: (DayShiftStatus) -> Unit
) {
    var filterType by remember { mutableStateOf("ALL") } // ALL, MY_SHIFT, REST_DAYS

    val filteredDays = remember(days, filterType) {
        when (filterType) {
            "MY_SHIFT" -> days.filter { it.isWorkDay }
            "REST_DAYS" -> days.filter { !it.isWorkDay }
            else -> days
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        // Filter pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "ALL" to "همه روزها",
                "MY_SHIFT" to "شیفت‌های کاری",
                "REST_DAYS" to "روزهای استراحت"
            ).forEach { (key, label) ->
                val isSelected = filterType == key
                Surface(
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { filterType = key }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            color = if (isSelected) AppTheme.colors.onPrimaryAccent else AppTheme.colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Weekday header (Saturday to Friday)
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                for (shortName in JalaliDate.WEEKDAY_SHORT) {
                    Text(
                        text = shortName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        color = if (shortName == "ج") ShiftHolidayColor else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Calendar Grid
        if (days.isNotEmpty()) {
            val firstDayOffset = days.first().date.dayOfWeek // 0 (Saturday) to 6 (Friday)

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.weight(1f)
            ) {
                // Empty offset cells before month start
                items(firstDayOffset) {
                    Box(modifier = Modifier.padding(2.dp).heightIn(min = 62.dp))
                }

                // Actual month days
                items(days) { dayStatus ->
                    val isToday = dayStatus.date == today
                    val isHiddenByFilter = filteredDays.none { it.date == dayStatus.date }
                    val gridColors = AppTheme.colors

                    val cellColors = com.example.ui.theme.getShiftCellColors(dayStatus.shiftType.category, gridColors.isDark)
                    val bgColor = cellColors.first
                    val textColor = cellColors.second

                    Surface(
                        modifier = Modifier
                            .padding(2.dp)
                            .heightIn(min = 64.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onDayClick(dayStatus) },
                        color = if (isHiddenByFilter) {
                            gridColors.cardSubtleBg.copy(alpha = 0.35f)
                        } else {
                            bgColor.copy(alpha = if (isToday) 1.0f else 0.90f)
                        },
                        border = if (isToday) {
                            androidx.compose.foundation.BorderStroke(1.5.dp, gridColors.todayBorder)
                        } else if (dayStatus.isOfficialHoliday) {
                            androidx.compose.foundation.BorderStroke(0.85.dp, gridColors.holiday)
                        } else null,
                        shape = RoundedCornerShape(8.dp),
                        shadowElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 3.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dayStatus.date.day.toPersianDigits(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = textColor
                                )

                                if (dayStatus.isOfficialHoliday) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(ShiftHolidayColor)
                                    )
                                }
                            }

                            Text(
                                text = dayStatus.shiftType.title.take(3),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )

                            if (isToday) {
                                Surface(
                                    color = textColor.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(3.dp)
                                ) {
                                    Text(
                                        text = "امروز",
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textColor,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.height(2.dp))
                            }
                        }
                    }
                }
            }

            // Legend at bottom
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val legendColors = AppTheme.colors
                    LegendItem(color = legendColors.chartDay, label = "روزکار")
                    LegendItem(color = legendColors.chartEvening, label = "عصرکار")
                    LegendItem(color = legendColors.chartNight, label = "شبکار")
                    LegendItem(color = legendColors.chartRest, label = "استراحت")
                    LegendItem(color = legendColors.holiday, label = "تعطیل")
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// 3. FOUR SHIFTS VIEW (A, B, C, D)
@Composable
private fun FourShiftsView(
    allPatterns: List<ShiftPattern>,
    activePattern: ShiftPattern?,
    today: JalaliDate,
    onSelectActive: (Long) -> Unit,
    onAddNewPattern: () -> Unit
) {
    val colors = AppTheme.colors
    val isDark = isAppInDarkTheme()
    val isGeneralShift = allPatterns.size == 1 && (allPatterns[0].groupCode == "G" || allPatterns[0].groupCode.isBlank())
    if (isGeneralShift) {
        val pattern = allPatterns.first()
        val todayStatus = ShiftCalculationEngine.getDayStatus(pattern, today)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.cardBg,
                border = BorderStroke(0.85.dp, colors.cardBorder),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = pattern.shiftName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.primaryAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "نوع شیفت شما روی «جنرال شیفت / روزکار دائم» تنظیم شده است و تمام روزهای کاری به‌صورت روزکار ثابت محاسبه می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = todayStatus.shiftType.color.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "وضعیت شیفت امروز (${today.formatShort()}):",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Surface(
                                color = todayStatus.shiftType.color,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = todayStatus.shiftType.title,
                                    color = com.example.ui.theme.readableOnColor(todayStatus.shiftType.color),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val groups = listOf("A", "B", "C", "D")
    var selectedGroup by remember { mutableStateOf("A") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        // Group Selector Capsule Row (A, B, C, D)
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                groups.forEach { code ->
                    val isSelected = selectedGroup == code
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { selectedGroup = code }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 7.dp)
                        ) {
                            Text(
                                text = "گروه $code",
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) colors.onPrimaryAccent else colors.textSecondary,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Find pattern matching selected group
        val patternForGroup = allPatterns.find { it.groupCode.equals(selectedGroup, ignoreCase = true) }
            ?: allPatterns.getOrNull(groups.indexOf(selectedGroup))

        if (patternForGroup != null) {
            val isCurrentActive = patternForGroup.id == activePattern?.id
            val todayStatus = ShiftCalculationEngine.getDayStatus(patternForGroup, today)

            // Compact Active Shift Card using AppTheme.colors (Dark & Light parity)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.cardBg,
                border = BorderStroke(0.85.dp, colors.cardBorder),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${patternForGroup.shiftName} (گروه ${patternForGroup.groupCode})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "الگو: ${patternForGroup.summaryText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }

                        if (isCurrentActive) {
                            Surface(
                                color = colors.successBg,
                                shape = RoundedCornerShape(7.dp),
                                border = BorderStroke(0.85.dp, colors.success.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = colors.success,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "شیفت فعال شما",
                                        color = colors.success,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onSelectActive(patternForGroup.id) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("انتخاب این شیفت", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Compact Status Today Banner
                    Surface(
                        color = todayStatus.shiftType.color.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "وضعیت شیفت امروز (${today.formatShort()}):",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            val todayColors = com.example.ui.theme.getShiftCellColors(todayStatus.shiftType.category, isDark)
                            Surface(
                                color = todayColors.first,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = todayStatus.shiftType.title,
                                    color = todayColors.second,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.5.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable comparison list for 14 days with Auto-Scroll to Today & Highlighted Today Card
            Text(
                text = "مقایسه ۱۴ روز آینده میان تمام گروه‌ها:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))

            val listState = rememberLazyListState()

            // Auto-scroll to today
            LaunchedEffect(selectedGroup, today) {
                listState.scrollToItem(0)
            }

            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(14) { index ->
                    val nextDate = today.addDays(index.toLong())
                    val isToday = index == 0

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isToday) colors.todayBg else colors.cardBg,
                        border = BorderStroke(
                            width = if (isToday) 1.25.dp else 0.85.dp,
                            color = if (isToday) colors.todayBorder else colors.cardBorder
                        ),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Day of Week + Date Info (RTL Right side)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Day of week text
                                Text(
                                    text = nextDate.dayOfWeekName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isToday) colors.todayText else colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = nextDate.formatShort(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isToday) colors.todayText else colors.textSecondary,
                                    maxLines = 1
                                )
                                if (isToday) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = colors.primaryAccent,
                                        shape = RoundedCornerShape(5.dp)
                                    ) {
                                        Text(
                                            text = "امروز",
                                            color = colors.onPrimaryAccent,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                        )
                                    }
                                }
                            }

                            // Four Shifts Badges (A, B, C, D)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (p in allPatterns.take(4)) {
                                    val shift = ShiftCalculationEngine.calculateShiftForDate(p, nextDate)
                                    val shiftColors = com.example.ui.theme.getShiftCellColors(shift.category, isDark)
                                    Surface(
                                        color = shiftColors.first,
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.widthIn(min = 50.dp).heightIn(min = 24.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${p.groupCode}: ${shift.title.take(3)}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = shiftColors.second,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.cardBg,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("شیفتی برای گروه $selectedGroup تعریف نشده است.")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onAddNewPattern,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("تعریف شیفت $selectedGroup")
                    }
                }
            }
        }
    }
}

// 4. SUMMARY PANEL (خلاصه کارکرد و آمار - مخصوص تب کاردکس)
@Composable
private fun MonthlySummarySection(
    monthOvertimeMinutes: Int,
    yearOvertimeMinutes: Int,
    monthLeaveMinutes: Int,
    yearLeaveMinutes: Int,
    monthRestCount: Int,
    yearRestCount: Int,
    monthSwapCount: Int,
    yearSwapCount: Int,
    monthNotesCount: Int,
    yearNotesCount: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        HorizontalDivider(color = AppTheme.colors.divider, thickness = 0.75.dp)
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "خلاصه کارکرد ماه",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Table Header
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "عنوان رویداد",
                    modifier = Modifier.weight(1.5f),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "این ماه",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "مجموع سال",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        SummaryTableRow(AppIcons.Overtime, "اضافه کاری", formatHours(monthOvertimeMinutes), formatHours(yearOvertimeMinutes), AppTheme.colors.success)
        SummaryTableRow(AppIcons.Leave, "مرخصی", formatHours(monthLeaveMinutes), formatHours(yearLeaveMinutes), AppTheme.colors.chartLeave)
        SummaryTableRow(AppIcons.RestDay, "استراحت", "${monthRestCount.toPersianDigits()} روز", "${yearRestCount.toPersianDigits()} روز", AppTheme.colors.info)
        SummaryTableRow(AppIcons.SwapShift, "تعویض شیفت", "${monthSwapCount.toPersianDigits()} مورد", "${yearSwapCount.toPersianDigits()} مورد", AppTheme.colors.violet)
        SummaryTableRow(AppIcons.DailyNote, "یادداشت روزانه", "${monthNotesCount.toPersianDigits()} مورد", "${yearNotesCount.toPersianDigits()} مورد", AppTheme.colors.warning)

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SummaryTableRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, monthVal: String, yearVal: String, accentColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1.5f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            monthVal,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
        Text(
            yearVal,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatHours(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return "${h.toPersianDigits()}:${"%02d".format(m).toPersianDigits()}"
}

@Composable
private fun EmptyShiftStateBanner(onAddNewShift: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "هنوز شیفتی تعریف نکرده‌اید.",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onAddNewShift) {
                Text("افزودن شیفت کاری", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Modern Smart Status Header for Today & Tomorrow.
 * Positioned right at the top of the Cardex tab list.
 */
@Composable
fun TodaySmartStatusHeader(
    today: JalaliDate,
    todayShift: ShiftType,
    tomorrow: JalaliDate,
    tomorrowShift: ShiftType,
    holidayTitle: String?,
    isOfficialHoliday: Boolean,
    shiftButtonLabel: String? = null,
    activePattern: ShiftPattern? = null,
    onQuickShiftSwitch: (() -> Unit)? = null,
    onAddOvertimeToday: () -> Unit,
    onAddLeaveToday: () -> Unit,
    onAddRestToday: () -> Unit,
    onAddSwapToday: () -> Unit,
    onAddNoteToday: () -> Unit,
    onOpenFullDayAction: (() -> Unit)? = null,
    onNavigateToCalendar: () -> Unit = {}
) {
    val isDark = isAppInDarkTheme()

    val themeColors = AppTheme.colors
    val cardBg = if (isDark) themeColors.cardSubtleBg.copy(alpha = 0.7f) else themeColors.onHero.copy(alpha = 0.14f)
    val cardBorder = if (isDark) themeColors.cardBorder else themeColors.onHero.copy(alpha = 0.22f)
    val textPrimary = if (isDark) themeColors.textPrimary else themeColors.onHero
    val textSecondary = if (isDark) themeColors.textSecondary else themeColors.onHero.copy(alpha = 0.90f)
    val iconBoxBg = if (isDark) themeColors.primarySoftBg else themeColors.onHero.copy(alpha = 0.18f)
    val iconBoxBorder = if (isDark) themeColors.primaryAccent.copy(alpha = 0.4f) else themeColors.onHero.copy(alpha = 0.25f)
    val iconTint = if (isDark) themeColors.primaryAccent else themeColors.onHero

    val workingHoursText = when (todayShift.category) {
        ShiftCategory.DAY -> "۰۷:۰۰ الی ۱۵:۰۰"
        ShiftCategory.EVENING -> "۱۵:۰۰ الی ۲۳:۰۰"
        ShiftCategory.NIGHT -> "۲۳:۰۰ الی ۰۷:۰۰"
        ShiftCategory.REST -> "روز آزاد و استراحت"
    }

    val groupCode = activePattern?.groupCode?.trim() ?: ""
    val groupTitle = when {
        groupCode.isNotBlank() -> ShiftGroup.fromCode(groupCode).titleFa
        activePattern != null && activePattern.shiftName.isNotBlank() -> activePattern.shiftName
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        // 1. Status Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = cardBg,
            border = BorderStroke(0.85.dp, cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                // Top row: Date title + Holiday badge + Shift Action Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = "امروز: ${today.dayOfWeekName} ${today.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[today.month - 1]}",
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }

                    if (onQuickShiftSwitch != null && shiftButtonLabel != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onQuickShiftSwitch)
                                .testTag("btn_shift_action"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isDark) themeColors.primarySoftBg else themeColors.onHero.copy(alpha = 0.20f),
                                border = BorderStroke(0.85.dp, if (isDark) themeColors.primaryAccent.copy(alpha = 0.45f) else themeColors.onHero.copy(alpha = 0.30f)),
                                modifier = Modifier.heightIn(min = 28.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SwapHoriz,
                                        contentDescription = null,
                                        tint = textPrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = shiftButtonLabel,
                                        color = textPrimary,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Middle row: Shift icon + Title + Working hours
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = iconBoxBg,
                        border = BorderStroke(0.75.dp, iconBoxBorder),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = getShiftCategoryIcon(todayShift.category),
                                contentDescription = todayShift.title,
                                tint = iconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = todayShift.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = textPrimary
                        )
                        Text(
                            text = workingHoursText,
                            color = textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        // 2. Tomorrow's Shift Forecast Bar
        Surface(
            color = cardBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(0.85.dp, cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "فردا:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = textSecondary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${tomorrow.dayOfWeekName} ${tomorrow.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[tomorrow.month - 1]}",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.5.sp,
                        color = textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = tomorrowShift.color
                ) {
                    Text(
                        text = tomorrowShift.title,
                        color = com.example.ui.theme.readableOnColor(tomorrowShift.color),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        // 3. Calendar View Shortcut Bar
        Surface(
            onClick = onNavigateToCalendar,
            color = cardBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(0.85.dp, cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(iconBoxBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "تقویم مستقل و ماهانه شیفت‌ها",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = textPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "مشاهده تقویم",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) themeColors.primaryAccent else themeColors.onHero
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = if (isDark) themeColors.primaryAccent else themeColors.onHero,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun ShiftSelectorModalDialog(
    allPatterns: List<ShiftPattern>,
    activePattern: ShiftPattern?,
    onSelectPattern: (Long) -> Unit,
    onOpenPresets: () -> Unit,
    onNavigateToShiftBuilder: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 440.dp)
                    .heightIn(max = 580.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "تغییر و انتخاب شیفت کاری",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "شیفت فعال خود را به سرعت انتخاب کنید",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = AppTheme.colors.divider, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (allPatterns.isNotEmpty()) {
                        Text(
                            text = "الگوهای ذخیره‌شده شما:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        allPatterns.forEach { pattern ->
                            val isActive = activePattern?.id == pattern.id
                            Surface(
                                onClick = {
                                    onSelectPattern(pattern.id)
                                    Toast.makeText(
                                        context,
                                        "شیفت «${pattern.shiftName}» فعال شد",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.30f),
                                border = BorderStroke(
                                    if (isActive) 1.25.dp else 0.85.dp,
                                    if (isActive) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = pattern.shiftName,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (pattern.groupCode.isNotBlank() && pattern.groupCode != "G") {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(5.dp),
                                                    color = MaterialTheme.colorScheme.secondaryContainer
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "گروه ${pattern.groupCode}",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "چرخه: ${pattern.cycle.joinToString(" ← ") { it.title }}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (isActive) {
                                        Surface(
                                            shape = RoundedCornerShape(7.dp),
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = AppTheme.colors.onPrimaryAccent,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "فعال",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = AppTheme.colors.onPrimaryAccent
                                                )
                                            }
                                        }
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalDivider(color = AppTheme.colors.divider, thickness = 0.75.dp)
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Secondary Options
                    Text(
                        text = "سایر گزینه‌ها:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Surface(
                        onClick = {
                            onDismiss()
                            onOpenPresets()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f),
                        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AppTheme.colors.warningBg,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = AppTheme.colors.warning,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "بارگذاری از الگوهای آماده",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onNavigateToShiftBuilder()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppTheme.colors.primaryAccent,
                            contentColor = AppTheme.colors.onPrimaryAccent
                        ),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = AppTheme.colors.onPrimaryAccent,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "تعریف الگوی شیفت جدید / سفارشی",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppTheme.colors.onPrimaryAccent
                            )
                        }
                    }
                }
            }
        }
    }
}
}

