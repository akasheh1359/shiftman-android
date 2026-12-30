package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.calendar.Holidays
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.haptic.rememberHapticManager
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftType
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

sealed class NextShiftCardState {
    data object NoActivePattern : NextShiftCardState()

    data class Unavailable(
        val todayStatusLabel: String,
        val todayIsWork: Boolean,
        val message: String = "شیفت کاری بعدی در بازه پیش رو یافت نشد"
    ) : NextShiftCardState()

    data class Ready(
        val nextShiftType: ShiftType,
        val nextShiftDate: JalaliDate,
        val nextShiftTitle: String,
        val timeRangeText: String?,
        val countdownText: String,
        val daysUntil: Long,
        val todayStatusLabel: String,
        val todayIsWork: Boolean,
        val isGeneralPermanentDay: Boolean,
        val isCurrentlyOnShift: Boolean,
        val isNextShiftHoliday: Boolean
    ) : NextShiftCardState()
}

/**
 * Pure, testable calculator for the Home "شیفت بعدی" card.
 * Delegates exclusively to [ShiftCalculationEngine] so there is zero parallel shift math.
 */
object NextShiftCalculator {

    private fun parseLocalTime(raw: String): LocalTime? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val parts = trimmed.split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        return if (hour in 0..23 && minute in 0..59) LocalTime.of(hour, minute) else null
    }

    internal fun formatCountdownFa(totalMinutes: Long): String {
        if (totalMinutes < 1L) return "کمتر از ۱ دقیقه مانده"
        val days = totalMinutes / (24L * 60L)
        val hours = (totalMinutes % (24L * 60L)) / 60L
        val minutes = totalMinutes % 60L
        return when {
            days > 0L && hours > 0L ->
                "${days.toPersianDigits()} روز و ${hours.toPersianDigits()} ساعت مانده"
            days > 0L ->
                "${days.toPersianDigits()} روز مانده"
            hours > 0L && minutes > 0L ->
                "${hours.toPersianDigits()} ساعت و ${minutes.toPersianDigits()} دقیقه مانده"
            hours > 0L ->
                "${hours.toPersianDigits()} ساعت مانده"
            else ->
                "${minutes.toPersianDigits()} دقیقه مانده"
        }
    }

    private fun formatTimeRange(shift: ShiftType): String? {
        val start = shift.startTime.trim()
        val end = shift.endTime.trim()
        if (start.isEmpty() || end.isEmpty()) return null
        return "${start.toPersianDigits()} تا ${end.toPersianDigits()}"
    }

    fun compute(
        activePattern: ShiftPattern?,
        now: LocalDateTime = LocalDateTime.now()
    ): NextShiftCardState {
        if (activePattern == null) return NextShiftCardState.NoActivePattern

        val today = JalaliDate.fromGregorian(now.year, now.monthValue, now.dayOfMonth)
        val yesterday = today.addDays(-1)
        val (mainType, _) = ShiftCalculationEngine.detectMainShiftType(activePattern)
        val isGeneralDay = mainType == MainShiftType.GENERAL_PERMANENT_DAY

        val todayShift = ShiftCalculationEngine.calculateShiftForDate(activePattern, today)
        val yesterdayShift = ShiftCalculationEngine.calculateShiftForDate(activePattern, yesterday)

        val todayStatusLabel = if (todayShift.isWork) {
            if (isGeneralDay) "روزکار" else "کاری • ${todayShift.title}"
        } else {
            if (isGeneralDay && today.dayOfWeek in 5..6) "استراحت (پایان هفته)" else "استراحت"
        }

        // Check if currently inside yesterday's overnight shift (e.g. 23:00 -> 07:00)
        var isCurrentlyOnShift = false
        val yStart = parseLocalTime(yesterdayShift.startTime)
        val yEnd = parseLocalTime(yesterdayShift.endTime)
        if (yesterdayShift.isWork && yStart != null && yEnd != null && yEnd <= yStart) {
            val yEndDateTime = now.toLocalDate().atTime(yEnd)
            if (now.isBefore(yEndDateTime)) {
                isCurrentlyOnShift = true
            }
        }

        // Check if today's shift is upcoming or currently active
        if (todayShift.isWork) {
            val tStart = parseLocalTime(todayShift.startTime)
            val tEnd = parseLocalTime(todayShift.endTime)
            if (tStart != null && tEnd != null) {
                val startDt = now.toLocalDate().atTime(tStart)
                val endDt = if (tEnd <= tStart) {
                    now.toLocalDate().plusDays(1).atTime(tEnd)
                } else {
                    now.toLocalDate().atTime(tEnd)
                }
                if (now.isBefore(startDt)) {
                    val minutesUntil = Duration.between(now, startDt).toMinutes()
                    val title = if (isGeneralDay) "روزکار" else todayShift.title
                    return NextShiftCardState.Ready(
                        nextShiftType = todayShift,
                        nextShiftDate = today,
                        nextShiftTitle = title,
                        timeRangeText = formatTimeRange(todayShift),
                        countdownText = formatCountdownFa(minutesUntil),
                        daysUntil = 0L,
                        todayStatusLabel = todayStatusLabel,
                        todayIsWork = true,
                        isGeneralPermanentDay = isGeneralDay,
                        isCurrentlyOnShift = isCurrentlyOnShift,
                        isNextShiftHoliday = Holidays.isHoliday(today)
                    )
                } else if (now.isBefore(endDt)) {
                    isCurrentlyOnShift = true
                }
            } else {
                // Shift has no defined hours; report today's shift honestly without guessing a countdown.
                val title = if (isGeneralDay) "روزکار" else todayShift.title
                return NextShiftCardState.Ready(
                    nextShiftType = todayShift,
                    nextShiftDate = today,
                    nextShiftTitle = title,
                    timeRangeText = null,
                    countdownText = "امروز",
                    daysUntil = 0L,
                    todayStatusLabel = todayStatusLabel,
                    todayIsWork = true,
                    isGeneralPermanentDay = isGeneralDay,
                    isCurrentlyOnShift = false,
                    isNextShiftHoliday = Holidays.isHoliday(today)
                )
            }
        }

        // Otherwise find the next work shift strictly using ShiftCalculationEngine
        for (dayOffset in 1L..30L) {
            val candidateDate = today.addDays(dayOffset)
            val candidateShift = ShiftCalculationEngine.calculateShiftForDate(activePattern, candidateDate)
            if (candidateShift.isWork) {
                val cStart = parseLocalTime(candidateShift.startTime)
                val countdown = if (cStart != null) {
                    val targetDt = now.toLocalDate().plusDays(dayOffset).atTime(cStart)
                    val totalMinutes = Duration.between(now, targetDt).toMinutes().coerceAtLeast(0L)
                    formatCountdownFa(totalMinutes)
                } else {
                    if (dayOffset == 1L) "فردا" else "${dayOffset.toPersianDigits()} روز دیگر"
                }
                val title = if (isGeneralDay) "روزکار" else candidateShift.title
                return NextShiftCardState.Ready(
                    nextShiftType = candidateShift,
                    nextShiftDate = candidateDate,
                    nextShiftTitle = title,
                    timeRangeText = formatTimeRange(candidateShift),
                    countdownText = countdown,
                    daysUntil = dayOffset,
                    todayStatusLabel = todayStatusLabel,
                    todayIsWork = todayShift.isWork,
                    isGeneralPermanentDay = isGeneralDay,
                    isCurrentlyOnShift = isCurrentlyOnShift,
                    isNextShiftHoliday = Holidays.isHoliday(candidateDate)
                )
            }
        }

        return NextShiftCardState.Unavailable(
            todayStatusLabel = todayStatusLabel,
            todayIsWork = todayShift.isWork
        )
    }
}

