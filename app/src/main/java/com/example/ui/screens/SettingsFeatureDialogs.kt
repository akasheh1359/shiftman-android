package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.SaveAs
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewWeek
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.backup.BackupRestoreHelper
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.haptic.rememberHapticManager
import com.example.core.notification.ShiftReminderLeadTime
import com.example.core.shift.GenericPresetType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftPattern
import com.example.ui.components.AppBadge
import com.example.ui.components.AppCompactChip
import com.example.ui.components.AppDangerButton
import com.example.ui.components.AppModalDialog
import com.example.ui.components.AppModalHeader
import com.example.ui.components.AppOutlinedButton
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.AppTextButton
import com.example.ui.components.AppTonalButton
import com.example.ui.components.ShiftCyclePreviewStrip
import com.example.ui.theme.AppTheme
import com.example.ui.theme.shiftCategoryTextColor
import com.example.widget.WidgetThemeHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatBackupTimestamp(timestampMillis: Long): String {
    if (timestampMillis <= 0L) return "هنوز ثبت نشده"
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = timestampMillis }
    val jalali = JalaliDate.fromGregorian(
        cal.get(java.util.Calendar.YEAR),
        cal.get(java.util.Calendar.MONTH) + 1,
        cal.get(java.util.Calendar.DAY_OF_MONTH)
    )
    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMillis))
    return "${jalali.formatPersian(true)} • ساعت ${timeStr.toPersianDigits()}"
}

