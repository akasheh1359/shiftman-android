package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Subject
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Phone
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.haptic.rememberHapticManager
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftType
import com.example.data.local.entities.CoworkerEntity
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.ui.screens.CoworkerPickerDialog
import com.example.ui.screens.launchCoworkerDialer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppTheme
import com.example.ui.theme.ShiftDayColor
import com.example.ui.theme.ShiftEveningColor
import com.example.ui.theme.ShiftHolidayColor
import com.example.ui.theme.ShiftNightColor
import com.example.ui.theme.ShiftRestColor

/**
 * Bottom action menu to select which operation to perform for a day.
 */
@Composable
fun DayActionMenuDialog(
    date: JalaliDate,
    currentShift: ShiftType = ShiftType.REST,
    onAddOvertime: () -> Unit,
    onAddLeave: () -> Unit,
    onAddRest: () -> Unit,
    onAddSwap: () -> Unit,
    onAddNote: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = true,
            dismissOnBackPress = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = true
                    ) {}, // consume click to prevent auto-close when clicking inside
                shape = RoundedCornerShape(18.dp),
                color = AppTheme.colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, AppTheme.colors.cardBorder)
            ) {
                val colors = AppTheme.colors
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = date.formatPersian(true),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "یکی از عملیات زیر را برای این تاریخ انتخاب نمایید.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }

                    // Divider
                    androidx.compose.material3.HorizontalDivider(
                        color = colors.divider,
                        thickness = 0.75.dp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // Operations List
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActionMenuItem(
                            icon = AppIcons.Overtime,
                            title = "ثبت اضافه کاری",
                            subtitle = "ثبت ساعات اضافه‌کاری قبل، بعد یا روز تعطیل",
                            color = colors.success,
                            onClick = {
                                onDismiss()
                                onAddOvertime()
                            }
                        )
                        ActionMenuItem(
                            icon = AppIcons.Leave,
                            title = "ثبت مرخصی",
                            subtitle = "مرخصی ساعتی یا روزانه با کسر ساعات",
                            color = colors.chartLeave,
                            onClick = {
                                onDismiss()
                                onAddLeave()
                            }
                        )
                        ActionMenuItem(
                            icon = AppIcons.RestDay,
                            title = "ثبت استراحت / آف",
                            subtitle = "تبدیل شیفت کاری به استراحت و عدم حضور",
                            color = colors.info,
                            onClick = {
                                onDismiss()
                                onAddRest()
                            }
                        )
                        ActionMenuItem(
                            icon = AppIcons.SwapShift,
                            title = "تعویض شیفت با همکار",
                            subtitle = "ثبت جابجایی شیفت کاری با هم‌نوبت",
                            color = colors.violet,
                            onClick = {
                                onDismiss()
                                onAddSwap()
                            }
                        )
                        ActionMenuItem(
                            icon = AppIcons.DailyNote,
                            title = "یادداشت روزانه",
                            subtitle = "ثبت رویداد، یادآوری یا شرح وظایف این روز",
                            color = colors.warning,
                            onClick = {
                                onDismiss()
                                onAddNote()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = RoundedCornerShape(12.dp),
        color = colors.cardSubtleBg,
        border = BorderStroke(0.85.dp, colors.cardBorder),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = color.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// 1. OVERTIME REGISTRATION DIALOG (CREATION)
@Composable
fun OvertimeDialog(
    date: JalaliDate,
    isDateEditable: Boolean = true,
    onSave: (OvertimeEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val hapticManager = rememberHapticManager()
    var selectedDate by remember(date) { mutableStateOf(date) }
    var showDatePicker by remember { mutableStateOf(false) }
    var startTime by remember { mutableStateOf("15:00") }
    var endTime by remember { mutableStateOf("19:00") }
    var selectedPresetMinutes by remember { mutableStateOf<Int?>(240) }
    var description by remember { mutableStateOf("") }
    var timeError by remember { mutableStateOf<String?>(null) }

    val durationMinutes = remember(startTime, endTime) {
        calculateMinutesBetween(startTime, endTime)
    }
    val crossesMidnight = remember(startTime, endTime) {
        val s = parseTimeToMinutes(startTime)
        val e = parseTimeToMinutes(endTime)
        s != null && e != null && e < s
    }

    if (showDatePicker) {
        PersianDatePickerDialog(
            initialDate = selectedDate,
            onDateSelected = {
                selectedDate = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = colors.infoBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.MoreTime,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "ثبت اضافه کاری",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "محاسبه دقیق ساعات کاری مضاعف و اضافه کار",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable area
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date selector card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "تاریخ مدنظر:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .then(if (isDateEditable) Modifier.clickable { showDatePicker = true } else Modifier),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.cardSubtleBg,
                                border = BorderStroke(0.85.dp, colors.info.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.infoBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.info,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "${selectedDate.dayOfWeekName} ${selectedDate.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[selectedDate.month - 1]} ${selectedDate.year.toPersianDigits()}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = colors.onInfoBg
                                        )
                                        Text(
                                            text = if (isDateEditable) "انتخاب تاریخ از تقویم بازشونده" else "ثبت برای این تاریخ مشخص",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }

                                    if (isDateEditable) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = colors.info,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Quick preset hours
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "پیش‌فرض‌های سریع:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(1 to "۱ ساعت", 2 to "۲ ساعت", 4 to "۴ ساعت", 8 to "۸ ساعت").forEach { (hrs, label) ->
                                    val presetMinutes = hrs * 60
                                    val isSelected = selectedPresetMinutes == presetMinutes
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) colors.info else colors.infoBg,
                                        border = BorderStroke(
                                            if (isSelected) 1.2.dp else 0.85.dp,
                                            if (isSelected) colors.info else colors.info.copy(alpha = 0.35f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                hapticManager.performSelectionFeedback()
                                                val baseStart = parseTimeToMinutes(startTime) ?: (15 * 60)
                                                startTime = formatMinutesToTime(baseStart)
                                                endTime = formatMinutesToTime(baseStart + presetMinutes)
                                                selectedPresetMinutes = presetMinutes
                                                timeError = null
                                            }
                                            .testTag("overtime_preset_${hrs}h")
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = TextAlign.Center,
                                                color = if (isSelected) com.example.ui.theme.readableOnColor(colors.info) else colors.onInfoBg
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        TimePickerSpinner(
                            initialTime = startTime,
                            label = "ساعت شروع",
                            testTag = "overtime_start_time_btn",
                            onTimeSelected = { newStart ->
                                startTime = newStart
                                selectedPresetMinutes?.let { presetMin ->
                                    val startMin = parseTimeToMinutes(newStart)
                                    if (startMin != null) {
                                        endTime = formatMinutesToTime(startMin + presetMin)
                                    }
                                }
                                timeError = null
                            }
                        )

                        TimePickerSpinner(
                            initialTime = endTime,
                            label = "ساعت پایان",
                            testTag = "overtime_end_time_btn",
                            onTimeSelected = { newEnd ->
                                endTime = newEnd
                                val newDuration = calculateMinutesBetween(startTime, newEnd)
                                selectedPresetMinutes = listOf(60, 120, 240, 480).firstOrNull { it == newDuration }
                                timeError = null
                            }
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (durationMinutes > 0) colors.successBg else colors.dangerBg,
                            border = BorderStroke(
                                0.85.dp,
                                if (durationMinutes > 0) colors.success.copy(alpha = 0.4f) else colors.danger.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val hours = durationMinutes / 60
                            val minutes = durationMinutes % 60
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "مدت زمان اضافه‌کاری:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${hours.toPersianDigits()}:${"%02d".format(minutes).toPersianDigits()} ساعت",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (durationMinutes > 0) colors.onSuccessBg else colors.danger,
                                        modifier = Modifier.testTag("overtime_duration_text")
                                    )
                                }
                                if (crossesMidnight) {
                                    Text(
                                        text = "عبور از نیمه‌شب (تا روز بعد محاسبه شد)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.info,
                                        modifier = Modifier.testTag("overtime_midnight_badge")
                                    )
                                }
                            }
                        }

                        if (timeError != null) {
                            Text(
                                text = timeError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("توضیحات (اختیاری)") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Action buttons at the bottom
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = {
                                if (durationMinutes <= 0) {
                                    hapticManager.performErrorFeedback()
                                    timeError = "ساعت پایان باید با ساعت شروع متفاوت باشد"
                                    return@Button
                                }
                                hapticManager.performSuccessFeedback()
                                onSave(
                                    OvertimeEntity(
                                        id = 0,
                                        date = selectedDate.toIsoString(),
                                        startTime = startTime,
                                        endTime = endTime,
                                        durationMinutes = durationMinutes,
                                        description = description.trim()
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("save_overtime_btn"),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("ذخیره اضافه‌کاری", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// REUSABLE CONFIRM DELETE DIALOG (Centered, Compact & Professional)
// =========================================================================
@Composable
fun DeleteConfirmDialog(
    title: String = "حذف عملیات",
    message: String = "آیا از حذف این مورد اطمینان دارید؟",
    confirmButtonText: String = "بله، حذف شود",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val hapticManager = rememberHapticManager()
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .widthIn(min = 280.dp, max = 336.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = false) {}, // Consume clicks inside dialog
                shape = RoundedCornerShape(16.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Circular Warning / Delete icon
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.dangerBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = colors.danger,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Buttons row with accessible rounded buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                hapticManager.performErrorFeedback()
                                onConfirm()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.danger,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = confirmButtonText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.85.dp, colors.cardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = colors.textSecondary
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "انصراف",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

// 1B. OVERTIME EDIT DIALOG (SEPARATE DIALOG FOR EDITING)
@Composable
fun OvertimeEditDialog(
    date: JalaliDate,
    existing: OvertimeEntity,
    onSave: (OvertimeEntity) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val hapticManager = rememberHapticManager()
    var startTime by remember(existing) { mutableStateOf(existing.startTime) }
    var endTime by remember(existing) { mutableStateOf(existing.endTime) }
    var selectedPresetMinutes by remember(existing) {
        val d = calculateMinutesBetween(existing.startTime, existing.endTime)
        mutableStateOf(listOf(60, 120, 240, 480).firstOrNull { it == d })
    }
    var description by remember(existing) { mutableStateOf(existing.description) }
    var timeError by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteConfirmDialog(
            title = "حذف اضافه‌کاری",
            message = "آیا از حذف این ساعت اضافه‌کاری ثبت‌شده اطمینان دارید؟",
            onConfirm = {
                hapticManager.performErrorFeedback()
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = {
                hapticManager.performButtonFeedback()
                showDeleteConfirm = false
            }
        )
    }

    val durationMinutes = remember(startTime, endTime) {
        calculateMinutesBetween(startTime, endTime)
    }
    val crossesMidnight = remember(startTime, endTime) {
        val s = parseTimeToMinutes(startTime)
        val e = parseTimeToMinutes(endTime)
        s != null && e != null && e < s
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = colors.infoBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.MoreTime,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "ویرایش اضافه کاری",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "تغییر ساعات یا مشخصات اضافه کاری",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable area
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "تاریخ ثبت‌شده:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.cardSubtleBg,
                                border = BorderStroke(0.85.dp, colors.info.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.infoBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.info,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "${date.dayOfWeekName} ${date.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[date.month - 1]} ${date.year.toPersianDigits()}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = colors.onInfoBg
                                        )
                                        Text(
                                            text = "تاریخ این عملیات",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(1 to "۱ ساعت", 2 to "۲ ساعت", 4 to "۴ ساعت", 8 to "۸ ساعت").forEach { (hrs, label) ->
                                val presetMinutes = hrs * 60
                                val isSelected = selectedPresetMinutes == presetMinutes
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) colors.info else colors.infoBg,
                                    border = BorderStroke(
                                        if (isSelected) 1.2.dp else 0.85.dp,
                                        if (isSelected) colors.info else colors.info.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            hapticManager.performSelectionFeedback()
                                            val baseStart = parseTimeToMinutes(startTime) ?: (15 * 60)
                                            startTime = formatMinutesToTime(baseStart)
                                            endTime = formatMinutesToTime(baseStart + presetMinutes)
                                            selectedPresetMinutes = presetMinutes
                                            timeError = null
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) com.example.ui.theme.readableOnColor(colors.info) else colors.onInfoBg
                                        )
                                    }
                                }
                            }
                        }

                        TimePickerSpinner(
                            initialTime = startTime,
                            label = "ساعت شروع",
                            onTimeSelected = { newStart ->
                                startTime = newStart
                                selectedPresetMinutes?.let { presetMin ->
                                    val startMin = parseTimeToMinutes(newStart)
                                    if (startMin != null) {
                                        endTime = formatMinutesToTime(startMin + presetMin)
                                    }
                                }
                                timeError = null
                            }
                        )

                        TimePickerSpinner(
                            initialTime = endTime,
                            label = "ساعت پایان",
                            onTimeSelected = { newEnd ->
                                endTime = newEnd
                                val newDuration = calculateMinutesBetween(startTime, newEnd)
                                selectedPresetMinutes = listOf(60, 120, 240, 480).firstOrNull { it == newDuration }
                                timeError = null
                            }
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (durationMinutes > 0) colors.successBg else colors.dangerBg,
                            border = BorderStroke(
                                0.85.dp,
                                if (durationMinutes > 0) colors.success.copy(alpha = 0.4f) else colors.danger.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val hours = durationMinutes / 60
                            val minutes = durationMinutes % 60
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "مدت زمان اضافه‌کاری:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${hours.toPersianDigits()}:${"%02d".format(minutes).toPersianDigits()} ساعت",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (durationMinutes > 0) colors.onSuccessBg else colors.danger
                                    )
                                }
                                if (crossesMidnight) {
                                    Text(
                                        text = "عبور از نیمه‌شب (تا روز بعد محاسبه شد)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.info
                                    )
                                }
                            }
                        }

                        if (timeError != null) {
                            Text(
                                text = timeError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("توضیحات (اختیاری)") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Action buttons at the bottom
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                showDeleteConfirm = true
                            },
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("حذف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = {
                                if (durationMinutes <= 0) {
                                    hapticManager.performErrorFeedback()
                                    timeError = "ساعت پایان باید با ساعت شروع متفاوت باشد"
                                    return@Button
                                }
                                hapticManager.performSuccessFeedback()
                                onSave(
                                    OvertimeEntity(
                                        id = existing.id,
                                        date = existing.date,
                                        startTime = startTime,
                                        endTime = endTime,
                                        durationMinutes = durationMinutes,
                                        description = description.trim(),
                                        patternId = existing.patternId
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1.35f)
                                .heightIn(min = 48.dp)
                                .testTag("save_overtime_edit_btn"),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("ثبت تغییرات", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

// 2. LEAVE REGISTRATION DIALOG (CREATION)
@Composable
fun LeaveDialog(
    date: JalaliDate,
    isDateEditable: Boolean = true,
    onSave: (LeaveEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val hapticManager = rememberHapticManager()
    var selectedDate by remember(date) { mutableStateOf(date) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isHourly by remember { mutableStateOf(true) }
    var startTime by remember { mutableStateOf("08:00") }
    var endTime by remember { mutableStateOf("12:00") }
    var description by remember { mutableStateOf("") }

    val durationMinutes = remember(isHourly, startTime, endTime) {
        if (isHourly) calculateMinutesBetween(startTime, endTime) else 480 // 8 hours for full day
    }

    if (showDatePicker) {
        PersianDatePickerDialog(
            initialDate = selectedDate,
            onDateSelected = {
                selectedDate = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = colors.successBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.EventBusy,
                                    contentDescription = null,
                                    tint = colors.success,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "ثبت مرخصی",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "ثبت و مدیریت انواع مرخصی ساعتی یا روزانه",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable area
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date selector card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.success,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "تاریخ مدنظر:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .then(if (isDateEditable) Modifier.clickable { showDatePicker = true } else Modifier),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.cardSubtleBg,
                                border = BorderStroke(0.85.dp, colors.success.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.successBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.success,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "${selectedDate.dayOfWeekName} ${selectedDate.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[selectedDate.month - 1]} ${selectedDate.year.toPersianDigits()}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = colors.onSuccessBg
                                        )
                                        Text(
                                            text = if (isDateEditable) "انتخاب تاریخ از تقویم بازشونده" else "ثبت برای این تاریخ مشخص",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }

                                    if (isDateEditable) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = colors.success,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Leave type selector (hourly vs daily)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = colors.success,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "نوع مرخصی:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isHourly) colors.successBg else colors.cardSubtleBg,
                                    border = BorderStroke(
                                        if (isHourly) 1.25.dp else 0.85.dp,
                                        if (isHourly) colors.success else colors.cardBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clickable { isHourly = true }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "مرخصی ساعتی",
                                            fontSize = 12.sp,
                                            fontWeight = if (isHourly) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (isHourly) colors.onSuccessBg else colors.textSecondary
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (!isHourly) colors.successBg else colors.cardSubtleBg,
                                    border = BorderStroke(
                                        if (!isHourly) 1.25.dp else 0.85.dp,
                                        if (!isHourly) colors.success else colors.cardBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clickable { isHourly = false }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "مرخصی روزانه",
                                            fontSize = 12.sp,
                                            fontWeight = if (!isHourly) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (!isHourly) colors.onSuccessBg else colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        if (isHourly) {
                            TimePickerSpinner(
                                initialTime = startTime,
                                label = "از ساعت",
                                onTimeSelected = { startTime = it }
                            )
                            TimePickerSpinner(
                                initialTime = endTime,
                                label = "تا ساعت",
                                onTimeSelected = { endTime = it }
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.warningBg,
                            border = BorderStroke(0.85.dp, colors.warning.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val hours = durationMinutes / 60
                            val minutes = durationMinutes % 60
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "کسر کار مرخصی:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isHourly) "${hours.toPersianDigits()}:${"%02d".format(minutes).toPersianDigits()} ساعت" else "۱ روز کامل کاری",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onWarningBg
                                )
                            }
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("نوع مرخصی / توضیحات (استحقاقی، استعلاجی...)") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Action buttons at the bottom
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = {
                                hapticManager.performSuccessFeedback()
                                onSave(
                                    LeaveEntity(
                                        id = 0,
                                        date = selectedDate.toIsoString(),
                                        isHourly = isHourly,
                                        startTime = if (isHourly) startTime else "00:00",
                                        endTime = if (isHourly) endTime else "23:59",
                                        durationMinutes = durationMinutes,
                                        description = description.trim()
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("save_leave_btn"),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("ذخیره مرخصی", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

// 2B. LEAVE EDIT DIALOG (SEPARATE DIALOG FOR EDITING)
@Composable
fun LeaveEditDialog(
    date: JalaliDate,
    existing: LeaveEntity,
    onSave: (LeaveEntity) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val hapticManager = rememberHapticManager()
    var isHourly by remember { mutableStateOf(existing.isHourly) }
    var startTime by remember { mutableStateOf(existing.startTime) }
    var endTime by remember { mutableStateOf(existing.endTime) }
    var description by remember { mutableStateOf(existing.description) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteConfirmDialog(
            title = "حذف مرخصی",
            message = "آیا از حذف این مرخصی ثبت‌شده اطمینان دارید؟",
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    val durationMinutes = remember(isHourly, startTime, endTime) {
        if (isHourly) calculateMinutesBetween(startTime, endTime) else 480 // 8 hours for full day
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = colors.successBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.EventBusy,
                                    contentDescription = null,
                                    tint = colors.success,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "ویرایش مرخصی",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "تغییر نوع یا مشخصات مرخصی",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable area
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.success,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "تاریخ ثبت‌شده:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.cardSubtleBg,
                                border = BorderStroke(0.85.dp, colors.success.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.successBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.success,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "${date.dayOfWeekName} ${date.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[date.month - 1]} ${date.year.toPersianDigits()}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = colors.onSuccessBg
                                        )
                                        Text(
                                            text = "تاریخ این مرخصی",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        // Leave type selector (hourly vs daily)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = colors.success,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "نوع مرخصی:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isHourly) colors.successBg else colors.cardSubtleBg,
                                    border = BorderStroke(
                                        if (isHourly) 1.25.dp else 0.85.dp,
                                        if (isHourly) colors.success else colors.cardBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clickable { isHourly = true }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "مرخصی ساعتی",
                                            fontSize = 12.sp,
                                            fontWeight = if (isHourly) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (isHourly) colors.onSuccessBg else colors.textSecondary
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (!isHourly) colors.successBg else colors.cardSubtleBg,
                                    border = BorderStroke(
                                        if (!isHourly) 1.25.dp else 0.85.dp,
                                        if (!isHourly) colors.success else colors.cardBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clickable { isHourly = false }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "مرخصی روزانه",
                                            fontSize = 12.sp,
                                            fontWeight = if (!isHourly) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (!isHourly) colors.onSuccessBg else colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        if (isHourly) {
                            TimePickerSpinner(
                                initialTime = startTime,
                                label = "از ساعت",
                                onTimeSelected = { startTime = it }
                            )
                            TimePickerSpinner(
                                initialTime = endTime,
                                label = "تا ساعت",
                                onTimeSelected = { endTime = it }
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.warningBg,
                            border = BorderStroke(0.85.dp, colors.warning.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val hours = durationMinutes / 60
                            val minutes = durationMinutes % 60
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "کسر کار مرخصی:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (isHourly) "${hours.toPersianDigits()}:${"%02d".format(minutes).toPersianDigits()} ساعت" else "۱ روز کامل کاری",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onWarningBg
                                )
                            }
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("نوع مرخصی / توضیحات (استحقاقی، استعلاجی...)") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Action buttons at the bottom
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("حذف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = {
                                hapticManager.performSuccessFeedback()
                                onSave(
                                    LeaveEntity(
                                        id = existing.id,
                                        date = existing.date,
                                        isHourly = isHourly,
                                        startTime = if (isHourly) startTime else "00:00",
                                        endTime = if (isHourly) endTime else "23:59",
                                        durationMinutes = durationMinutes,
                                        description = description.trim(),
                                        patternId = existing.patternId
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1.35f)
                                .heightIn(min = 48.dp)
                                .testTag("save_leave_edit_btn"),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("ثبت تغییرات", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

// 3. REST REGISTRATION DIALOG (CREATION)
@Composable
fun RestDialog(
    date: JalaliDate,
    isDateEditable: Boolean = true,
    onSave: (RestEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val hapticManager = rememberHapticManager()
    var selectedDate by remember(date) { mutableStateOf(date) }
    var showDatePicker by remember { mutableStateOf(false) }
    var startTime by remember { mutableStateOf("00:00") }
    var endTime by remember { mutableStateOf("23:59") }
    var description by remember { mutableStateOf("") }

    if (showDatePicker) {
        PersianDatePickerDialog(
            initialDate = selectedDate,
            onDateSelected = {
                selectedDate = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = colors.infoBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Bedtime,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "ثبت استراحت / آف",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "ثبت روزهای استراحت یا عدم حضور مقرر",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable area
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date selector card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "تاریخ مدنظر:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .then(if (isDateEditable) Modifier.clickable { showDatePicker = true } else Modifier),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.cardSubtleBg,
                                border = BorderStroke(0.85.dp, colors.info.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.infoBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.info,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "${selectedDate.dayOfWeekName} ${selectedDate.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[selectedDate.month - 1]} ${selectedDate.year.toPersianDigits()}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = colors.onInfoBg
                                        )
                                        Text(
                                            text = if (isDateEditable) "انتخاب تاریخ از تقویم بازشونده" else "ثبت برای این تاریخ مشخص",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }

                                    if (isDateEditable) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = colors.info,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.infoBg,
                            border = BorderStroke(0.85.dp, colors.info.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bedtime,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "با ثبت این گزینه، این روز به عنوان استراحت لحاظ می‌شود.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onInfoBg,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        TimePickerSpinner(
                            initialTime = startTime,
                            label = "از ساعت",
                            onTimeSelected = { startTime = it }
                        )

                        TimePickerSpinner(
                            initialTime = endTime,
                            label = "تا ساعت",
                            onTimeSelected = { endTime = it }
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("علت یا توضیحات استراحت (اختیاری)") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Action buttons at the bottom
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = {
                                hapticManager.performSuccessFeedback()
                                val minutes = calculateMinutesBetween(startTime, endTime)
                                onSave(
                                    RestEntity(
                                        id = 0,
                                        date = selectedDate.toIsoString(),
                                        startTime = startTime,
                                        endTime = endTime,
                                        durationMinutes = minutes,
                                        description = description.trim()
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("save_rest_btn"),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("ذخیره استراحت", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

// 3B. REST EDIT DIALOG (SEPARATE DIALOG FOR EDITING)
@Composable
fun RestEditDialog(
    date: JalaliDate,
    existing: RestEntity,
    onSave: (RestEntity) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val hapticManager = rememberHapticManager()
    var startTime by remember { mutableStateOf(existing.startTime) }
    var endTime by remember { mutableStateOf(existing.endTime) }
    var description by remember { mutableStateOf(existing.description) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteConfirmDialog(
            title = "حذف استراحت",
            message = "آیا از حذف استراحت ثبت‌شده اطمینان دارید؟",
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = colors.infoBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Bedtime,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "ویرایش استراحت / آف",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "تغییر ساعات یا مشخصات استراحت مقرر",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable area
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.info,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "تاریخ ثبت‌شده:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.cardSubtleBg,
                                border = BorderStroke(0.85.dp, colors.info.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.infoBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.info,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "${date.dayOfWeekName} ${date.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[date.month - 1]} ${date.year.toPersianDigits()}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = colors.onInfoBg
                                        )
                                        Text(
                                            text = "تاریخ این استراحت",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        TimePickerSpinner(
                            initialTime = startTime,
                            label = "از ساعت",
                            onTimeSelected = { startTime = it }
                        )

                        TimePickerSpinner(
                            initialTime = endTime,
                            label = "تا ساعت",
                            onTimeSelected = { endTime = it }
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("علت یا توضیحات استراحت (اختیاری)") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Action buttons at the bottom
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("حذف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = {
                                hapticManager.performSuccessFeedback()
                                val minutes = calculateMinutesBetween(startTime, endTime)
                                onSave(
                                    RestEntity(
                                        id = existing.id,
                                        date = existing.date,
                                        startTime = startTime,
                                        endTime = endTime,
                                        durationMinutes = minutes,
                                        description = description.trim(),
                                        patternId = existing.patternId
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1.35f)
                                .heightIn(min = 48.dp)
                                .testTag("save_rest_edit_btn"),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("ثبت تغییرات", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

// 4. SHIFT SWAP REGISTRATION DIALOG (CREATION)
private data class SwapShiftCardItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
private fun rememberSwapShiftOptionsList(): List<SwapShiftCardItem> {
    val c = AppTheme.colors
    return remember(c) {
        listOf(
            SwapShiftCardItem("شیفت صبح", "۸ ساعت", Icons.Default.WbSunny, c.info),
            SwapShiftCardItem("شیفت عصر", "۸ ساعت", Icons.Default.WbTwilight, c.warning),
            SwapShiftCardItem("شیفت شب", "۸ ساعت", Icons.Default.Bedtime, c.violet),
            SwapShiftCardItem("شیفت ۲۴ ساعته", "۲۴ ساعت", Icons.Default.AccessTime, c.secondaryAccent),
            SwapShiftCardItem("استراحت / آف", "عدم حضور", Icons.Default.Weekend, c.success),
            SwapShiftCardItem("شیفت اضافه کاری", "۸ ساعت", Icons.Default.AlarmAdd, c.danger)
        )
    }
}

@Composable
fun ShiftSwapDialog(
    date: JalaliDate,
    currentShift: ShiftType,
    isDateEditable: Boolean = true,
    coworkers: List<CoworkerEntity> = emptyList(),
    onQuickAddCoworker: (CoworkerEntity, (CoworkerEntity) -> Unit) -> Unit = { c, cb -> cb(c) },
    onSave: (ShiftSwapEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hapticManager = rememberHapticManager()
    var selectedDate by remember(date) { mutableStateOf(date) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showCoworkerPicker by remember { mutableStateOf(false) }
    var selectedShiftTitle by remember {
        mutableStateOf(
            when (currentShift.category) {
                ShiftCategory.DAY -> "شیفت عصر"
                ShiftCategory.EVENING -> "شیفت شب"
                ShiftCategory.NIGHT -> "استراحت / آف"
                ShiftCategory.REST -> "شیفت صبح"
            }
        )
    }
    var coworkerName by remember { mutableStateOf("") }
    var coworkerPhone by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    if (showDatePicker) {
        PersianDatePickerDialog(
            initialDate = selectedDate,
            onDateSelected = { newDate ->
                selectedDate = newDate
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showCoworkerPicker) {
        CoworkerPickerDialog(
            coworkers = coworkers,
            selectedName = coworkerName,
            onSelect = { selected ->
                coworkerName = selected.fullName
                coworkerPhone = selected.phone
                showCoworkerPicker = false
            },
            onQuickAddCoworker = onQuickAddCoworker,
            onDismiss = { showCoworkerPicker = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = colors.warningBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null,
                                    tint = colors.warning,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "ثبت جابجایی یا تغییر شیفت",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "تعیین شیفت جایگزین یا جابجایی با همکار",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable content area
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date selector card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.warning,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "تاریخ مدنظر:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .then(if (isDateEditable) Modifier.clickable { showDatePicker = true } else Modifier),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.cardSubtleBg,
                                border = BorderStroke(0.85.dp, colors.warning.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.warningBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.warning,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "${selectedDate.dayOfWeekName} ${selectedDate.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[selectedDate.month - 1]} ${selectedDate.year.toPersianDigits()}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.5.sp,
                                            color = colors.onWarningBg
                                        )
                                        Text(
                                            text = if (isDateEditable) "انتخاب تاریخ از تقویم بازشونده" else "ثبت برای این تاریخ مشخص",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }

                                    if (isDateEditable) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = colors.warning,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Shift selector grid (2 columns)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = colors.warning,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "انتخاب شیفت جایگزین این روز:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            for (rowIdx in 0 until 3) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (colIdx in 0 until 2) {
                                        val opt = rememberSwapShiftOptionsList()[rowIdx * 2 + colIdx]
                                        val isSelected = selectedShiftTitle == opt.title
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 56.dp)
                                                .clickable { selectedShiftTitle = opt.title },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) opt.color.copy(alpha = if (colors.isDark) 0.18f else 0.10f) else colors.cardSubtleBg,
                                            border = if (isSelected) BorderStroke(1.5.dp, opt.color) else BorderStroke(0.85.dp, colors.cardBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Surface(
                                                        modifier = Modifier.size(32.dp),
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = opt.color.copy(alpha = if (colors.isDark) 0.22f else 0.15f)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = opt.icon,
                                                                contentDescription = null,
                                                                tint = opt.color,
                                                                modifier = Modifier.size(17.dp)
                                                            )
                                                        }
                                                    }
                                                    Column {
                                                        Text(
                                                            text = opt.title,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp,
                                                            color = colors.textPrimary,
                                                            maxLines = 1
                                                        )
                                                        Text(
                                                            text = opt.subtitle,
                                                            fontSize = 10.sp,
                                                            color = colors.textSecondary
                                                        )
                                                    }
                                                }

                                                if (isSelected) {
                                                    Surface(
                                                        modifier = Modifier.size(18.dp),
                                                        shape = CircleShape,
                                                        color = opt.color
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = com.example.ui.theme.readableOnColor(opt.color),
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (rowIdx < 2) {
                                    Spacer(modifier = Modifier.height(7.dp))
                                }
                            }
                        }

                        // Coworker searchable picker field
                        Surface(
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                showCoworkerPicker = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.cardSubtleBg,
                            border = BorderStroke(
                                0.85.dp,
                                if (coworkerName.isNotBlank()) colors.warning.copy(alpha = 0.6f) else colors.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("swap_coworker_picker_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.warningBg
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (coworkerName.isBlank()) Icons.Default.Group else Icons.Default.Person,
                                            contentDescription = null,
                                            tint = colors.warning,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (coworkerName.isBlank()) "انتخاب همکار از فهرست" else coworkerName,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp,
                                        color = if (coworkerName.isBlank()) colors.textSecondary else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (coworkerPhone.isNotBlank()) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = coworkerPhone.toPersianDigits(),
                                                fontSize = 11.sp,
                                                color = colors.textSecondary
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "جستجو یا ثبت سریع همکار جدید",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                                if (coworkerPhone.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            hapticManager.performButtonFeedback()
                                            launchCoworkerDialer(context, coworkerPhone)
                                        },
                                        modifier = Modifier.testTag("swap_coworker_call_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = "تماس با همکار",
                                            tint = colors.warning,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (coworkerName.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            hapticManager.performSelectionFeedback()
                                            coworkerName = ""
                                            coworkerPhone = ""
                                        },
                                        modifier = Modifier.testTag("swap_coworker_clear_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "پاک کردن همکار",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = colors.warning,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Description
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = { Text("علت یا توضیحات جابجایی (اختیاری)", fontSize = 12.5.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Subject,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    // Action buttons
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, maxLines = 1, softWrap = false)
                        }

                        Button(
                            onClick = {
                                hapticManager.performSuccessFeedback()
                                onSave(
                                    ShiftSwapEntity(
                                        id = 0,
                                        date = selectedDate.toIsoString(),
                                        originalShift = currentShift.title,
                                        newShift = selectedShiftTitle,
                                        coworkerName = coworkerName.ifBlank { "همکار" },
                                        coworkerPhone = coworkerPhone.trim(),
                                        description = description.trim()
                                    )
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("save_shift_swap_btn"),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("ثبت جابجایی", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

// 4B. SHIFT SWAP EDIT DIALOG
@Composable
fun ShiftSwapEditDialog(
    date: JalaliDate,
    currentShift: ShiftType,
    existing: ShiftSwapEntity,
    coworkers: List<CoworkerEntity> = emptyList(),
    onQuickAddCoworker: (CoworkerEntity, (CoworkerEntity) -> Unit) -> Unit = { c, cb -> cb(c) },
    onSave: (ShiftSwapEntity) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hapticManager = rememberHapticManager()
    var selectedDate by remember(existing) {
        mutableStateOf(
            try { JalaliDate.fromIsoString(existing.date) } catch (e: Exception) { date }
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showCoworkerPicker by remember { mutableStateOf(false) }
    var selectedShiftTitle by remember(existing) { mutableStateOf(existing.newShift) }
    var coworkerName by remember(existing) { mutableStateOf(existing.coworkerName) }
    var coworkerPhone by remember(existing) { mutableStateOf(existing.coworkerPhone) }
    var description by remember(existing) { mutableStateOf(existing.description) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteConfirmDialog(
            title = "حذف جابجایی شیفت",
            message = "آیا از حذف این جابجایی شیفت ثبت‌شده اطمینان دارید؟",
            onConfirm = {
                hapticManager.performErrorFeedback()
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = {
                hapticManager.performButtonFeedback()
                showDeleteConfirm = false
            }
        )
    }

    if (showDatePicker) {
        PersianDatePickerDialog(
            initialDate = selectedDate,
            onDateSelected = { newDate ->
                selectedDate = newDate
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showCoworkerPicker) {
        CoworkerPickerDialog(
            coworkers = coworkers,
            selectedName = coworkerName,
            onSelect = { selected ->
                coworkerName = selected.fullName
                coworkerPhone = selected.phone
                showCoworkerPicker = false
            },
            onQuickAddCoworker = onQuickAddCoworker,
            onDismiss = { showCoworkerPicker = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = colors.warningBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null,
                                    tint = colors.warning,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "ویرایش جابجایی یا تغییر شیفت",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "تغییر اطلاعات شیفت جایگزین یا همکار",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable content area
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date selector card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.warning,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "تاریخ مدنظر:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .clickable { showDatePicker = true },
                                shape = RoundedCornerShape(12.dp),
                                color = colors.cardSubtleBg,
                                border = BorderStroke(0.85.dp, colors.warning.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.warningBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.warning,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "${selectedDate.dayOfWeekName} ${selectedDate.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[selectedDate.month - 1]} ${selectedDate.year.toPersianDigits()}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.5.sp,
                                            color = colors.onWarningBg
                                        )
                                        Text(
                                            text = "انتخاب تاریخ از تقویم بازشونده",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = colors.warning,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Shift selector grid (2 columns)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = colors.warning,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "انتخاب شیفت جایگزین این روز:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            for (rowIdx in 0 until 3) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (colIdx in 0 until 2) {
                                        val opt = rememberSwapShiftOptionsList()[rowIdx * 2 + colIdx]
                                        val isSelected = selectedShiftTitle == opt.title
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 56.dp)
                                                .clickable { selectedShiftTitle = opt.title },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) opt.color.copy(alpha = if (colors.isDark) 0.18f else 0.10f) else colors.cardSubtleBg,
                                            border = if (isSelected) BorderStroke(1.5.dp, opt.color) else BorderStroke(0.85.dp, colors.cardBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Surface(
                                                        modifier = Modifier.size(32.dp),
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = opt.color.copy(alpha = if (colors.isDark) 0.22f else 0.15f)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = opt.icon,
                                                                contentDescription = null,
                                                                tint = opt.color,
                                                                modifier = Modifier.size(17.dp)
                                                            )
                                                        }
                                                    }
                                                    Column {
                                                        Text(
                                                            text = opt.title,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp,
                                                            color = colors.textPrimary,
                                                            maxLines = 1
                                                        )
                                                        Text(
                                                            text = opt.subtitle,
                                                            fontSize = 10.sp,
                                                            color = colors.textSecondary
                                                        )
                                                    }
                                                }

                                                if (isSelected) {
                                                    Surface(
                                                        modifier = Modifier.size(18.dp),
                                                        shape = CircleShape,
                                                        color = opt.color
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = com.example.ui.theme.readableOnColor(opt.color),
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (rowIdx < 2) {
                                    Spacer(modifier = Modifier.height(7.dp))
                                }
                            }
                        }

                        // Coworker searchable picker field
                        Surface(
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                showCoworkerPicker = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.cardSubtleBg,
                            border = BorderStroke(
                                0.85.dp,
                                if (coworkerName.isNotBlank()) colors.warning.copy(alpha = 0.6f) else colors.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("swap_edit_coworker_picker_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.warningBg
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (coworkerName.isBlank()) Icons.Default.Group else Icons.Default.Person,
                                            contentDescription = null,
                                            tint = colors.warning,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (coworkerName.isBlank()) "انتخاب همکار از فهرست" else coworkerName,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp,
                                        color = if (coworkerName.isBlank()) colors.textSecondary else colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (coworkerPhone.isNotBlank()) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            Text(
                                                text = coworkerPhone.toPersianDigits(),
                                                fontSize = 11.sp,
                                                color = colors.textSecondary
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "جستجو یا ثبت سریع همکار جدید",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                                if (coworkerPhone.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            hapticManager.performButtonFeedback()
                                            launchCoworkerDialer(context, coworkerPhone)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = "تماس با همکار",
                                            tint = colors.warning,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (coworkerName.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            hapticManager.performSelectionFeedback()
                                            coworkerName = ""
                                            coworkerPhone = ""
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "پاک کردن همکار",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = colors.warning,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Description
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = { Text("علت یا توضیحات جابجایی (اختیاری)", fontSize = 12.5.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Subject,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    // Action buttons
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                showDeleteConfirm = true
                            },
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("حذف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }

                        Button(
                            onClick = {
                                hapticManager.performSuccessFeedback()
                                onSave(
                                    ShiftSwapEntity(
                                        id = existing.id,
                                        date = selectedDate.toIsoString(),
                                        originalShift = existing.originalShift,
                                        newShift = selectedShiftTitle,
                                        coworkerName = coworkerName.ifBlank { "همکار" },
                                        coworkerPhone = coworkerPhone.trim(),
                                        description = description.trim(),
                                        patternId = existing.patternId
                                    )
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.weight(1.35f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("ثبت تغییرات", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

// 5. DAILY NOTE REGISTRATION DIALOG (CREATION)
@Composable
fun DailyNoteDialog(
    date: JalaliDate,
    isDateEditable: Boolean = true,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val hapticManager = rememberHapticManager()
    var selectedDate by remember(date) { mutableStateOf(date) }
    var showDatePicker by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }

    if (showDatePicker) {
        PersianDatePickerDialog(
            initialDate = selectedDate,
            onDateSelected = {
                selectedDate = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = colors.violetBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.EditNote,
                                    contentDescription = null,
                                    tint = colors.violet,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "یادداشت روزانه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "ثبت رویداد یا یادآوری برای این روز",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable area
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date selector card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.violet,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "تاریخ مدنظر:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .then(if (isDateEditable) Modifier.clickable { showDatePicker = true } else Modifier),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.cardSubtleBg,
                                border = BorderStroke(0.85.dp, colors.violet.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.violetBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.violet,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "${selectedDate.dayOfWeekName} ${selectedDate.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[selectedDate.month - 1]} ${selectedDate.year.toPersianDigits()}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = colors.onVioletBg
                                        )
                                        Text(
                                            text = if (isDateEditable) "انتخاب تاریخ از تقویم بازشونده" else "ثبت برای این تاریخ مشخص",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }

                                    if (isDateEditable) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = colors.violet,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("متن یادداشت، رویداد، شیفت کاری یا کارهای روزانه...") },
                            minLines = 4,
                            maxLines = 8,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Action buttons at the bottom
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = {
                                hapticManager.performSuccessFeedback()
                                onSave(selectedDate.toIsoString(), noteText.trim())
                            },
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("save_daily_note_btn"),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("ذخیره یادداشت", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

// 5B. DAILY NOTE EDIT DIALOG (SEPARATE DIALOG FOR EDITING)
@Composable
fun DailyNoteEditDialog(
    date: JalaliDate,
    existingNote: String,
    onSave: (String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val hapticManager = rememberHapticManager()
    var noteText by remember { mutableStateOf(existingNote) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        DeleteConfirmDialog(
            title = "حذف یادداشت",
            message = "آیا از حذف این یادداشت اطمینان دارید؟",
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismiss)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            val colors = AppTheme.colors
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click
                shape = RoundedCornerShape(18.dp),
                color = colors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = colors.violetBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.EditNote,
                                    contentDescription = null,
                                    tint = colors.violet,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "ویرایش یادداشت روزانه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "تغییر یا تکمیل متن یادداشت",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    androidx.compose.material3.HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Scrollable area
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date card
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = colors.violet,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "تاریخ ثبت‌شده:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.cardSubtleBg,
                                border = BorderStroke(0.85.dp, colors.violet.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.violetBg
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = colors.violet,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "${date.dayOfWeekName} ${date.day.toPersianDigits()} ${JalaliDate.MONTH_NAMES[date.month - 1]} ${date.year.toPersianDigits()}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = colors.onVioletBg
                                        )
                                        Text(
                                            text = "تاریخ این یادداشت",
                                            fontSize = 10.5.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("متن یادداشت، رویداد، شیفت کاری یا کارهای روزانه...") },
                            minLines = 4,
                            maxLines = 8,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Action buttons at the bottom
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("حذف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = {
                                hapticManager.performButtonFeedback()
                                onDismiss()
                            },
                            modifier = Modifier.weight(0.9f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("انصراف", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = {
                                hapticManager.performSuccessFeedback()
                                onSave(noteText.trim())
                            },
                            modifier = Modifier
                                .weight(1.35f)
                                .heightIn(min = 48.dp)
                                .testTag("save_daily_note_edit_btn"),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("ثبت تغییرات", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

private fun calculateMinutesBetween(start: String, end: String): Int {
    return calculateDurationMinutesSafe(start, end)
}
