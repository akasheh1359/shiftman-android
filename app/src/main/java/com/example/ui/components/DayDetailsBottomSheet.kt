package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.haptic.rememberHapticManager
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftType
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.ui.theme.AppTheme

/**
 * Compact dot/pill event descriptor used inside calendar cells and Cardex rows.
 */
data class DayEventDot(
    val shortLabel: String,
    val color: Color
)

/**
 * Fixed-height delicate indicator strip for calendar day cells.
 * Displays at most 2 colored dots and summarizes any extra events with "+N" (Persian digits)
 * so cell dimensions remain strictly uniform regardless of how many events exist.
 */
@Composable
fun DayEventIndicatorStrip(
    eventDots: List<DayEventDot>,
    totalCount: Int,
    modifier: Modifier = Modifier,
    dotSize: Dp = 4.5.dp,
    stripHeight: Dp = 10.dp,
    overflowFontSize: TextUnit = 8.sp
) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(stripHeight),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (totalCount > 0) {
            val visibleDots = eventDots.take(2)
            visibleDots.forEachIndexed { idx, dot ->
                if (idx > 0) Spacer(modifier = Modifier.width(3.dp))
                Box(
                    modifier = Modifier
                        .size(dotSize)
                        .clip(CircleShape)
                        .background(dot.color)
                )
            }
            val overflow = totalCount - visibleDots.size
            if (overflow > 0) {
                Spacer(modifier = Modifier.width(2.5.dp))
                Text(
                    text = "+${overflow.toPersianDigits()}",
                    style = LocalTextStyle.current.merge(
                        TextStyle(
                            fontSize = overflowFontSize,
                            lineHeight = overflowFontSize,
                            fontWeight = FontWeight.Bold,
                            color = colors.textSecondary,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        )
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Compact inline summary row for Cardex rows.
 * Replaces multi-button FlowRow chips so rows stay sleek and uniform:
 * shows at most 2 concise colored indicators + "+N" count badge.
 */
@Composable
fun DayEventSummaryPills(
    eventDots: List<DayEventDot>,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    if (totalCount <= 0) return
    val colors = AppTheme.colors
    val visible = eventDots.take(2)
    val overflow = totalCount - visible.size

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        visible.forEach { dot ->
            Surface(
                color = dot.color.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                border = BorderStroke(0.6.dp, dot.color.copy(alpha = if (colors.isDark) 0.42f else 0.25f)),
                shape = RoundedCornerShape(6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.5.dp)
                            .clip(CircleShape)
                            .background(dot.color)
                    )
                    Text(
                        text = dot.shortLabel,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = dot.color,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (overflow > 0) {
            Surface(
                color = colors.cardSubtleBg,
                border = BorderStroke(0.6.dp, colors.cardBorder),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "+${overflow.toPersianDigits()}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                )
            }
        }
    }
}

private fun formatDurationFa(minutes: Int): String {
    if (minutes <= 0) return ""
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h > 0 && m > 0 -> "${h.toPersianDigits()} ساعت و ${m.toPersianDigits()} دقیقه"
        h > 0 -> "${h.toPersianDigits()} ساعت"
        else -> "${m.toPersianDigits()} دقیقه"
    }
}

/**
 * Clean, theme-aware Material 3 ModalBottomSheet showing all registered events for a selected day
 * along with Add / Edit / Delete actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailsBottomSheet(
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
    onAddOvertime: () -> Unit,
    onAddLeave: () -> Unit,
    onAddRest: () -> Unit,
    onAddSwap: () -> Unit,
    onAddNote: () -> Unit,
    onEditOvertime: (OvertimeEntity) -> Unit,
    onDeleteOvertime: (Long) -> Unit,
    onEditLeave: (LeaveEntity) -> Unit,
    onDeleteLeave: (Long) -> Unit,
    onEditRest: ((RestEntity) -> Unit)? = null,
    onDeleteRest: (Long) -> Unit,
    onEditSwap: (ShiftSwapEntity) -> Unit,
    onDeleteSwap: (Long) -> Unit,
    onEditNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val totalEvents = overtimes.size + leaves.size + rests.size + swaps.size + notes.size

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardBg,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.divider)
            )
        }
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 18.dp)
                    .testTag("day_details_bottom_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Date + close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.primarySoftBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${date.dayOfWeekName} ${date.day.toPersianDigits()} ${date.monthName} ${date.year.toPersianDigits()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isToday) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = colors.primaryAccent
                                    ) {
                                        Text(
                                            text = "امروز",
                                            color = colors.onPrimaryAccent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (totalEvents > 0) {
                                    "${totalEvents.toPersianDigits()} رویداد ثبت‌شده"
                                } else {
                                    "جزئیات و رویدادهای روز"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "بستن",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Shift & Holiday badges
                val (shiftLabel, shiftColor) = when (shiftType.category) {
                    ShiftCategory.DAY -> "روزکار" to colors.chartDay
                    ShiftCategory.EVENING -> "عصرکار" to colors.chartEvening
                    ShiftCategory.NIGHT -> "شبکار" to colors.chartNight
                    ShiftCategory.REST -> "استراحت" to colors.chartRest
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = shiftColor.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                        border = BorderStroke(0.7.dp, shiftColor.copy(alpha = 0.30f))
                    ) {
                        Text(
                            text = "شیفت: $shiftLabel",
                            color = shiftColor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    if (!holidayTitle.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isOfficialHoliday) colors.holidayBg else colors.cardSubtleBg,
                            border = BorderStroke(
                                0.7.dp,
                                if (isOfficialHoliday) colors.holidayBorder else colors.cardBorder
                            )
                        ) {
                            Text(
                                text = holidayTitle,
                                color = if (isOfficialHoliday) colors.holiday else colors.textSecondary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Official & cultural occasions for exact date consistency across all views
                val dayOccasions = remember(date) {
                    com.example.core.calendar.CalendarEvents.getEventsForDate(date)
                        .filterNot { it == "جمعه (تعطیل رسمی)" }
                        .filterNot { occ ->
                            !holidayTitle.isNullOrBlank() && occ.replace("(تعطیل رسمی)", "").trim() == holidayTitle.trim()
                        }
                }
                if (dayOccasions.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("day_sheet_occasions"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isOfficialHoliday) colors.holidayBg.copy(alpha = 0.55f) else colors.cardSubtleBg,
                        border = BorderStroke(
                            0.7.dp,
                            if (isOfficialHoliday) colors.holidayBorder else colors.cardBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "مناسبت‌های این روز",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isOfficialHoliday) colors.holiday else colors.textSecondary
                            )
                            dayOccasions.forEach { occasion ->
                                Text(
                                    text = "• $occasion",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = colors.divider, thickness = 0.75.dp)

                // Events Section
                if (totalEvents == 0) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("day_sheet_empty_state"),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.cardSubtleBg,
                        border = BorderStroke(0.75.dp, colors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "هیچ رویدادی برای این تاریخ ثبت نشده است",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "از گزینه‌های زیر برای افزودن رویداد جدید استفاده کنید",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                        }
                    }
                } else {
                    Text(
                        text = "رویدادهای ثبت‌شده",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        overtimes.forEach { ot ->
                            val duration = formatDurationFa(ot.durationMinutes)
                            val timeInfo = if (ot.startTime.isNotBlank() && ot.endTime.isNotBlank()) {
                                "ساعت ${ot.startTime.toPersianDigits()} تا ${ot.endTime.toPersianDigits()}"
                            } else ""
                            DayEventDetailCard(
                                typeLabel = "اضافه‌کاری",
                                title = if (duration.isNotBlank()) "مدت: $duration" else "اضافه‌کاری ثبت‌شده",
                                description = ot.description,
                                extraInfo = timeInfo,
                                icon = Icons.Default.AlarmAdd,
                                accentColor = colors.success,
                                onEdit = {
                                    haptic.performSelectionFeedback()
                                    onEditOvertime(ot)
                                },
                                onDelete = { onDeleteOvertime(ot.id) }
                            )
                        }

                        leaves.forEach { lv ->
                            val typeTitle = if (lv.isHourly) "مرخصی ساعتی" else "مرخصی روزانه"
                            val duration = if (lv.isHourly) formatDurationFa(lv.durationMinutes) else "کل روز"
                            val timeInfo = if (lv.isHourly && lv.startTime.isNotBlank() && lv.endTime.isNotBlank()) {
                                "ساعت ${lv.startTime.toPersianDigits()} تا ${lv.endTime.toPersianDigits()}"
                            } else ""
                            DayEventDetailCard(
                                typeLabel = "مرخصی",
                                title = if (duration.isNotBlank()) "$typeTitle • $duration" else typeTitle,
                                description = lv.description,
                                extraInfo = timeInfo,
                                icon = Icons.Default.EventBusy,
                                accentColor = colors.warning,
                                onEdit = {
                                    haptic.performSelectionFeedback()
                                    onEditLeave(lv)
                                },
                                onDelete = { onDeleteLeave(lv.id) }
                            )
                        }

                        rests.forEach { rst ->
                            val duration = formatDurationFa(rst.durationMinutes)
                            val timeInfo = if (rst.startTime.isNotBlank() && rst.endTime.isNotBlank()) {
                                "ساعت ${rst.startTime.toPersianDigits()} تا ${rst.endTime.toPersianDigits()}"
                            } else ""
                            DayEventDetailCard(
                                typeLabel = "استراحت",
                                title = if (duration.isNotBlank()) "مدت: $duration" else "استراحت روزانه",
                                description = rst.description,
                                extraInfo = timeInfo,
                                icon = Icons.Default.Weekend,
                                accentColor = colors.info,
                                onEdit = onEditRest?.let { editFn ->
                                    {
                                        haptic.performSelectionFeedback()
                                        editFn(rst)
                                    }
                                },
                                onDelete = { onDeleteRest(rst.id) }
                            )
                        }

                        swaps.forEach { sw ->
                            val shiftFlow = if (sw.originalShift.isNotBlank() && sw.newShift.isNotBlank()) {
                                "${sw.originalShift} ← ${sw.newShift}"
                            } else ""
                            val coworkerInfo = buildString {
                                if (sw.coworkerName.isNotBlank()) append("همکار: ${sw.coworkerName}")
                                if (sw.coworkerPhone.isNotBlank()) {
                                    if (isNotEmpty()) append(" • ")
                                    append(sw.coworkerPhone.toPersianDigits())
                                }
                            }
                            DayEventDetailCard(
                                typeLabel = "تعویض شیفت",
                                title = if (shiftFlow.isNotBlank()) shiftFlow else "تعویض شیفت ثبت‌شده",
                                description = sw.description,
                                extraInfo = coworkerInfo,
                                icon = Icons.Default.SwapHoriz,
                                accentColor = colors.violet,
                                onEdit = {
                                    haptic.performSelectionFeedback()
                                    onEditSwap(sw)
                                },
                                onDelete = { onDeleteSwap(sw.id) }
                            )
                        }

                        notes.forEach { nt ->
                            DayEventDetailCard(
                                typeLabel = "یادداشت",
                                title = "یادداشت روزانه",
                                description = nt.text,
                                extraInfo = "",
                                icon = Icons.Default.EditNote,
                                accentColor = colors.chartEvening,
                                onEdit = {
                                    haptic.performSelectionFeedback()
                                    onEditNote(nt)
                                },
                                onDelete = { onDeleteNote(nt) }
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.divider, thickness = 0.75.dp)

                // Add New Event Section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (totalEvents == 0) "افزودن رویداد" else "افزودن رویداد جدید",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SheetAddActionButton(
                            label = "اضافه‌کاری",
                            icon = Icons.Default.AlarmAdd,
                            color = colors.success,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptic.performSelectionFeedback()
                                onAddOvertime()
                            }
                        )
                        SheetAddActionButton(
                            label = "مرخصی",
                            icon = Icons.Default.EventBusy,
                            color = colors.warning,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptic.performSelectionFeedback()
                                onAddLeave()
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SheetAddActionButton(
                            label = "استراحت",
                            icon = Icons.Default.Weekend,
                            color = colors.info,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptic.performSelectionFeedback()
                                onAddRest()
                            }
                        )
                        SheetAddActionButton(
                            label = "تعویض شیفت",
                            icon = Icons.Default.SwapHoriz,
                            color = colors.violet,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptic.performSelectionFeedback()
                                onAddSwap()
                            }
                        )
                    }
                    SheetAddActionButton(
                        label = "یادداشت روزانه",
                        icon = Icons.Default.EditNote,
                        color = colors.chartEvening,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            haptic.performSelectionFeedback()
                            onAddNote()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DayEventDetailCard(
    typeLabel: String,
    title: String,
    description: String,
    extraInfo: String,
    icon: ImageVector,
    accentColor: Color,
    onEdit: (() -> Unit)?,
    onDelete: () -> Unit
) {
    val colors = AppTheme.colors
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteConfirmDialog(
            title = "حذف $typeLabel",
            message = "آیا از حذف این مورد اطمینان دارید؟",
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
        color = accentColor.copy(alpha = if (colors.isDark) 0.13f else 0.07f),
        border = BorderStroke(0.8.dp, accentColor.copy(alpha = if (colors.isDark) 0.34f else 0.24f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(17.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = accentColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                ) {
                    Text(
                        text = typeLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                if (extraInfo.isNotBlank()) {
                    Text(
                        text = extraInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                if (description.isNotBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                if (onEdit != null) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "ویرایش",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "حذف",
                        tint = colors.holiday,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetAddActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = color.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
        border = BorderStroke(0.8.dp, color.copy(alpha = if (colors.isDark) 0.36f else 0.25f))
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
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