@Composable
fun BackupRestoreHubDialog(
    lastMeta: BackupRestoreHelper.LastBackupMeta,
    isBackingUp: Boolean,
    isRestoring: Boolean,
    statusMessage: String?,
    statusIsError: Boolean,
    onBackupToDownloads: () -> Unit,
    onBackupToCustomLocation: () -> Unit,
    onRestoreFromLatest: () -> Unit,
    onPickBackupFile: () -> Unit,
    onClearStatus: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppTheme.colors
    val busy = isBackingUp || isRestoring

    AppModalDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        modifier = Modifier.testTag("backup_hub_dialog")
    ) {
        AppModalHeader(
            title = "پشتیبان‌گیری و بازیابی",
            subtitle = "حفاظت آفلاین و انتقال امن اطلاعات شیفت‌نگار",
            icon = Icons.Outlined.CloudDownload,
            accentColor = colors.info
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Last Backup Status Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("backup_status_card"),
                shape = RoundedCornerShape(14.dp),
                color = if (lastMeta.hasBackup) colors.successBg else colors.cardSubtleBg,
                border = BorderStroke(
                    0.85.dp,
                    if (lastMeta.hasBackup) colors.success.copy(alpha = 0.28f) else colors.cardBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = (if (lastMeta.hasBackup) colors.success else colors.textMuted).copy(alpha = 0.14f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (lastMeta.hasBackup) Icons.Outlined.CheckCircle else Icons.Outlined.Info,
                                contentDescription = null,
                                tint = if (lastMeta.hasBackup) colors.success else colors.textSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (lastMeta.hasBackup) "آخرین نسخه پشتیبان" else "هنوز نسخه‌ای ذخیره نشده است",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        if (lastMeta.hasBackup) {
                            Text(
                                text = formatBackupTimestamp(lastMeta.timestampMillis),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                            Text(
                                text = "${lastMeta.fileName} (${lastMeta.locationLabel})",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (lastMeta.itemCount > 0) {
                                Spacer(modifier = Modifier.height(2.dp))
                                AppBadge(
                                    text = "${lastMeta.itemCount.toPersianDigits()} رکورد ثبت‌شده",
                                    color = colors.success
                                )
                            }
                        } else {
                            Text(
                                text = "برای جلوگیری از از دست رفتن اطلاعات هنگام تعویض گوشی، یک نسخه پشتیبان تهیه کنید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Operation feedback banner (in-progress / success / error)
            AnimatedVisibility(visible = busy || !statusMessage.isNullOrBlank()) {
                val accent = when {
                    busy -> colors.info
                    statusIsError -> colors.danger
                    else -> colors.success
                }
                val bg = when {
                    busy -> colors.infoBg
                    statusIsError -> colors.dangerBg
                    else -> colors.successBg
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bg,
                    border = BorderStroke(0.85.dp, accent.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = accent
                            )
                        } else {
                            Icon(
                                imageVector = if (statusIsError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = when {
                                isBackingUp -> "در حال آماده‌سازی و ذخیره فایل پشتیبان..."
                                isRestoring -> "در حال اعتبارسنجی و بازیابی اطلاعات..."
                                else -> statusMessage ?: ""
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (!busy && !statusMessage.isNullOrBlank()) {
                            AppTextButton(
                                text = "بستن",
                                onClick = onClearStatus,
                                color = accent
                            )
                        }
                    }
                }
            }

            // Section 1: Create Backup
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSubtleBg,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudUpload,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "ایجاد نسخه پشتیبان",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                    Text(
                        text = "شامل الگوهای شیفت، اضافه‌کاری، مرخصی، استراحت، تعویض‌ها، یادداشت‌ها، کارها و گزارش‌ها با قالب سازگار JSON.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    AppPrimaryButton(
                        text = "ذخیره سریع در Downloads",
                        icon = Icons.Outlined.CloudDownload,
                        enabled = !busy,
                        onClick = onBackupToDownloads,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "backup_save_downloads_btn"
                    )
                    AppTonalButton(
                        text = "انتخاب محل ذخیره دلخواه",
                        icon = Icons.Outlined.SaveAs,
                        enabled = !busy,
                        accentColor = colors.primaryAccent,
                        onClick = onBackupToCustomLocation,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "backup_save_custom_btn"
                    )
                }
            }

            // Section 2: Restore Backup
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSubtleBg,
                border = BorderStroke(0.85.dp, colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Restore,
                            contentDescription = null,
                            tint = colors.violet,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "بازیابی نسخه پشتیبان",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }
                    Text(
                        text = "پیش از جایگزینی داده‌ها، تعداد رکوردهای فایل بررسی و تأیید شما دریافت می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    AppOutlinedButton(
                        text = "بازیابی خودکار از آخرین فایل",
                        icon = Icons.Outlined.AutoAwesome,
                        enabled = !busy,
                        accentColor = colors.violet,
                        onClick = onRestoreFromLatest,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "restore_latest_btn"
                    )
                    AppOutlinedButton(
                        text = "انتخاب فایل JSON از حافظه",
                        icon = Icons.Outlined.FolderOpen,
                        enabled = !busy,
                        accentColor = colors.info,
                        onClick = onPickBackupFile,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "restore_pick_file_btn"
                    )
                }
            }

            // Brief tip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.infoBg,
                border = BorderStroke(0.75.dp, colors.info.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = colors.info,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = "پشتیبان‌گیری به‌صورت ۱۰۰٪ آفلاین انجام می‌شود و هیچ اطلاعاتی به بیرون از گوشی ارسال نمی‌شود.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onInfoBg
                    )
                }
            }
        }
    }
}

@Composable
fun BackupRestoreConfirmDialog(
    fileName: String,
    summary: BackupRestoreHelper.BackupSummary?,
    isRestoring: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppTheme.colors
    AppModalDialog(
        onDismissRequest = { if (!isRestoring) onDismiss() },
        modifier = Modifier.testTag("restore_confirm_dialog")
    ) {
        AppModalHeader(
            title = "تأیید بازیابی اطلاعات",
            subtitle = "پیش از جایگزینی، مشخصات فایل را بررسی کنید",
            icon = Icons.Outlined.WarningAmber,
            accentColor = colors.danger
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.cardSubtleBg,
                border = BorderStroke(0.85.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = fileName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    if (summary != null) {
                        if (summary.exportFormattedDate.isNotBlank()) {
                            Text(
                                text = "تاریخ فایل: ${summary.exportFormattedDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppBadge(text = "${summary.patternsCount.toPersianDigits()} الگو", color = colors.primaryAccent)
                            AppBadge(text = "${summary.overtimeCount.toPersianDigits()} اضافه‌کاری", color = colors.success)
                            AppBadge(text = "${summary.leavesCount.toPersianDigits()} مرخصی", color = colors.warning)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppBadge(text = "${summary.tasksCount.toPersianDigits()} کار", color = colors.info)
                            AppBadge(text = "${summary.notesCount.toPersianDigits()} یادداشت", color = colors.secondaryAccent)
                            AppBadge(text = "${summary.totalItems.toPersianDigits()} مجموع", color = colors.violet)
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.dangerBg,
                border = BorderStroke(0.85.dp, colors.danger.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(11.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = colors.danger,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "با تأیید این عملیات، اطلاعات فعلی مرتبط با فایل انتخاب‌شده با نسخه پشتیبان جایگزین می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onDangerBg
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppOutlinedButton(
                    text = "انصراف",
                    enabled = !isRestoring,
                    accentColor = colors.textSecondary,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                AppDangerButton(
                    text = if (isRestoring) "در حال بازیابی..." else "تأیید و بازیابی",
                    icon = Icons.Outlined.Restore,
                    enabled = !isRestoring,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1.3f),
                    testTag = "confirm_restore_btn"
                )
            }
        }
    }
}

@Composable
fun NotificationsRemindersDialog(
    context: Context,
    activePattern: ShiftPattern?,
    isPermissionGranted: Boolean,
    areSystemNotificationsEnabled: Boolean,
    isShiftReminderEnabled: Boolean,
    shiftLeadTime: ShiftReminderLeadTime,
    isTaskReminderEnabled: Boolean,
    onRequestPermission: () -> Unit,
    onToggleShiftReminder: (Boolean) -> Unit,
    onSelectShiftLeadTime: (ShiftReminderLeadTime) -> Unit,
    onToggleTaskReminder: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    val needsPermission = !areSystemNotificationsEnabled ||
        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isPermissionGranted)

    val tomorrow = remember { JalaliDate.today().addDays(1) }
    val tomorrowShift = remember(activePattern, tomorrow) {
        activePattern?.let { ShiftCalculationEngine.calculateShiftForDate(it, tomorrow) }
    }

    AppModalDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("notifications_reminders_dialog")
    ) {
        AppModalHeader(
            title = "اعلان‌ها و یادآوری‌ها",
            subtitle = "زمان‌بندی هوشمند نوبت‌های کاری و وظایف",
            icon = Icons.Outlined.NotificationsActive,
            accentColor = colors.warning
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Permission Status Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (needsPermission) colors.dangerBg else colors.successBg,
                border = BorderStroke(
                    0.85.dp,
                    (if (needsPermission) colors.danger else colors.success).copy(alpha = 0.28f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (needsPermission) Icons.Outlined.NotificationsOff else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (needsPermission) colors.danger else colors.success,
                            modifier = Modifier.size(19.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (needsPermission) "مجوز اعلان اندروید غیرفعال است" else "مجوز ارسال اعلان فعال است",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (needsPermission) {
                                    "برای دریافت به‌موقع یادآوری شیفت‌ها و کارها، دسترسی اعلان را فعال کنید."
                                } else {
                                    "اعلان‌های شیفت‌نگار در سطح سیستم‌عامل مجاز هستند."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                    if (needsPermission) {
                        AppDangerButton(
                            text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isPermissionGranted) {
                                "فعال‌سازی مجوز اعلان"
                            } else {
                                "باز کردن تنظیمات اعلان گوشی"
                            },
                            icon = Icons.Outlined.Notifications,
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isPermissionGranted) {
                                    onRequestPermission()
                                } else {
                                    try {
                                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.fromParts("package", context.packageName, null)
                                        }
                                        context.startActivity(intent)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Category 1: Shift Reminders
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSubtleBg,
                border = BorderStroke(0.85.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.primarySoftBg,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "یادآوری شیفت کاری",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                AppBadge(
                                    text = if (isShiftReminderEnabled) "فعال" else "غیرفعال",
                                    color = if (isShiftReminderEnabled) colors.success else colors.textMuted
                                )
                            }
                            Text(
                                text = "هشدار هوشمند قبل از شروع نوبت کاری بعدی",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = isShiftReminderEnabled,
                            onCheckedChange = {
                                haptic.performSelectionFeedback()
                                onToggleShiftReminder(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimaryAccent,
                                checkedTrackColor = colors.primaryAccent
                            ),
                            modifier = Modifier.testTag("switch_shift_reminder")
                        )
                    }

                    AnimatedVisibility(visible = isShiftReminderEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Alarm,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "زمان یادآوری قبل از شروع شیفت",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                            }
                            val rows = ShiftReminderLeadTime.entries.chunked(3)
                            rows.forEach { chunk ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    chunk.forEach { option ->
                                        AppCompactChip(
                                            text = option.title.replace(" قبل", ""),
                                            selected = shiftLeadTime == option,
                                            solidActive = true,
                                            onClick = { onSelectShiftLeadTime(option) },
                                            modifier = Modifier.weight(1f),
                                            testTag = "lead_time_${option.minutes}"
                                        )
                                    }
                                    repeat(3 - chunk.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                            // Live preview
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.primarySoftBg,
                                border = BorderStroke(0.75.dp, colors.primaryAccent.copy(alpha = 0.22f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "پیش‌نمایش اعلان فردا (${tomorrow.formatPersian(true)})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primaryAccent
                                    )
                                    Text(
                                        text = if (tomorrowShift != null && (tomorrowShift.isWork || tomorrowShift.startTime.isNotBlank())) {
                                            "شیفت «${tomorrowShift.title}» ساعت ${tomorrowShift.startTime.toPersianDigits()} • اعلان ${shiftLeadTime.title}"
                                        } else {
                                            "فردا نوبت کاری فعالی ثبت نشده است (استراحت / مرخصی)."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Category 2: Task Reminders
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSubtleBg,
                border = BorderStroke(0.85.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.infoBg,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.TaskAlt,
                                contentDescription = null,
                                tint = colors.info,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "یادآوری کارها و وظایف",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            AppBadge(
                                text = if (isTaskReminderEnabled) "فعال" else "غیرفعال",
                                color = if (isTaskReminderEnabled) colors.success else colors.textMuted
                            )
                        }
                        Text(
                            text = "هشدار برای کارهای زمان‌بندی‌شده و تکراری",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Switch(
                        checked = isTaskReminderEnabled,
                        onCheckedChange = {
                            haptic.performSelectionFeedback()
                            onToggleTaskReminder(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onPrimaryAccent,
                            checkedTrackColor = colors.primaryAccent
                        ),
                        modifier = Modifier.testTag("switch_task_reminder")
                    )
                }
            }

            // Honest scope note for events without push alarms
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.cardSubtleBg,
                border = BorderStroke(0.75.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "سوابق مرخصی، اضافه‌کاری و یادداشت‌های روزانه درون تقویم و گزارش‌ها نگهداری می‌شوند و اعلان فشاری خودکار ندارند.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }

            // Test notification button
            AppTonalButton(
                text = "ارسال اعلان آزمایشی",
                icon = Icons.Outlined.Notifications,
                accentColor = colors.primaryAccent,
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isPermissionGranted) {
                        onRequestPermission()
                    } else {
                        onSendTestNotification()
                        Toast.makeText(context, "اعلان آزمایشی ارسال شد.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "send_test_notification_btn"
            )
        }
    }
}

@Composable
fun NotificationPanelAndWidgetsDialog(
    context: Context,
    activePattern: ShiftPattern?,
    isPersistentNotificationEnabled: Boolean,
    showDateInNotification: Boolean,
    showTodayShiftInNotification: Boolean,
    showNextShiftInNotification: Boolean,
    showHolidaysInNotification: Boolean,
    showShiftTimeInNotification: Boolean,
    autoUpdateNotification: Boolean,
    onTogglePersistent: (Boolean) -> Unit,
    onToggleDate: (Boolean) -> Unit,
    onToggleTodayShift: (Boolean) -> Unit,
    onToggleNextShift: (Boolean) -> Unit,
    onToggleHolidays: (Boolean) -> Unit,
    onToggleShiftTime: (Boolean) -> Unit,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    val scope = rememberCoroutineScope()
    val today = remember { JalaliDate.today() }
    val tomorrow = remember { today.addDays(1) }
    val todayShift = remember(activePattern, today) {
        activePattern?.let { ShiftCalculationEngine.calculateShiftForDate(it, today) }
    }
    val tomorrowShift = remember(activePattern, tomorrow) {
        activePattern?.let { ShiftCalculationEngine.calculateShiftForDate(it, tomorrow) }
    }
    var isRefreshingWidgets by remember { mutableStateOf(false) }

    AppModalDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("panel_and_widgets_dialog")
    ) {
        AppModalHeader(
            title = "پنل اعلان و ویجت‌ها",
            subtitle = "اعلان ثابت نوار وضعیت و پیش‌نمایش ۵ ویجت صفحه اصلی",
            icon = Icons.Outlined.Widgets,
            accentColor = colors.violet
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Persistent Notification Preview Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSubtleBg,
                border = BorderStroke(0.85.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = colors.violet,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "اعلان ثابت نوار وضعیت",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                        AppBadge(
                            text = if (isPersistentNotificationEnabled) "روشن" else "خاموش",
                            color = if (isPersistentNotificationEnabled) colors.success else colors.textMuted
                        )
                    }

                    // Simulated OS Notification Card Preview
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.cardBg,
                        border = BorderStroke(0.75.dp, colors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.primaryAccent.copy(alpha = 0.16f),
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Today,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "شیفت‌نگار • پیش‌نمایش اعلان",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textMuted
                                )
                            }
                            if (showDateInNotification) {
                                Text(
                                    text = today.formatPersian(true),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                            if (showTodayShiftInNotification) {
                                val tTitle = todayShift?.title ?: "روزکار"
                                val tTime = if (showShiftTimeInNotification && !todayShift?.startTime.isNullOrBlank()) {
                                    " (${todayShift?.startTime?.toPersianDigits()} تا ${todayShift?.endTime?.toPersianDigits()})"
                                } else ""
                                Text(
                                    text = "امروز: $tTitle$tTime",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textPrimary
                                )
                            }
                            if (showNextShiftInNotification) {
                                val nTitle = tomorrowShift?.title ?: "استراحت"
                                Text(
                                    text = "فردا: $nTitle",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable {
                                haptic.performSelectionFeedback()
                                onTogglePersistent(!isPersistentNotificationEnabled)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "نمایش اعلان دائمی",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "ظاهر نهایی نوار اعلان مطابق سیستم‌عامل اندروید نمایش داده می‌شود.",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = isPersistentNotificationEnabled,
                            onCheckedChange = {
                                haptic.performSelectionFeedback()
                                onTogglePersistent(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimaryAccent,
                                checkedTrackColor = colors.primaryAccent
                            ),
                            modifier = Modifier.testTag("switch_persistent_notification")
                        )
                    }

                    AnimatedVisibility(visible = isPersistentNotificationEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            HorizontalDivider(color = colors.divider, thickness = 0.75.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            CompactNotificationToggle("تاریخ شمسی", "درج روز، ماه و سال", showDateInNotification, onToggleDate)
                            CompactNotificationToggle("شیفت امروز", "عنوان و وضعیت نوبت امروز", showTodayShiftInNotification, onToggleTodayShift)
                            CompactNotificationToggle("شیفت فردا", "مشخصات نوبت کاری بعدی", showNextShiftInNotification, onToggleNextShift)
                            CompactNotificationToggle("مناسبت‌ها", "نمایش مناسبت و تعطیل رسمی", showHolidaysInNotification, onToggleHolidays)
                            CompactNotificationToggle("ساعت شیفت", "بازه شروع و پایان نوبت", showShiftTimeInNotification, onToggleShiftTime)
                            CompactNotificationToggle("به‌روزرسانی خودکار", "هماهنگی هنگام تغییر روز", autoUpdateNotification, onToggleAutoUpdate)
                        }
                    }
                }
            }

            // Widgets Showcase Header + Refresh Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ویجت‌های ۵گانه صفحه اصلی",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                AppTextButton(
                    text = if (isRefreshingWidgets) "در حال بروزرسانی..." else "بروزرسانی",
                    icon = Icons.Outlined.Refresh,
                    enabled = !isRefreshingWidgets,
                    color = colors.primaryAccent,
                    onClick = {
                        scope.launch {
                            isRefreshingWidgets = true
                            WidgetThemeHelper.refreshAllWidgets(context)
                            isRefreshingWidgets = false
                            Toast.makeText(context, "همه ویجت‌ها با تم و داده‌های جدید بروزرسانی شدند.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            // Real Styled Widget Preview Cards
            WidgetPreviewCard(
                title = "شیفت امروز",
                sizeBadge = "4×2 / 5×2",
                description = "شمارش معکوس و وضعیت نوبت کاری امروز با رنگ‌بندی تم",
                icon = Icons.Outlined.Today,
                accentColor = colors.primaryAccent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(todayShift?.title ?: "شیفت روز", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primaryAccent)
                        Text(
                            text = if (!todayShift?.startTime.isNullOrBlank()) "${todayShift?.startTime?.toPersianDigits()} تا ${todayShift?.endTime?.toPersianDigits()}" else "ساعت ثبت نشده",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                    AppBadge(text = today.formatPersian(false), color = colors.tertiaryAccent)
                }
            }

            WidgetPreviewCard(
                title = "شیفت بعدی",
                sizeBadge = "3×2",
                description = "نمایش سریع نوبت کاری بعدی و بازه زمانی آن",
                icon = Icons.Outlined.Schedule,
                accentColor = colors.secondaryAccent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("فردا • ${tomorrowShift?.title ?: "استراحت"}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text(tomorrowShift?.startTime?.toPersianDigits() ?: "—", style = MaterialTheme.typography.labelSmall, color = colors.secondaryAccent, fontWeight = FontWeight.Bold)
                }
            }

            WidgetPreviewCard(
                title = "چند روز آینده",
                sizeBadge = "4×3",
                description = "نمای جدولی ۵ روز آینده برای برنامه‌ریزی سریع",
                icon = Icons.Outlined.ViewWeek,
                accentColor = colors.info
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    (0..4).forEach { offset ->
                        val d = today.addDays(offset.toLong())
                        val s = activePattern?.let { ShiftCalculationEngine.calculateShiftForDate(it, d) }
                        val catColor = colors.shiftCategoryTextColor(s?.category ?: ShiftCategory.REST)
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = catColor.copy(alpha = if (colors.isDark) 0.22f else 0.14f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(d.day.toPersianDigits(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = catColor)
                                Text(s?.title?.take(3) ?: "است", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = colors.textSecondary, maxLines = 1)
                            }
                        }
                    }
                }
            }

            WidgetPreviewCard(
                title = "تقویم و مناسبت",
                sizeBadge = "3×2",
                description = "تاریخ شمسی، مناسبت رسمی و نوبت امروز و فردا",
                icon = Icons.Outlined.CalendarMonth,
                accentColor = colors.holiday
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(today.formatPersian(true), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    AppBadge(text = "تقویم شمسی", color = colors.holiday)
                }
            }

            WidgetPreviewCard(
                title = "حقوق و کارکرد",
                sizeBadge = "3×2",
                description = "خلاصه روزهای کارکرد، اضافه‌کاری و برآورد حقوق ماه جاری",
                icon = Icons.Outlined.AccountBalanceWallet,
                accentColor = colors.success
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(colors.heroStart, colors.heroEnd)))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تخمین حقوق ${today.monthName}", style = MaterialTheme.typography.labelSmall, color = colors.onHero.copy(alpha = 0.88f))
                        Text("به‌روزرسانی زنده", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.onHero)
                    }
                }
            }

            // Add Widget Guide
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.infoBg,
                border = BorderStroke(0.75.dp, colors.info.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = colors.info,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "راهنمای افزودن: انگشت را روی فضای خالی صفحه اصلی گوشی نگه دارید ← «ویجت‌ها» ← «شیفت‌نگار» ← ویجت دلخواه را بکشید و رها کنید.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onInfoBg
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactNotificationToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable {
                haptic.performSelectionFeedback()
                onCheckedChange(!checked)
            }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Switch(
            checked = checked,
            onCheckedChange = {
                haptic.performSelectionFeedback()
                onCheckedChange(it)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onPrimaryAccent,
                checkedTrackColor = colors.primaryAccent
            )
        )
    }
}

@Composable
private fun WidgetPreviewCard(
    title: String,
    sizeBadge: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    previewContent: @Composable () -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardSubtleBg,
        border = BorderStroke(0.85.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                AppBadge(text = sizeBadge.toPersianDigits(), color = accentColor)
            }
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.cardBg,
                border = BorderStroke(0.75.dp, colors.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(9.dp)) {
                    previewContent()
                }
            }
        }
    }
}

@Composable
fun ShiftPatternSettingsDialog(
    activePattern: ShiftPattern?,
    onOpenShiftTypeSelector: () -> Unit,
    onRenameClick: () -> Unit,
    onLoadGenericPreset: (GenericPresetType) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppTheme.colors
    val haptic = rememberHapticManager()
    val presets = remember {
        listOf(
            Triple(GenericPresetType.ROTATION_2_2_1_2_1, "الگوی ۲-۲-۱-۲-۱", "۲ صبح، ۲ عصر، ۱ استراحت، ۲ شب، ۱ استراحت"),
            Triple(GenericPresetType.ROTATION_2_2_2_2, "الگوی ۲-۲-۲-۲", "چرخه ۸ روزه متوازن نوبتی"),
            Triple(GenericPresetType.ROTATION_12_24_48, "الگوی ۱۲-۲۴-۴۸", "شیفت‌های ۱۲ ساعته همراه با استراحت"),
            Triple(GenericPresetType.GENERAL_DAY_SHIFT, "روزکار اداری", "برنامه ثابت روزکاری")
        )
    }

    AppModalDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("shift_pattern_settings_dialog")
    ) {
        AppModalHeader(
            title = "الگوی نوبت‌کاری",
            subtitle = "مشاهده ساختار فعال و انتخاب سریع الگوهای آماده",
            icon = Icons.Outlined.Schedule,
            accentColor = colors.tertiaryAccent
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Active Pattern Compact Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.primarySoftBg,
                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            AppBadge(text = "الگوی فعال", color = colors.primaryAccent)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activePattern?.let {
                                    if (it.groupCode.isNotBlank() && it.groupCode != "G") "${it.shiftName} (گروه ${it.groupCode})" else it.shiftName
                                } ?: "تعریف نشده",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (activePattern != null) {
                            AppTextButton(
                                text = "ویرایش نام",
                                icon = Icons.Outlined.Edit,
                                color = colors.primaryAccent,
                                onClick = onRenameClick
                            )
                        }
                    }
                    if (activePattern != null && activePattern.cycle.isNotEmpty()) {
                        Text(
                            text = "طول چرخه: ${activePattern.cycle.size.toPersianDigits()} روز • شروع: ${activePattern.startDate.formatPersian(false)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            AppPrimaryButton(
                text = "تغییر ساختار و نوع شیفت",
                icon = Icons.Outlined.Tune,
                onClick = {
                    onDismiss()
                    onOpenShiftTypeSelector()
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "open_shift_type_selector_btn"
            )

            Text(
                text = "الگوهای آماده (بارگذاری سریع)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(top = 2.dp)
            )

            presets.forEach { (presetType, title, desc) ->
                val isLikelyActive = activePattern?.shiftName?.contains(title.removePrefix("الگوی ")) == true
                Surface(
                    onClick = {
                        haptic.performSelectionFeedback()
                        onLoadGenericPreset(presetType)
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isLikelyActive) colors.selectedBg else colors.cardSubtleBg,
                    border = BorderStroke(
                        width = if (isLikelyActive) 1.2.dp else 0.85.dp,
                        color = if (isLikelyActive) colors.selectedBorder else colors.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pattern_preset_${presetType.name}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLikelyActive) colors.primaryAccent else colors.textPrimary
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                            if (isLikelyActive) {
                                AppBadge(text = "انتخاب‌شده", color = colors.primaryAccent)
                            }
                        }
                        ShiftCyclePreviewStrip(presetType)
                    }
                }
            }
        }
    }
}
