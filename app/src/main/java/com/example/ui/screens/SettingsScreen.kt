package com.example.ui.screens

import com.example.BuildConfig
import com.example.core.licensing.LicenseManager
import com.example.ui.components.TrialBannerCard
import com.example.ui.components.PurchaseDialog
import com.example.ui.theme.AppTheme

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Filter1
import androidx.compose.material.icons.filled.Filter2
import androidx.compose.material.icons.filled.Filter3
import androidx.compose.material3.SwitchDefaults
import com.example.core.haptic.HapticPreferences
import com.example.core.haptic.HapticIntensity
import com.example.core.haptic.rememberHapticManager
import com.example.core.security.SecurityPreferences
import com.example.core.update.AppUpdateManager
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.notification.ShiftReminderLeadTime
import com.example.core.shift.GenericPresetType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftPattern
import com.example.ui.components.TimePickerSpinner
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    activePattern: ShiftPattern?,
    onLoadGenericPreset: (GenericPresetType) -> Unit = {},
    onOpenShiftTypeSelector: () -> Unit = {},
    onRenameActivePattern: (Long, String) -> Unit = { _, _ -> },
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    themeStyle: AppThemeStyle = AppThemeStyle.CLASSIC,
    appFont: AppFont = AppFont.VAZIRMATN,
    fontSizeOption: FontSizeOption = FontSizeOption.MEDIUM,
    isShiftReminderEnabled: Boolean = true,
    shiftLeadTime: ShiftReminderLeadTime = ShiftReminderLeadTime.MINUTES_60,
    isTaskReminderEnabled: Boolean = true,
    onSelectThemeMode: (ThemeMode) -> Unit = {},
    onSelectThemeStyle: (AppThemeStyle) -> Unit = {},
    onSelectAppFont: (AppFont) -> Unit = {},
    onSelectFontSize: (FontSizeOption) -> Unit = {},
    onToggleShiftReminder: (Boolean) -> Unit = {},
    onSelectShiftLeadTime: (ShiftReminderLeadTime) -> Unit = {},
    onToggleTaskReminder: (Boolean) -> Unit = {},
    onSendTestNotification: () -> Unit = {},
    onNavigateToPersonalization: () -> Unit = {},
    onNavigateToTasks: () -> Unit = {},
    onNavigateToCoworkers: () -> Unit = {},
    onNavigateToUserProfile: () -> Unit = {},
    onNavigateToAppLock: () -> Unit = {},
    onNavigateToAccountSecurity: () -> Unit = onNavigateToUserProfile,
    onNavigateToLearningHub: () -> Unit = {},
    onPerformBackup: suspend (Context) -> Result<String> = { Result.success("ShiftMan_Backup.json") },
    onPerformBackupToUri: suspend (Context, Uri, String) -> Result<String> = { _, _, name -> Result.success(name) },
    onPerformRestoreJson: suspend (String) -> Result<Int> = { Result.success(0) },
    onPerformAutoRestore: suspend (Context) -> Result<Int> = { Result.success(0) },
    onGetLatestBackupName: suspend (Context) -> String? = { null },
    onGetLatestBackupWithContent: suspend (Context) -> Pair<String, String>? = { null },
    openShiftPatternDirectly: Boolean = false,
    onShiftPatternDirectHandled: () -> Unit = {},
    openBackupHubDirectly: Boolean = false,
    onBackupHubDirectHandled: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    BackHandler(enabled = true) {
        onBack()
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showHolidays by remember { mutableStateOf(true) }

    // Rename Shift Dialog
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameInput by remember { mutableStateOf(activePattern?.shiftName ?: "") }

    // Backup Dialog States
    var isBackingUp by remember { mutableStateOf(false) }
    var lastBackupMeta by remember {
        mutableStateOf(com.example.core.backup.BackupRestoreHelper.getLastBackupMeta(context))
    }
    var backupStatusMessage by remember { mutableStateOf<String?>(null) }
    var backupStatusIsError by remember { mutableStateOf(false) }
    var pendingSaveAsFileName by remember { mutableStateOf("ShiftMan_Backup.json") }

    // Restore Dialog States
    var showRestoreConfirmDialog by remember { mutableStateOf(false) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    var pendingRestoreFileName by remember { mutableStateOf<String?>(null) }
    var pendingRestoreSummary by remember {
        mutableStateOf<com.example.core.backup.BackupRestoreHelper.BackupSummary?>(null)
    }
    var isAutoRestoreMode by remember { mutableStateOf(false) }
    var isRestoring by remember { mutableStateOf(false) }

    // Licensing & Trial States
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var licenseInfo by remember { mutableStateOf(LicenseManager.getLicenseInfo(context)) }

    // About & Features Showcase
    var showAboutFeaturesDialog by remember { mutableStateOf(false) }

    // Grid Menu Modal Dialog States
    var showNotificationDialog by remember { mutableStateOf(false) }
    var showWidgetAndNotificationDialog by remember { mutableStateOf(false) }
    var showShiftPatternDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showManualUpdateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(openShiftPatternDirectly) {
        if (openShiftPatternDirectly) {
            showShiftPatternDialog = true
            onShiftPatternDirectHandled()
        }
    }

    LaunchedEffect(openBackupHubDirectly) {
        if (openBackupHubDirectly) {
            lastBackupMeta = com.example.core.backup.BackupRestoreHelper.getLastBackupMeta(context)
            backupStatusMessage = null
            showBackupDialog = true
            onBackupHubDirectHandled()
        }
    }

    val hapticManager = rememberHapticManager()

    // SAF Save As Launcher for custom backup location
    val saveBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                isBackingUp = true
                backupStatusMessage = null
                val result = onPerformBackupToUri(context, uri, pendingSaveAsFileName)
                isBackingUp = false
                if (result.isSuccess) {
                    val savedName = result.getOrNull() ?: pendingSaveAsFileName
                    lastBackupMeta = com.example.core.backup.BackupRestoreHelper.getLastBackupMeta(context)
                    backupStatusMessage = "فایل «$savedName» با موفقیت در مسیر انتخابی ذخیره شد."
                    backupStatusIsError = false
                } else {
                    backupStatusMessage = result.exceptionOrNull()?.message ?: "خطا در ذخیره فایل پشتیبان."
                    backupStatusIsError = true
                }
            }
        }
    }

    // File Picker for Manual Restore with JSON summary validation
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    backupStatusMessage = "امکان خواندن فایل انتخاب‌شده وجود ندارد."
                    backupStatusIsError = true
                    return@rememberLauncherForActivityResult
                }
                val json = inputStream.use { it.bufferedReader(Charsets.UTF_8).readText() }
                val summaryResult = com.example.core.backup.BackupRestoreHelper.parseBackupSummary(json)
                if (summaryResult.isSuccess) {
                    pendingRestoreJson = json
                    pendingRestoreSummary = summaryResult.getOrNull()
                    pendingRestoreFileName = uri.lastPathSegment?.substringAfterLast('/') ?: "فایل پشتیبان انتخاب‌شده"
                    isAutoRestoreMode = false
                    showRestoreConfirmDialog = true
                } else {
                    backupStatusMessage = summaryResult.exceptionOrNull()?.message ?: "فایل انتخاب‌شده معتبر نیست."
                    backupStatusIsError = true
                }
            } catch (e: Exception) {
                backupStatusMessage = "خطا در خواندن فایل پشتیبان: ${e.message}"
                backupStatusIsError = true
            }
        }
    }

    val appColors = AppTheme.colors
    val isDark = appColors.isDark
    val screenBgColor = appColors.screenBg

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBgColor)
    ) {
                // Full-width Header covering status bar with Back Arrow and Centered Title "تنظیمات"
                Surface(
                    color = appColors.heroStart,
                    border = if (isDark) BorderStroke(0.85.dp, appColors.cardBorder) else null,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .statusBarsPadding()
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "بازگشت",
                                    tint = appColors.onHero,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Text(
                            text = "تنظیمات",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.5.sp,
                            color = appColors.onHero,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    if (!LicenseManager.isDebugBuild) {
                        TrialBannerCard(
                            licenseInfo = licenseInfo,
                            onOpenPurchaseDialog = { showPurchaseDialog = true },
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    val securityPrefs = remember { SecurityPreferences.getInstance(context) }
                    val isPinEnabled by securityPrefs.isPinEnabled.collectAsState()
                    val isBiometricEnabled by securityPrefs.isBiometricEnabled.collectAsState()

                    // Card Group 1: شخصی‌سازی (عنوان و آیکون بدون توضیح اضافی)
                    SettingsGroupCard {
                        SettingsListRowItem(
                            title = "شخصی‌سازی",
                            icon = Icons.Default.AutoAwesome,
                            iconColor = appColors.primaryAccent,
                            onClick = onNavigateToPersonalization,
                            modifier = Modifier.testTag("settings_personalization_item")
                        )
                    }

                    // Card Group 2: حساب کاربری و امنیت
                    val setColors = AppTheme.colors
                    SettingsGroupCard {
                        SettingsListRowItem(
                            title = "حساب کاربری",
                            icon = Icons.Default.Person,
                            iconColor = setColors.primaryAccent,
                            onClick = onNavigateToUserProfile
                        )
                        SettingsDivider()
                        SettingsListRowItem(
                            title = "قفل برنامه",
                            icon = Icons.Default.Lock,
                            iconColor = setColors.danger,
                            onClick = onNavigateToAppLock
                        )
                    }

                    // Card Group 3: اعلان‌ها، ویجت و برنامه‌ریزی
                    SettingsGroupCard {
                        SettingsListRowItem(
                            title = "اعلان‌ها و یادآوری‌ها",
                            icon = Icons.Default.Notifications,
                            iconColor = setColors.warning,
                            onClick = { showNotificationDialog = true }
                        )
                        SettingsDivider()
                        SettingsListRowItem(
                            title = "پنل اعلان و ویجت‌ها",
                            icon = Icons.Default.Tune,
                            iconColor = setColors.violet,
                            onClick = { showWidgetAndNotificationDialog = true }
                        )
                        SettingsDivider()
                        SettingsListRowItem(
                            title = "مدیریت کارها و وظایف",
                            icon = Icons.Default.AssignmentTurnedIn,
                            iconColor = setColors.success,
                            onClick = onNavigateToTasks
                        )
                        SettingsDivider()
                        SettingsListRowItem(
                            title = "همکاران و مخاطبین",
                            icon = Icons.Default.Group,
                            iconColor = setColors.info,
                            onClick = onNavigateToCoworkers
                        )
                        SettingsDivider()
                        SettingsListRowItem(
                            title = "الگوی نوبت‌کاری",
                            icon = Icons.Default.Schedule,
                            iconColor = setColors.tertiaryAccent,
                            onClick = { showShiftPatternDialog = true }
                        )
                    }

                    // Card Group 4: داده‌ها، راهنما، بروزرسانی و پشتیبانی
                    SettingsGroupCard {
                        SettingsListRowItem(
                            title = "پشتیبان‌گیری و بازیابی",
                            icon = Icons.Default.CloudDownload,
                            iconColor = setColors.info,
                            onClick = {
                                lastBackupMeta = com.example.core.backup.BackupRestoreHelper.getLastBackupMeta(context)
                                backupStatusMessage = null
                                showBackupDialog = true
                            }
                        )
                        SettingsDivider()
                        SettingsListRowItem(
                            title = "مرکز یادگیری و راهنما",
                            icon = Icons.Default.School,
                            iconColor = setColors.violet,
                            onClick = { onNavigateToLearningHub() }
                        )
                        SettingsDivider()
                        SettingsListRowItem(
                            title = "بروزرسانی برنامه",
                            icon = Icons.Default.CloudDownload,
                            iconColor = setColors.success,
                            onClick = { showManualUpdateDialog = true }
                        )
                        SettingsDivider()
                        SettingsListRowItem(
                            title = "ارتباط با پشتیبانی",
                            icon = Icons.Default.SupportAgent,
                            iconColor = setColors.info,
                            onClick = { showSupportDialog = true }
                        )
                        SettingsDivider()
                        SettingsListRowItem(
                            title = "اشتراک‌گذاری شیفت‌نگار",
                            icon = Icons.Default.Share,
                            iconColor = setColors.secondaryAccent,
                            onClick = {
                                try {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "برنامه شیفت‌نگار")
                                        putExtra(Intent.EXTRA_TEXT, "برنامه تقویم و مدیریت نوبت‌کاری «شیفت‌نگار» - برنامه‌ریزی هوشمند شیفت‌های کاری، مرخصی و کارکرد")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری شیفت‌نگار"))
                                } catch (e: Exception) {
                                    Toast.makeText(context, "امکان اشتراک‌گذاری در دسترس نیست", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        SettingsDivider()
                        SettingsListRowItem(
                            title = "درباره شیفت‌نگار",
                            icon = Icons.Default.Info,
                            iconColor = setColors.holiday,
                            onClick = {
                                hapticManager.performSelectionFeedback()
                                showAboutFeaturesDialog = true
                            }
                        )
                    }

                    // Card Group 5: خروج از برنامه
                    SettingsGroupCard {
                        SettingsListRowItem(
                            title = "خروج از برنامه",
                            icon = Icons.Default.PowerSettingsNew,
                            iconColor = setColors.danger,
                            isDestructive = true,
                            onClick = { showExitDialog = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

    // 0. Modal Dialog: License Purchase
    if (showPurchaseDialog) {
        PurchaseDialog(
            onDismissRequest = { showPurchaseDialog = false },
            onPurchaseSuccess = {
                licenseInfo = LicenseManager.getLicenseInfo(context)
            }
        )
    }

    // 3. Modal Dialog: Notification Settings (upgraded categorized hub)
    if (showNotificationDialog) {
        val isPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
        val areSystemNotificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()

        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                Toast.makeText(context, "مجوز اعلان‌ها با موفقیت فعال شد.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "مجوز اعلان‌ها رد شد. برای دریافت اعلان، از تنظیمات گوشی دسترسی دهید.", Toast.LENGTH_LONG).show()
            }
        }

        NotificationsRemindersDialog(
            context = context,
            activePattern = activePattern,
            isPermissionGranted = isPermissionGranted,
            areSystemNotificationsEnabled = areSystemNotificationsEnabled,
            isShiftReminderEnabled = isShiftReminderEnabled,
            shiftLeadTime = shiftLeadTime,
            isTaskReminderEnabled = isTaskReminderEnabled,
            onRequestPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onToggleShiftReminder = onToggleShiftReminder,
            onSelectShiftLeadTime = onSelectShiftLeadTime,
            onToggleTaskReminder = onToggleTaskReminder,
            onSendTestNotification = onSendTestNotification,
            onDismiss = { showNotificationDialog = false }
        )
    }

    // Modal Dialog: Widgets & Persistent Notification Panel (upgraded with live preview + 5 widget showcases)
    if (showWidgetAndNotificationDialog) {
        val notificationPrefs = remember { com.example.core.notification.NotificationPreferences.getInstance(context) }
        val isPersistentNotificationEnabled by notificationPrefs.isPersistentNotificationEnabled.collectAsState()
        val showDateInNotification by notificationPrefs.showDateInNotification.collectAsState()
        val showTodayShiftInNotification by notificationPrefs.showTodayShiftInNotification.collectAsState()
        val showNextShiftInNotification by notificationPrefs.showNextShiftInNotification.collectAsState()
        val showHolidaysInNotification by notificationPrefs.showHolidaysInNotification.collectAsState()
        val showShiftTimeInNotification by notificationPrefs.showShiftTimeInNotification.collectAsState()
        val autoUpdateNotification by notificationPrefs.autoUpdateNotification.collectAsState()

        val persistentPermissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                notificationPrefs.setPersistentNotificationEnabled(true)
                com.example.notification.NotificationScheduler.syncAll(context)
                Toast.makeText(context, "اعلان دائمی با موفقیت فعال شد.", Toast.LENGTH_SHORT).show()
            } else {
                notificationPrefs.setPersistentNotificationEnabled(false)
                com.example.notification.NotificationScheduler.syncAll(context)
                Toast.makeText(context, "برای فعال‌سازی اعلان دائمی، مجوز اعلان الزامی است.", Toast.LENGTH_LONG).show()
            }
        }

        NotificationPanelAndWidgetsDialog(
            context = context,
            activePattern = activePattern,
            isPersistentNotificationEnabled = isPersistentNotificationEnabled,
            showDateInNotification = showDateInNotification,
            showTodayShiftInNotification = showTodayShiftInNotification,
            showNextShiftInNotification = showNextShiftInNotification,
            showHolidaysInNotification = showHolidaysInNotification,
            showShiftTimeInNotification = showShiftTimeInNotification,
            autoUpdateNotification = autoUpdateNotification,
            onTogglePersistent = { enabled ->
                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    persistentPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    notificationPrefs.setPersistentNotificationEnabled(enabled)
                    com.example.notification.NotificationScheduler.syncAll(context)
                }
            },
            onToggleDate = {
                notificationPrefs.setShowDateInNotification(it)
                com.example.notification.NotificationScheduler.syncAll(context)
            },
            onToggleTodayShift = {
                notificationPrefs.setShowTodayShiftInNotification(it)
                com.example.notification.NotificationScheduler.syncAll(context)
            },
            onToggleNextShift = {
                notificationPrefs.setShowNextShiftInNotification(it)
                com.example.notification.NotificationScheduler.syncAll(context)
            },
            onToggleHolidays = {
                notificationPrefs.setShowHolidaysInNotification(it)
                com.example.notification.NotificationScheduler.syncAll(context)
            },
            onToggleShiftTime = {
                notificationPrefs.setShowShiftTimeInNotification(it)
                com.example.notification.NotificationScheduler.syncAll(context)
            },
            onToggleAutoUpdate = {
                notificationPrefs.setAutoUpdateNotification(it)
                com.example.notification.NotificationScheduler.syncAll(context)
            },
            onDismiss = { showWidgetAndNotificationDialog = false }
        )
    }

    // 4. Restore Confirmation Dialog (upgraded with pre-restore summary preview)
    if (showRestoreConfirmDialog) {
        BackupRestoreConfirmDialog(
            fileName = pendingRestoreFileName ?: "نسخه پشتیبان",
            summary = pendingRestoreSummary,
            isRestoring = isRestoring,
            onConfirm = {
                coroutineScope.launch {
                    isRestoring = true
                    backupStatusMessage = null
                    val result = if (isAutoRestoreMode && pendingRestoreJson == null) {
                        onPerformAutoRestore(context)
                    } else {
                        pendingRestoreJson?.let { onPerformRestoreJson(it) }
                            ?: Result.failure(Exception("محتوای فایل خالی است."))
                    }
                    isRestoring = false
                    showRestoreConfirmDialog = false
                    if (result.isSuccess) {
                        val count = result.getOrNull() ?: 0
                        backupStatusMessage = "بازیابی کامل شد ($count رکورد با موفقیت بازگردانی شد)."
                        backupStatusIsError = false
                    } else {
                        backupStatusMessage = result.exceptionOrNull()?.message ?: "خطا در بازیابی نسخه پشتیبان."
                        backupStatusIsError = true
                    }
                }
            },
            onDismiss = {
                if (!isRestoring) {
                    showRestoreConfirmDialog = false
                }
            }
        )
    }

    // Rename Shift Dialog
    if (showRenameDialog && activePattern != null) {
        SettingsModalDialog(
            onDismissRequest = { showRenameDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.Edit,
                iconColor = AppTheme.colors.info,
                iconBgColor = AppTheme.colors.infoBg,
                title = "ویرایش نام شیفت کاری",
                subtitle = "تعیین عنوان دلخواه برای شیفت فعال"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text("نام شیفت") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (renameInput.isNotBlank()) {
                            onRenameActivePattern(activePattern.id, renameInput.trim())
                            Toast.makeText(context, "نام شیفت تغییر یافت.", Toast.LENGTH_SHORT).show()
                            showRenameDialog = false
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ذخیره تغییرات", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                }
            }
        }
    }

    // Comprehensive About & Features Showcase Modal
    if (showAboutFeaturesDialog) {
        AboutFeaturesDialog(onDismiss = { showAboutFeaturesDialog = false })
    }



    // 4. Modal Dialog: Shift Pattern Settings (upgraded with cycle previews)
    if (showShiftPatternDialog) {
        ShiftPatternSettingsDialog(
            activePattern = activePattern,
            onOpenShiftTypeSelector = onOpenShiftTypeSelector,
            onRenameClick = {
                activePattern?.let {
                    renameInput = it.shiftName
                    showRenameDialog = true
                }
            },
            onLoadGenericPreset = { preset ->
                onLoadGenericPreset(preset)
                Toast.makeText(context, "الگوی انتخاب‌شده بارگذاری شد.", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showShiftPatternDialog = false }
        )
    }

    // 5. Modal Dialog: Backup & Restore Hub (upgraded with status metadata, Save As & summary preview)
    if (showBackupDialog) {
        BackupRestoreHubDialog(
            lastMeta = lastBackupMeta,
            isBackingUp = isBackingUp,
            isRestoring = isRestoring,
            statusMessage = backupStatusMessage,
            statusIsError = backupStatusIsError,
            onBackupToDownloads = {
                if (!LicenseManager.isFeatureUnlocked(context)) {
                    showBackupDialog = false
                    showPurchaseDialog = true
                    return@BackupRestoreHubDialog
                }
                coroutineScope.launch {
                    isBackingUp = true
                    backupStatusMessage = null
                    val result = onPerformBackup(context)
                    isBackingUp = false
                    if (result.isSuccess) {
                        val fileName = result.getOrNull() ?: "ShiftMan_Backup.json"
                        lastBackupMeta = com.example.core.backup.BackupRestoreHelper.getLastBackupMeta(context)
                        backupStatusMessage = "فایل «$fileName» در پوشه Downloads/ShiftMan ذخیره شد."
                        backupStatusIsError = false
                    } else {
                        backupStatusMessage = result.exceptionOrNull()?.message ?: "خطا در پشتیبان‌گیری."
                        backupStatusIsError = true
                    }
                }
            },
            onBackupToCustomLocation = {
                if (!LicenseManager.isFeatureUnlocked(context)) {
                    showBackupDialog = false
                    showPurchaseDialog = true
                    return@BackupRestoreHubDialog
                }
                val defaultName = com.example.core.backup.BackupRestoreHelper.generateDefaultBackupFileName()
                pendingSaveAsFileName = defaultName
                try {
                    saveBackupLauncher.launch(defaultName)
                } catch (e: Exception) {
                    backupStatusMessage = "امکان باز کردن انتخاب‌گر مسیر ذخیره وجود ندارد."
                    backupStatusIsError = true
                }
            },
            onRestoreFromLatest = {
                if (!LicenseManager.isFeatureUnlocked(context)) {
                    showBackupDialog = false
                    showPurchaseDialog = true
                    return@BackupRestoreHubDialog
                }
                coroutineScope.launch {
                    backupStatusMessage = null
                    val latestPair = onGetLatestBackupWithContent(context)
                    if (latestPair != null) {
                        val (name, json) = latestPair
                        val summaryRes = com.example.core.backup.BackupRestoreHelper.parseBackupSummary(json)
                        if (summaryRes.isSuccess) {
                            pendingRestoreFileName = name
                            pendingRestoreJson = json
                            pendingRestoreSummary = summaryRes.getOrNull()
                            isAutoRestoreMode = true
                            showRestoreConfirmDialog = true
                        } else {
                            backupStatusMessage = summaryRes.exceptionOrNull()?.message ?: "فایل یافت‌شده معتبر نیست."
                            backupStatusIsError = true
                        }
                    } else {
                        val latestName = onGetLatestBackupName(context)
                        if (latestName != null) {
                            pendingRestoreFileName = latestName
                            pendingRestoreJson = null
                            pendingRestoreSummary = null
                            isAutoRestoreMode = true
                            showRestoreConfirmDialog = true
                        } else {
                            backupStatusMessage = "فایل پشتیبانی در پوشه Downloads یافت نشد. لطفاً فایل JSON را دستی انتخاب کنید."
                            backupStatusIsError = true
                        }
                    }
                }
            },
            onPickBackupFile = {
                if (!LicenseManager.isFeatureUnlocked(context)) {
                    showBackupDialog = false
                    showPurchaseDialog = true
                    return@BackupRestoreHubDialog
                }
                try {
                    filePickerLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                } catch (e: Exception) {
                    backupStatusMessage = "خطا در باز کردن انتخاب‌گر فایل: ${e.message}"
                    backupStatusIsError = true
                }
            },
            onClearStatus = { backupStatusMessage = null },
            onDismiss = {
                if (!isBackingUp && !isRestoring) {
                    showBackupDialog = false
                }
            }
        )
    }

    // 6. Modal Dialog: Exit Confirmation
    if (showExitDialog) {
        SettingsModalDialog(
            onDismissRequest = { showExitDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.PowerSettingsNew,
                iconColor = AppTheme.colors.danger,
                iconBgColor = AppTheme.colors.dangerBg,
                title = "خروج از برنامه",
                subtitle = "بستن کامل برنامه «شیفت‌نگار»"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "آیا مایل به خروج کامل از اپلیکیشن «شیفت‌نگار» هستید؟",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Button(
                    onClick = {
                        showExitDialog = false
                        (context as? Activity)?.finish()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("خروج کامل از برنامه", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                }
            }
        }
    }

    // 7. Modal Dialog: Contact Support
    if (showSupportDialog) {
        var supportMessage by remember { mutableStateOf("") }

        SettingsModalDialog(
            onDismissRequest = { showSupportDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.SupportAgent,
                iconColor = AppTheme.colors.info,
                iconBgColor = AppTheme.colors.infoBg,
                title = "ارتباط با پشتیبانی",
                subtitle = "ارسال نظرات، پیشنهادات و گزارش مشکلات به توسعه‌دهنده"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = supportMessage,
                    onValueChange = { supportMessage = it },
                    label = { Text("متن پیام شما") },
                    placeholder = { Text("مشکل، پیشنهاد یا نظر خود را بنویسید...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                    maxLines = 6,
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSupportDialog = false },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("انصراف")
                    }

                    Button(
                        onClick = {
                            val launched = AppUpdateManager.openSupportEmailComposer(context, supportMessage)
                            if (launched) {
                                showSupportDialog = false
                            }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ارسال")
                    }
                }
            }
        }
    }

    // 8. Modal Dialog: App Update (shares unified AppUpdateManager logic with auto-check)
    if (showManualUpdateDialog) {
        var isCheckingUpdate by remember { mutableStateOf(false) }
        var updateResult by remember { mutableStateOf<AppUpdateManager.UpdateInfo?>(null) }

        LaunchedEffect(Unit) {
            isCheckingUpdate = true
            updateResult = AppUpdateManager.checkForUpdate(context, force = true)
            isCheckingUpdate = false
        }

        val themeColors = AppTheme.colors
        val detectedStore = updateResult?.storeType ?: AppUpdateManager.detectStoreSource(context)
        val storeActionLabel = when {
            updateResult?.isUpdateAvailable == true -> "بروزرسانی"
            detectedStore == com.example.core.licensing.StoreType.CAFE_BAZAAR -> "کافه‌بازار"
            detectedStore == com.example.core.licensing.StoreType.MYKET -> "مایکت"
            else -> "صفحه انتشار"
        }

        SettingsModalDialog(
            onDismissRequest = { showManualUpdateDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.CloudDownload,
                iconColor = themeColors.success,
                iconBgColor = themeColors.successBg,
                title = "بروزرسانی برنامه",
                subtitle = "بررسی و دریافت جدیدترین نسخه شیفت‌نگار"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isCheckingUpdate) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(36.dp),
                        color = themeColors.primaryAccent
                    )
                    Text(
                        text = "در حال بررسی وضعیت آخرین نسخه...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = themeColors.textSecondary
                    )
                } else {
                    Surface(
                        color = themeColors.cardSubtleBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, themeColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "نسخه فعلی شما: ${BuildConfig.VERSION_NAME.toPersianDigits()}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = themeColors.textPrimary
                            )
                            val info = updateResult
                            if (info != null && info.isUpdateAvailable) {
                                Text(
                                    text = "نسخه جدید: ${info.latestVersionName.toPersianDigits()}",
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = themeColors.primaryAccent
                                )
                            }
                            val statusMessage = when (info?.status) {
                                AppUpdateManager.UpdateCheckStatus.UPDATE_AVAILABLE ->
                                    "نسخه جدیدی از شیفت نگار در دسترس است. برای استفاده از قابلیت‌های جدید و بهبودهای برنامه، آن را بروزرسانی کنید."
                                AppUpdateManager.UpdateCheckStatus.OFFLINE ->
                                    "اتصال اینترنت برقرار نیست. لطفاً پس از اتصال دوباره بررسی کنید."
                                AppUpdateManager.UpdateCheckStatus.ERROR ->
                                    "در بررسی نسخه جدید خطایی رخ داد. می‌توانید وضعیت را مستقیم از فروشگاه بررسی کنید."
                                AppUpdateManager.UpdateCheckStatus.NO_SOURCE_CONFIGURED ->
                                    "در حال حاضر سرور بررسی خودکار نسخه تنظیم نشده است. می‌توانید آخرین نسخه را مستقیم از فروشگاه بررسی کنید."
                                AppUpdateManager.UpdateCheckStatus.UP_TO_DATE,
                                AppUpdateManager.UpdateCheckStatus.SKIPPED_COOLDOWN,
                                null ->
                                    "برنامه شما به‌روز است و از آخرین نسخه رسمی استفاده می‌کنید."
                            }
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = themeColors.textSecondary
                            )
                            if (info != null && info.isUpdateAvailable && info.releaseNotes.isNotBlank()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    color = themeColors.divider
                                )
                                Text(
                                    text = info.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = themeColors.textSecondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showManualUpdateDialog = false },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, themeColors.cardBorder)
                        ) {
                            Text("بستن", color = themeColors.textSecondary)
                        }

                        Button(
                            onClick = {
                                showManualUpdateDialog = false
                                AppUpdateManager.openStoreUpdatePage(context, detectedStore)
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themeColors.primaryAccent,
                                contentColor = themeColors.onPrimaryAccent
                            )
                        ) {
                            Text(storeActionLabel)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Professional Full Screen Showcase for "شیفت من" with Top Right Back Arrow
 */
@Composable
private fun AboutFeaturesDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars)
            ) {
                val appColors = AppTheme.colors
                // Top Navigation Header Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = appColors.heroStart,
                    shadowElevation = 0.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        appColors.heroStart,
                                        appColors.heroEnd
                                    )
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        // Top Right: Back Arrow Button (In Persian RTL layout, Start is on the Right)
                        Row(
                            modifier = Modifier.align(Alignment.CenterStart),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onDismiss) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(appColors.onHero.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "بازگشت و خروج",
                                        tint = appColors.onHero,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }

                        // Top Center Title
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "درباره «شیفت‌نگار»",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = appColors.onHero
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "شناسه، قابلیت‌ها و مشخصات فنی",
                                style = MaterialTheme.typography.labelSmall,
                                color = appColors.onHero.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Scrollable Content Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Hero Brand Header Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        shadowElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                shadowElevation = 0.dp,
                                modifier = Modifier.size(60.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = "لوگو شیفت‌نگار",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "شیفت‌نگار (ShiftNegar)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "سامانه هوشمند و جامع مدیریت شیفت‌های کاری، کاردکس، محاسبات حقوق و ویجت‌های اندروید",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "نسخه ${BuildConfig.VERSION_NAME.toPersianDigits()}",
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Surface(
                                    color = appColors.successBg,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "۱۰۰٪ آفلاین و امن",
                                        color = appColors.onSuccessBg,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Quick Highlights 2x2 Grid
                    val aboutColors = AppTheme.colors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickStatCard(
                            icon = Icons.Default.CalendarMonth,
                            title = "تقویم جلالی",
                            value = "۱۰۰۰ ساله نجومی",
                            color = aboutColors.info,
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            icon = Icons.Default.Layers,
                            title = "ویجت‌های زنده",
                            value = "۵ ویجت کاربردی",
                            color = aboutColors.violet,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickStatCard(
                            icon = Icons.Default.Calculate,
                            title = "قانون کار",
                            value = "محاسبه دقیق حقوق",
                            color = aboutColors.warning,
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            icon = Icons.Default.Security,
                            title = "حریم خصوصی",
                            value = "ذخیره‌سازی محلی",
                            color = aboutColors.success,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Category 1: Shift & Calendar Engine
                    FeatureCategoryHeader(
                        title = "۱. تقویم و شیفت‌بندی چرخشی (Shift Engine)",
                        icon = Icons.Default.CalendarMonth,
                        color = aboutColors.info
                    )

                    FeatureItemCard(
                        icon = Icons.Default.CalendarMonth,
                        iconColor = aboutColors.info,
                        title = "تقویم هوشمند نوبت‌کاری و مناسبت‌ها",
                        description = "موتور محاسباتی جلالی ۱۰۰۰ ساله با ۳ حالت نمایش: تقویم گرافیکی، کاردکس ماهانه و تقویم ۴ گروهه همزمان (الف، ب، ج، د)."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Tune,
                        iconColor = aboutColors.info,
                        title = "پشتیبانی از تمام الگوهای شیفت",
                        description = "پشتیبانی کامل از ۲ شیفت، ۳ شیفت، ۴ شیفت، ۱۲ ساعته، ۲۴/۴۸، روزکار/شب‌کار و الگوهای چرخشی سفارشی."
                    )

                    // Category 2: Widgets & Live Notifications
                    FeatureCategoryHeader(
                        title = "۲. ویجت‌ها و سرویس‌های زنده (Widgets & Notifications)",
                        icon = Icons.Default.Layers,
                        color = aboutColors.violet
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Layers,
                        iconColor = aboutColors.violet,
                        title = "۵ ویجت کاربردی صفحه اصلی (App Widgets)",
                        description = "شامل ویجت شیفت امروز، ویجت شیفت بعدی، ویجت تقویم و مناسبت‌ها، ویجت برنامه چند روز آینده و ویجت تخمین حقوق."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Notifications,
                        iconColor = aboutColors.chartLeave,
                        title = "اعلان دائمی نوار وضعیت (Persistent Notification)",
                        description = "نمایش زنده شیفت امروز، ساعت شروع و پایان و مناسبت‌ها روی نوار وضعیت و قفل صفحه بدون مصرف باتری."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Schedule,
                        iconColor = aboutColors.violet,
                        title = "سیستم هوشمند یادآوری شیفت فردا",
                        description = "اعلان خودکار یادآوری نوبت کاری فردا در ساعت دلخواه شب قبل با پشتیبانی کامل از اندروید ۱۳+."
                    )

                    // Category 3: Labor Law Salary Calculator
                    FeatureCategoryHeader(
                        title = "۳. محاسبه‌گر حقوق و دستمزد قانون کار (Salary Calculator)",
                        icon = Icons.Default.Calculate,
                        color = aboutColors.warning
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Calculate,
                        iconColor = aboutColors.warning,
                        title = "محاسبه کامل حقوق و اضافه کاری",
                        description = "محاسبه دقیق دستمزد پایه، اضافه‌کاری عادی (۴۰٪)، جمعه‌کاری (۴۰٪)، شب‌کاری (۳۵٪) و مانده مرخصی."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Business,
                        iconColor = aboutColors.warning,
                        title = "انواع فوق‌العاده نوبت‌کاری (Shift Allowances)",
                        description = "محاسبه خودکار و دقیق فوق‌العاده شیفت‌های ۱۰٪، ۱۵٪، ۲۲.۵٪ و ۳۵٪ مطابق با آخرین مصوبات وزارت کار."
                    )

                    // Category 4: Swapping, Tasks & Notes
                    FeatureCategoryHeader(
                        title = "۴. جابجایی شیفت، وظایف و یادداشت‌ها (Swapping & Tasks)",
                        icon = Icons.Default.SwapHoriz,
                        color = aboutColors.success
                    )

                    FeatureItemCard(
                        icon = Icons.Default.SwapHoriz,
                        iconColor = aboutColors.success,
                        title = "مدیریت تعویض و جابجایی شیفت",
                        description = "دکمه دسترسی سریع برای ثبت جابجایی شیفت با همکاران، تعیین وضعیت تسویه و آرشیو کامل تعویض‌ها."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.AssignmentTurnedIn,
                        iconColor = aboutColors.success,
                        title = "مدیریت کارهای روزانه و چک‌لیست (To-Do List)",
                        description = "ثبت وظایف شیفت کاری، اولویت‌بندی (فوری، مهم، عادی) و یادآوری دقیق زمان انجام کارها."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.EventNote,
                        iconColor = aboutColors.tertiaryAccent,
                        title = "ثبت یادداشت و گزارش تحویل شیفت",
                        description = "ثبت وقایع روزانه، یادداشت‌های تحویل کاری به شیفت بعدی و جستجوی سریع در تاریخچه یادداشت‌ها."
                    )

                    // Category 5: Analytics & Export
                    FeatureCategoryHeader(
                        title = "۵. گزارش‌گیری تحلیلی و اکسل (Analytics & Reports)",
                        icon = Icons.Default.QueryStats,
                        color = aboutColors.holiday
                    )

                    FeatureItemCard(
                        icon = Icons.Default.QueryStats,
                        iconColor = aboutColors.holiday,
                        title = "نمودارها و گزارشات تفکیکی ماهانه",
                        description = "نمودارهای دایره‌ای و خطی تفکیک ساعات کارکرد واقعی، استراحت، مرخصی استحقاقی/استعلاجی و غیبت."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.UploadFile,
                        iconColor = aboutColors.holiday,
                        title = "خروجی فایل اکسل (CSV Export)",
                        description = "امکان استخراج فاکتور کارکرد ماهانه به‌صورت فایل استاندارد اکسل جهت ارائه به بخش حسابداری."
                    )

                    // Category 6: Security & Themes
                    FeatureCategoryHeader(
                        title = "۶. امنیت، پشتیبان‌گیری و شخصی‌سازی (Security & Themes)",
                        icon = Icons.Default.Security,
                        color = aboutColors.primaryAccent
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Backup,
                        iconColor = aboutColors.primaryAccent,
                        title = "پشتیبان‌گیری و بازیابی آفلاین (JSON)",
                        description = "ذخیره‌سازی ۱۰۰٪ محلی اطلاعات با قابلیت استخراج فایل پشتیبان و انتقال آسان به گوشی دیگر."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Palette,
                        iconColor = aboutColors.info,
                        title = "شخصی‌سازی ظاهری و قلم‌های فارسی",
                        description = "پشتیبانی کامل از تم تاریک و روشن، سفارشی‌سازی رنگ شیفت‌ها و انتخاب قلم‌های محبوب (وزیرمتن، ایران‌یکان، شبنم)."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.School,
                        iconColor = aboutColors.violet,
                        title = "مرکز آموزش و راهنمای تعاملی (Learning Hub)",
                        description = "آموزش‌های متنی و تصویری تمام بخش‌های برنامه، ترفندهای استفاده و قوانین مربوط به نوبت‌کاری."
                    )

                    // Privacy & Security Banner
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = aboutColors.success,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تضمین حریم خصوصی و امنیت داده‌ها",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "تمام داده‌های شما درون پایگاه داده امن محلی دستگاه ذخیره شده و به هیچ سرور یا اینترنت ارسال نمی‌شود.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Bottom Exit Button
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "بازگشت به برنامه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickStatCard(
    icon: ImageVector,
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(0.85.dp, color.copy(alpha = 0.22f)),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = color.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun FeatureCategoryHeader(
    title: String,
    icon: ImageVector,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun FeatureItemCard(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    description: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = iconColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

private fun generateSampleBackupJson(pattern: ShiftPattern?): String {
    return """
    {
      "app": "ShiftMan",
      "version": "1.0.0",
      "exportDate": "${JalaliDate.today().toIsoString()}",
      "activeShift": {
        "shiftTitle": "${pattern?.shiftName ?: "شیفت کاری"}",
        "group": "${pattern?.groupCode ?: "A"}",
        "cycleLength": ${pattern?.cycleLength ?: 8}
      }
    }
    """.trimIndent()
}

@Composable
private fun SettingsGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val appColors = AppTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = appColors.cardBg,
        border = BorderStroke(0.85.dp, appColors.cardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = 14.dp),
        color = AppTheme.colors.divider,
        thickness = 0.75.dp
    )
}

@Composable
private fun SettingsListRowItem(
    title: String,
    icon: ImageVector,
    iconColor: Color,
    iconBgColor: Color = Color.Transparent,
    subtitle: String? = null,
    badgeText: String? = null,
    onClick: () -> Unit,
    showChevron: Boolean = true,
    isDestructive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val hapticManager = rememberHapticManager()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(onClick = {
                hapticManager.performSelectionFeedback()
                onClick()
            })
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Naked direct linear icon without any surrounding frame or background shape
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.5.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            if (showChevron) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsGridCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(114.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.linearGradient(gradientColors)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = com.example.ui.theme.readableOnColor(gradientColors.firstOrNull() ?: AppTheme.colors.primaryAccent),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    color = gradientColors.first().copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = gradientColors.first(),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SettingsModalDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(AppTheme.colors.scrim)
                .clickable(onClick = onDismissRequest)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxAllowedHeight = maxHeight * 0.85f
            val appColors = AppTheme.colors
            Surface(
                modifier = modifier
                    .fillMaxWidth(0.95f)
                    .heightIn(max = maxAllowedHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = false) {}, // consume click to prevent auto-close
                shape = RoundedCornerShape(18.dp),
                color = appColors.cardBg,
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(0.85.dp, appColors.cardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun SettingsDialogHeader(
    icon: ImageVector,
    iconColor: Color,
    iconBgColor: Color,
    title: String,
    subtitle: String
) {
    val appColors = AppTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = CircleShape,
            color = iconColor.copy(alpha = if (appColors.isDark) 0.18f else 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = appColors.textPrimary,
                fontSize = 15.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = appColors.textSecondary,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
    HorizontalDivider(
        color = appColors.divider,
        thickness = 0.75.dp
    )
    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Normal,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

