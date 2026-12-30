package com.example.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.DayShiftStatus
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftType
import com.example.ui.theme.ShiftHolidayColor
import com.example.ui.theme.getShiftCategoryTextColor

import com.example.ui.theme.AppTheme
import com.example.ui.theme.isAppInDarkTheme

/**
 * Four Shifts Monthly Table View (جدول چهارشیفت ماهانه: A, B, C, D)
 * Faithfully matches Screenshots 2, 3 and 4 with full 31-day coverage and today highlight.
 */
@Composable
fun FourShiftsTableView(
    days: List<DayShiftStatus>,
    today: JalaliDate,
    activePattern: ShiftPattern?,
    allPatterns: List<ShiftPattern>,
    onDayClick: (DayShiftStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    if (days.isEmpty()) return

    val isDark = isAppInDarkTheme()

    // Auto-scroll list state to today's date
    val listState = rememberLazyListState()
    val todayIndex = remember(days, today) {
        days.indexOfFirst { it.date == today }.coerceAtLeast(0)
    }

    LaunchedEffect(todayIndex) {
        if (todayIndex >= 0) {
            listState.scrollToItem(todayIndex)
        }
    }

    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBg)
    ) {
        // Table Column Header (Ultra-Compact Height with subtle outline icons)
        // In Persian RTL: Row items go from Right to Left:
        // Right-most: "روز", Next: "هفته", Next: "A", "B", "C", "D"
        Surface(
            color = colors.heroStart,
            border = if (isDark) BorderStroke(0.75.dp, colors.cardBorder) else null,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("four_shifts_header_bar")
        ) {
            Column {
                if (activePattern != null && activePattern.cycle.size <= 1) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "برنامه فعال: جنرال شیفت (روزکار دائم) — چرخه ۴ گروهی اعمال نمی‌شود.",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.5.dp)
                        )
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val showHeaderIcons = maxWidth >= 356.dp
                    val showFullActiveGroupLabel = maxWidth >= 360.dp
                    val dayColWidth = 38.dp
                    val weekColWidth = 82.dp

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 30.dp)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Right: Day number column header ("روز")
                        Row(
                            modifier = Modifier.width(dayColWidth),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (showHeaderIcons) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.onHero.copy(alpha = 0.85f),
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                            }
                            Text(
                                text = "روز",
                                color = colors.onHero,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                lineHeight = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Next: Weekday column header ("هفته")
                        Row(
                            modifier = Modifier.width(weekColWidth),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (showHeaderIcons) {
                                Icon(
                                    imageVector = Icons.Outlined.DateRange,
                                    contentDescription = null,
                                    tint = colors.onHero.copy(alpha = 0.85f),
                                    modifier = Modifier.size(10.5.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                            }
                            Text(
                                text = "هفته",
                                color = colors.onHero,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                lineHeight = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Four Group Columns: A, B, C, D (single compact line pill when active)
                        listOf("A", "B", "C", "D").forEach { groupCode ->
                            val isActiveGroup = activePattern?.groupCode.equals(groupCode, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("four_shifts_header_group_$groupCode"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = if (isActiveGroup) colors.warningBg else colors.onHero.copy(alpha = 0.09f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = if (isActiveGroup) {
                                        BorderStroke(0.9.dp, colors.warning)
                                    } else {
                                        BorderStroke(0.5.dp, colors.onHero.copy(alpha = 0.16f))
                                    },
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = if (isActiveGroup) 5.dp else 6.dp,
                                            vertical = 2.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        if (isActiveGroup && showHeaderIcons) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = "گروه فعال",
                                                tint = colors.onWarningBg,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isActiveGroup && showFullActiveGroupLabel) "$groupCode·شما" else groupCode,
                                            color = if (isActiveGroup) colors.onWarningBg else colors.onHero,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp,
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
        }

        Spacer(modifier = Modifier.height(2.dp))

        // 3. Scrollable Month Rows (Day 1 to End of Month) with Auto-Focus to Today
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(days) { dayStatus ->
                val isToday = dayStatus.date == today

                // Calculate shifts for all 4 groups on this date
                val fourShifts = remember(dayStatus.date, activePattern, allPatterns) {
                    ShiftCalculationEngine.getFourShiftsForDate(
                        targetDate = dayStatus.date,
                        activePattern = activePattern,
                        allPatterns = allPatterns
                    )
                }

                val shiftA = fourShifts["A"] ?: ShiftType.DAY
                val shiftB = fourShifts["B"] ?: ShiftType.DAY
                val shiftC = fourShifts["C"] ?: ShiftType.DAY
                val shiftD = fourShifts["D"] ?: ShiftType.DAY

                val rowBg = if (isToday) colors.todayBg else colors.cardBg

                val rowBorderColor = if (isToday) colors.todayBorder else colors.cardBorder

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            border = BorderStroke(
                                width = if (isToday) 1.25.dp else 0.85.dp,
                                color = rowBorderColor
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ),
                    shape = RoundedCornerShape(8.dp),
                    color = rowBg
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Day Number Column (Right-most in RTL)
                        Box(
                            modifier = Modifier.width(38.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayStatus.date.day.toPersianDigits(),
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isToday -> colors.todayText
                                    dayStatus.isOfficialHoliday -> colors.holiday
                                    else -> colors.textPrimary
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }

                        // 2. Weekday Name Column ("یکشنبه", "دوشنبه", ...)
                        Box(
                            modifier = Modifier.width(82.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = dayStatus.date.dayOfWeekName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when {
                                        isToday -> colors.todayText
                                        dayStatus.isOfficialHoliday -> colors.holiday
                                        else -> colors.textSecondary
                                    },
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isToday) {
                                    Surface(
                                        color = colors.primaryAccent,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "امروز",
                                            color = colors.onPrimaryAccent,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Shift Status for Group A
                        ShiftGroupCell(
                            shiftType = shiftA,
                            modifier = Modifier.weight(1f)
                        )

                        // 4. Shift Status for Group B
                        ShiftGroupCell(
                            shiftType = shiftB,
                            modifier = Modifier.weight(1f)
                        )

                        // 5. Shift Status for Group C
                        ShiftGroupCell(
                            shiftType = shiftC,
                            modifier = Modifier.weight(1f)
                        )

                        // 6. Shift Status for Group D
                        ShiftGroupCell(
                            shiftType = shiftD,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Displays the shift label for a group cell with category-based text color (without container card).
 */
@Composable
private fun ShiftGroupCell(
    shiftType: ShiftType,
    modifier: Modifier = Modifier
) {
    val isDark = isAppInDarkTheme()
    val textColor = getShiftCategoryTextColor(shiftType.category, isDark)

    Box(
        modifier = modifier.heightIn(min = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = shiftType.title,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

