package com.example.ui.components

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Forest Green Table Column Header (Compact Height)
        // In Persian RTL: Row items go from Right to Left!
        // Right-most: "روز", Next: "هفته", Next: "A", Next: "B", Next: "C", Next: "D"
        Surface(
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                if (activePattern != null && activePattern.cycle.size <= 1) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "برنامه کاری فعال شما: جنرال شیفت (روزکار دائم) می‌باشد. چرخه نوبت‌کاری ۴ گروهی برای این حالت اعمال نمی‌شود.",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Right: Day number column header ("روز")
                    Box(
                        modifier = Modifier.width(42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "روز",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            lineHeight = 11.sp
                        )
                    }

                    // Next: Weekday column header ("هفته")
                    Box(
                        modifier = Modifier.width(78.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "هفته",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            lineHeight = 11.sp
                        )
                    }

                    // Four Group Columns: A, B, C, D
                    listOf("A", "B", "C", "D").forEach { groupCode ->
                        val isActiveGroup = activePattern?.groupCode.equals(groupCode, ignoreCase = true)
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = if (isActiveGroup) Color(0xFFFEF08A) else Color.Transparent,
                                shape = RoundedCornerShape(3.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy((-1).dp)
                                ) {
                                    Text(
                                        text = groupCode,
                                        color = if (isActiveGroup) Color(0xFF713F12) else Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.5.sp,
                                        lineHeight = 11.sp
                                    )
                                    Text(
                                        text = if (isActiveGroup) "شیفت شما" else "گروه",
                                        color = if (isActiveGroup) Color(0xFF854D0E) else Color.White.copy(alpha = 0.85f),
                                        fontSize = 7.sp,
                                        lineHeight = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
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

                // Row container:
                // - Normal days: Distinct grayish background (Color(0xFFF1F5F9)) with border Color(0xFFCBD5E1)
                // - Today: Distinct warm golden/amber background (Color(0xFFFEF3C7)) with border Color(0xFFF59E0B)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            border = BorderStroke(
                                width = if (isToday) 1.5.dp else 1.dp,
                                color = if (isToday) Color(0xFFF59E0B) else Color(0xFFCBD5E1)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isToday) Color(0xFFFEF3C7) else Color(0xFFF1F5F9)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Day Number Column (Right-most in RTL)
                        Box(
                            modifier = Modifier.width(42.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayStatus.date.day.toPersianDigits(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isToday) Color(0xFFD97706) else if (dayStatus.isOfficialHoliday) ShiftHolidayColor else Color(0xFF334155),
                                textAlign = TextAlign.Center
                            )
                        }

                        // 2. Weekday Name Column ("یکشنبه", "دوشنبه", ...)
                        Box(
                            modifier = Modifier.width(78.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = dayStatus.date.dayOfWeekName,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isToday) Color(0xFF92400E) else if (dayStatus.isOfficialHoliday) ShiftHolidayColor else Color(0xFF334155),
                                    textAlign = TextAlign.Center
                                )
                                if (isToday) {
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Surface(
                                        color = Color(0xFFD97706),
                                        shape = RoundedCornerShape(3.dp)
                                    ) {
                                        Text(
                                            text = "امروز",
                                            color = Color.White,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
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
    val textColor = getShiftCategoryTextColor(shiftType.category)

    Box(
        modifier = modifier.heightIn(min = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = shiftType.title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

