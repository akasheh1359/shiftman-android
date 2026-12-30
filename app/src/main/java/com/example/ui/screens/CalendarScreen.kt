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
import com.example.ui.theme.AppTheme
import com.example.ui.theme.isAppInDarkTheme
import com.example.ui.theme.shiftPillColors
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.AlarmAdd
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Weekend
import com.example.ui.components.AppCenteredScreenHeader
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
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
import com.example.data.local.entities.CoworkerEntity
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.ui.components.DailyNoteDialog
import com.example.ui.components.DailyNoteEditDialog
import com.example.ui.components.DayDetailsBottomSheet
import com.example.ui.components.DayEventDot
import com.example.ui.components.DayEventIndicatorStrip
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
    coworkersList: List<CoworkerEntity> = emptyList(),
    onSaveCoworkerAndReturn: (CoworkerEntity, (CoworkerEntity) -> Unit) -> Unit = { c, cb -> cb(c) },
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

    // Collect all occasions & holidays for displayed month (single source of truth, deduplicated)
    val monthOccasions = remember(displayedYear, displayedMonth, daysInMonthList) {
        val monthEvents = CalendarEvents.getEventsForMonth(displayedYear, displayedMonth)
            .associateBy { it.day }
        daysInMonthList.mapNotNull { dayStatus ->
            val d = dayStatus.date
            val event = monthEvents[d.day]
            val titles = event?.titles.orEmpty()
            if (titles.isNotEmpty()) {
                MonthOccasionItem(
                    date = d,
                    titles = titles,
                    isOfficialHoliday = event?.isHoliday == true || d.isWeekend
                )
            } else {
                null
            }
        }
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
                                }
                            )
                        }
                    }

                    // Item: Shift Legend Bar (Visual Guidance)
                    item {
                        ShiftLegendBar()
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

    // Day Details Bottom Sheet (Shows all events of the day + Add / Edit / Delete)
    if (showDayOperationsSheet) {
        val selectedDateIso = selectedDate.toIsoString()
        val dayShift = if (activePattern != null) {
            ShiftCalculationEngine.calculateShiftForDate(activePattern, selectedDate)
        } else {
            ShiftSchedule.getShiftForDate(selectedDate, mainShiftType, shiftGroup)
        }
        val holiday = Holidays.getHoliday(selectedDate)

        DayDetailsBottomSheet(
            date = selectedDate,
            isToday = selectedDate == today,
            shiftType = dayShift,
            holidayTitle = holiday?.title,
            isOfficialHoliday = Holidays.isHoliday(selectedDate),
            overtimes = patternOvertime.filter { it.date == selectedDateIso },
            leaves = patternLeaves.filter { it.date == selectedDateIso },
            rests = patternRest.filter { it.date == selectedDateIso },
            swaps = patternSwaps.filter { it.date == selectedDateIso },
            notes = patternNotes.filter { it.date == selectedDateIso },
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
            },
            onEditOvertime = { ot ->
                showDayOperationsSheet = false
                editingOvertime = ot
                showOvertimeEditModal = true
            },
            onDeleteOvertime = onDeleteOvertime,
            onEditLeave = { lv ->
                showDayOperationsSheet = false
                editingLeave = lv
                showLeaveEditModal = true
            },
            onDeleteLeave = onDeleteLeave,
            onDeleteRest = onDeleteRest,
            onEditSwap = { sw ->
                showDayOperationsSheet = false
                editingSwap = sw
                showSwapEditModal = true
            },
            onDeleteSwap = onDeleteSwap,
            onEditNote = { nt ->
                showDayOperationsSheet = false
                editingNote = nt
                showNoteEditModal = true
            },
            onDeleteNote = {
                onSaveNote(selectedDateIso, "")
            },
            onDismiss = { showDayOperationsSheet = false }
        )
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
            coworkers = coworkersList,
            onQuickAddCoworker = onSaveCoworkerAndReturn,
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
                coworkers = coworkersList,
                onQuickAddCoworker = onSaveCoworkerAndReturn,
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

    val colors = AppTheme.colors
    val onHero = colors.onHero
    AppCenteredScreenHeader(
        title = "تقویم شیفت",
        icon = Icons.Outlined.CalendarMonth,
        bottomContent = {
            // Month Navigation Row (‹  شهریور ۱۴۰۵  ›)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = onHero.copy(alpha = 0.13f),
                border = BorderStroke(0.85.dp, onHero.copy(alpha = 0.22f)),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Prev Month (RTL back arrow) - full 48dp IconButton touch target
                    IconButton(onClick = onPrevMonth) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ماه قبل",
                            tint = onHero,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Month & Year Clickable Picker
                    Surface(
                        onClick = onOpenDatePicker,
                        color = Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$monthName ${year.toString().toPersianDigits()}",
                                color = onHero,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "انتخاب ماه",
                                tint = onHero.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Next Month (RTL forward arrow) - full 48dp IconButton touch target
                    IconButton(onClick = onNextMonth) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "ماه بعد",
                            tint = onHero,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun CalendarGuidanceBanner() {
    val colors = AppTheme.colors
    val bgColor = colors.warningBg
    val borderColor = colors.warning.copy(alpha = 0.45f)
    val textColor = colors.onWarningBg
    val iconColor = colors.warning

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 5.dp),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(0.85.dp, borderColor),
        shadowElevation = 0.dp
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
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "راهنما: برای ثبت عملیات مرخصی و اضافه کاری و استراحت و تعویض شیفت و یادداشت روی تاریخ موردنظر کلیک نمائید.",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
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

    val colors = AppTheme.colors
    Surface(
        color = colors.cardSubtleBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 7.dp, vertical = 7.dp)
                    .testTag("calendar_weekday_header"),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                weekdayFullNames.forEachIndexed { index, name ->
                    val isFriday = index == 6
                    Text(
                        text = name,
                        fontSize = 11.sp,
                        fontWeight = if (isFriday) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isFriday) colors.holiday else colors.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("weekday_header_$index")
                    )
                }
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

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = 6.dp)
                .testTag("calendar_month_grid_${year}_$month"),
            verticalArrangement = Arrangement.spacedBy(5.dp)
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
                            val overtimeCount = remember(overtimeList, dateIso) { overtimeList.count { it.date == dateIso } }
                            val leaveCount = remember(leavesList, dateIso) { leavesList.count { it.date == dateIso } }
                            val restCount = remember(restList, dateIso) { restList.count { it.date == dateIso } }
                            val swapCount = remember(swapsList, dateIso) { swapsList.count { it.date == dateIso } }
                            val noteCount = remember(notesList, dateIso) { notesList.count { it.date == dateIso } }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            ) {
                                DayCalendarCell(
                                    day = dayNum,
                                    isToday = isToday,
                                    isSelected = isSelected,
                                    isHoliday = isHoliday,
                                    shiftType = shiftType,
                                    overtimeCount = overtimeCount,
                                    leaveCount = leaveCount,
                                    restCount = restCount,
                                    swapCount = swapCount,
                                    noteCount = noteCount,
                                    onClick = { onDateSelected(date) }
                                )
                            }
                        } else {
                            // Empty placeholder cell locked to 1:1 square so every row matches
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .testTag("calendar_empty_cell_${r}_$c")
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 4. Individual Day Cell (Premium Square Card + Rounded Shift Pill)
// -------------------------------------------------------------------------

@Composable
private fun DayCalendarCell(
    day: Int,
    isToday: Boolean,
    isSelected: Boolean,
    isHoliday: Boolean,
    shiftType: ShiftType,
    overtimeCount: Int,
    leaveCount: Int,
    restCount: Int,
    swapCount: Int,
    noteCount: Int,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    val cellShape = RoundedCornerShape(12.dp)

    // Dynamic border & cool slate/blue-gray surface styling across all 7 Light & Dark themes
    val borderColor = when {
        isSelected -> colors.selectedBorder
        isToday -> colors.todayBorder
        else -> colors.calendarCellBorder
    }

    val borderWidth = when {
        isSelected -> 1.75.dp
        isToday -> 1.35.dp
        else -> 0.85.dp
    }

    val cellBackground = when {
        isSelected -> colors.calendarSelectedBg
        isToday -> colors.todayBg
        else -> colors.calendarCellBg
    }

    // Shift label + dedicated soft pill colors (green / orange / blue / cool gray)
    val shiftLabel = when (shiftType.category) {
        ShiftCategory.DAY -> "روزکار"
        ShiftCategory.EVENING -> "عصر"
        ShiftCategory.NIGHT -> "شبکار"
        ShiftCategory.REST -> "استراحت"
    }
    val (pillBgColor, pillTextColor) = colors.shiftPillColors(shiftType.category)

    val eventDots = buildList {
        repeat(overtimeCount) { add(DayEventDot("اضافه‌کاری", colors.success)) }
        repeat(leaveCount) { add(DayEventDot("مرخصی", colors.warning)) }
        repeat(restCount) { add(DayEventDot("استراحت", colors.info)) }
        repeat(swapCount) { add(DayEventDot("تعویض", colors.violet)) }
        repeat(noteCount) { add(DayEventDot("یادداشت", colors.chartEvening)) }
    }
    val totalEventCount = eventDots.size

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clip(cellShape)
            .clickable(onClick = onClick)
            .testTag("day_cell_$day"),
        shape = cellShape,
        color = cellBackground,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = if (colors.isDark) 0.dp else 0.5.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val cellSize = maxWidth
            val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
            val compactMode = cellSize < 46.dp
            val roomyMode = cellSize >= 60.dp
            val scaleGuard = if (cellSize < 54.dp && fontScale > 1.0f) {
                1f / (1f + (fontScale - 1f) * 0.65f)
            } else {
                1f
            }

            val dayFontSp = (when {
                compactMode -> 12f
                roomyMode -> 15f
                else -> 13.5f
            } * scaleGuard).sp

            val pillFontSp = (when {
                compactMode -> 7.6f
                roomyMode -> 10.5f
                else -> 8.8f
            } * scaleGuard).sp

            val verticalPad = when {
                compactMode -> 2.dp
                roomyMode -> 5.dp
                else -> 3.dp
            }
            val horizontalPad = if (compactMode) 2.dp else 3.dp
            val pillHorizontalPad = when {
                compactMode -> 3.dp
                roomyMode -> 7.dp
                else -> 4.5.dp
            }
            val pillVerticalPad = when {
                compactMode -> 1.dp
                roomyMode -> 2.5.dp
                else -> 1.5.dp
            }
            val stripHeight = when {
                compactMode -> 7.dp
                roomyMode -> 10.dp
                else -> 8.5.dp
            }
            val dotSize = if (compactMode) 3.5.dp else 4.5.dp
            val overflowFontSp = (if (compactMode) 7f else 8f) * scaleGuard

            val baseTextStyle = LocalTextStyle.current
            val trimStyle = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad, vertical = verticalPad),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Day Number (Top) + Delicate Holiday Indicator Dot
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.toString().toPersianDigits(),
                        style = baseTextStyle.merge(trimStyle).merge(
                            TextStyle(
                                fontSize = dayFontSp,
                                lineHeight = dayFontSp * 1.05f,
                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.SemiBold,
                                color = when {
                                    isHoliday -> colors.holiday
                                    isToday -> colors.todayText
                                    else -> colors.textPrimary
                                },
                                textAlign = TextAlign.Center
                            )
                        ),
                        maxLines = 1,
                        softWrap = false
                    )

                    if (isHoliday) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 1.dp, top = 1.dp)
                                .size(if (compactMode) 4.dp else 4.5.dp)
                                .clip(CircleShape)
                                .background(colors.holiday.copy(alpha = 0.9f))
                        )
                    }
                }

                // 2. Rounded Shift Pill Badge (Green / Orange / Blue / Cool Gray)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = pillBgColor,
                    shadowElevation = 0.dp,
                    modifier = Modifier.testTag("day_cell_pill_$day")
                ) {
                    Text(
                        text = shiftLabel,
                        style = baseTextStyle.merge(trimStyle).merge(
                            TextStyle(
                                fontSize = pillFontSp,
                                lineHeight = pillFontSp * 1.05f,
                                fontWeight = FontWeight.SemiBold,
                                color = pillTextColor,
                                textAlign = TextAlign.Center
                            )
                        ),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = pillHorizontalPad, vertical = pillVerticalPad)
                    )
                }

                // 3. Fixed-height delicate indicator dots (max 2 dots + "+N" count)
                DayEventIndicatorStrip(
                    eventDots = eventDots,
                    totalCount = totalEventCount,
                    dotSize = dotSize,
                    stripHeight = stripHeight,
                    overflowFontSize = overflowFontSp.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------------------
// 5. Shift Legend Bar (Matching Rounded Pill Palette)
// -------------------------------------------------------------------------

@Composable
private fun ShiftLegendBar() {
    val colors = AppTheme.colors
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .testTag("calendar_shift_legend"),
            shape = RoundedCornerShape(12.dp),
            color = colors.cardSubtleBg,
            border = BorderStroke(0.75.dp, colors.cardBorder),
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val (dayBg, dayFg) = colors.shiftPillColors(ShiftCategory.DAY)
                val (eveBg, eveFg) = colors.shiftPillColors(ShiftCategory.EVENING)
                val (nightBg, nightFg) = colors.shiftPillColors(ShiftCategory.NIGHT)
                val (restBg, restFg) = colors.shiftPillColors(ShiftCategory.REST)
                LegendPillItem(label = "روزکار", pillBg = dayBg, pillText = dayFg)
                LegendPillItem(label = "عصرکار", pillBg = eveBg, pillText = eveFg)
                LegendPillItem(label = "شبکار", pillBg = nightBg, pillText = nightFg)
                LegendPillItem(label = "استراحت", pillBg = restBg, pillText = restFg)
            }
        }
    }
}

