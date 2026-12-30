package com.example.ui.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.CalendarEvents
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.DayShiftStatus
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftType
import com.example.core.haptic.rememberHapticManager
import com.example.ui.theme.AppTheme
import com.example.ui.theme.getShiftCellColors

/**
 * Graphical Calendar View (تقویم گرافیکی با مناسبت های تقویم)
 * Faithfully matches Screenshot 1 layout and visual identity.
 */
@Composable
fun GraphicalShiftCalendar(
    days: List<DayShiftStatus>,
    today: JalaliDate,
    activePattern: ShiftPattern?,
    onDayClick: (DayShiftStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    if (days.isEmpty()) return

    val currentYear = days.first().date.year
    val currentMonth = days.first().date.month

    var selectedDate by remember { mutableStateOf(today) }

    // Load detailed calendar events for current month
    val monthEvents = remember(currentYear, currentMonth) {
        CalendarEvents.getEventsForMonth(currentYear, currentMonth)
    }

    // Days matrix calculation:
    // Persian days of week: 0 = Saturday (شنبه), 1 = Sunday (یکشنبه), ... 6 = Friday (جمعه)
    val firstDayOffset = days.first().date.dayOfWeek
    val daysCount = days.size
    val totalWeeks = ((firstDayOffset + daysCount + 6) / 7).coerceIn(4, 6)

    // Lookup map: (dayOfWeek, weekIndex) -> DayShiftStatus
    val matrixMap = remember(days, firstDayOffset) {
        val map = mutableMapOf<Pair<Int, Int>, DayShiftStatus>()
        for (dayStatus in days) {
            val cellIndex = firstDayOffset + (dayStatus.date.day - 1)
            val weekIndex = cellIndex / 7
            val dow = dayStatus.date.dayOfWeek
            map[Pair(dow, weekIndex)] = dayStatus
        }
        map
    }

    val colors = AppTheme.colors
    val hapticManager = rememberHapticManager()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(colors.screenBg)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Hero Header: "روزهای هفته"
            Surface(
                color = colors.heroStart,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "روزهای هفته",
                        color = colors.onHero,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 2. Transposed Calendar Matrix directly on surface (RTL Layout)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val weekdayLabels = listOf(
                    "شنبه",
                    "یکشنبه",
                    "دوشنبه",
                    "سه شنبه",
                    "چهارشنبه",
                    "پنجشنبه",
                    "جمعه"
                )

                for (dow in 0..6) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Right-most Column in RTL: Weekday Name Label
                        Box(
                            modifier = Modifier
                                .width(68.dp)
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = weekdayLabels[dow],
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (dow == 6) colors.holiday else colors.textPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }

                        // Week columns in RTL: Week 0 on the right (next to weekday name), progressing to totalWeeks-1 on the left
                        for (w in 0 until totalWeeks) {
                            val dayStatus = matrixMap[Pair(dow, w)]
                            if (dayStatus != null) {
                                val isToday = dayStatus.date == today
                                val isSelected = dayStatus.date == selectedDate

                                val (bgColor, textColor) = getShiftCellColors(dayStatus.shiftType.category, colors.isDark)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .padding(horizontal = 2.dp, vertical = 1.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bgColor)
                                        .clickable {
                                            hapticManager.performSelectionFeedback()
                                            selectedDate = dayStatus.date
                                            onDayClick(dayStatus)
                                        }
                                        .run {
                                            if (isToday) {
                                                border(
                                                    BorderStroke(1.6.dp, colors.todayBorder),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                            } else if (isSelected) {
                                                border(
                                                    BorderStroke(1.2.dp, colors.selectedBorder),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                            } else this
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = dayStatus.date.day.toPersianDigits(),
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = dayStatus.shiftType.title,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textColor.copy(alpha = 0.9f),
                                            maxLines = 1
                                        )
                                    }
                                }
                            } else {
                                // Empty placeholder cell for non-existent days in this week
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3. Calendar Events Section directly below calendar matrix
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                // Header of Events Section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "مناسبت‌های تقویم (${JalaliDate.MONTH_NAMES[currentMonth - 1]} ${currentYear.toPersianDigits()})",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(4.dp))

                // Events List
                monthEvents.forEach { eventItem ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp, horizontal = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Right: Day number with Calendar icon in RTL
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarMonth,
                                    contentDescription = null,
                                    tint = if (eventItem.isHoliday) colors.holiday else colors.textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = eventItem.day.toPersianDigits(),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (eventItem.isHoliday) colors.holiday else colors.textPrimary
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Left: List of event titles
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.Start
                            ) {
                                eventItem.titles.forEach { title ->
                                    Text(
                                        text = "▪ $title",
                                        fontSize = 11.sp,
                                        fontWeight = if (eventItem.isHoliday) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (eventItem.isHoliday) colors.holiday else colors.textPrimary.copy(alpha = 0.85f),
                                        lineHeight = 16.sp,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalDivider(color = colors.divider.copy(alpha = 0.6f), thickness = 0.6.dp)
                    }
                }
            }
        }
    }
}
