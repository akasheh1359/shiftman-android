package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.CalendarEvents
import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.DayShiftStatus
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.core.shift.ShiftType
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.ui.components.DailyNoteDialog
import com.example.ui.components.DailyNoteEditDialog
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.LeaveDialog
import com.example.ui.components.LeaveEditDialog
import com.example.ui.components.OvertimeDialog
import com.example.ui.components.OvertimeEditDialog
import com.example.ui.components.PersianDatePickerDialog
import com.example.ui.components.RestDialog
import com.example.ui.components.RestEditDialog
import com.example.ui.components.ShiftSwapDialog
import com.example.ui.components.ShiftSwapEditDialog
import kotlinx.coroutines.launch

private const val BASE_YEAR = 1350
private const val TOTAL_MONTHS = 1200 // 100 years

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    activePattern: ShiftPattern?,
    mainShiftType: MainShiftType,
    shiftGroup: ShiftGroup,
    overtimeList: List<OvertimeEntity>,
    leavesList: List<LeaveEntity>,
    restList: List<RestEntity>,
    swapsList: List<ShiftSwapEntity>,
    notesList: List<NoteEntity>,
    onSaveOvertime: (OvertimeEntity) -> Unit,
    onDeleteOvertime: (Long) -> Unit,
    onSaveLeave: (LeaveEntity) -> Unit,
    onDeleteLeave: (Long) -> Unit,
    onSaveRest: (RestEntity) -> Unit,
    onDeleteRest: (Long) -> Unit,
    onSaveSwap: (ShiftSwapEntity) -> Unit,
    onDeleteSwap: (Long) -> Unit,
    onSaveNote: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { JalaliDate.today() }
    val coroutineScope = rememberCoroutineScope()

    // Initialize pager with today's month index
    val initialPage = remember {
        (today.year - BASE_YEAR) * 12 + (today.month - 1)
    }
    val pagerState = rememberPagerState(initialPage = initialPage) { TOTAL_MONTHS }

    // Derived current year and month from pager state
    val displayedYear = BASE_YEAR + (pagerState.currentPage / 12)
    val displayedMonth = (pagerState.currentPage % 12) + 1

    var selectedDate by remember { mutableStateOf(today) }
    var showDatePickerJump by remember { mutableStateOf(false) }
    var showDayOperationsSheet by remember { mutableStateOf(false) }

    // Operation dialog states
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

    // Month prefix for query matching "YYYY-MM"
    val monthPrefix = "%04d-%02d".format(displayedYear, displayedMonth)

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

    // Month-specific data for summary
    val monthOvertime = remember(patternOvertime, monthPrefix) {
        patternOvertime.filter { it.date.startsWith(monthPrefix) }
    }
    val monthLeaves = remember(patternLeaves, monthPrefix) {
        patternLeaves.filter { it.date.startsWith(monthPrefix) }
    }
    val monthRest = remember(patternRest, monthPrefix) {
        patternRest.filter { it.date.startsWith(monthPrefix) }
    }
    val monthSwaps = remember(patternSwaps, monthPrefix) {
        patternSwaps.filter { it.date.startsWith(monthPrefix) }
    }
    val monthNotes = remember(patternNotes, monthPrefix) {
        patternNotes.filter { it.date.startsWith(monthPrefix) }
    }

    // Days in current displayed month
    val daysInMonthList = remember(displayedYear, displayedMonth, activePattern, mainShiftType, shiftGroup) {
        val count = JalaliDate.daysInMonth(displayedYear, displayedMonth)
        (1..count).map { day ->
            val date = JalaliDate(displayedYear, displayedMonth, day)
            val shift = if (activePattern != null) {
                ShiftCalculationEngine.calculateShiftForDate(activePattern, date)
            } else {
                ShiftSchedule.getShiftForDate(date, mainShiftType, shiftGroup)
            }
            val hol = Holidays.getHoliday(date)
            DayShiftStatus(
                date = date,
                shiftType = shift,
                cycleIndex = 0,
                isWorkDay = shift.isWork,
                isOfficialHoliday = Holidays.isHoliday(date),
                holidayTitle = hol?.title
            )
        }
    }

    // Collect all occasions & holidays for displayed month
    val monthOccasions = remember(displayedYear, displayedMonth, daysInMonthList) {
        val solarEvents = CalendarEvents.getEventsForMonth(displayedYear, displayedMonth)
        val list = mutableListOf<MonthOccasionItem>()
        for (dayStatus in daysInMonthList) {
            val d = dayStatus.date
            val hol = Holidays.getHoliday(d)
            val eventsForDay = solarEvents.find { it.day == d.day }
            val titles = mutableListOf<String>()
            if (hol != null) {
                titles.add(hol.title)
            }
            eventsForDay?.titles?.forEach {
                if (!titles.contains(it)) titles.add(it)
            }
            if (titles.isNotEmpty()) {
                list.add(
                    MonthOccasionItem(
                        date = d,
                        titles = titles,
                        isOfficialHoliday = hol?.isOfficialHoliday == true || d.isWeekend
                    )
                )
            }
        }
        list
    }

    // Jump to month helper
    val jumpToMonth: (Int, Int) -> Unit = { targetYear, targetMonth ->
        val page = (targetYear - BASE_YEAR) * 12 + (targetMonth - 1)
        if (page in 0 until TOTAL_MONTHS) {
            coroutineScope.launch {
                pagerState.animateScrollToPage(page)
            }
        }
    }

    // Scroll state & FAB visibility tracking
    val listState = rememberLazyListState()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // 1. Calendar Professional Header (Minimal, Clean, Persian)
                CalendarScreenHeader(
                    year = displayedYear,
                    month = displayedMonth,
                    today = today,
                    onPrevMonth = {
                        if (pagerState.currentPage > 0) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        }
                    },
                    onNextMonth = {
                        if (pagerState.currentPage < TOTAL_MONTHS - 1) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    onGoToToday = {
                        selectedDate = today
                        jumpToMonth(today.year, today.month)
                    },
                    onOpenDatePicker = {
                        showDatePickerJump = true
                    }
                )

                // Guidance Banner above Weekday Header Row
                CalendarGuidanceBanner()

                // 2. Weekday Names Row (Saturday to Friday)
                WeekdayHeaderRow()

                // 3. Scrollable Main Content with Horizontal Pager for Calendar Grid
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    // Item: Swipeable Monthly Calendar Grid
                    item {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calendar_month_pager")
                        ) { page ->
                            val pageYear = BASE_YEAR + (page / 12)
                            val pageMonth = (page % 12) + 1

                            MonthGridPage(
                                year = pageYear,
                                month = pageMonth,
                                today = today,
                                selectedDate = selectedDate,
                                activePattern = activePattern,
                                mainShiftType = mainShiftType,
                                shiftGroup = shiftGroup,
                                overtimeList = patternOvertime,
                                leavesList = patternLeaves,
                                restList = patternRest,
                                swapsList = patternSwaps,
                                notesList = patternNotes,
                                onDateSelected = { date ->
                                    selectedDate = date
                                    showDayOperationsSheet = true
                                }
                            )
                        }
                    }

                    // Item: Shift Legend Bar (Visual Guidance)
                    item {
                        ShiftLegendBar()
                    }

                    // Item: Quick Day Status Bar for Selected Date
                    item {
                        SelectedDayBanner(
                            selectedDate = selectedDate,
                            today = today,
                            activePattern = activePattern,
                            mainShiftType = mainShiftType,
                            shiftGroup = shiftGroup
                        )
                    }

                    // Item: Registered Operations Card for Selected Date
                    item {
                        val selectedDateIso = selectedDate.toIsoString()
                        SelectedDayOperationsCard(
                            date = selectedDate,
                            isToday = selectedDate == today,
                            shiftType = if (activePattern != null) {
                                ShiftCalculationEngine.calculateShiftForDate(activePattern, selectedDate)
                            } else {
                                ShiftSchedule.getShiftForDate(selectedDate, mainShiftType, shiftGroup)
                            },
                            holidayTitle = Holidays.getHoliday(selectedDate)?.title,
                            isOfficialHoliday = Holidays.isHoliday(selectedDate),
                            overtimes = patternOvertime.filter { it.date == selectedDateIso },
                            leaves = patternLeaves.filter { it.date == selectedDateIso },
                            rests = patternRest.filter { it.date == selectedDateIso },
                            swaps = patternSwaps.filter { it.date == selectedDateIso },
                            notes = patternNotes.filter { it.date == selectedDateIso },
                            onRegisterNewOperation = {
                                showDayOperationsSheet = true
                            },
                            onEditOvertime = { ot ->
                                editingOvertime = ot
                                showOvertimeEditModal = true
                            },
                            onDeleteOvertime = onDeleteOvertime,
                            onEditLeave = { lv ->
                                editingLeave = lv
                                showLeaveEditModal = true
                            },
                            onDeleteLeave = onDeleteLeave,
                            onDeleteRest = onDeleteRest,
                            onEditSwap = { sw ->
                                editingSwap = sw
                                showSwapEditModal = true
                            },
                            onDeleteSwap = onDeleteSwap,
                            onEditNote = { nt ->
                                editingNote = nt
                                showNoteEditModal = true
                            },
                            onDeleteNote = {
                                onSaveNote(selectedDate.toIsoString(), "")
                            }
                        )
                    }

                    // Item: Monthly Summary Card («خلاصه این ماه»)
                    item {
                        MonthlySummaryCard(
                            year = displayedYear,
                            month = displayedMonth,
                            days = daysInMonthList,
                            overtimes = monthOvertime,
                            leaves = monthLeaves,
                            rests = monthRest,
                            swaps = monthSwaps,
                            notes = monthNotes
                        )
                    }

                    // Item: Occasions & Holidays of Current Month («مناسبت‌های این ماه»)
                    item {
                        MonthlyOccasionsCard(
                            year = displayedYear,
                            month = displayedMonth,
                            occasions = monthOccasions,
                            onSelectDate = { date ->
                                selectedDate = date
                                showDayOperationsSheet = true
                            }
                        )
                    }
                }
            }
        }
    }

    // Jump to Date Picker Dialog
    if (showDatePickerJump) {
        PersianDatePickerDialog(
            initialDate = selectedDate,
            onDateSelected = { newDate ->
                selectedDate = newDate
                jumpToMonth(newDate.year, newDate.month)
                showDatePickerJump = false
            },
            onDismiss = { showDatePickerJump = false }
        )
    }

    // Day Operations Dialog (Centered, Modern, Beautiful - Only for Registering Actions)
    if (showDayOperationsSheet) {
        val dayShift = if (activePattern != null) {
            ShiftCalculationEngine.calculateShiftForDate(activePattern, selectedDate)
        } else {
            ShiftSchedule.getShiftForDate(selectedDate, mainShiftType, shiftGroup)
        }
        val holiday = Holidays.getHoliday(selectedDate)

        Dialog(
            onDismissRequest = { showDayOperationsSheet = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = true,
                dismissOnBackPress = true
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showDayOperationsSheet = false }
                    )
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = true
                        ) {},
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp),
                    tonalElevation = 6.dp,
                    shadowElevation = 16.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        DayOperationsDialogContent(
                            date = selectedDate,
                            isToday = selectedDate == today,
                            shiftType = dayShift,
                            holidayTitle = holiday?.title,
                            isOfficialHoliday = Holidays.isHoliday(selectedDate),
                            onAddOvertime = {
                                showDayOperationsSheet = false
                                editingOvertime = null
                                showOvertimeModal = true
                            },
                            onAddLeave = {
                                showDayOperationsSheet = false
                                editingLeave = null
                                showLeaveModal = true
                            },
                            onAddRest = {
                                showDayOperationsSheet = false
                                editingRest = null
                                showRestModal = true
                            },
                            onAddSwap = {
                                showDayOperationsSheet = false
                                editingSwap = null
                                showSwapModal = true
                            },
                            onAddNote = {
                                showDayOperationsSheet = false
                                editingNote = null
                                showNoteModal = true
                            }
                        )
                    }
                }
            }
        }
    }

    // Operation Modals (Overtime, Leave, Rest, Swap, Note)
    if (showOvertimeModal) {
        OvertimeDialog(
            date = selectedDate,
            isDateEditable = false,
            onSave = {
                onSaveOvertime(it)
                showOvertimeModal = false
            },
            onDismiss = { showOvertimeModal = false }
        )
    }

    if (showOvertimeEditModal) {
        editingOvertime?.let { existing ->
            OvertimeEditDialog(
                date = selectedDate,
                existing = existing,
                onSave = {
                    onSaveOvertime(it)
                    editingOvertime = null
                    showOvertimeEditModal = false
                },
                onDelete = {
                    onDeleteOvertime(existing.id)
                    editingOvertime = null
                    showOvertimeEditModal = false
                },
                onDismiss = {
                    editingOvertime = null
                    showOvertimeEditModal = false
                }
            )
        }
    }

    if (showLeaveModal) {
        LeaveDialog(
            date = selectedDate,
            isDateEditable = false,
            onSave = {
                onSaveLeave(it)
                showLeaveModal = false
            },
            onDismiss = { showLeaveModal = false }
        )
    }

    if (showLeaveEditModal) {
        editingLeave?.let { existing ->
            LeaveEditDialog(
                date = selectedDate,
                existing = existing,
                onSave = {
                    onSaveLeave(it)
                    editingLeave = null
                    showLeaveEditModal = false
                },
                onDelete = {
                    onDeleteLeave(existing.id)
                    editingLeave = null
                    showLeaveEditModal = false
                },
                onDismiss = {
                    editingLeave = null
                    showLeaveEditModal = false
                }
            )
        }
    }

    if (showRestModal) {
        RestDialog(
            date = selectedDate,
            isDateEditable = false,
            onSave = {
                onSaveRest(it)
                showRestModal = false
            },
            onDismiss = { showRestModal = false }
        )
    }

    val currentShiftForTarget = if (activePattern != null) {
        ShiftCalculationEngine.calculateShiftForDate(activePattern, selectedDate)
    } else {
        ShiftType.REST
    }

    if (showRestEditModal) {
        editingRest?.let { existing ->
            RestEditDialog(
                date = selectedDate,
                existing = existing,
                onSave = {
                    onSaveRest(it)
                    editingRest = null
                    showRestEditModal = false
                },
                onDelete = {
                    onDeleteRest(existing.id)
                    editingRest = null
                    showRestEditModal = false
                },
                onDismiss = {
                    editingRest = null
                    showRestEditModal = false
                }
            )
        }
    }

    if (showSwapModal) {
        ShiftSwapDialog(
            date = selectedDate,
            currentShift = currentShiftForTarget,
            isDateEditable = false,
            onSave = {
                onSaveSwap(it)
                showSwapModal = false
            },
            onDismiss = { showSwapModal = false }
        )
    }

    if (showSwapEditModal) {
        editingSwap?.let { existing ->
            ShiftSwapEditDialog(
                date = selectedDate,
                currentShift = currentShiftForTarget,
                existing = existing,
                onSave = {
                    onSaveSwap(it)
                    editingSwap = null
                    showSwapEditModal = false
                },
                onDelete = {
                    onDeleteSwap(existing.id)
                    editingSwap = null
                    showSwapEditModal = false
                },
                onDismiss = {
                    editingSwap = null
                    showSwapEditModal = false
                }
            )
        }
    }

    if (showNoteModal) {
        DailyNoteDialog(
            date = selectedDate,
            isDateEditable = false,
            onSave = { selectedDateIso, text ->
                onSaveNote(selectedDateIso, text)
                showNoteModal = false
            },
            onDismiss = { showNoteModal = false }
        )
    }

    if (showNoteEditModal) {
        editingNote?.let { existing ->
            DailyNoteEditDialog(
                date = selectedDate,
                existingNote = existing.text,
                onSave = { text ->
                    onSaveNote(selectedDate.toIsoString(), text)
                    editingNote = null
                    showNoteEditModal = false
                },
                onDelete = {
                    onSaveNote(selectedDate.toIsoString(), "")
                    editingNote = null
                    showNoteEditModal = false
                },
                onDismiss = {
                    editingNote = null
                    showNoteEditModal = false
                }
            )
        }
    }
}