@Composable
private fun LegendPillItem(label: String, pillBg: Color, pillText: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = pillBg,
        shadowElevation = 0.dp
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = pillText,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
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

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${selectedDate.dayOfWeekName} ${selectedDate.day.toString().toPersianDigits()} ${selectedDate.monthName}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isToday) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "امروز",
                                    color = AppTheme.colors.onPrimaryAccent,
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
                                color = AppTheme.colors.holiday,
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

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "خلاصه ماه $monthName",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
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
                    tint = AppTheme.colors.success,
                    modifier = Modifier.weight(1f)
                )

                // Rest days
                SummaryTile(
                    label = "روزهای استراحت",
                    value = "${restDaysCount.toString().toPersianDigits()} روز",
                    icon = Icons.Outlined.Weekend,
                    tint = AppTheme.colors.chartNight,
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
                    icon = Icons.Outlined.AlarmAdd,
                    tint = AppTheme.colors.chartLeave,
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
                    icon = Icons.Outlined.EventBusy,
                    tint = AppTheme.colors.chartOvertime,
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
        shape = RoundedCornerShape(10.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(0.75.dp, tint.copy(alpha = 0.22f)),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .size(21.dp)
                    .testTag("summary_tile_icon_$label")
            )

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
    val isDark = isAppInDarkTheme()
    val monthName = JalaliDate.MONTH_NAMES.getOrElse(month - 1) { "" }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val occColors = AppTheme.colors
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(occColors.holidayBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = occColors.holiday,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "مناسبت‌های ماه $monthName",
                        fontWeight = FontWeight.Bold,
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

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "بستن" else "باز کردن",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                val occColors = AppTheme.colors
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
                                    .heightIn(min = 48.dp)
                                    .clickable { onSelectDate(item.date) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (item.isOfficialHoliday) occColors.holidayBg else occColors.cardSubtleBg,
                                border = BorderStroke(
                                    0.75.dp,
                                    if (item.isOfficialHoliday) occColors.holidayBorder else occColors.cardBorder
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
                                            color = if (item.isOfficialHoliday) occColors.holiday else occColors.primaryAccent
                                        )
                                        Text(
                                            text = item.titles.joinToString(" / "),
                                            fontSize = 11.5.sp,
                                            color = occColors.textPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (item.isOfficialHoliday) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = occColors.holiday
                                        ) {
                                            Text(
                                                text = "تعطیل",
                                                color = com.example.ui.theme.readableOnColor(occColors.holiday),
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

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("selected_day_operations_card"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            0.85.dp,
            if (hasAnyOperation) AppTheme.colors.primaryAccent.copy(alpha = 0.40f) else AppTheme.colors.cardBorder
        ),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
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
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(AppTheme.colors.primarySoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (hasAnyOperation) Icons.Default.EditNote else Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = AppTheme.colors.primaryAccent,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "عملیات‌های ${date.dayOfWeekName} ${date.day.toString().toPersianDigits()} ${date.monthName}",
                            fontWeight = FontWeight.Bold,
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

                val colors = AppTheme.colors
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onRegisterNewOperation),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.primaryAccent,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = colors.onPrimaryAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "ثبت عملیات",
                                color = colors.onPrimaryAccent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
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
                            tint = AppTheme.colors.success,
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
                            tint = AppTheme.colors.chartLeave,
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
                            tint = AppTheme.colors.info,
                            onEdit = null,
                            onDelete = { onDeleteRest(rst.id) }
                        )
                    }

                    // Swaps
                    swaps.forEach { sw ->
                        OperationRecordItem(
                            title = "تعویض شیفت",
                            subtitle = buildString {
                                append("با: ${sw.coworkerName}")
                                if (sw.coworkerPhone.isNotBlank()) {
                                    append(" (${sw.coworkerPhone.toPersianDigits()})")
                                }
                                if (sw.description.isNotBlank()) {
                                    append(" • ${sw.description}")
                                }
                            },
                            icon = Icons.Default.SwapHoriz,
                            tint = AppTheme.colors.violet,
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
                            tint = AppTheme.colors.warning,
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
            .padding(16.dp)
    ) {
        // Header Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${date.dayOfWeekName} ${date.day.toString().toPersianDigits()} ${date.monthName} ${date.year.toString().toPersianDigits()}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (isToday) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = "امروز",
                        color = AppTheme.colors.onPrimaryAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        val colors = AppTheme.colors
        val isDark = isAppInDarkTheme()
        // Shift and Holiday Badges Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val (shiftLabel, shiftBg, shiftTextColor) = when (shiftType.category) {
                ShiftCategory.DAY -> Triple("روزکار", colors.chartDay.copy(alpha = 0.14f), colors.chartDay)
                ShiftCategory.EVENING -> Triple("عصرکار", colors.chartEvening.copy(alpha = 0.14f), colors.chartEvening)
                ShiftCategory.NIGHT -> Triple("شبکار", colors.chartNight.copy(alpha = 0.14f), colors.chartNight)
                ShiftCategory.REST -> Triple("استراحت", colors.chartRest.copy(alpha = 0.14f), colors.chartRest)
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = shiftBg
            ) {
                Text(
                    text = "شیفت: $shiftLabel",
                    color = shiftTextColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            holidayTitle?.let { title ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isOfficialHoliday) colors.holidayBg else colors.cardSubtleBg
                ) {
                    Text(
                        text = title,
                        color = if (isOfficialHoliday) colors.holiday else colors.textSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
                    color = AppTheme.colors.success,
                    modifier = Modifier.weight(1f),
                    onClick = onAddOvertime
                )
                DayActionButton(
                    label = "ثبت مرخصی",
                    icon = Icons.Default.EventBusy,
                    color = AppTheme.colors.chartLeave,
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
                    color = AppTheme.colors.info,
                    modifier = Modifier.weight(1f),
                    onClick = onAddRest
                )
                DayActionButton(
                    label = "تعویض شیفت",
                    icon = Icons.Default.SwapHoriz,
                    color = AppTheme.colors.violet,
                    modifier = Modifier.weight(1f),
                    onClick = onAddSwap
                )
            }

            DayActionButton(
                label = "یادداشت روزانه",
                icon = Icons.Default.EditNote,
                color = AppTheme.colors.warning,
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
        shape = RoundedCornerShape(10.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(0.75.dp, tint.copy(alpha = 0.25f)),
        shadowElevation = 0.dp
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
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
                }

                Column {
                    Text(text = title, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface)
                    if (subtitle.isNotBlank()) {
                        Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            val colors = AppTheme.colors
            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                if (onEdit != null) {
                    IconButton(onClick = onEdit) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "ویرایش", tint = tint, modifier = Modifier.size(18.dp))
                    }
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "حذف", tint = colors.holiday, modifier = Modifier.size(18.dp))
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
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.1f),
        border = BorderStroke(0.85.dp, color.copy(alpha = 0.28f)),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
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
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
    }
}