/**
 * Compact, battery-friendly "شیفت بعدی" card for the Home screen.
 * Updates on minute boundaries (no per-second ticker) and refreshes on ON_RESUME.
 */
@Composable
fun SmartNextShiftCard(
    activePattern: ShiftPattern?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fixedNowForPreview: LocalDateTime? = null
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    val lifecycleOwner = LocalLifecycleOwner.current

    var currentTime by remember(fixedNowForPreview) {
        mutableStateOf(fixedNowForPreview ?: LocalDateTime.now())
    }

    if (fixedNowForPreview == null) {
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    currentTime = LocalDateTime.now()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        LaunchedEffect(activePattern) {
            currentTime = LocalDateTime.now()
            while (true) {
                val now = LocalDateTime.now()
                val millisUntilNextMinute = ((60 - now.second) * 1000L - (now.nano / 1_000_000L)).coerceIn(1_000L, 60_000L)
                delay(millisUntilNextMinute)
                currentTime = LocalDateTime.now()
            }
        }
    }

    val state = remember(activePattern, currentTime) {
        NextShiftCalculator.compute(activePattern, currentTime)
    }

    val accentColor = when (state) {
        is NextShiftCardState.Ready -> when (state.nextShiftType.category) {
            ShiftCategory.DAY -> colors.chartDay
            ShiftCategory.EVENING -> colors.chartEvening
            ShiftCategory.NIGHT -> colors.chartNight
            ShiftCategory.REST -> colors.chartRest
        }
        is NextShiftCardState.Unavailable -> colors.textMuted
        NextShiftCardState.NoActivePattern -> colors.warning
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                haptic.performSelectionFeedback()
                onClick()
            }
            .testTag("smart_next_shift_card"),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBg,
        border = BorderStroke(0.9.dp, accentColor.copy(alpha = if (colors.isDark) 0.42f else 0.28f))
    ) {
        when (state) {
            NextShiftCardState.NoActivePattern -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = if (colors.isDark) 0.18f else 0.11f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventBusy,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "شیفت بعدی",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "الگوی شیفت فعالی انتخاب نشده است",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "مشاهده تقویم",
                        tint = colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            is NextShiftCardState.Unavailable -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.cardSubtleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "شیفت بعدی",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textSecondary
                            )
                            Text(
                                text = "امروز: ${state.todayStatusLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                        }
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            is NextShiftCardState.Ready -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Row 1: Title + Next Shift + Today Status Chip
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
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(accentColor.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                ShiftCategoryIcon(
                                    category = state.nextShiftType.category,
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "شیفت بعدی",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textSecondary
                                    )
                                    if (state.isCurrentlyOnShift) {
                                        Text(
                                            text = "در حال شیفت",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.success,
                                            modifier = Modifier.testTag("smart_next_shift_active_badge")
                                        )
                                    }
                                }
                                Text(
                                    text = state.nextShiftTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("smart_next_shift_title")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        val todayChipColor = if (state.todayIsWork) colors.success else colors.info
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = todayChipColor.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                            modifier = Modifier.widthIn(max = 175.dp)
                        ) {
                            Text(
                                text = "امروز: ${state.todayStatusLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = todayChipColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("smart_next_shift_today_status")
                            )
                        }
                    }

                    HorizontalDivider(color = colors.divider, thickness = 0.65.dp)

                    // Row 2: Jalali Date + Hours + Countdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = if (state.isNextShiftHoliday) colors.holiday else colors.textMuted,
                                modifier = Modifier.size(13.dp)
                            )
                            val datePart = state.nextShiftDate.formatPersian(includeDayName = true)
                            val detailPart = if (state.timeRangeText != null) {
                                "$datePart • ${state.timeRangeText}"
                            } else {
                                datePart
                            }
                            Text(
                                text = detailPart,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.isNextShiftHoliday) colors.holiday else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("smart_next_shift_date_time")
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.widthIn(max = 185.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = state.countdownText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("smart_next_shift_countdown")
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
