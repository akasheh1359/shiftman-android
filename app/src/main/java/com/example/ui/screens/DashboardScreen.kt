package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.collectAsState
import coil.compose.AsyncImage
import com.example.core.security.SecurityPreferences
import java.io.File
import com.example.ui.theme.isAppInDarkTheme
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
import androidx.compose.ui.graphics.Color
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
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.ui.components.DailyNoteDialog
import com.example.ui.components.DayActionMenuDialog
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
import com.example.ui.components.DailyNoteEditDialog
import com.example.ui.components.ShiftTypeBadge
import com.example.ui.components.WelcomeShiftDialog
import com.example.ui.components.getShiftCategoryIcon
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
    onPerformBackup: suspend (android.content.Context) -> Result<String> = { Result.success("ShiftMan_Backup.json") }
) {
    val today = remember { JalaliDate.today() }
    var currentYear by remember { mutableIntStateOf(today.year) }
    var currentMonth by remember { mutableIntStateOf(today.month) }

    // 0: کاردکس (Cardex), 1: چهارشیفت (Four Shifts)
    var selectedTab by remember { mutableIntStateOf(0) }

    var showDatePickerJump by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showShiftSelectorModal by remember { mutableStateOf(false) }
    var showWelcomePresetDialog by remember { mutableStateOf(false) }
    var showBackupModal by remember { mutableStateOf(false) }
    var isBackingUp by remember { mutableStateOf(false) }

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

    Column(modifier = Modifier.fillMaxSize()) {
        // 1. Dashboard Collapsible Header
        DashboardHeader(
            year = currentYear,
            month = currentMonth,
            shiftButtonLabel = shiftButtonLabel,
            activePattern = activePattern,
            today = today,
            todayShift = todayShift,
            tomorrow = tomorrow,
            tomorrowShift = tomorrowShift,
            holidayTitle = todayHolidayTitle,
            isOfficialHoliday = isTodayHoliday,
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
            },
            onJumpToDate = { showDatePickerJump = true },
            onGoToToday = {
                currentYear = today.year
                currentMonth = today.month
            },
            showMenu = showMoreMenu,
            onToggleMenu = { showMoreMenu = it },
            onAddNewShift = onNavigateToShiftBuilder,
            onQuickShiftSwitch = {
                showShiftSelectorModal = false
                showShiftSelectorModal = true
            },
            onNavigateToTasks = onNavigateToTasks,
            onNavigateToCalendar = onNavigateToCalendar
        )

        // Empty state notice if no shift is active
        if (activePattern == null) {
            EmptyShiftStateBanner(onAddNewShift = onNavigateToShiftBuilder)
        }

        // 2. Fixed Quick Access Section (Stays fixed below Header)
        QuickAccessSection(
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
                showShiftSelectorModal = true
            },
            onPerformBackup = { showBackupModal = true }
        )

        // 3. Fixed Tabs Bar ("کاردکس" | "چهارشیفت")
        CardexTabsBar(
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it }
        )

        // 4. Tab Content with Swipe Support (HorizontalPager)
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
                        onManagePatterns = {
                            showShiftSelectorModal = true
                        },
                        onPerformBackup = { showBackupModal = true }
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
            val currentShift = if (activePattern != null) {
                ShiftCalculationEngine.calculateShiftForDate(activePattern, date)
            } else {
                ShiftType.REST
            }
            DayActionMenuDialog(
                date = date,
                currentShift = currentShift,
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
                onDismiss = { showActionMenu = false }
            )
        }
    }

    if (showOvertimeModal) {
        OvertimeDialog(
            date = targetDialogDate,
            isDateEditable = isModalDateEditable,
            onSave = {
                onSaveOvertime(it)
                showOvertimeModal = false
            },
            onDismiss = {
                showOvertimeModal = false
            }
        )
    }

    if (showOvertimeEditModal) {
        editingOvertime?.let { existing ->
            OvertimeEditDialog(
                date = targetDialogDate,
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
            date = targetDialogDate,
            isDateEditable = isModalDateEditable,
            onSave = {
                onSaveLeave(it)
                showLeaveModal = false
            },
            onDismiss = {
                showLeaveModal = false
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
            date = targetDialogDate,
            isDateEditable = isModalDateEditable,
            onSave = {
                onSaveRest(it)
                showRestModal = false
            },
            onDismiss = {
                showRestModal = false
            }
        )
    }

    if (showRestEditModal) {
        editingRest?.let { existing ->
            RestEditDialog(
                date = targetDialogDate,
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
            onSave = {
                onSaveSwap(it)
                showSwapModal = false
            },
            onDismiss = {
                showSwapModal = false
            }
        )
    }

    if (showSwapEditModal) {
        editingSwap?.let { existing ->
            ShiftSwapEditDialog(
                date = targetDialogDate,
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
            date = targetDialogDate,
            isDateEditable = isModalDateEditable,
            onSave = { selectedDateIso, text ->
                onSaveNote(selectedDateIso, text)
                showNoteModal = false
            },
            onDismiss = {
                showNoteModal = false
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
                },
                onDelete = {
                    onSaveNote(targetDialogDate.toIsoString(), "")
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
            onDismiss = { showShiftSelectorModal = false }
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

    if (showBackupModal) {
        val context = LocalContext.current
        val coroutineScope = rememberCoroutineScope()
        Dialog(
            onDismissRequest = { if (!isBackingUp) showBackupModal = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(enabled = !isBackingUp) { showBackupModal = false },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .widthIn(max = 440.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isAppInDarkTheme()) Color(0xFF1E293B) else Color(0xFFEEF2FF),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CloudSync,
                                    contentDescription = null,
                                    tint = if (isAppInDarkTheme()) Color(0xFF818CF8) else Color(0xFF4F46E5),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "پشتیبان‌گیری از داده‌ها",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "ذخیره‌سازی کامل اطلاعات کلیه شیفت‌ها، اضافه کارها، مرخصی‌ها، یادداشت‌ها و تنظیمات برنامه در پوشه دانلودها.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    isBackingUp = true
                                    val result = onPerformBackup(context)
                                    isBackingUp = false
                                    showBackupModal = false
                                    if (result.isSuccess) {
                                        val fileName = result.getOrNull() ?: "ShiftMan_Backup.json"
                                        Toast.makeText(context, "پشتیبان‌گیری با موفقیت انجام شد:\n$fileName", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "خطا در پشتیبان‌گیری: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            enabled = !isBackingUp,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(imageVector = Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ایجاد فایل پشتیبان جدید", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { showBackupModal = false },
                            enabled = !isBackingUp,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.Medium, fontSize = 13.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    year: Int,
    month: Int,
    shiftButtonLabel: String = "انتخاب شیفت",
    activePattern: ShiftPattern?,
    today: JalaliDate,
    todayShift: ShiftType,
    tomorrow: JalaliDate,
    tomorrowShift: ShiftType,
    holidayTitle: String?,
    isOfficialHoliday: Boolean,
    onAddOvertimeToday: () -> Unit,
    onAddLeaveToday: () -> Unit,
    onAddRestToday: () -> Unit,
    onAddNoteToday: () -> Unit,
    onAddSwapToday: () -> Unit,
    onOpenFullDayAction: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToDate: () -> Unit,
    onGoToToday: () -> Unit,
    showMenu: Boolean,
    onToggleMenu: (Boolean) -> Unit,
    onAddNewShift: () -> Unit,
    onQuickShiftSwitch: () -> Unit = {},
    onNavigateToTasks: () -> Unit = {},
    onNavigateToCalendar: () -> Unit = {}
) {
    val context = LocalContext.current
    val securityPrefs = remember(context) { SecurityPreferences.getInstance(context) }
    val userName by securityPrefs.userName.collectAsState()
    val personnelCode by securityPrefs.personnelCode.collectAsState()
    val organizationName by securityPrefs.organizationName.collectAsState()
    val profileImagePath by securityPrefs.profileImagePath.collectAsState()
    val jobTitle by securityPrefs.jobTitle.collectAsState()

    val isDark = isAppInDarkTheme()
    val headerBg = if (isDark) Color(0xFF142921) else MaterialTheme.colorScheme.primary
    var isExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            kotlinx.coroutines.delay(4000L)
            isExpanded = false
        }
    }

    val imageFile = remember(profileImagePath) {
        profileImagePath?.let { File(it) }?.takeIf { it.exists() }
    }

    Surface(
        color = headerBg,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
        ) {
            // ROW 1: TOP PROFILE IDENTITY & MONTH NAVIGATION BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Right Cluster (RTL Start): Profile Avatar + Name + Personnel ID
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { isExpanded = !isExpanded }
                ) {
                    // Avatar (44dp)
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageFile != null) {
                            AsyncImage(
                                model = imageFile,
                                contentDescription = "عکس پروفایل",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "پروفایل",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // User Name & Subtitle
                    Column(
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = userName.ifBlank { "کاربر شیفت‌نگار" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitleText = when {
                            personnelCode.isNotBlank() -> "پرسنلی: ${personnelCode.toPersianDigits()}"
                            organizationName.isNotBlank() -> organizationName
                            jobTitle.isNotBlank() -> jobTitle
                            else -> "نوبت‌کار"
                        }
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Normal,
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Left Cluster (RTL End): Month Navigation & Menu
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    // Prev Month
                    Surface(
                        onClick = onPrevMonth,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "ماه قبل",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Month & Year Pill
                    Surface(
                        onClick = onJumpToDate,
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f))
                    ) {
                        Text(
                            text = "${JalaliDate.MONTH_NAMES[month - 1]} ${year.toPersianDigits()}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 13.5.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }

                    // Next Month
                    Surface(
                        onClick = onNextMonth,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "ماه بعد",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // 3-Dots Menu
                    Box {
                        Surface(
                            onClick = { onToggleMenu(true) },
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "منوی گزینه‌ها",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { onToggleMenu(false) }
                        ) {
                            DropdownMenuItem(
                                text = { Text("بازگشت به تاریخ امروز") },
                                leadingIcon = {
                                    Icon(Icons.Default.Today, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                },
                                onClick = {
                                    onToggleMenu(false)
                                    onGoToToday()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("انتخاب سریع تاریخ") },
                                leadingIcon = {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                },
                                onClick = {
                                    onToggleMenu(false)
                                    onJumpToDate()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("مدیریت کارها و یادآوری‌ها") },
                                leadingIcon = {
                                    Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                },
                                onClick = {
                                    onToggleMenu(false)
                                    onNavigateToTasks()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("تعریف شیفت کاری جدید") },
                                leadingIcon = {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                },
                                onClick = {
                                    onToggleMenu(false)
                                    onAddNewShift()
                                }
                            )
                        }
                    }
                }
            }

            // ROW 2: Collapsible Today Shift Capsule & Expanded Profile Details
            if (!isExpanded) {
                // Collapsed Compact Shift Status Capsule
                Surface(
                    onClick = { isExpanded = true },
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Right Side: Today Date & Holiday Info
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Today,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "امروز: ${today.dayOfWeekName} ${today.day} ${JalaliDate.MONTH_NAMES[today.month - 1]}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                if (holidayTitle != null) {
                                    Text(
                                        text = holidayTitle,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOfficialHoliday) Color(0xFFFCA5A5) else Color(0xFFFDE68A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Text(
                                        text = "برای جزئیات شیفت لمس کنید",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color.White.copy(alpha = 0.75f)
                                    )
                                }
                            }
                        }

                        // Left Side: Shift Badge + Chevron
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val groupCode = activePattern?.groupCode?.trim() ?: ""
                            if (groupCode.isNotBlank()) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "گروه $groupCode",
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            val shiftColors = when (todayShift.category) {
                                ShiftCategory.DAY -> Pair(com.example.ui.theme.ShiftDayColorBg, com.example.ui.theme.ShiftDayColorText)
                                ShiftCategory.REST -> Pair(com.example.ui.theme.ShiftRestColorBg, com.example.ui.theme.ShiftRestColorText)
                                ShiftCategory.EVENING -> Pair(com.example.ui.theme.ShiftEveningColorBg, com.example.ui.theme.ShiftEveningColorText)
                                ShiftCategory.NIGHT -> Pair(com.example.ui.theme.ShiftNightColorBg, com.example.ui.theme.ShiftNightColorText)
                            }
                            Surface(
                                color = shiftColors.first,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, shiftColors.second.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = todayShift.title,
                                    color = shiftColors.second,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "نمایش جزئیات",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                // EXPANDED HEADER CONTENT
                Column {
                    // Work Profile Detailed Section in Expanded Mode (if organization or personnel code exists)
                    if (personnelCode.isNotBlank() || organizationName.isNotBlank() || jobTitle.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (personnelCode.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Badge,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "کد پرسنلی: ${personnelCode.toPersianDigits()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (personnelCode.isNotBlank() && organizationName.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(16.dp)
                                            .background(Color.White.copy(alpha = 0.3f))
                                    )
                                }

                                if (organizationName.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Business,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = organizationName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Smart Shift Status Header Details
                    TodaySmartStatusHeader(
                        today = today,
                        todayShift = todayShift,
                        tomorrow = tomorrow,
                        tomorrowShift = tomorrowShift,
                        holidayTitle = holidayTitle,
                        isOfficialHoliday = isOfficialHoliday,
                        shiftButtonLabel = shiftButtonLabel,
                        activePattern = activePattern,
                        onQuickShiftSwitch = onQuickShiftSwitch,
                        onAddOvertimeToday = onAddOvertimeToday,
                        onAddLeaveToday = onAddLeaveToday,
                        onAddRestToday = onAddRestToday,
                        onAddNoteToday = onAddNoteToday,
                        onAddSwapToday = onAddSwapToday,
                        onOpenFullDayAction = onOpenFullDayAction,
                        onNavigateToCalendar = onNavigateToCalendar
                    )

                    // Collapse Bar Button
                    Surface(
                        onClick = { isExpanded = false },
                        shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                        color = Color.Black.copy(alpha = 0.12f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "بستن جزئیات",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = "بستن جزئیات",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tab Navigation Bar ("کاردکس" | "چهارشیفت")
 */
@Composable
fun CardexTabsBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isAppInDarkTheme()
    val containerBg = if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f) else Color(0xFFF1F5F9)
    val activeTabBg = if (isDark) MaterialTheme.colorScheme.primary else Color(0xFF0D9488)
    val activeTabText = Color.White
    val inactiveTabText = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF64748B)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        color = containerBg,
        border = BorderStroke(1.dp, if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f) else Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val tabTitles = listOf("کاردکس", "چهارشیفت")
            tabTitles.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                Surface(
                    onClick = { onSelectTab(index) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(
                            when (index) {
                                0 -> "tab_cardex"
                                else -> "tab_four_shifts"
                            }
                        ),
                    shape = RoundedCornerShape(11.dp),
                    color = if (isSelected) activeTabBg else Color.Transparent,
                    shadowElevation = if (isSelected) 1.dp else 0.dp
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = if (isSelected) 14.5.sp else 13.5.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isSelected) activeTabText else inactiveTabText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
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
    modifier: Modifier = Modifier
) {
    val isDark = isAppInDarkTheme()
    val cardContainer = if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) else Color(0xFFF8FAFC)
    val cardBorder = if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f) else Color(0xFFE2E8F0)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        // Subsection 1: Daily Operations
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (isDark) MaterialTheme.colorScheme.primaryContainer else Color(0xFFE6FFFA),
                modifier = Modifier.size(18.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = null,
                        tint = if (isDark) MaterialTheme.colorScheme.primary else Color(0xFF0D9488),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Text(
                text = "عملیات روزانه شیفت",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF0F172A)
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        // 5 Daily Operation Cards in 1 Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            VerticalQuickAccessCard(
                title = "ثبت\nمرخصی",
                icon = Icons.Outlined.EventBusy,
                iconBgColor = if (isDark) Color(0xFF3B2012) else Color(0xFFFFF1E8),
                iconColor = if (isDark) Color(0xFFFB923C) else Color(0xFFC2410C),
                containerColor = cardContainer,
                borderColor = cardBorder,
                onClick = onAddLeaveToday,
                modifier = Modifier.weight(1f)
            )
            VerticalQuickAccessCard(
                title = "اضافه‌\nکاری",
                icon = Icons.Outlined.MoreTime,
                iconBgColor = if (isDark) Color(0xFF143823) else Color(0xFFE8FDF0),
                iconColor = if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D),
                containerColor = cardContainer,
                borderColor = cardBorder,
                onClick = onAddOvertimeToday,
                modifier = Modifier.weight(1f)
            )
            VerticalQuickAccessCard(
                title = "ثبت\nاستراحت",
                icon = Icons.Outlined.Bedtime,
                iconBgColor = if (isDark) Color(0xFF113835) else Color(0xFFE6FFFA),
                iconColor = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0F766E),
                containerColor = cardContainer,
                borderColor = cardBorder,
                onClick = onAddRestToday,
                modifier = Modifier.weight(1f)
            )
            VerticalQuickAccessCard(
                title = "تعویض\nشیفت",
                icon = Icons.Outlined.SwapHoriz,
                iconBgColor = if (isDark) Color(0xFF2C1938) else Color(0xFFF5EDFF),
                iconColor = if (isDark) Color(0xFFC084FC) else Color(0xFF6B21A8),
                containerColor = cardContainer,
                borderColor = cardBorder,
                onClick = onAddSwapToday,
                modifier = Modifier.weight(1f)
            )
            VerticalQuickAccessCard(
                title = "ثبت\nیادداشت",
                icon = Icons.Outlined.EditNote,
                iconBgColor = if (isDark) Color(0xFF382D12) else Color(0xFFFEF9C3),
                iconColor = if (isDark) Color(0xFFFACC15) else Color(0xFFB45309),
                containerColor = cardContainer,
                borderColor = cardBorder,
                onClick = onAddNoteToday,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Subsection 2: Management Tools Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (isDark) MaterialTheme.colorScheme.secondaryContainer else Color(0xFFEEF2FF),
                modifier = Modifier.size(18.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = if (isDark) MaterialTheme.colorScheme.secondary else Color(0xFF4F46E5),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Text(
                text = "ابزارهای مدیریت و کاربردی",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF0F172A)
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        // 4 Management Tool Cards in 1 Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            VerticalQuickAccessCard(
                title = "گزارش\nکارکرد",
                icon = Icons.Outlined.AssignmentTurnedIn,
                iconBgColor = if (isDark) Color(0xFF1E293B) else Color(0xFFEEF2FF),
                iconColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                containerColor = cardContainer,
                borderColor = cardBorder,
                onClick = onOpenShiftReports,
                modifier = Modifier.weight(1f)
            )
            VerticalQuickAccessCard(
                title = "مدیریت\nکارها",
                icon = Icons.Outlined.CheckCircleOutline,
                iconBgColor = if (isDark) Color(0xFF0C2A4A) else Color(0xFFE0F2FE),
                iconColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                containerColor = cardContainer,
                borderColor = cardBorder,
                onClick = onNavigateToTasks,
                modifier = Modifier.weight(1f)
            )
            VerticalQuickAccessCard(
                title = "الگوی\nشیفت",
                icon = Icons.Outlined.Schedule,
                iconBgColor = if (isDark) Color(0xFF0E3038) else Color(0xFFECFEFF),
                iconColor = if (isDark) Color(0xFF22D3EE) else Color(0xFF0891B2),
                containerColor = cardContainer,
                borderColor = cardBorder,
                onClick = onManagePatterns,
                modifier = Modifier.weight(1f)
            )
            VerticalQuickAccessCard(
                title = "پشتیبان‌\nگیری",
                icon = Icons.Outlined.CloudSync,
                iconBgColor = if (isDark) Color(0xFF262626) else Color(0xFFF1F5F9),
                iconColor = if (isDark) Color(0xFFA3A3A3) else Color(0xFF475569),
                containerColor = cardContainer,
                borderColor = cardBorder,
                onClick = onPerformBackup,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun VerticalQuickAccessCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBgColor: Color,
    iconColor: Color,
    containerColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isAppInDarkTheme()

    Surface(
        onClick = onClick,
        modifier = modifier.height(86.dp),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title.replace("\n", " "),
                tint = iconColor,
                modifier = Modifier.size(27.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 13.5.sp,
                textAlign = TextAlign.Center,
                color = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF1E293B),
                maxLines = 2,
                softWrap = true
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

            Surface(
                onClick = { onDayClick(dayStatus) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.5.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    width = if (isToday) 1.5.dp else 1.dp,
                    color = if (isToday) Color(0xFFF59E0B) else if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f) else Color(0xFFCBD5E1)
                ),
                color = if (isToday) {
                    if (isDark) Color(0xFF3E2C10) else Color(0xFFFEF3C7)
                } else {
                    if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFF1F5F9)
                },
                shadowElevation = if (isToday) 1.dp else 0.dp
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
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isToday) (if (isDark) Color(0xFFFDE047) else Color(0xFF92400E)) else if (dayStatus.isOfficialHoliday) ShiftHolidayColor else if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF334155)
                            )
                            if (isToday) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = Color(0xFFD97706),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "امروز",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = dayStatus.shiftType.title,
                            color = getShiftCategoryTextColor(dayStatus.shiftType.category, isDark),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }

                    // Holiday text
                    if (dayStatus.holidayTitle != null) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "🔴 ${dayStatus.holidayTitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShiftHolidayColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else if (dayStatus.isOfficialHoliday) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "🔴 تعطیل رسمی (جمعه)",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShiftHolidayColor,
                            fontSize = 11.5.sp
                        )
                    }

                    // Event badges row across full width with FlowRow (prevents clipping/breaking of the last badge)
                    val hasAnyEvent = dayOvertime != null || dayLeave != null || dayRest != null || daySwap != null || dayNote != null
                    if (hasAnyEvent) {
                        Spacer(modifier = Modifier.height(7.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            dayOvertime?.let { ot ->
                                EventChip(
                                    type = EventChipType.OVERTIME,
                                    label = "${formatHours(ot.durationMinutes)} اضافه",
                                    onClick = { onEditOvertime(dayStatus.date, ot) }
                                )
                            }

                            dayLeave?.let { lv ->
                                EventChip(
                                    type = EventChipType.LEAVE,
                                    label = "${formatHours(lv.durationMinutes)} مرخصی",
                                    onClick = { onEditLeave(dayStatus.date, lv) }
                                )
                            }

                            dayRest?.let { rst ->
                                EventChip(
                                    type = EventChipType.REST,
                                    label = "استراحت",
                                    onClick = { onEditRest(dayStatus.date, rst) }
                                )
                            }

                            daySwap?.let { swp ->
                                EventChip(
                                    type = EventChipType.SWAP,
                                    label = "تعویض",
                                    onClick = { onEditSwap(dayStatus.date, swp) }
                                )
                            }

                            dayNote?.let { nt ->
                                EventChip(
                                    type = EventChipType.NOTE,
                                    label = "یادداشت",
                                    onClick = { onEditNote(dayStatus.date, nt) }
                                )
                            }
                        }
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
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { filterType = key }
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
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
                        fontWeight = FontWeight.ExtraBold,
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
                    Box(modifier = Modifier.padding(2.dp).height(62.dp))
                }

                // Actual month days
                items(days) { dayStatus ->
                    val isToday = dayStatus.date == today
                    val isHiddenByFilter = filteredDays.none { it.date == dayStatus.date }

                    val cellColors = when (dayStatus.shiftType.category) {
                        ShiftCategory.DAY -> Pair(com.example.ui.theme.ShiftDayColorBg, com.example.ui.theme.ShiftDayColorText)
                        ShiftCategory.REST -> Pair(com.example.ui.theme.ShiftRestColorBg, com.example.ui.theme.ShiftRestColorText)
                        ShiftCategory.EVENING -> Pair(com.example.ui.theme.ShiftEveningColorBg, com.example.ui.theme.ShiftEveningColorText)
                        ShiftCategory.NIGHT -> Pair(com.example.ui.theme.ShiftNightColorBg, com.example.ui.theme.ShiftNightColorText)
                    }
                    val bgColor = cellColors.first
                    val textColor = cellColors.second

                    Surface(
                        modifier = Modifier
                            .padding(2.dp)
                            .height(62.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onDayClick(dayStatus) },
                        color = if (isHiddenByFilter) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                        } else {
                            bgColor.copy(alpha = if (isToday) 1.0f else 0.88f)
                        },
                        border = if (isToday) {
                            androidx.compose.foundation.BorderStroke(2.dp, com.example.ui.theme.TodayBorder)
                        } else if (dayStatus.isOfficialHoliday) {
                            androidx.compose.foundation.BorderStroke(1.dp, ShiftHolidayColor)
                        } else null,
                        shape = RoundedCornerShape(10.dp),
                        shadowElevation = if (isToday) 3.dp else 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dayStatus.date.day.toPersianDigits(),
                                    fontWeight = FontWeight.ExtraBold,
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
                                    color = Color.White.copy(alpha = 0.35f),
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
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendItem(color = com.example.ui.theme.ShiftDayColorBg, label = "روزکار")
                    LegendItem(color = com.example.ui.theme.ShiftEveningColorBg, label = "عصرکار")
                    LegendItem(color = com.example.ui.theme.ShiftNightColorBg, label = "شبکار")
                    LegendItem(color = com.example.ui.theme.ShiftRestColorBg, label = "استراحت")
                    LegendItem(color = ShiftHolidayColor, label = "تعطیل")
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
    val isGeneralShift = allPatterns.size == 1 && (allPatterns[0].groupCode == "G" || allPatterns[0].groupCode.isBlank())
    if (isGeneralShift) {
        val pattern = allPatterns.first()
        val todayStatus = ShiftCalculationEngine.getDayStatus(pattern, today)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = pattern.shiftName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "نوع شیفت شما روی «جنرال شیفت / روزکار دائم» تنظیم شده است و تمام روزهای کاری به‌صورت روزکار ثابت محاسبه می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF475569)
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
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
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
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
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

            // Compact Active Shift Card with distinct slate container background
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF1F5F9)
                ),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${patternForGroup.shiftName} (گروه ${patternForGroup.groupCode})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "الگو: ${patternForGroup.summaryText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF475569),
                                fontSize = 11.sp
                            )
                        }

                        if (isCurrentActive) {
                            Surface(
                                color = Color(0xFFDCFCE7),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0xFF86EFAC))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF166534),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "شیفت فعال شما",
                                        color = Color(0xFF166534),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onSelectActive(patternForGroup.id) },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text("انتخاب این شیفت", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            val todayColors = when (todayStatus.shiftType.category) {
                                ShiftCategory.DAY -> Pair(com.example.ui.theme.ShiftDayColorBg, com.example.ui.theme.ShiftDayColorText)
                                ShiftCategory.REST -> Pair(com.example.ui.theme.ShiftRestColorBg, com.example.ui.theme.ShiftRestColorText)
                                ShiftCategory.EVENING -> Pair(com.example.ui.theme.ShiftEveningColorBg, com.example.ui.theme.ShiftEveningColorText)
                                ShiftCategory.NIGHT -> Pair(com.example.ui.theme.ShiftNightColorBg, com.example.ui.theme.ShiftNightColorText)
                            }
                            Surface(
                                color = todayColors.first,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = todayStatus.shiftType.title,
                                    color = todayColors.second,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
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

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isToday) Color(0xFFFEF3C7) else Color.White
                        ),
                        border = BorderStroke(
                            width = if (isToday) 1.5.dp else 1.dp,
                            color = if (isToday) Color(0xFFF59E0B) else Color(0xFFE2E8F0)
                        )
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
                                // Day of week text: Bold/ExtraBold in Deep Indigo/Navy color
                                Text(
                                    text = nextDate.dayOfWeekName,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1E1B4B)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = nextDate.formatShort(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isToday) Color(0xFFD97706) else Color(0xFF64748B)
                                )
                                if (isToday) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = Color(0xFFD97706),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "امروز",
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                        )
                                    }
                                }
                            }

                            // Four Shifts Badges (A, B, C, D)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (p in allPatterns.take(4)) {
                                    val shift = ShiftCalculationEngine.calculateShiftForDate(p, nextDate)
                                    val shiftColors = when (shift.category) {
                                        ShiftCategory.DAY -> Pair(com.example.ui.theme.ShiftDayColorBg, com.example.ui.theme.ShiftDayColorText)
                                        ShiftCategory.REST -> Pair(com.example.ui.theme.ShiftRestColorBg, com.example.ui.theme.ShiftRestColorText)
                                        ShiftCategory.EVENING -> Pair(com.example.ui.theme.ShiftEveningColorBg, com.example.ui.theme.ShiftEveningColorText)
                                        ShiftCategory.NIGHT -> Pair(com.example.ui.theme.ShiftNightColorBg, com.example.ui.theme.ShiftNightColorText)
                                    }
                                    Surface(
                                        color = shiftColors.first,
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.width(52.dp).height(25.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${p.groupCode}: ${shift.title.take(3)}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = shiftColors.second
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("شیفتی برای گروه $selectedGroup تعریف نشده است.")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onAddNewPattern,
                        shape = RoundedCornerShape(10.dp)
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
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), thickness = 1.dp)
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "خلاصه کارکرد ماه",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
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

        SummaryTableRow(AppIcons.Overtime, "اضافه کاری", formatHours(monthOvertimeMinutes), formatHours(yearOvertimeMinutes), Color(0xFF059669))
        SummaryTableRow(AppIcons.Leave, "مرخصی", formatHours(monthLeaveMinutes), formatHours(yearLeaveMinutes), Color(0xFFEA580C))
        SummaryTableRow(AppIcons.RestDay, "استراحت", "${monthRestCount.toPersianDigits()} روز", "${yearRestCount.toPersianDigits()} روز", Color(0xFF0284C7))
        SummaryTableRow(AppIcons.SwapShift, "تعویض شیفت", "${monthSwapCount.toPersianDigits()} مورد", "${yearSwapCount.toPersianDigits()} مورد", Color(0xFF7C3AED))
        SummaryTableRow(AppIcons.DailyNote, "یادداشت روزانه", "${monthNotesCount.toPersianDigits()} مورد", "${yearNotesCount.toPersianDigits()} مورد", Color(0xFFD97706))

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

    val cardBg = if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.12f)
    val cardBorder = if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.18f)
    val textPrimary = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White
    val textSecondary = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.90f)
    val iconBoxBg = if (isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.18f)
    val iconBoxBorder = if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.25f)
    val iconTint = if (isDark) MaterialTheme.colorScheme.primary else Color.White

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
            shape = RoundedCornerShape(14.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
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
                        Surface(
                            onClick = onQuickShiftSwitch,
                            shape = RoundedCornerShape(50),
                            color = if (isDark) MaterialTheme.colorScheme.primaryContainer else Color.White.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .testTag("btn_shift_action")
                                .heightIn(min = 26.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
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
                                    fontWeight = FontWeight.Bold
                                )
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
                        shape = RoundedCornerShape(10.dp),
                        color = iconBoxBg,
                        border = BorderStroke(0.8.dp, iconBoxBorder),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = getShiftCategoryIcon(todayShift.category),
                                contentDescription = todayShift.title,
                                tint = iconTint,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = todayShift.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp,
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
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, cardBorder),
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
                    shape = RoundedCornerShape(8.dp),
                    color = tomorrowShift.color
                ) {
                    Text(
                        text = tomorrowShift.title,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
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
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, cardBorder),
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
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) MaterialTheme.colorScheme.primary else Color(0xFFFDE047)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = if (isDark) MaterialTheme.colorScheme.primary else Color(0xFFFDE047),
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
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 440.dp)
                    .heightIn(max = 580.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 10.dp,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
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
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "تغییر و انتخاب شیفت کاری",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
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

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (allPatterns.isNotEmpty()) {
                        Text(
                            text = "الگوهای ذخیره‌شده شما:",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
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
                                shape = RoundedCornerShape(16.dp),
                                color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(
                                    if (isActive) 2.dp else 1.dp,
                                    if (isActive) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = pattern.shiftName,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (pattern.groupCode.isNotBlank() && pattern.groupCode != "G") {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = MaterialTheme.colorScheme.secondaryContainer
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "گروه ${pattern.groupCode}",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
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
                                            shape = RoundedCornerShape(20.dp),
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "فعال",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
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

                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    // Secondary Options
                    Text(
                        text = "سایر گزینه‌ها:",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Surface(
                        onClick = {
                            onDismiss()
                            onOpenPresets()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF08A),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "بارگذاری از الگوهای آماده",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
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
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "تعریف الگوی شیفت جدید / سفارشی",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
}