// -------------------------------------------------------------------------
// 1. Calendar Header (Clean, Minimal, Professional)
// -------------------------------------------------------------------------

@Composable
private fun CalendarScreenHeader(
    year: Int,
    month: Int,
    today: JalaliDate,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToToday: () -> Unit,
    onOpenDatePicker: () -> Unit
) {
    val monthName = JalaliDate.MONTH_NAMES.getOrElse(month - 1) { "" }

    val isDark = isSystemInDarkTheme()
    Surface(
        color = if (isDark) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary,
        shadowElevation = if (isDark) 0.dp else 3.dp,
        border = if (isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            // Top Row: Title + Today Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = if (isDark) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "تقویم شیفت",
                            color = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "مشاهده و مدیریت شیفت‌ها و رویدادها",
                            color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.82f),
                            fontSize = 11.sp
                        )
                    }
                }

                // Button "امروز" (Pill shape)
                Surface(
                    onClick = onGoToToday,
                    shape = RoundedCornerShape(50),
                    color = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, if (isDark) MaterialTheme.colorScheme.outlineVariant else Color.White.copy(alpha = 0.3f)),
                    modifier = Modifier.testTag("calendar_today_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = null,
                            tint = if (isDark) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "امروز",
                            color = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Month Navigation Row (‹  شهریور ۱۴۰۵  ›)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, if (isDark) MaterialTheme.colorScheme.outlineVariant else Color.White.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Prev Month (RTL back arrow)
                    IconButton(
                        onClick = onPrevMonth,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ماه قبل",
                            tint = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Month & Year Clickable Picker
                    Surface(
                        onClick = onOpenDatePicker,
                        color = Color.Transparent,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$monthName ${year.toString().toPersianDigits()}",
                                color = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "انتخاب ماه",
                                tint = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Next Month (RTL forward arrow)
                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "ماه بعد",
                            tint = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarGuidanceBanner() {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val bgColor = if (isDark) Color(0xFF3E2723) else Color(0xFFFFF3E0)
    val borderColor = if (isDark) Color(0xFF8D6E63) else Color(0xFFFFB74D)
    val textColor = if (isDark) Color(0xFFFFE0B2) else Color(0xFFB71C1C)
    val iconColor = if (isDark) Color(0xFFFFB74D) else Color(0xFFE65100)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 5.dp),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "راهنما: برای ثبت عملیات مرخصی و اضافه کاری و استراحت و تعویض شیفت و یادداشت روی تاریخ موردنظر کلیک نمائید.",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

// -------------------------------------------------------------------------
// 2. Weekday Header Row
// -------------------------------------------------------------------------

@Composable
private fun WeekdayHeaderRow() {
    val weekdayFullNames = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه")

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            weekdayFullNames.forEachIndexed { index, name ->
                val isFriday = index == 6
                Text(
                    text = name,
                    fontSize = 11.5.sp,
                    fontWeight = if (isFriday) FontWeight.Bold else FontWeight.Medium,
                    color = if (isFriday) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// -------------------------------------------------------------------------
// 3. Month Grid Page (Inside Horizontal Pager)
// -------------------------------------------------------------------------

@Composable
private fun MonthGridPage(
    year: Int,
    month: Int,
    today: JalaliDate,
    selectedDate: JalaliDate,
    activePattern: ShiftPattern?,
    mainShiftType: MainShiftType,
    shiftGroup: ShiftGroup,
    overtimeList: List<OvertimeEntity>,
    leavesList: List<LeaveEntity>,
    restList: List<RestEntity>,
    swapsList: List<ShiftSwapEntity>,
    notesList: List<NoteEntity>,
    onDateSelected: (JalaliDate) -> Unit
) {
    val daysCount = remember(year, month) { JalaliDate.daysInMonth(year, month) }
    val firstDay = remember(year, month) { JalaliDate(year, month, 1) }
    val startOffset = firstDay.dayOfWeek // 0 = Saturday ... 6 = Friday

    val totalCells = startOffset + daysCount
    val rows = (totalCells + 6) / 7

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (r in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (c in 0..6) {
                    val cellIndex = r * 7 + c
                    val dayNum = cellIndex - startOffset + 1

                    if (dayNum in 1..daysCount) {
                        val date = JalaliDate(year, month, dayNum)
                        val isToday = date == today
                        val isSelected = date == selectedDate
                        val dateIso = date.toIsoString()

                        val shiftType = remember(activePattern, mainShiftType, shiftGroup, date) {
                            if (activePattern != null) {
                                ShiftCalculationEngine.calculateShiftForDate(activePattern, date)
                            } else {
                                ShiftSchedule.getShiftForDate(date, mainShiftType, shiftGroup)
                            }
                        }

                        val isHoliday = remember(date) { Holidays.isHoliday(date) }
                        val hasOvertime = remember(overtimeList, dateIso) { overtimeList.any { it.date == dateIso } }
                        val hasLeave = remember(leavesList, dateIso) { leavesList.any { it.date == dateIso } }
                        val hasRest = remember(restList, dateIso) { restList.any { it.date == dateIso } }
                        val hasSwap = remember(swapsList, dateIso) { swapsList.any { it.date == dateIso } }
                        val hasNote = remember(notesList, dateIso) { notesList.any { it.date == dateIso } }

                        Box(modifier = Modifier.weight(1f)) {
                            DayCalendarCell(
                                day = dayNum,
                                isToday = isToday,
                                isSelected = isSelected,
                                isHoliday = isHoliday,
                                shiftType = shiftType,
                                hasOvertime = hasOvertime,
                                hasLeave = hasLeave,
                                hasRest = hasRest,
                                hasSwap = hasSwap,
                                hasNote = hasNote,
                                onClick = { onDateSelected(date) }
                            )
                        }
                    } else {
                        // Empty placeholder cell for grid symmetry
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 4. Individual Day Cell (Redesigned: Clean, Modern, Readable, RTL)
// -------------------------------------------------------------------------

@Composable
private fun DayCalendarCell(
    day: Int,
    isToday: Boolean,
    isSelected: Boolean,
    isHoliday: Boolean,
    shiftType: ShiftType,
    hasOvertime: Boolean,
    hasLeave: Boolean,
    hasRest: Boolean,
    hasSwap: Boolean,
    hasNote: Boolean,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val brickYellow = if (isDark) Color(0xFF3B2818) else Color(0xFFFFDFCE)
    val brickBorder = if (isDark) Color(0xFFF97316) else Color(0xFFD9532F)

    // Dynamic border and background styling
    val borderColor = when {
        isToday -> if (isSelected) MaterialTheme.colorScheme.primary else brickBorder
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.5f else 0.35f)
    }

    val borderWidth = when {
        isSelected -> 2.dp
        isToday -> 1.5.dp
        else -> 0.7.dp
    }

    val cellBackground = when {
        isToday -> brickYellow
        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.6f else 0.35f)
        else -> MaterialTheme.colorScheme.surface
    }

    // Shift styling: Clean modern colored text without box
    val (shiftLabel, shiftTextColor) = when (shiftType.category) {
        ShiftCategory.DAY -> Pair("روزکار", if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D))
        ShiftCategory.EVENING -> Pair("عصر", if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309))
        ShiftCategory.NIGHT -> Pair("شبکار", if (isDark) Color(0xFFA5B4FC) else Color(0xFF4338CA))
        ShiftCategory.REST -> Pair("استراحت", if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .clickable(onClick = onClick)
            .testTag("day_cell_$day"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cellBackground),
        border = BorderStroke(borderWidth, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 1.5.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Day Number (Centered) & Holiday Indicator Dot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = day.toString().toPersianDigits(),
                    fontSize = 14.sp,
                    fontWeight = if (isSelected || isToday) FontWeight.ExtraBold else FontWeight.Bold,
                    color = if (isHoliday) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                if (isHoliday) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 1.dp, top = 1.dp)
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE11D48).copy(alpha = 0.75f))
                    )
                }
            }

            // 2. Shift Label (Direct colored text without box border)
            Text(
                text = shiftLabel,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = shiftTextColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Operation Indicator Dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .padding(horizontal = 1.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasOvertime) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 0.8.dp)
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEA580C))
                    )
                }
                if (hasLeave) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 0.8.dp)
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF9333EA))
                    )
                }
                if (hasRest) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 0.8.dp)
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0F766E))
                    )
                }
                if (hasSwap) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 0.8.dp)
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF6B21A8))
                    )
                }
                if (hasNote) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 0.8.dp)
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD97706))
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 5. Shift Legend Bar (Subtle, Clean Strip)
// -------------------------------------------------------------------------

