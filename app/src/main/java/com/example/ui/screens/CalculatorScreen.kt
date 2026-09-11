package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QueryBuilder
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.isAppInDarkTheme
import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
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
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.ui.components.PersianDatePickerDialog
import com.example.ui.components.SalaryCalculatorCardView
import com.example.ui.components.ShiftCategoryIcon
import com.example.ui.components.ShiftTypeBadge
import com.example.ui.theme.ShiftDayColor
import com.example.ui.theme.ShiftEveningColor
import com.example.ui.theme.ShiftHolidayColor
import com.example.ui.theme.ShiftNightColor
import com.example.ui.theme.ShiftRestColor

/**
 * Advanced Professional Shift Calculator Screen.
 *
 * Exclusively consumes [ShiftSchedule] and [ShiftCalculationEngine] as the
 * Single Source of Truth for all calculations.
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
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    val today = remember { JalaliDate.today() }

    // Resolve active shift configuration (from pattern or direct preferences)
    val (effectiveType, effectiveGroup) = remember(activePattern, currentMainType, currentGroup) {
        if (activePattern != null) {
            ShiftCalculationEngine.detectMainShiftType(activePattern)
        } else {
            Pair(currentMainType, currentGroup)
        }
    }

    // --- State for Section 2: شیفت یک تاریخ ---
    var singleTargetDate by remember { mutableStateOf(today) }
    var showSingleDatePicker by remember { mutableStateOf(false) }

    // --- State for Section 3: محاسبه بازه زمانی ---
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

    // --- State for Section 4: محاسبه ساعات کاری ---
    var shiftStartHourText by remember { mutableStateOf("07:00") }
    var shiftEndHourText by remember { mutableStateOf("15:00") }
    var selectedHoursPreset by remember { mutableIntStateOf(8) }

    // --- State for Section 7: فاصله بین دو تاریخ ---
    var distanceDate1 by remember { mutableStateOf(today) }
    var distanceDate2 by remember { mutableStateOf(today.addDays(30)) }
    var showDistanceDate1Picker by remember { mutableStateOf(false) }
    var showDistanceDate2Picker by remember { mutableStateOf(false) }

    // --- State for Section 8: پیش‌بینی برنامه آینده ---
    var forecastDaysCount by remember { mutableIntStateOf(7) }

    // --- State for Section 9: محاسبه سفارشی ---
    var customStartDate by remember { mutableStateOf(today) }
    var customEndDate by remember { mutableStateOf(today.addDays(30)) }
    var showCustomStartDatePicker by remember { mutableStateOf(false) }
    var showCustomEndDatePicker by remember { mutableStateOf(false) }
    var selectedCustomMetric by remember { mutableStateOf(CustomMetricType.WORK_DAYS) }

    // Recalculate quick status when type or group changes
    val todayStatus = remember(today, effectiveType, effectiveGroup) {
        ShiftSchedule.getDayStatus(today, effectiveType, effectiveGroup)
    }
    val tomorrowStatus = remember(today, effectiveType, effectiveGroup) {
        ShiftSchedule.getDayStatus(today.addDays(1), effectiveType, effectiveGroup)
    }

    // Find next working shift (skipping consecutive rest days)
    val nextWorkShiftInfo = remember(today, effectiveType, effectiveGroup) {
        findNextWorkShift(today, effectiveType, effectiveGroup)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // =========================================================================
        // Full-width Header covering status bar (Matching ShiftsScreen style)
        // =========================================================================
        val isDark = isAppInDarkTheme()
        Surface(
            color = if (isDark) Color(0xFF142921) else MaterialTheme.colorScheme.primary,
            border = if (isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)) else null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "محاسبه‌گر هوشمند شیفت",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = getShiftTypeDisplayName(effectiveType, effectiveGroup),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.88f)
                    )
                }

                OutlinedButton(
                    onClick = onNavigateToShifts,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (isDark) MaterialTheme.colorScheme.outlineVariant else Color.White.copy(alpha = 0.8f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = if (isDark) MaterialTheme.colorScheme.primary else Color.White),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = if (isDark) MaterialTheme.colorScheme.primary else Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "تغییر شیفت",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {

            // =========================================================================
            // Tab Bar: [ محاسبات شیفت ]   [ حقوق و دستمزد ]
            // =========================================================================
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calculator_tabs_header")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabSelectedColor = Color(0xFF10B981) // Light bright green (Emerald)

                    // تب 1: محاسبات شیفت
                    Surface(
                        shape = CircleShape,
                        color = if (selectedTabIndex == 0) tabSelectedColor else Color.Transparent,
                        shadowElevation = if (selectedTabIndex == 0) 3.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { selectedTabIndex = 0 }
                            .testTag("tab_shift_calc")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = if (selectedTabIndex == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "محاسبات شیفت",
                                fontSize = 13.5.sp,
                                fontWeight = if (selectedTabIndex == 0) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (selectedTabIndex == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // تب 2: حقوق و دستمزد
                    Surface(
                        shape = CircleShape,
                        color = if (selectedTabIndex == 1) tabSelectedColor else Color.Transparent,
                        shadowElevation = if (selectedTabIndex == 1) 3.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { selectedTabIndex = 1 }
                            .testTag("tab_salary_calc")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                tint = if (selectedTabIndex == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "حقوق و دستمزد",
                                fontSize = 13.5.sp,
                                fontWeight = if (selectedTabIndex == 1) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (selectedTabIndex == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTabIndex == 0) {
            // =========================================================================
            // بخش اول — محاسبه سریع (4 کارت بالا)
            // =========================================================================
        Text(
            text = "⚡ محاسبه سریع",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // شیفت امروز
            QuickStatCard(
                title = "شیفت امروز",
                badgeText = todayStatus.shiftType.title,
                subText = today.formatPersian(true),
                category = todayStatus.shiftType.category,
                color = todayStatus.shiftType.color,
                modifier = Modifier.weight(1f)
            )

            // شیفت فردا
            QuickStatCard(
                title = "شیفت فردا",
                badgeText = tomorrowStatus.shiftType.title,
                subText = today.addDays(1).dayOfWeekName,
                category = tomorrowStatus.shiftType.category,
                color = tomorrowStatus.shiftType.color,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // شیفت بعدی
            QuickStatCard(
                title = "شیفت کاری بعدی",
                badgeText = nextWorkShiftInfo?.shiftType?.title ?: "نامشخص",
                subText = if (nextWorkShiftInfo != null) {
                    if (nextWorkShiftInfo.daysAway == 0L) "امروز"
                    else if (nextWorkShiftInfo.daysAway == 1L) "فردا"
                    else "${nextWorkShiftInfo.daysAway.toString().toPersianDigits()} روز دیگر"
                } else "—",
                category = nextWorkShiftInfo?.shiftType?.category ?: ShiftCategory.DAY,
                color = nextWorkShiftInfo?.shiftType?.color ?: ShiftDayColor,
                modifier = Modifier.weight(1f)
            )

            // وضعیت امروز
            QuickStatCard(
                title = "وضعیت امروز",
                badgeText = if (todayStatus.isOfficialHoliday && todayStatus.holidayTitle != null) {
                    "تعطیل رسمی"
                } else if (todayStatus.shiftType.category == ShiftCategory.REST) {
                    "امروز استراحت"
                } else {
                    "امروز ${todayStatus.shiftType.title}"
                },
                subText = todayStatus.holidayTitle ?: if (todayStatus.isWorkDay) "روز کاری" else "روز غیرکاری",
                category = if (todayStatus.isOfficialHoliday) ShiftCategory.REST else todayStatus.shiftType.category,
                color = if (todayStatus.isOfficialHoliday) ShiftHolidayColor else todayStatus.shiftType.color,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // =========================================================================
        // بخش دوم — «شیفت یک تاریخ» (🔎 شیفت یک تاریخ)
        // =========================================================================
        SectionCard(
            title = "🔎 شیفت یک تاریخ",
            subtitle = "مشاهده نوبت‌کاری، وضعیت کاری و تعطیلی در یک روز معین"
        ) {
            val dateShiftStatus = remember(singleTargetDate, effectiveType, effectiveGroup) {
                ShiftSchedule.getDayStatus(singleTargetDate, effectiveType, effectiveGroup)
            }

            Text(
                text = "انتخاب تاریخ شمسی مورد نظر:",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSingleDatePicker = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = singleTargetDate.formatPersian(true),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "تغییر تاریخ",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Result Display Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = dateShiftStatus.shiftType.color.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, dateShiftStatus.shiftType.color.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = singleTargetDate.formatPersian(true),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val groupPrefix = if (effectiveType == MainShiftType.IRREGULAR_THREE_SHIFT) {
                            "گروه ${effectiveGroup.code} — "
                        } else ""
                        Text(
                            text = "$groupPrefix${dateShiftStatus.shiftType.title}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = dateShiftStatus.shiftType.color
                        )
                        if (dateShiftStatus.isOfficialHoliday && dateShiftStatus.holidayTitle != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "🎉 ${dateShiftStatus.holidayTitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ShiftHolidayColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = dateShiftStatus.shiftType.color,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShiftCategoryIcon(
                                category = dateShiftStatus.shiftType.category,
                                tint = if (dateShiftStatus.shiftType.category == ShiftCategory.REST) Color(0xFF075985) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = dateShiftStatus.shiftType.title,
                                color = if (dateShiftStatus.shiftType.category == ShiftCategory.REST) Color(0xFF075985) else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // =========================================================================
        // بخش سوم — «محاسبه بازه زمانی» (📅 محاسبه بازه)
        // =========================================================================
        SectionCard(
            title = "📅 محاسبه بازه زمانی",
            subtitle = "محاسبه دقیق تعداد روزهای کاری، استراحت و تفکیک انواع شیفت"
        ) {
            // Quick Range Presets
            Text(
                text = "انتخاب سریع بازه:",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "۷ روزه" to 7,
                    "۱ ماهه" to 30,
                    "۳ ماهه" to 90,
                    "۶ ماهه" to 180,
                    "سال ۱۴۰۵" to 365
                ).forEach { (label, days) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                if (label == "سال ۱۴۰۵") {
                                    rangeStartDate = JalaliDate(1405, 1, 1)
                                    rangeEndDate = JalaliDate(1405, 12, 29)
                                } else {
                                    rangeStartDate = today
                                    rangeEndDate = today.addDays((days - 1).toLong())
                                }
                                rangeError = null
                                rangeCalculationResult = ShiftSchedule.calculateRange(
                                    rangeStartDate,
                                    rangeEndDate,
                                    effectiveType,
                                    effectiveGroup
                                )
                            }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Date Pickers Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // From Date
                Column(modifier = Modifier.weight(1f)) {
                    Text("از تاریخ:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showRangeStartDatePicker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rangeStartDate.toString().toPersianDigits(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // To Date
                Column(modifier = Modifier.weight(1f)) {
                    Text("تا تاریخ:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showRangeEndDatePicker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rangeEndDate.toString().toPersianDigits(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            rangeError?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Calculate Button
            Button(
                onClick = {
                    if (rangeEndDate < rangeStartDate) {
                        rangeError = "تاریخ شروع نمی‌تواند بعد از تاریخ پایان باشد."
                        rangeCalculationResult = null
                    } else {
                        rangeError = null
                        rangeCalculationResult = ShiftSchedule.calculateRange(
                            rangeStartDate,
                            rangeEndDate,
                            effectiveType,
                            effectiveGroup
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag("calculate_range_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(imageVector = Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("محاسبه کارکرد و شیفت‌ها", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            // Results Display
            AnimatedVisibility(
                visible = rangeCalculationResult != null,
                enter = fadeIn(animationSpec = tween(250)),
                exit = fadeOut(animationSpec = tween(150))
            ) {
                rangeCalculationResult?.let { res ->
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                        HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        Text(
                            text = "نتایج محاسبه بازه:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // 3 Summary Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MetricHighlightBox(
                                label = "تعداد کل روزها",
                                value = "${res.totalCalculatedDays.toString().toPersianDigits()} روز",
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            MetricHighlightBox(
                                label = "تعداد روزهای کاری",
                                value = "${res.totalWorkDays.toString().toPersianDigits()} روز",
                                color = Color(0xFF10B981),
                                modifier = Modifier.weight(1f)
                            )
                            MetricHighlightBox(
                                label = "تعداد استراحت",
                                value = "${res.restCount.toString().toPersianDigits()} روز",
                                color = Color(0xFF64748B),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Breakdown Grid
                        Text(
                            text = "تفکیک شیفت‌ها در بازه:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ShiftCountBadge(
                                title = "روزکار",
                                count = res.dayShiftCount,
                                category = ShiftCategory.DAY,
                                color = ShiftDayColor,
                                modifier = Modifier.weight(1f)
                            )
                            ShiftCountBadge(
                                title = "عصرکار",
                                count = res.eveningShiftCount,
                                category = ShiftCategory.EVENING,
                                color = ShiftEveningColor,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ShiftCountBadge(
                                title = "شبکار",
                                count = res.nightShiftCount,
                                category = ShiftCategory.NIGHT,
                                color = ShiftNightColor,
                                modifier = Modifier.weight(1f)
                            )
                            ShiftCountBadge(
                                title = "استراحت",
                                count = res.restCount,
                                category = ShiftCategory.REST,
                                color = ShiftRestColor,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (res.workingHolidaysCount > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = ShiftHolidayColor.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, ShiftHolidayColor.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "هم‌پوشانی شیفت کاری با تعطیلات رسمی:",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ShiftHolidayColor
                                    )
                                    Text(
                                        text = "${res.workingHolidaysCount.toString().toPersianDigits()} روز",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ShiftHolidayColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // =========================================================================
        // بخش چهارم — محاسبه ساعات کاری (⏱️ محاسبه ساعات)
        // =========================================================================
        SectionCard(
            title = "⏱️ محاسبه ساعات کاری",
            subtitle = "محاسبه مجموع ساعات کارکرد بازه و میانگین روزانه با پشتیبانی از شیفت شب عبوری از نیمه‌شب"
        ) {
            val totalWorkDays = rangeCalculationResult?.totalWorkDays ?: 0
            val totalCalculatedDays = rangeCalculationResult?.totalCalculatedDays ?: 30

            val hoursPerShift = remember(shiftStartHourText, shiftEndHourText, selectedHoursPreset) {
                calculateShiftDurationHours(shiftStartHourText, shiftEndHourText, selectedHoursPreset)
            }

            val totalHours = totalWorkDays * hoursPerShift
            val averageDailyHours = if (totalCalculatedDays > 0) totalHours.toDouble() / totalCalculatedDays else 0.0

            Text(
                text = "تنظیم ساعت شیفت کاری:",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Presets chips for common shift durations
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "۸ ساعته" to (8 to ("07:00" to "15:00")),
                    "۱۲ ساعته روز" to (12 to ("07:00" to "19:00")),
                    "۱۲ ساعته شب" to (12 to ("19:00" to "07:00")),
                    "۲۴ ساعته" to (24 to ("07:00" to "07:00"))
                ).forEach { (label, data) ->
                    val (hours, times) = data
                    val isSelected = selectedHoursPreset == hours && shiftStartHourText == times.first && shiftEndHourText == times.second
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedHoursPreset = hours
                                shiftStartHourText = times.first
                                shiftEndHourText = times.second
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Custom Start & End time inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ساعت شروع:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(3.dp))
                    OutlinedTextField(
                        value = shiftStartHourText,
                        onValueChange = {
                            shiftStartHourText = it
                            selectedHoursPreset = 0
                        },
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text("ساعت پایان:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(3.dp))
                    OutlinedTextField(
                        value = shiftEndHourText,
                        onValueChange = {
                            shiftEndHourText = it
                            selectedHoursPreset = 0
                        },
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hours Result Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "مجموع ساعات کاری بازه:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${totalHours.toString().toPersianDigits()} ساعت",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "میانگین ساعت کاری روزانه:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${"%.1f".format(averageDailyHours).toPersianDigits()} ساعت در روز",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "محاسبه بر اساس: ${totalWorkDays.toString().toPersianDigits()} روز کاری × ${hoursPerShift.toString().toPersianDigits()} ساعت هر شیفت",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // =========================================================================
        // بخش پنجم — «شیفت بعدی» (🔜 شیفت بعدی من)
        // =========================================================================
        SectionCard(
            title = "🔜 شیفت بعدی من",
            subtitle = "نزدیک‌ترین شیفت کاری پیش‌رو با عبور هوشمند از روزهای استراحت متوالی"
        ) {
            if (nextWorkShiftInfo != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = nextWorkShiftInfo.shiftType.color.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, nextWorkShiftInfo.shiftType.color.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ShiftCategoryIcon(
                                    category = nextWorkShiftInfo.shiftType.category,
                                    tint = nextWorkShiftInfo.shiftType.color,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = nextWorkShiftInfo.shiftType.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = nextWorkShiftInfo.shiftType.color
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = nextWorkShiftInfo.date.formatPersian(true),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            color = nextWorkShiftInfo.shiftType.color,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (nextWorkShiftInfo.daysAway == 0L) "امروز"
                                else if (nextWorkShiftInfo.daysAway == 1L) "فردا"
                                else "${nextWorkShiftInfo.daysAway.toString().toPersianDigits()} روز دیگر",
                                color = if (nextWorkShiftInfo.shiftType.category == ShiftCategory.REST) Color(0xFF075985) else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            } else {
                Text("شیفت کاری بعدی یافت نشد.", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // =========================================================================
        // بخش ششم — «شمارش شیفت‌ها» (📊 شمارش شیفت‌ها)
        // =========================================================================
        SectionCard(
            title = "📊 شمارش تفکیکی شیفت‌ها (سالیانه / دوره‌ای)",
            subtitle = "آمار دقیق شیفت‌ها استخراج شده مستقیم از موتور مرکزی ShiftSchedule"
        ) {
            val year1405Result = remember(effectiveType, effectiveGroup) {
                ShiftSchedule.calculateRange(
                    JalaliDate(1405, 1, 1),
                    JalaliDate(1405, 12, 29),
                    effectiveType,
                    effectiveGroup
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "آمار کل سال ۱۴۰۵ (۳۶۵ روز)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                        ) {
                            Text(
                                text = "۱۴۰۵/۰۱/۰۱ تا ۱۴۰۵/۱۲/۲۹".toPersianDigits(),
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ShiftStatRowBox("روزکار", year1405Result.dayShiftCount, ShiftDayColor, Modifier.weight(1f))
                        ShiftStatRowBox("عصرکار", year1405Result.eveningShiftCount, ShiftEveningColor, Modifier.weight(1f))
                        ShiftStatRowBox("شبکار", year1405Result.nightShiftCount, ShiftNightColor, Modifier.weight(1f))
                        ShiftStatRowBox("استراحت", year1405Result.restCount, ShiftRestColor, Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // =========================================================================
        // بخش هفتم — محاسبه فاصله دو تاریخ (📏 فاصله بین دو تاریخ)
        // =========================================================================
        SectionCard(
            title = "📏 فاصله بین دو تاریخ",
            subtitle = "محاسبه دقیق تعداد روزها و هفته‌ها بین دو تاریخ شمسی و روزهای کاری"
        ) {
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Date 1
                Column(modifier = Modifier.weight(1f)) {
                    Text("تاریخ مبدأ:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDistanceDate1Picker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = distanceDate1.toString().toPersianDigits(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Date 2
                Column(modifier = Modifier.weight(1f)) {
                    Text("تاریخ مقصد:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDistanceDate2Picker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = distanceDate2.toString().toPersianDigits(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("فاصله کل:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${totalDistanceDays.toString().toPersianDigits()} روز",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تفکیک به هفته و روز:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${weeks.toString().toPersianDigits()} هفته و ${remDays.toString().toPersianDigits()} روز",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("روزهای کاری در این فاصله:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${distanceShiftResult.totalWorkDays.toString().toPersianDigits()} روز کاری / ${distanceShiftResult.restCount.toString().toPersianDigits()} روز استراحت",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // =========================================================================
        // بخش هشتم — «پیش‌بینی برنامه» (🔮 پیش‌بینی برنامه)
        // =========================================================================
        SectionCard(
            title = "🔮 پیش‌بینی برنامه آینده",
            subtitle = "مشاهده تقویم و شیفت‌های پیش‌رو بر مبنای جدول مرجع"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "۷ روز آینده" to 7,
                    "۱۴ روز آینده" to 14,
                    "۳۰ روز آینده" to 30,
                    "۳ ماه آینده" to 90
                ).forEach { (label, count) ->
                    val isSelected = forecastDaysCount == count
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { forecastDaysCount = count }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Forecast List View (Display all days based on selected forecastDaysCount)
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (i in 0 until forecastDaysCount) {
                    val date = today.addDays(i.toLong())
                    val dayStatus = ShiftSchedule.getDayStatus(date, effectiveType, effectiveGroup)

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = dayStatus.shiftType.color.copy(alpha = 0.08f),
                        border = BorderStroke(0.5.dp, dayStatus.shiftType.color.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = date.dayOfWeekName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(60.dp)
                                )
                                Text(
                                    text = "${date.day.toString().toPersianDigits()} ${date.monthName}",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (dayStatus.isOfficialHoliday && dayStatus.holidayTitle != null) {
                                    Text(
                                        text = "تعطیل",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ShiftHolidayColor,
                                        modifier = Modifier.padding(end = 6.dp)
                                    )
                                }
                                Surface(
                                    color = dayStatus.shiftType.color,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ShiftCategoryIcon(
                                            category = dayStatus.shiftType.category,
                                            tint = if (dayStatus.shiftType.category == ShiftCategory.REST) Color(0xFF075985) else Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = dayStatus.shiftType.title,
                                            color = if (dayStatus.shiftType.category == ShiftCategory.REST) Color(0xFF075985) else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // =========================================================================
        // بخش نهم — محاسبه سفارشی (⚙️ محاسبه سفارشی)
        // =========================================================================
        SectionCard(
            title = "⚙️ محاسبه سفارشی",
            subtitle = "انتخاب بازه دلخواه و مشاهده شاخص مشخص مورد نیاز"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Custom Start
                Column(modifier = Modifier.weight(1f)) {
                    Text("از تاریخ:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCustomStartDatePicker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = customStartDate.toString().toPersianDigits(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Custom End
                Column(modifier = Modifier.weight(1f)) {
                    Text("تا تاریخ:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCustomEndDatePicker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = customEndDate.toString().toPersianDigits(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text("انتخاب نوع شاخص محاسبه:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))

            // Metric Selector Chips
            val metrics = listOf(
                CustomMetricType.WORK_DAYS to "روزهای کاری",
                CustomMetricType.REST_DAYS to "استراحت",
                CustomMetricType.DAY_SHIFTS to "روزکار",
                CustomMetricType.EVENING_SHIFTS to "عصرکار",
                CustomMetricType.NIGHT_SHIFTS to "شبکار",
                CustomMetricType.TOTAL_HOURS to "مجموع ساعات",
                CustomMetricType.NEXT_SHIFT to "شیفت بعدی"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                metrics.take(4).forEach { (m, label) ->
                    val isSelected = selectedCustomMetric == m
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedCustomMetric = m }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                metrics.drop(4).forEach { (m, label) ->
                    val isSelected = selectedCustomMetric == m
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedCustomMetric = m }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Result Display for custom metric
            val customRangeResult = remember(customStartDate, customEndDate, effectiveType, effectiveGroup) {
                val start = if (customStartDate <= customEndDate) customStartDate else customEndDate
                val end = if (customStartDate <= customEndDate) customEndDate else customStartDate
                ShiftSchedule.calculateRange(start, end, effectiveType, effectiveGroup)
            }

            val customResultValue = when (selectedCustomMetric) {
                CustomMetricType.WORK_DAYS -> "${customRangeResult.totalWorkDays.toString().toPersianDigits()} روز کاری"
                CustomMetricType.REST_DAYS -> "${customRangeResult.restCount.toString().toPersianDigits()} روز استراحت"
                CustomMetricType.DAY_SHIFTS -> "${customRangeResult.dayShiftCount.toString().toPersianDigits()} شیفت روزکار"
                CustomMetricType.EVENING_SHIFTS -> "${customRangeResult.eveningShiftCount.toString().toPersianDigits()} شیفت عصرکار"
                CustomMetricType.NIGHT_SHIFTS -> "${customRangeResult.nightShiftCount.toString().toPersianDigits()} شیفت شبکار"
                CustomMetricType.TOTAL_HOURS -> "${(customRangeResult.totalWorkDays * 8).toString().toPersianDigits()} ساعت (مبنای ۸ ساعت)"
                CustomMetricType.NEXT_SHIFT -> nextWorkShiftInfo?.let { "${it.shiftType.title} (${it.date.formatPersian()})" } ?: "—"
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "نتیجه شاخص انتخابی:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = customResultValue,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    } else {
            // =========================================================================
            // تب دوم — حقوق و دستمزد
            // =========================================================================
            SalaryCalculatorCardView(
                currentMainType = effectiveType,
                currentGroup = effectiveGroup,
                overtimeList = overtimeList,
                leavesList = leavesList,
                restList = restList
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // =========================================================================
    // Dialogs
    // =========================================================================
    if (showSingleDatePicker) {
        PersianDatePickerDialog(
            initialDate = singleTargetDate,
            onDateSelected = {
                singleTargetDate = it
                showSingleDatePicker = false
            },
            onDismiss = { showSingleDatePicker = false }
        )
    }

    if (showRangeStartDatePicker) {
        PersianDatePickerDialog(
            initialDate = rangeStartDate,
            onDateSelected = {
                rangeStartDate = it
                showRangeStartDatePicker = false
            },
            onDismiss = { showRangeStartDatePicker = false }
        )
    }

    if (showRangeEndDatePicker) {
        PersianDatePickerDialog(
            initialDate = rangeEndDate,
            onDateSelected = {
                rangeEndDate = it
                showRangeEndDatePicker = false
            },
            onDismiss = { showRangeEndDatePicker = false }
        )
    }

    if (showDistanceDate1Picker) {
        PersianDatePickerDialog(
            initialDate = distanceDate1,
            onDateSelected = {
                distanceDate1 = it
                showDistanceDate1Picker = false
            },
            onDismiss = { showDistanceDate1Picker = false }
        )
    }

    if (showDistanceDate2Picker) {
        PersianDatePickerDialog(
            initialDate = distanceDate2,
            onDateSelected = {
                distanceDate2 = it
                showDistanceDate2Picker = false
            },
            onDismiss = { showDistanceDate2Picker = false }
        )
    }

    if (showCustomStartDatePicker) {
        PersianDatePickerDialog(
            initialDate = customStartDate,
            onDateSelected = {
                customStartDate = it
                showCustomStartDatePicker = false
            },
            onDismiss = { showCustomStartDatePicker = false }
        )
    }

    if (showCustomEndDatePicker) {
        PersianDatePickerDialog(
            initialDate = customEndDate,
            onDateSelected = {
                customEndDate = it
                showCustomEndDatePicker = false
            },
            onDismiss = { showCustomEndDatePicker = false }
        )
    }
}
}

// =============================================================================
// Helper Composables & Data Structures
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

/**
 * Finds the next working shift from the given date.
 */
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

/**
 * Calculates shift duration in hours, safely supporting overnight crossings.
 */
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
private fun SectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun QuickStatCard(
    title: String,
    badgeText: String,
    subText: String,
    category: ShiftCategory,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.09f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                ShiftCategoryIcon(
                    category = category,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = badgeText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MetricHighlightBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                textAlign = TextAlign.Center
            )
        }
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
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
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
                    modifier = Modifier.size(16.dp),
                    tint = color
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                "${count.toString().toPersianDigits()} روز",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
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
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = count.toString().toPersianDigits(),
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
    }
}
