package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.haptic.rememberHapticManager
import com.example.core.shift.DayShiftStatus
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCalculationResult
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.core.shift.ShiftType
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.ui.components.*
import com.example.ui.theme.*

private enum class ShiftCalcTool(
    val title: String,
    val shortDesc: String,
    val icon: ImageVector
) {
    SINGLE_DATE("استعلام تاریخ", "شیفت هر روز دلخواه", Icons.Default.Search),
    RANGE_AND_HOURS("ساعات و اضافه‌کاری", "محاسبه موقت بدون ثبت", Icons.Default.Schedule),
    DISTANCE_FORECAST("فاصله و پیش‌بینی", "فاصله زمانی و آینده", Icons.Default.Timeline),
    ANNUAL_CUSTOM("آمار و شاخص", "آمار سالانه و سفارشی", Icons.Default.QueryStats)
}

/**
 * Progressive-disclosure Professional Shift & Salary Calculator Screen.
 * Exclusively consumes [ShiftSchedule] and [ShiftCalculationEngine].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    allPatterns: List<ShiftPattern> = emptyList(),
    activePattern: ShiftPattern? = null,
    currentMainType: MainShiftType = MainShiftType.IRREGULAR_THREE_SHIFT,
    currentGroup: ShiftGroup = ShiftGroup.A,
    overtimeList: List<OvertimeEntity> = emptyList(),
    leavesList: List<LeaveEntity> = emptyList(),
    restList: List<RestEntity> = emptyList(),
    onNavigateToShifts: () -> Unit = {},
    onSelectShiftSchedule: (MainShiftType, ShiftGroup) -> Unit = { _, _ -> }
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedTool by rememberSaveable { mutableStateOf(ShiftCalcTool.SINGLE_DATE) }
    val tabStateHolder = rememberSaveableStateHolder()

    val today = remember { JalaliDate.today() }

    val (effectiveType, effectiveGroup) = remember(activePattern, currentMainType, currentGroup) {
        if (activePattern != null) {
            ShiftCalculationEngine.detectMainShiftType(activePattern)
        } else {
            Pair(currentMainType, currentGroup)
        }
    }

    // Tool 1: Single date lookup
    var singleTargetDate by remember { mutableStateOf(today) }
    var showSingleDatePicker by remember { mutableStateOf(false) }

    // Tool 2: Range & work hours
    var rangeStartDate by remember { mutableStateOf(today) }
    var rangeEndDate by remember { mutableStateOf(today.addDays(29)) }
    var showRangeStartDatePicker by remember { mutableStateOf(false) }
    var showRangeEndDatePicker by remember { mutableStateOf(false) }
    var rangeCalculationResult by remember {
        mutableStateOf<ShiftCalculationResult?>(
            ShiftSchedule.calculateRange(today, today.addDays(29), effectiveType, effectiveGroup)
        )
    }
    var rangeError by remember { mutableStateOf<String?>(null) }
    var shiftStartHourText by remember { mutableStateOf("07:00") }
    var shiftEndHourText by remember { mutableStateOf("15:00") }
    var selectedHoursPreset by remember { mutableIntStateOf(8) }
    var showAdvancedHours by rememberSaveable { mutableStateOf(false) }
    var whatIfOvertimeHours by rememberSaveable { mutableIntStateOf(0) }
    var whatIfLeaveHours by rememberSaveable { mutableIntStateOf(0) }

    // Tool 3: Distance & Forecast
    var distanceDate1 by remember { mutableStateOf(today) }
    var distanceDate2 by remember { mutableStateOf(today.addDays(30)) }
    var showDistanceDate1Picker by remember { mutableStateOf(false) }
    var showDistanceDate2Picker by remember { mutableStateOf(false) }
    var forecastDaysCount by rememberSaveable { mutableIntStateOf(7) }

    // Tool 4: Annual & Custom metric
    var customStartDate by remember { mutableStateOf(today) }
    var customEndDate by remember { mutableStateOf(today.addDays(30)) }
    var showCustomStartDatePicker by remember { mutableStateOf(false) }
    var showCustomEndDatePicker by remember { mutableStateOf(false) }
    var selectedCustomMetric by remember { mutableStateOf(CustomMetricType.WORK_DAYS) }

    // Quick live stats
    val todayStatus = remember(today, effectiveType, effectiveGroup) {
        ShiftSchedule.getDayStatus(today, effectiveType, effectiveGroup)
    }
    val tomorrowStatus = remember(today, effectiveType, effectiveGroup) {
        ShiftSchedule.getDayStatus(today.addDays(1), effectiveType, effectiveGroup)
    }
    val nextWorkShiftInfo = remember(today, effectiveType, effectiveGroup) {
        findNextWorkShift(today, effectiveType, effectiveGroup)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBg)
    ) {
        // Unified Centered Screen Header
        AppCenteredScreenHeader(
            title = "محاسبه‌گر هوشمند",
            icon = Icons.Outlined.Calculate
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Segmented Switcher: Shift Calculator | Salary Calculator
            AppSegmentedTabs(
                tabs = listOf(
                    "محاسبات شیفت" to Icons.Default.Schedule,
                    "حقوق و دستمزد" to Icons.Default.Payments
                ),
                selectedIndex = selectedTabIndex,
                onSelect = { selectedTabIndex = it },
                testTagPrefix = "calculator_tab",
                modifier = Modifier.testTag("calculator_tabs_header")
            )

            AnimatedContent(
                targetState = selectedTabIndex,
                transitionSpec = { fadeIn(tween(170)) togetherWith fadeOut(tween(120)) },
                label = "calculator_main_tab"
            ) { activeTab ->
                tabStateHolder.SaveableStateProvider(key = "calc_tab_$activeTab") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (activeTab == 0) {
                // 1. Compact Live Today & Next Shift Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactLiveStatusTile(
                        title = "وضعیت امروز",
                        mainText = todayStatus.shiftType.title,
                        subText = if (todayStatus.isOfficialHoliday && todayStatus.holidayTitle != null) {
                            todayStatus.holidayTitle
                        } else {
                            today.formatPersian(true)
                        },
                        category = todayStatus.shiftType.category,
                        accentColor = if (todayStatus.isOfficialHoliday) colors.holiday else todayStatus.shiftType.color,
                        isHoliday = todayStatus.isOfficialHoliday,
                        modifier = Modifier.weight(1f)
                    )

                    CompactLiveStatusTile(
                        title = "شیفت کاری بعدی",
                        mainText = nextWorkShiftInfo?.shiftType?.title ?: "نامشخص",
                        subText = when (nextWorkShiftInfo?.daysAway) {
                            null -> "—"
                            0L -> "امروز (${tomorrowStatus.shiftType.title} فردا)"
                            1L -> "فردا • ${nextWorkShiftInfo.date.dayOfWeekName}"
                            else -> "${nextWorkShiftInfo.daysAway.toString().toPersianDigits()} روز دیگر"
                        },
                        category = nextWorkShiftInfo?.shiftType?.category ?: ShiftCategory.DAY,
                        accentColor = nextWorkShiftInfo?.shiftType?.color ?: colors.primaryAccent,
                        isHoliday = false,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 2. Shared Animated 2x2 Tool Selector (Clear solid active state)
                val tools = ShiftCalcTool.entries
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (rowIndex in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (colIndex in 0..1) {
                                val tool = tools[rowIndex * 2 + colIndex]
                                val isSelected = selectedTool == tool
                                AppCompactChip(
                                    text = tool.title,
                                    selected = isSelected,
                                    icon = tool.icon,
                                    solidActive = true,
                                    onClick = { selectedTool = tool },
                                    modifier = Modifier.weight(1f),
                                    testTag = "calc_tool_${tool.name.lowercase()}"
                                )
                            }
                        }
                    }
                }

                // 3. Active Tool Input + Result Area (Animated Disclosure)
                AnimatedContent(
                    targetState = selectedTool,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "active_calc_tool"
                ) { activeTool ->
                    when (activeTool) {
                        ShiftCalcTool.SINGLE_DATE -> {
                            SingleDateLookupSection(
                                targetDate = singleTargetDate,
                                tomorrowStatus = tomorrowStatus,
                                effectiveType = effectiveType,
                                effectiveGroup = effectiveGroup,
                                onPickDate = { showSingleDatePicker = true },
                                onQuickOffset = { offset ->
                                    haptic.performSelectionFeedback()
                                    singleTargetDate = today.addDays(offset.toLong())
                                }
                            )
                        }

                        ShiftCalcTool.RANGE_AND_HOURS -> {
                            RangeAndHoursSection(
                                today = today,
                                effectiveType = effectiveType,
                                effectiveGroup = effectiveGroup,
                                rangeStartDate = rangeStartDate,
                                rangeEndDate = rangeEndDate,
                                rangeResult = rangeCalculationResult,
                                rangeError = rangeError,
                                shiftStartHourText = shiftStartHourText,
                                shiftEndHourText = shiftEndHourText,
                                selectedHoursPreset = selectedHoursPreset,
                                whatIfOvertimeHours = whatIfOvertimeHours,
                                whatIfLeaveHours = whatIfLeaveHours,
                                showAdvancedHours = showAdvancedHours,
                                onToggleAdvancedHours = { showAdvancedHours = !showAdvancedHours },
                                onPickStartDate = { showRangeStartDatePicker = true },
                                onPickEndDate = { showRangeEndDatePicker = true },
                                onOvertimeHoursChange = { whatIfOvertimeHours = it.coerceIn(0, 300) },
                                onLeaveHoursChange = { whatIfLeaveHours = it.coerceIn(0, 300) },
                                onApplyPresetRange = { label, days ->
                                    haptic.performSelectionFeedback()
                                    if (label == "سال ۱۴۰۵") {
                                        rangeStartDate = JalaliDate(1405, 1, 1)
                                        rangeEndDate = JalaliDate(1405, 12, 29)
                                    } else {
                                        rangeStartDate = today
                                        rangeEndDate = today.addDays((days - 1).toLong())
                                    }
                                    rangeError = null
                                    rangeCalculationResult = ShiftSchedule.calculateRange(
                                        rangeStartDate, rangeEndDate, effectiveType, effectiveGroup
                                    )
                                },
                                onCalculateRange = {
                                    if (rangeEndDate < rangeStartDate) {
                                        rangeError = "تاریخ شروع نمی‌تواند بعد از تاریخ پایان باشد."
                                        rangeCalculationResult = null
                                    } else {
                                        rangeError = null
                                        rangeCalculationResult = ShiftSchedule.calculateRange(
                                            rangeStartDate, rangeEndDate, effectiveType, effectiveGroup
                                        )
                                    }
                                },
                                onHoursPresetSelect = { hours, startT, endT ->
                                    selectedHoursPreset = hours
                                    shiftStartHourText = startT
                                    shiftEndHourText = endT
                                },
                                onStartHourChange = {
                                    shiftStartHourText = it
                                    selectedHoursPreset = 0
                                },
                                onEndHourChange = {
                                    shiftEndHourText = it
                                    selectedHoursPreset = 0
                                }
                            )
                        }

                        ShiftCalcTool.DISTANCE_FORECAST -> {
                            DistanceAndForecastSection(
                                today = today,
                                effectiveType = effectiveType,
                                effectiveGroup = effectiveGroup,
                                distanceDate1 = distanceDate1,
                                distanceDate2 = distanceDate2,
                                forecastDaysCount = forecastDaysCount,
                                onPickDate1 = { showDistanceDate1Picker = true },
                                onPickDate2 = { showDistanceDate2Picker = true },
                                onSelectForecastDays = { forecastDaysCount = it }
                            )
                        }

                        ShiftCalcTool.ANNUAL_CUSTOM -> {
                            AnnualAndCustomSection(
                                effectiveType = effectiveType,
                                effectiveGroup = effectiveGroup,
                                customStartDate = customStartDate,
                                customEndDate = customEndDate,
                                selectedMetric = selectedCustomMetric,
                                nextWorkShiftInfo = nextWorkShiftInfo,
                                onPickStart = { showCustomStartDatePicker = true },
                                onPickEnd = { showCustomEndDatePicker = true },
                                onSelectMetric = { selectedCustomMetric = it }
                            )
                        }
                    }
                }
            } else {
                SalaryCalculatorCardView(
                    currentMainType = effectiveType,
                    currentGroup = effectiveGroup,
                    overtimeList = overtimeList,
                    leavesList = leavesList,
                    restList = restList
                )
            }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Date Pickers
    if (showSingleDatePicker) {
        PersianDatePickerDialog(
            initialDate = singleTargetDate,
            onDateSelected = { singleTargetDate = it; showSingleDatePicker = false },
            onDismiss = { showSingleDatePicker = false }
        )
    }
    if (showRangeStartDatePicker) {
        PersianDatePickerDialog(
            initialDate = rangeStartDate,
            onDateSelected = { rangeStartDate = it; showRangeStartDatePicker = false },
            onDismiss = { showRangeStartDatePicker = false }
        )
    }
    if (showRangeEndDatePicker) {
        PersianDatePickerDialog(
            initialDate = rangeEndDate,
            onDateSelected = { rangeEndDate = it; showRangeEndDatePicker = false },
            onDismiss = { showRangeEndDatePicker = false }
        )
    }
    if (showDistanceDate1Picker) {
        PersianDatePickerDialog(
            initialDate = distanceDate1,
            onDateSelected = { distanceDate1 = it; showDistanceDate1Picker = false },
            onDismiss = { showDistanceDate1Picker = false }
        )
    }
    if (showDistanceDate2Picker) {
        PersianDatePickerDialog(
            initialDate = distanceDate2,
            onDateSelected = { distanceDate2 = it; showDistanceDate2Picker = false },
            onDismiss = { showDistanceDate2Picker = false }
        )
    }
    if (showCustomStartDatePicker) {
        PersianDatePickerDialog(
            initialDate = customStartDate,
            onDateSelected = { customStartDate = it; showCustomStartDatePicker = false },
            onDismiss = { showCustomStartDatePicker = false }
        )
    }
    if (showCustomEndDatePicker) {
        PersianDatePickerDialog(
            initialDate = customEndDate,
            onDateSelected = { customEndDate = it; showCustomEndDatePicker = false },
            onDismiss = { showCustomEndDatePicker = false }
        )
    }
}

@Composable
private fun SingleDateLookupSection(
    targetDate: JalaliDate,
    tomorrowStatus: DayShiftStatus,
    effectiveType: MainShiftType,
    effectiveGroup: ShiftGroup,
    onPickDate: () -> Unit,
    onQuickOffset: (Int) -> Unit
) {
    val colors = AppTheme.colors
    val dateShiftStatus = remember(targetDate, effectiveType, effectiveGroup) {
        ShiftSchedule.getDayStatus(targetDate, effectiveType, effectiveGroup)
    }
    val today = remember { JalaliDate.today() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppCard {
            AppSectionHeader(
                title = "استعلام وضعیت یک تاریخ",
                icon = Icons.Default.Event,
                accentColor = colors.primaryAccent
            )
            Spacer(modifier = Modifier.height(10.dp))

            AppSelectorField(
                label = "تاریخ شمسی انتخاب‌شده",
                value = targetDate.formatPersian(true),
                icon = Icons.Default.CalendarMonth,
                onClick = onPickDate
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("امروز" to 0, "فردا" to 1, "۷ روز بعد" to 7, "۳۰ روز بعد" to 30).forEach { (label, offset) ->
                    AppCompactChip(
                        text = label,
                        selected = targetDate == today.addDays(offset.toLong()),
                        onClick = { onQuickOffset(offset) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Result Hero Card
        AppTonalCard(accentColor = dateShiftStatus.shiftType.color) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = targetDate.formatPersian(true),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val groupPrefix = if (effectiveType == MainShiftType.IRREGULAR_THREE_SHIFT) {
                        "گروه ${effectiveGroup.code} — "
                    } else ""
                    Text(
                        text = "$groupPrefix${dateShiftStatus.shiftType.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = dateShiftStatus.shiftType.color
                    )
                    if (dateShiftStatus.isOfficialHoliday && dateShiftStatus.holidayTitle != null) {
                        Spacer(modifier = Modifier.height(5.dp))
                        AppBadge(
                            text = dateShiftStatus.holidayTitle ?: "تعطیل رسمی",
                            color = colors.holiday,
                            icon = Icons.Default.Star
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    color = dateShiftStatus.shiftType.color,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    val fg = readableOnColor(dateShiftStatus.shiftType.color)
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        ShiftCategoryIcon(
                            category = dateShiftStatus.shiftType.category,
                            tint = fg,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = dateShiftStatus.shiftType.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = fg
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = dateShiftStatus.shiftType.color.copy(alpha = 0.18f), thickness = 0.75.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "برنامه فردا (مرجع سریع):",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
                AppBadge(
                    text = tomorrowStatus.shiftType.title,
                    color = tomorrowStatus.shiftType.color
                )
            }
        }
    }
}

@Composable
private fun RangeAndHoursSection(
    today: JalaliDate,
    effectiveType: MainShiftType,
    effectiveGroup: ShiftGroup,
    rangeStartDate: JalaliDate,
    rangeEndDate: JalaliDate,
    rangeResult: ShiftCalculationResult?,
    rangeError: String?,
    shiftStartHourText: String,
    shiftEndHourText: String,
    selectedHoursPreset: Int,
    whatIfOvertimeHours: Int,
    whatIfLeaveHours: Int,
    showAdvancedHours: Boolean,
    onToggleAdvancedHours: () -> Unit,
    onPickStartDate: () -> Unit,
    onPickEndDate: () -> Unit,
    onOvertimeHoursChange: (Int) -> Unit,
    onLeaveHoursChange: (Int) -> Unit,
    onApplyPresetRange: (String, Int) -> Unit,
    onCalculateRange: () -> Unit,
    onHoursPresetSelect: (Int, String, String) -> Unit,
    onStartHourChange: (String) -> Unit,
    onEndHourChange: (String) -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Step 1: Range Input Card
        AppCard {
            AppSectionHeader(
                title = "محاسبه بازه زمانی",
                icon = Icons.Default.DateRange,
                accentColor = colors.primaryAccent
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                listOf(
                    "۷ روزه" to 7,
                    "۱ ماهه" to 30,
                    "۳ ماهه" to 90,
                    "۶ ماهه" to 180,
                    "سال ۱۴۰۵" to 365
                ).forEach { (label, days) ->
                    val isPresetSelected = if (label == "سال ۱۴۰۵") {
                        rangeStartDate == JalaliDate(1405, 1, 1) && rangeEndDate == JalaliDate(1405, 12, 29)
                    } else {
                        rangeStartDate == today && rangeEndDate == today.addDays((days - 1).toLong())
                    }
                    AppCompactChip(
                        text = label,
                        selected = isPresetSelected,
                        onClick = { onApplyPresetRange(label, days) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppSelectorField(
                    label = "از تاریخ",
                    value = rangeStartDate.toString().toPersianDigits(),
                    icon = Icons.Default.CalendarMonth,
                    onClick = onPickStartDate,
                    modifier = Modifier.weight(1f)
                )
                AppSelectorField(
                    label = "تا تاریخ",
                    value = rangeEndDate.toString().toPersianDigits(),
                    icon = Icons.Default.CalendarMonth,
                    onClick = onPickEndDate,
                    modifier = Modifier.weight(1f)
                )
            }

            if (rangeError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = rangeError,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.danger
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            AppPrimaryButton(
                text = "محاسبه کارکرد و شیفت‌ها",
                icon = Icons.Default.Calculate,
                onClick = onCalculateRange,
                modifier = Modifier.fillMaxWidth(),
                testTag = "calculate_range_btn"
            )
        }

        // Step 2: Dedicated Result Card (Flattened)
        AnimatedVisibility(
            visible = rangeResult != null,
            enter = fadeIn(tween(200)) + expandVertically(),
            exit = fadeOut(tween(150)) + shrinkVertically()
        ) {
            rangeResult?.let { res ->
                val hoursPerShift = remember(shiftStartHourText, shiftEndHourText, selectedHoursPreset) {
                    calculateShiftDurationHours(shiftStartHourText, shiftEndHourText, selectedHoursPreset)
                }
                val totalHours = res.totalWorkDays * hoursPerShift
                val avgDaily = if (res.totalCalculatedDays > 0) totalHours.toDouble() / res.totalCalculatedDays else 0.0

                AppCard {
                    AppSectionHeader(
                        title = "نتایج تفکیکی بازه",
                        subtitle = "${rangeStartDate.toString().toPersianDigits()} تا ${rangeEndDate.toString().toPersianDigits()}",
                        icon = Icons.Default.Analytics,
                        accentColor = colors.success
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppKpiTile(
                            title = "کل بازه",
                            value = "${res.totalCalculatedDays.toString().toPersianDigits()} روز",
                            icon = Icons.Default.CalendarToday,
                            accentColor = colors.primaryAccent,
                            modifier = Modifier.weight(1f)
                        )
                        AppKpiTile(
                            title = "روز کاری",
                            value = "${res.totalWorkDays.toString().toPersianDigits()} روز",
                            icon = Icons.Default.WorkHistory,
                            accentColor = colors.success,
                            modifier = Modifier.weight(1f)
                        )
                        AppKpiTile(
                            title = "استراحت",
                            value = "${res.restCount.toString().toPersianDigits()} روز",
                            icon = Icons.Default.LocalCafe,
                            accentColor = colors.info,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShiftCountBadge("روزکار", res.dayShiftCount, ShiftCategory.DAY, colors.chartDay, Modifier.weight(1f))
                        ShiftCountBadge("عصرکار", res.eveningShiftCount, ShiftCategory.EVENING, colors.chartEvening, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShiftCountBadge("شبکار", res.nightShiftCount, ShiftCategory.NIGHT, colors.chartNight, Modifier.weight(1f))
                        ShiftCountBadge("استراحت", res.restCount, ShiftCategory.REST, colors.chartRest, Modifier.weight(1f))
                    }

                    if (res.workingHolidaysCount > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = colors.holidayBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.85.dp, colors.holidayBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "هم‌پوشانی با تعطیلات رسمی",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.holiday
                                )
                                Text(
                                    text = "${res.workingHolidaysCount.toString().toPersianDigits()} روز",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.holiday
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Inline Work Hours Strip (No double AppTonalCard border inside AppCard)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.07f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "مجموع ساعات کارکرد بازه",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "${res.totalWorkDays.toString().toPersianDigits()} روز × ${hoursPerShift.toString().toPersianDigits()} ساعت (${"%.1f".format(avgDaily).toPersianDigits()} ساعت/روز)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )
                            }
                            Text(
                                text = "${totalHours.toString().toPersianDigits()} ساعت",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.primaryAccent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Stateless What-If Overtime & Leave Adjustment Tool
                    val netHours = (totalHours + whatIfOvertimeHours - whatIfLeaveHours).coerceAtLeast(0)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.cardSubtleBg,
                        border = BorderStroke(0.85.dp, colors.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculator_what_if_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "محاسبه سریع اضافه‌کاری و کسر مرخصی",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "موقت • بدون ثبت",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CompactHourStepper(
                                    label = "اضافه‌کاری فرضی",
                                    value = whatIfOvertimeHours,
                                    accentColor = colors.success,
                                    onDecrement = {
                                        haptic.performSelectionFeedback()
                                        onOvertimeHoursChange(whatIfOvertimeHours - 1)
                                    },
                                    onIncrement = {
                                        haptic.performSelectionFeedback()
                                        onOvertimeHoursChange(whatIfOvertimeHours + 1)
                                    },
                                    minusTag = "calculator_overtime_minus",
                                    plusTag = "calculator_overtime_plus",
                                    modifier = Modifier.weight(1f)
                                )
                                CompactHourStepper(
                                    label = "کسر مرخصی فرضی",
                                    value = whatIfLeaveHours,
                                    accentColor = colors.warning,
                                    onDecrement = {
                                        haptic.performSelectionFeedback()
                                        onLeaveHoursChange(whatIfLeaveHours - 1)
                                    },
                                    onIncrement = {
                                        haptic.performSelectionFeedback()
                                        onLeaveHoursChange(whatIfLeaveHours + 1)
                                    },
                                    minusTag = "calculator_leave_minus",
                                    plusTag = "calculator_leave_plus",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(color = colors.divider, thickness = 0.65.dp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "خالص کارکرد (موظف + اضافه‌کاری − مرخصی)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${netHours.toPersianDigits()} ساعت",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.success,
                                    modifier = Modifier.testTag("calculator_net_hours_value")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Borderless collapsible toggle row inside the card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                haptic.performSelectionFeedback()
                                onToggleAdvancedHours()
                            }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(17.dp))
                            Text(
                                text = "تنظیمات پیشرفته ساعت شیفت",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            )
                        }
                        Icon(
                            imageVector = if (showAdvancedHours) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedHours) {
                        Column(modifier = Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "۸ ساعته" to (8 to ("07:00" to "15:00")),
                                    "۱۲ روز" to (12 to ("07:00" to "19:00")),
                                    "۱۲ شب" to (12 to ("19:00" to "07:00")),
                                    "۲۴ ساعته" to (24 to ("07:00" to "07:00"))
                                ).forEach { (label, data) ->
                                    val (hours, times) = data
                                    val isSelected = selectedHoursPreset == hours && shiftStartHourText == times.first && shiftEndHourText == times.second
                                    AppCompactChip(
                                        text = label,
                                        selected = isSelected,
                                        onClick = { onHoursPresetSelect(hours, times.first, times.second) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = shiftStartHourText,
                                    onValueChange = onStartHourChange,
                                    label = { Text("ساعت شروع") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = shiftEndHourText,
                                    onValueChange = onEndHourChange,
                                    label = { Text("ساعت پایان") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DistanceAndForecastSection(
    today: JalaliDate,
    effectiveType: MainShiftType,
    effectiveGroup: ShiftGroup,
    distanceDate1: JalaliDate,
    distanceDate2: JalaliDate,
    forecastDaysCount: Int,
    onPickDate1: () -> Unit,
    onPickDate2: () -> Unit,
    onSelectForecastDays: (Int) -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()

    val totalDistanceDays = remember(distanceDate1, distanceDate2) {
        val d = distanceDate1.daysUntil(distanceDate2)
        if (d < 0) -d else d
    }
    val weeks = totalDistanceDays / 7
    val remDays = totalDistanceDays % 7
    val distanceShiftResult = remember(distanceDate1, distanceDate2, effectiveType, effectiveGroup) {
        val start = if (distanceDate1 <= distanceDate2) distanceDate1 else distanceDate2
        val end = if (distanceDate1 <= distanceDate2) distanceDate2 else distanceDate1
        ShiftSchedule.calculateRange(start, end, effectiveType, effectiveGroup)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Distance Calculator Card
        AppCard {
            AppSectionHeader(
                title = "فاصله دقیق بین دو تاریخ",
                icon = Icons.Default.Straighten,
                accentColor = colors.info
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppSelectorField(
                    label = "تاریخ مبدأ",
                    value = distanceDate1.toString().toPersianDigits(),
                    icon = Icons.Default.CalendarMonth,
                    onClick = onPickDate1,
                    accentColor = colors.info,
                    modifier = Modifier.weight(1f)
                )
                AppSelectorField(
                    label = "تاریخ مقصد",
                    value = distanceDate2.toString().toPersianDigits(),
                    icon = Icons.Default.CalendarMonth,
                    onClick = onPickDate2,
                    accentColor = colors.info,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.info.copy(alpha = if (colors.isDark) 0.14f else 0.07f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("فاصله کل", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                        Text(
                            text = "${totalDistanceDays.toString().toPersianDigits()} روز (${weeks.toString().toPersianDigits()} هفته و ${remDays.toString().toPersianDigits()} روز)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.info
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("نوبت کاری در این فاصله", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        Text(
                            text = "${distanceShiftResult.totalWorkDays.toString().toPersianDigits()} کاری / ${distanceShiftResult.restCount.toString().toPersianDigits()} استراحت",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.success
                        )
                    }
                }
            }
        }

        // Forecast Card (Clean divider-separated rows inside a single hairline list)
        AppCard {
            AppSectionHeader(
                title = "پیش‌بینی برنامه پیش‌رو",
                icon = Icons.Default.Timeline,
                accentColor = colors.primaryAccent
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "۷ روز" to 7,
                    "۱۴ روز" to 14,
                    "۳۰ روز" to 30,
                    "۳ ماه" to 90
                ).forEach { (label, count) ->
                    AppCompactChip(
                        text = label,
                        selected = forecastDaysCount == count,
                        onClick = { onSelectForecastDays(count) },
                        modifier = Modifier.weight(1f)
                    )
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
                    for (i in 0 until forecastDaysCount) {
                        val date = today.addDays(i.toLong())
                        val dayStatus = ShiftSchedule.getDayStatus(date, effectiveType, effectiveGroup)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = date.dayOfWeekName,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                    modifier = Modifier.width(66.dp)
                                )
                                Text(
                                    text = "${date.day.toString().toPersianDigits()} ${date.monthName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (dayStatus.isOfficialHoliday && dayStatus.holidayTitle != null) {
                                    AppBadge(text = "تعطیل", color = colors.holiday)
                                }
                                Surface(
                                    color = dayStatus.shiftType.color,
                                    shape = RoundedCornerShape(7.dp)
                                ) {
                                    val fg = readableOnColor(dayStatus.shiftType.color)
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ShiftCategoryIcon(
                                            category = dayStatus.shiftType.category,
                                            tint = fg,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = dayStatus.shiftType.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = fg,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                        if (i < forecastDaysCount - 1) {
                            HorizontalDivider(
                                color = colors.divider,
                                thickness = 0.65.dp,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnualAndCustomSection(
    effectiveType: MainShiftType,
    effectiveGroup: ShiftGroup,
    customStartDate: JalaliDate,
    customEndDate: JalaliDate,
    selectedMetric: CustomMetricType,
    nextWorkShiftInfo: NextShiftInfo?,
    onPickStart: () -> Unit,
    onPickEnd: () -> Unit,
    onSelectMetric: (CustomMetricType) -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()

    val year1405Result = remember(effectiveType, effectiveGroup) {
        ShiftSchedule.calculateRange(
            JalaliDate(1405, 1, 1),
            JalaliDate(1405, 12, 29),
            effectiveType,
            effectiveGroup
        )
    }

    val customRangeResult = remember(customStartDate, customEndDate, effectiveType, effectiveGroup) {
        val start = if (customStartDate <= customEndDate) customStartDate else customEndDate
        val end = if (customStartDate <= customEndDate) customEndDate else customStartDate
        ShiftSchedule.calculateRange(start, end, effectiveType, effectiveGroup)
    }

    val customResultValue = when (selectedMetric) {
        CustomMetricType.WORK_DAYS -> "${customRangeResult.totalWorkDays.toString().toPersianDigits()} روز کاری"
        CustomMetricType.REST_DAYS -> "${customRangeResult.restCount.toString().toPersianDigits()} روز استراحت"
        CustomMetricType.DAY_SHIFTS -> "${customRangeResult.dayShiftCount.toString().toPersianDigits()} شیفت روزکار"
        CustomMetricType.EVENING_SHIFTS -> "${customRangeResult.eveningShiftCount.toString().toPersianDigits()} شیفت عصرکار"
        CustomMetricType.NIGHT_SHIFTS -> "${customRangeResult.nightShiftCount.toString().toPersianDigits()} شیفت شبکار"
        CustomMetricType.TOTAL_HOURS -> "${(customRangeResult.totalWorkDays * 8).toString().toPersianDigits()} ساعت (مبنای ۸ ساعت)"
        CustomMetricType.NEXT_SHIFT -> nextWorkShiftInfo?.let { "${it.shiftType.title} (${it.date.formatPersian()})" } ?: "—"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Annual 1405 Summary
        AppCard {
            AppSectionHeader(
                title = "آمار سال ۱۴۰۵ (۳۶۵ روز)",
                icon = Icons.Default.QueryStats,
                accentColor = colors.primaryAccent
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ShiftStatRowBox("روزکار", year1405Result.dayShiftCount, colors.chartDay, Modifier.weight(1f))
                ShiftStatRowBox("عصرکار", year1405Result.eveningShiftCount, colors.chartEvening, Modifier.weight(1f))
                ShiftStatRowBox("شبکار", year1405Result.nightShiftCount, colors.chartNight, Modifier.weight(1f))
                ShiftStatRowBox("استراحت", year1405Result.restCount, colors.chartRest, Modifier.weight(1f))
            }
        }

        // Custom Metric Calculator
        AppCard {
            AppSectionHeader(
                title = "محاسبه شاخص سفارشی",
                icon = Icons.Default.Tune,
                accentColor = colors.violet
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppSelectorField(
                    label = "از تاریخ",
                    value = customStartDate.toString().toPersianDigits(),
                    icon = Icons.Default.CalendarMonth,
                    onClick = onPickStart,
                    accentColor = colors.violet,
                    modifier = Modifier.weight(1f)
                )
                AppSelectorField(
                    label = "تا تاریخ",
                    value = customEndDate.toString().toPersianDigits(),
                    icon = Icons.Default.CalendarMonth,
                    onClick = onPickEnd,
                    accentColor = colors.violet,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "نوع شاخص",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))

            val metrics = listOf(
                CustomMetricType.WORK_DAYS to "روزهای کاری",
                CustomMetricType.REST_DAYS to "استراحت",
                CustomMetricType.DAY_SHIFTS to "روزکار",
                CustomMetricType.EVENING_SHIFTS to "عصرکار",
                CustomMetricType.NIGHT_SHIFTS to "شبکار",
                CustomMetricType.TOTAL_HOURS to "مجموع ساعات",
                CustomMetricType.NEXT_SHIFT to "شیفت بعدی"
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                metrics.take(4).forEach { (m, label) ->
                    AppCompactChip(
                        text = label,
                        selected = selectedMetric == m,
                        accentColor = colors.violet,
                        onClick = { onSelectMetric(m) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                metrics.drop(4).forEach { (m, label) ->
                    AppCompactChip(
                        text = label,
                        selected = selectedMetric == m,
                        accentColor = colors.violet,
                        onClick = { onSelectMetric(m) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.violet.copy(alpha = if (colors.isDark) 0.14f else 0.07f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "نتیجه شاخص انتخابی",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Text(
                        text = customResultValue,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.violet
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactLiveStatusTile(
    title: String,
    mainText: String,
    subText: String?,
    category: ShiftCategory,
    accentColor: Color,
    isHoliday: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.cardBg,
        border = BorderStroke(0.85.dp, accentColor.copy(alpha = 0.30f)),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    fontWeight = FontWeight.Medium
                )
                ShiftCategoryIcon(
                    category = category,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = mainText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subText ?: "—",
                style = MaterialTheme.typography.labelSmall,
                color = if (isHoliday) colors.holiday else colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =============================================================================
// Helper Data Structures & Logic
// =============================================================================

private enum class CustomMetricType {
    WORK_DAYS,
    REST_DAYS,
    DAY_SHIFTS,
    EVENING_SHIFTS,
    NIGHT_SHIFTS,
    TOTAL_HOURS,
    NEXT_SHIFT
}

private data class NextShiftInfo(
    val date: JalaliDate,
    val shiftType: ShiftType,
    val daysAway: Long
)

private fun findNextWorkShift(
    startDate: JalaliDate,
    mainShiftType: MainShiftType,
    group: ShiftGroup
): NextShiftInfo? {
    val todayStatus = ShiftSchedule.getDayStatus(startDate, mainShiftType, group)
    if (todayStatus.isWorkDay) {
        return NextShiftInfo(date = startDate, shiftType = todayStatus.shiftType, daysAway = 0)
    }
    for (i in 1..60) {
        val nextDate = startDate.addDays(i.toLong())
        val status = ShiftSchedule.getDayStatus(nextDate, mainShiftType, group)
        if (status.isWorkDay) {
            return NextShiftInfo(date = nextDate, shiftType = status.shiftType, daysAway = i.toLong())
        }
    }
    return null
}

private fun calculateShiftDurationHours(
    start: String,
    end: String,
    fallbackHours: Int
): Int {
    if (fallbackHours > 0) return fallbackHours
    return try {
        val startParts = start.trim().split(":")
        val endParts = end.trim().split(":")
        val startHour = startParts[0].toInt()
        val startMin = if (startParts.size > 1) startParts[1].toInt() else 0
        val endHour = endParts[0].toInt()
        val endMin = if (endParts.size > 1) endParts[1].toInt() else 0

        val startTotalMinutes = startHour * 60 + startMin
        val endTotalMinutes = endHour * 60 + endMin

        val diffMinutes = if (endTotalMinutes >= startTotalMinutes) {
            endTotalMinutes - startTotalMinutes
        } else {
            (24 * 60 - startTotalMinutes) + endTotalMinutes
        }
        (diffMinutes / 60).coerceAtLeast(1)
    } catch (_: Exception) {
        8
    }
}

private fun getShiftTypeDisplayName(type: MainShiftType, group: ShiftGroup): String {
    return when (type) {
        MainShiftType.IRREGULAR_THREE_SHIFT -> "نوبت‌کاری سه نوبتی نامنظم — گروه ${group.code}"
        MainShiftType.GENERAL_PERMANENT_DAY -> "روزکار دائم (جنرال شیفت)"
        MainShiftType.SHIFT_2_2_2_2 -> "نوبت‌کاری ۲-۲-۲-۲"
        MainShiftType.SHIFT_12_24_48 -> "نوبت‌کاری ۱۲-۲۴-۴۸"
    }
}

@Composable
private fun ShiftCountBadge(
    title: String,
    count: Int,
    category: ShiftCategory,
    color: Color,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        color = color.copy(alpha = if (colors.isDark) 0.12f else 0.07f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.85.dp, color.copy(alpha = 0.20f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ShiftCategoryIcon(
                    category = category,
                    modifier = Modifier.size(15.dp),
                    tint = color
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary
                )
            }
            Text(
                "${count.toString().toPersianDigits()} روز",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun ShiftStatRowBox(
    title: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        color = color.copy(alpha = if (colors.isDark) 0.12f else 0.07f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.85.dp, color.copy(alpha = 0.20f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = count.toString().toPersianDigits(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun CompactHourStepper(
    label: String,
    value: Int,
    accentColor: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    minusTag: String,
    plusTag: String,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.cardBg,
        border = BorderStroke(0.85.dp, accentColor.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onDecrement,
                    enabled = value > 0,
                    modifier = Modifier.testTag(minusTag)
                ) {
                    Icon(
                        imageVector = Icons.Default.RemoveCircleOutline,
                        contentDescription = "کاهش $label",
                        tint = if (value > 0) accentColor else colors.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "${value.toPersianDigits()} س",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1
                )
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.testTag(plusTag)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircleOutline,
                        contentDescription = "افزایش $label",
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