@Composable
private fun ShiftLegendBar() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(label = "روزکار", dotColor = Color(0xFF15803D))
            LegendItem(label = "عصرکار", dotColor = Color(0xFFB45309))
            LegendItem(label = "شبکار", dotColor = Color(0xFF4338CA))
            LegendItem(label = "استراحت", dotColor = Color(0xFF475569))
        }
    }
}

@Composable
private fun LegendItem(label: String, dotColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// -------------------------------------------------------------------------
// 6. Selected Day Banner
// -------------------------------------------------------------------------

@Composable
private fun SelectedDayBanner(
    selectedDate: JalaliDate,
    today: JalaliDate,
    activePattern: ShiftPattern?,
    mainShiftType: MainShiftType,
    shiftGroup: ShiftGroup
) {
    val isToday = selectedDate == today
    val shift = if (activePattern != null) {
        ShiftCalculationEngine.calculateShiftForDate(activePattern, selectedDate)
    } else {
        ShiftSchedule.getShiftForDate(selectedDate, mainShiftType, shiftGroup)
    }
    val holiday = Holidays.getHoliday(selectedDate)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${selectedDate.dayOfWeekName} ${selectedDate.day.toString().toPersianDigits()} ${selectedDate.monthName}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isToday) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "امروز",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "شیفت: ${shift.title}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        holiday?.let {
                            Text(
                                text = "• ${it.title}",
                                fontSize = 11.5.sp,
                                color = Color(0xFFE11D48),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 7. Monthly Summary Card («خلاصه این ماه»)
// -------------------------------------------------------------------------

@Composable
private fun MonthlySummaryCard(
    year: Int,
    month: Int,
    days: List<DayShiftStatus>,
    overtimes: List<OvertimeEntity>,
    leaves: List<LeaveEntity>,
    rests: List<RestEntity>,
    swaps: List<ShiftSwapEntity>,
    notes: List<NoteEntity>
) {
    val monthName = JalaliDate.MONTH_NAMES.getOrElse(month - 1) { "" }
    val workDaysCount = days.count { it.isWorkDay }
    val restDaysCount = days.count { !it.isWorkDay }
    val overtimeMinutes = overtimes.sumOf { it.durationMinutes }
    val leaveMinutes = leaves.sumOf { it.durationMinutes }

    val overtimeHours = overtimeMinutes / 60
    val overtimeMins = overtimeMinutes % 60
    val leaveHours = leaveMinutes / 60
    val leaveMins = leaveMinutes % 60

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "خلاصه ماه $monthName",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${days.size.toString().toPersianDigits()} روز",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4-box stat grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Work days
                SummaryTile(
                    label = "روزهای کاری",
                    value = "${workDaysCount.toString().toPersianDigits()} روز",
                    icon = Icons.Outlined.Schedule,
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.weight(1f)
                )

                // Rest days
                SummaryTile(
                    label = "روزهای استراحت",
                    value = "${restDaysCount.toString().toPersianDigits()} روز",
                    icon = Icons.Default.Weekend,
                    tint = Color(0xFF4F46E5),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Overtime
                val otFormatted = if (overtimeHours > 0) {
                    "${overtimeHours.toString().toPersianDigits()} ساعت ${if (overtimeMins > 0) "و ${overtimeMins.toString().toPersianDigits()} د" else ""}"
                } else if (overtimeMins > 0) {
                    "${overtimeMins.toString().toPersianDigits()} دقیقه"
                } else {
                    "۰"
                }
                SummaryTile(
                    label = "اضافه کاری",
                    value = otFormatted,
                    icon = Icons.Default.AlarmAdd,
                    tint = Color(0xFFEA580C),
                    modifier = Modifier.weight(1f)
                )

                // Leave
                val lvFormatted = if (leaveHours > 0) {
                    "${leaveHours.toString().toPersianDigits()} ساعت ${if (leaveMins > 0) "و ${leaveMins.toString().toPersianDigits()} د" else ""}"
                } else if (leaveMins > 0) {
                    "${leaveMins.toString().toPersianDigits()} دقیقه"
                } else {
                    "۰"
                }
                SummaryTile(
                    label = "مرخصی",
                    value = lvFormatted,
                    icon = Icons.Default.EventBusy,
                    tint = Color(0xFF9333EA),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryTile(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(0.8.dp, tint.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column {
                Text(
                    text = label,
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// -------------------------------------------------------------------------
// 8. Monthly Occasions & Holidays Card
// -------------------------------------------------------------------------

data class MonthOccasionItem(
    val date: JalaliDate,
    val titles: List<String>,
    val isOfficialHoliday: Boolean
)

@Composable
private fun MonthlyOccasionsCard(
    year: Int,
    month: Int,
    occasions: List<MonthOccasionItem>,
    onSelectDate: (JalaliDate) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val isDark = isSystemInDarkTheme()
    val monthName = JalaliDate.MONTH_NAMES.getOrElse(month - 1) { "" }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color(0xFFE11D48).copy(alpha = 0.22f) else Color(0xFFE11D48).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFFB7185) else Color(0xFFE11D48),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "مناسبت‌های ماه $monthName",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = occasions.size.toString().toPersianDigits(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }

                IconButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (occasions.isEmpty()) {
                        Text(
                            text = "مناسبت خاصی برای این ماه ثبت نشده است.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    } else {
                        occasions.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectDate(item.date) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (item.isOfficialHoliday) {
                                    if (isDark) Color(0xFF3B1820) else Color(0xFFFEF2F2)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                },
                                border = BorderStroke(
                                    0.8.dp,
                                    if (item.isOfficialHoliday) {
                                        if (isDark) Color(0xFF9F1239) else Color(0xFFFCA5A5)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "${item.date.day.toString().toPersianDigits()} $monthName",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (item.isOfficialHoliday) (if (isDark) Color(0xFFFB7185) else Color(0xFFE11D48)) else MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = item.titles.joinToString(" / "),
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (item.isOfficialHoliday) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isDark) Color(0xFF9F1239) else Color(0xFFE11D48)
                                        ) {
                                            Text(
                                                text = "تعطیل",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 9. Selected Day Operations Card (Displayed on Calendar Screen before Monthly Summary)
// -------------------------------------------------------------------------

@Composable
private fun SelectedDayOperationsCard(
    date: JalaliDate,
    isToday: Boolean,
    shiftType: ShiftType,
    holidayTitle: String?,
    isOfficialHoliday: Boolean,
    overtimes: List<OvertimeEntity>,
    leaves: List<LeaveEntity>,
    rests: List<RestEntity>,
    swaps: List<ShiftSwapEntity>,
    notes: List<NoteEntity>,
    onRegisterNewOperation: () -> Unit,
    onEditOvertime: (OvertimeEntity) -> Unit,
    onDeleteOvertime: (Long) -> Unit,
    onEditLeave: (LeaveEntity) -> Unit,
    onDeleteLeave: (Long) -> Unit,
    onDeleteRest: (Long) -> Unit,
    onEditSwap: (ShiftSwapEntity) -> Unit,
    onDeleteSwap: (Long) -> Unit,
    onEditNote: (NoteEntity) -> Unit,
    onDeleteNote: () -> Unit
) {
    val hasAnyOperation = overtimes.isNotEmpty() || leaves.isNotEmpty() || rests.isNotEmpty() || swaps.isNotEmpty() || notes.isNotEmpty()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (hasAnyOperation) Color(0xFF0F766E).copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (hasAnyOperation) Color(0xFF0F766E).copy(alpha = 0.12f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (hasAnyOperation) Icons.Default.EditNote else Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = if (hasAnyOperation) Color(0xFF0F766E) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "عملیات‌های ${date.dayOfWeekName} ${date.day.toString().toPersianDigits()} ${date.monthName}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (hasAnyOperation) "مشاهده، ویرایش و حذف موارد ثبت‌شده" else "هیچ عملیاتی برای این تاریخ ثبت نشده است",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    onClick = onRegisterNewOperation,
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF0F766E),
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "ثبت عملیات",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (hasAnyOperation) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Overtimes
                    overtimes.forEach { ot ->
                        OperationRecordItem(
                            title = "اضافه کاری: ${ot.durationMinutes / 60} ساعت و ${ot.durationMinutes % 60} دقیقه",
                            subtitle = "ساعت ${ot.startTime.toPersianDigits()} تا ${ot.endTime.toPersianDigits()}${if (ot.description.isNotBlank()) " • " + ot.description else ""}",
                            icon = Icons.Default.AlarmAdd,
                            tint = Color(0xFF059669),
                            onEdit = { onEditOvertime(ot) },
                            onDelete = { onDeleteOvertime(ot.id) }
                        )
                    }

                    // Leaves
                    leaves.forEach { lv ->
                        val lvTitle = if (lv.isHourly) "مرخصی ساعتی" else "مرخصی روزانه"
                        val lvSub = if (lv.isHourly) {
                            "${lv.durationMinutes / 60} ساعت و ${lv.durationMinutes % 60} دقیقه${if (lv.description.isNotBlank()) " • " + lv.description else ""}"
                        } else {
                            if (lv.description.isNotBlank()) lv.description else "مرخصی کل روز"
                        }
                        OperationRecordItem(
                            title = lvTitle,
                            subtitle = lvSub,
                            icon = Icons.Default.EventBusy,
                            tint = Color(0xFFEA580C),
                            onEdit = { onEditLeave(lv) },
                            onDelete = { onDeleteLeave(lv.id) }
                        )
                    }

                    // Rests
                    rests.forEach { rst ->
                        OperationRecordItem(
                            title = "استراحت ثبت‌شده",
                            subtitle = if (rst.description.isNotBlank()) rst.description else if (rst.durationMinutes > 0) "${rst.durationMinutes / 60} ساعت و ${rst.durationMinutes % 60} دقیقه" else "استراحت روزانه",
                            icon = Icons.Default.Weekend,
                            tint = Color(0xFF0284C7),
                            onEdit = null,
                            onDelete = { onDeleteRest(rst.id) }
                        )
                    }

                    // Swaps
                    swaps.forEach { sw ->
                        OperationRecordItem(
                            title = "تعویض شیفت",
                            subtitle = "با: ${sw.coworkerName}${if (sw.description.isNotBlank()) " • " + sw.description else ""}",
                            icon = Icons.Default.SwapHoriz,
                            tint = Color(0xFF7C3AED),
                            onEdit = { onEditSwap(sw) },
                            onDelete = { onDeleteSwap(sw.id) }
                        )
                    }

                    // Notes
                    notes.forEach { nt ->
                        OperationRecordItem(
                            title = "یادداشت روزانه",
                            subtitle = nt.text,
                            icon = Icons.Default.EditNote,
                            tint = Color(0xFFD97706),
                            onEdit = { onEditNote(nt) },
                            onDelete = onDeleteNote
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 10. Day Operations Dialog Content (Registration Only)
// -------------------------------------------------------------------------

@Composable
private fun DayOperationsDialogContent(
    date: JalaliDate,
    isToday: Boolean,
    shiftType: ShiftType,
    holidayTitle: String?,
    isOfficialHoliday: Boolean,
    onAddOvertime: () -> Unit,
    onAddLeave: () -> Unit,
    onAddRest: () -> Unit,
    onAddSwap: () -> Unit,
    onAddNote: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        // Header Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${date.dayOfWeekName} ${date.day.toString().toPersianDigits()} ${date.monthName} ${date.year.toString().toPersianDigits()}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (isToday) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "امروز",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Shift and Holiday Badges Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val (shiftLabel, shiftBg, shiftTextColor) = when (shiftType.category) {
                ShiftCategory.DAY -> Triple("روزکار", Color(0xFFDCFCE7), Color(0xFF15803D))
                ShiftCategory.EVENING -> Triple("عصرکار", Color(0xFFFEF3C7), Color(0xFFB45309))
                ShiftCategory.NIGHT -> Triple("شبکار", Color(0xFFE0E7FF), Color(0xFF4338CA))
                ShiftCategory.REST -> Triple("استراحت", Color(0xFFF1F5F9), Color(0xFF475569))
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = shiftBg
            ) {
                Text(
                    text = "شیفت: $shiftLabel",
                    color = shiftTextColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            holidayTitle?.let { title ->
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isOfficialHoliday) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = title,
                        color = if (isOfficialHoliday) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "یکی از عملیات زیر را برای این تاریخ انتخاب نمایید:",
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.primary
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )

        // Quick Add Actions
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DayActionButton(
                    label = "ثبت اضافه‌کاری",
                    icon = Icons.Default.AlarmAdd,
                    color = Color(0xFF059669),
                    modifier = Modifier.weight(1f),
                    onClick = onAddOvertime
                )
                DayActionButton(
                    label = "ثبت مرخصی",
                    icon = Icons.Default.EventBusy,
                    color = Color(0xFFEA580C),
                    modifier = Modifier.weight(1f),
                    onClick = onAddLeave
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DayActionButton(
                    label = "ثبت استراحت",
                    icon = Icons.Default.Weekend,
                    color = Color(0xFF0284C7),
                    modifier = Modifier.weight(1f),
                    onClick = onAddRest
                )
                DayActionButton(
                    label = "تعویض شیفت",
                    icon = Icons.Default.SwapHoriz,
                    color = Color(0xFF7C3AED),
                    modifier = Modifier.weight(1f),
                    onClick = onAddSwap
                )
            }

            DayActionButton(
                label = "یادداشت روزانه",
                icon = Icons.Default.EditNote,
                color = Color(0xFFD97706),
                modifier = Modifier.fillMaxWidth(),
                onClick = onAddNote
            )
        }
    }
}

@Composable
private fun OperationRecordItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onEdit: (() -> Unit)?,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteConfirmDialog(
            title = "حذف عملیات",
            message = "آیا از حذف «$title» اطمینان دارید؟",
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(0.8.dp, tint.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                }

                Column {
                    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface)
                    if (subtitle.isNotBlank()) {
                        Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (onEdit != null) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "ویرایش", tint = tint, modifier = Modifier.size(15.dp))
                    }
                }
                IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(30.dp)) {
                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color(0xFFE11D48), modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

@Composable
private fun DayActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
