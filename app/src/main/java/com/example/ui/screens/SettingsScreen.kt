package com.example.ui.screens

import com.example.BuildConfig
import com.example.core.licensing.LicenseManager
import com.example.ui.components.TrialBannerCard
import com.example.ui.components.PurchaseDialog
import com.example.ui.theme.isAppInDarkTheme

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
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Work
import com.example.core.security.SecurityPreferences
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
import androidx.compose.runtime.Composable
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
    appFont: AppFont = AppFont.YEKAN,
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
    onNavigateToTasks: () -> Unit = {},
    onNavigateToAccountSecurity: () -> Unit = {},
    onNavigateToLearningHub: () -> Unit = {},
    onPerformBackup: suspend (Context) -> Result<String> = { Result.success("ShiftMan_Backup.json") },
    onPerformRestoreJson: suspend (String) -> Result<Int> = { Result.success(0) },
    onPerformAutoRestore: suspend (Context) -> Result<Int> = { Result.success(0) },
    onGetLatestBackupName: suspend (Context) -> String? = { null }
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showHolidays by remember { mutableStateOf(true) }

    // Rename Shift Dialog
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameInput by remember { mutableStateOf(activePattern?.shiftName ?: "") }

    // Backup Dialog States
    var showBackupConfirmDialog by remember { mutableStateOf(false) }
    var isBackingUp by remember { mutableStateOf(false) }
    var showBackupSuccessDialog by remember { mutableStateOf(false) }
    var backupResultFileName by remember { mutableStateOf("") }

    // Restore Dialog States
    var showRestoreOptionsDialog by remember { mutableStateOf(false) }
    var showRestoreConfirmDialog by remember { mutableStateOf(false) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }
    var pendingRestoreFileName by remember { mutableStateOf<String?>(null) }
    var isAutoRestoreMode by remember { mutableStateOf(false) }
    var isRestoring by remember { mutableStateOf(false) }
    var showRestoreSuccessDialog by remember { mutableStateOf(false) }
    var restoredItemsCount by remember { mutableStateOf(0) }
    var restoreJsonInput by remember { mutableStateOf("") }

    // Licensing & Trial States
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var licenseInfo by remember { mutableStateOf(LicenseManager.getLicenseInfo(context)) }

    // About & Features Showcase
    var showAboutFeaturesDialog by remember { mutableStateOf(false) }

    // Grid Menu Modal Dialog States
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showTypographyDialog by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf(false) }
    var showWidgetAndNotificationDialog by remember { mutableStateOf(false) }
    var showShiftPatternDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    // File Picker for Manual Restore
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val json = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    pendingRestoreJson = json
                    pendingRestoreFileName = uri.lastPathSegment?.substringAfterLast('/') ?: "فایل انتخاب شده"
                    isAutoRestoreMode = false
                    showRestoreOptionsDialog = false
                    showRestoreConfirmDialog = true
                }
            } catch (e: Exception) {
                Toast.makeText(context, "خطا در خواندن فایل پشتیبان: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Full-width Header covering status bar (Matching ShiftsScreen style)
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isDark) MaterialTheme.colorScheme.outlineVariant else Color.White.copy(alpha = 0.3f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = if (isDark) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "تنظیمات و شخصی‌سازی",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "تنظیمات یادآوری شیفت، تم، نوع شیفت کاری و پشتیبان‌گیری",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

        // Licensing & Trial Status Banner
        TrialBannerCard(
            licenseInfo = licenseInfo,
            onOpenPurchaseDialog = { showPurchaseDialog = true },
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val securityPrefs = remember { SecurityPreferences.getInstance(context) }
        val isPinEnabled by securityPrefs.isPinEnabled.collectAsState()
        val isBiometricEnabled by securityPrefs.isBiometricEnabled.collectAsState()

        Spacer(modifier = Modifier.height(14.dp))

        // 2-Column Grid List for Settings Menu
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Row 1: Account & Security & Appearance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsGridCard(
                    title = "حساب و امنیت",
                    subtitle = "پروفایل، رمز و اثر انگشت",
                    badgeText = if (isPinEnabled || isBiometricEnabled) "محافظت‌شده" else "ورود",
                    icon = Icons.Default.Security,
                    gradientColors = listOf(Color(0xFF0D9488), Color(0xFF0F766E)),
                    onClick = onNavigateToAccountSecurity,
                    modifier = Modifier.weight(1f)
                )

                SettingsGridCard(
                    title = "ظاهر برنامه",
                    subtitle = "حالت شب، روز و تم سیستم",
                    badgeText = themeMode.title,
                    icon = Icons.Default.Palette,
                    gradientColors = listOf(Color(0xFF8B5CF6), Color(0xFF6366F1)),
                    onClick = { showAppearanceDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2: Text Format & Tasks Management
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsGridCard(
                    title = "قالب و قلم متن",
                    subtitle = "انتخاب فونت و اندازه متن",
                    badgeText = appFont.title,
                    icon = Icons.Default.FormatSize,
                    gradientColors = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)),
                    onClick = { showTypographyDialog = true },
                    modifier = Modifier.weight(1f)
                )

                SettingsGridCard(
                    title = "مدیریت کارها",
                    subtitle = "ثبت وظایف و یادآوری‌ها",
                    badgeText = "ورود",
                    icon = Icons.Default.AssignmentTurnedIn,
                    gradientColors = listOf(Color(0xFF10B981), Color(0xFF047857)),
                    onClick = onNavigateToTasks,
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 3: Notifications & Widgets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsGridCard(
                    title = "اعلان و هشدار",
                    subtitle = "یادآوری هوشمند نوبت‌کاری",
                    badgeText = if (isShiftReminderEnabled) shiftLeadTime.title else "غیرفعال",
                    icon = Icons.Default.Notifications,
                    gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFB45309)),
                    onClick = { showNotificationDialog = true },
                    modifier = Modifier.weight(1f)
                )

                SettingsGridCard(
                    title = "ویجت و اعلان",
                    subtitle = "اعلان نوار و ویجت‌های صفحه",
                    badgeText = "مدیریت",
                    icon = Icons.Default.Tune,
                    gradientColors = listOf(Color(0xFF6366F1), Color(0xFF4338CA)),
                    onClick = { showWidgetAndNotificationDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 4: Shift Pattern & Backup
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsGridCard(
                    title = "الگوی نوبت‌کاری",
                    subtitle = "تنظیم چرخش شیفت و گروه",
                    badgeText = activePattern?.shiftName ?: "تعریف نشده",
                    icon = Icons.Default.Schedule,
                    gradientColors = listOf(Color(0xFF06B6D4), Color(0xFF0F766E)),
                    onClick = { showShiftPatternDialog = true },
                    modifier = Modifier.weight(1f)
                )

                SettingsGridCard(
                    title = "پشتیبان‌گیری",
                    subtitle = "ذخیره فایل و بازگردانی داده",
                    badgeText = "داده‌ها",
                    icon = Icons.Default.CloudDownload,
                    gradientColors = listOf(Color(0xFF0EA5E9), Color(0xFF0369A1)),
                    onClick = { showBackupDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 5: Learning Hub & About
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsGridCard(
                    title = "مرکز یادگیری",
                    subtitle = "آموزش امکانات و راهنما",
                    badgeText = "آموزش",
                    icon = Icons.Default.School,
                    gradientColors = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9)),
                    onClick = { onNavigateToLearningHub() },
                    modifier = Modifier.weight(1f)
                )

                SettingsGridCard(
                    title = "درباره شیفت‌نگار",
                    subtitle = "شناسه، سازنده و قابلیت‌ها",
                    badgeText = "نسخه ${BuildConfig.VERSION_NAME.toPersianDigits()}",
                    icon = Icons.Default.Info,
                    gradientColors = listOf(Color(0xFFEC4899), Color(0xFFBE185D)),
                    onClick = { showAboutFeaturesDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 6: Share & Exit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsGridCard(
                    title = "اشتراک‌گذاری",
                    subtitle = "معرفی برنامه به همکاران",
                    badgeText = "اشتراک",
                    icon = Icons.Default.Share,
                    gradientColors = listOf(Color(0xFF10B981), Color(0xFF059669)),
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
                    },
                    modifier = Modifier.weight(1f)
                )

                SettingsGridCard(
                    title = "خروج از برنامه",
                    subtitle = "بستن کامل نرم‌افزار",
                    badgeText = "خروج",
                    icon = Icons.Default.PowerSettingsNew,
                    gradientColors = listOf(Color(0xFFEF4444), Color(0xFFB91C1C)),
                    onClick = { showExitDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }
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

    // 3. Modal Dialog: Notification Settings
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

        val tomorrow = JalaliDate.today().addDays(1)
        val tomorrowShift = if (activePattern != null) {
            ShiftCalculationEngine.calculateShiftForDate(activePattern, tomorrow)
        } else null

        SettingsModalDialog(
            onDismissRequest = { showNotificationDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.Notifications,
                iconColor = Color(0xFFEA580C),
                iconBgColor = Color(0xFFFFF7ED),
                title = "تنظیمات اعلان و یادآوری",
                subtitle = "مدیریت هشدارهای هوشمند شیفت و وظایف کاری"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // System Permission Warning (if disabled)
                if (!areSystemNotificationsEnabled || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isPermissionGranted)) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "اعلان‌های برنامه در دستگاه غیرفعال هستند",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "برای دریافت به‌موقع یادآوری شیفت‌ها و وظایف کاری، دسترسی ارسال اعلان را فعال کنید.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isPermissionGranted) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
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
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("فعال‌سازی مجوز اعلان", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Section 1: Shift Reminder Toggle & Lead Time
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            ) {
                                Text(
                                    text = "یادآوری شیفت کاری",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "ارسال هشدار قبل از شروع هر نوبت کاری",
                                    fontSize = 12.sp,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = isShiftReminderEnabled,
                                onCheckedChange = { onToggleShiftReminder(it) }
                            )
                        }

                        if (isShiftReminderEnabled) {
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "زمان یادآوری قبل از شیفت:",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            ShiftReminderLeadTime.entries.forEach { option ->
                                val isSelected = shiftLeadTime == option
                                Surface(
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable { onSelectShiftLeadTime(option) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = option.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onSelectShiftLeadTime(option) },
                                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 2: Task Reminders Toggle
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = "یادآوری کارها و وظایف",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ارسال هشدار برای کارهای ثبت‌شده دارای یادآور",
                                fontSize = 12.sp,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Switch(
                            checked = isTaskReminderEnabled,
                            onCheckedChange = { onToggleTaskReminder(it) }
                        )
                    }
                }

                // Section 3: Live Preview of Next Shift Reminder
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.EventNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "پیش‌نمایش اعلان شیفت فردا (${tomorrow.formatPersian(true)}):",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (tomorrowShift != null && (tomorrowShift.isWork || tomorrowShift.startTime.isNotBlank())) {
                                "⏰ شیفت بعدی شما: شیفت «${tomorrowShift.title}» فردا ساعت ${tomorrowShift.startTime} شروع می‌شود.\n(یادآوری: ${shiftLeadTime.title})"
                            } else {
                                "فردا شیفت کاری فعالی برای یادآوری وجود ندارد (استراحت / مرخصی)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                        )
                    }
                }

                // Section 4: Test Notification Action Button
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isPermissionGranted) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSendTestNotification()
                            Toast.makeText(context, "اعلان آزمایشی ارسال شد.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ارسال اعلان آزمایشی (تست)",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    // Modal Dialog: Widgets & Persistent Notification Settings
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

        SettingsModalDialog(
            onDismissRequest = { showWidgetAndNotificationDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.Tune,
                iconColor = Color(0xFF6366F1),
                iconBgColor = Color(0xFFEEF2FF),
                title = "ویجت‌ها و اعلان دائمی",
                subtitle = "تنظیمات اعلان ثابت نوار وضعیت و ویجت‌های صفحه اصلی"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "اعلان دائمی (Persistent Notification):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                            ) {
                                Text(
                                    text = "فعالسازی اعلان دائمی",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "نمایش دائمی تاریخ و شیفت در نوار وضعیت",
                                    fontSize = 12.sp,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = isPersistentNotificationEnabled,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val hasPermission = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasPermission) {
                                                notificationPrefs.setPersistentNotificationEnabled(true)
                                                com.example.notification.NotificationScheduler.syncAll(context)
                                                Toast.makeText(context, "اعلان دائمی با موفقیت فعال شد.", Toast.LENGTH_SHORT).show()
                                            } else {
                                                persistentPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        } else {
                                            notificationPrefs.setPersistentNotificationEnabled(true)
                                            com.example.notification.NotificationScheduler.syncAll(context)
                                            Toast.makeText(context, "اعلان دائمی با موفقیت فعال شد.", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        notificationPrefs.setPersistentNotificationEnabled(false)
                                        com.example.notification.NotificationScheduler.syncAll(context)
                                        Toast.makeText(context, "اعلان دائمی غیرفعال شد.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }

                        if (isPersistentNotificationEnabled) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(10.dp))

                            SettingSwitchRow(
                                title = "نمایش تاریخ شمسی",
                                subtitle = "درج روز، ماه و سال در متن اعلان",
                                checked = showDateInNotification,
                                onCheckedChange = { checked ->
                                    notificationPrefs.setShowDateInNotification(checked)
                                    com.example.notification.NotificationScheduler.syncAll(context)
                                }
                            )

                            SettingSwitchRow(
                                title = "نمایش شیفت امروز",
                                subtitle = "عنوان و وضعیت نوبت کاری امروز",
                                checked = showTodayShiftInNotification,
                                onCheckedChange = { checked ->
                                    notificationPrefs.setShowTodayShiftInNotification(checked)
                                    com.example.notification.NotificationScheduler.syncAll(context)
                                }
                            )

                            SettingSwitchRow(
                                title = "نمایش شیفت بعدی",
                                subtitle = "مشخصات و عنوان نوبت کاری بعدی",
                                checked = showNextShiftInNotification,
                                onCheckedChange = { checked ->
                                    notificationPrefs.setShowNextShiftInNotification(checked)
                                    com.example.notification.NotificationScheduler.syncAll(context)
                                }
                            )

                            SettingSwitchRow(
                                title = "نمایش مناسبت‌ها",
                                subtitle = "مناسبت و تعطیلات رسمی روز",
                                checked = showHolidaysInNotification,
                                onCheckedChange = { checked ->
                                    notificationPrefs.setShowHolidaysInNotification(checked)
                                    com.example.notification.NotificationScheduler.syncAll(context)
                                }
                            )

                            SettingSwitchRow(
                                title = "نمایش ساعت شیفت",
                                subtitle = "بازه زمانی شروع و پایان شیفت کاری",
                                checked = showShiftTimeInNotification,
                                onCheckedChange = { checked ->
                                    notificationPrefs.setShowShiftTimeInNotification(checked)
                                    com.example.notification.NotificationScheduler.syncAll(context)
                                }
                            )

                            SettingSwitchRow(
                                title = "بروزرسانی خودکار",
                                subtitle = "به‌روزرسانی خودکار در تغییر روز و نوبت کاری",
                                checked = autoUpdateNotification,
                                onCheckedChange = { checked ->
                                    notificationPrefs.setAutoUpdateNotification(checked)
                                    com.example.notification.NotificationScheduler.syncAll(context)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "ویجت‌های ۵ گانه صفحه اصلی (Glance):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    color = Color(0xFFEFF6FF),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "راهنمای فعال‌سازی: جهت استفاده، انگشت خود را روی صفحه اصلی گوشی (Home Screen) نگه دارید و از منوی ویجت‌ها (Widgets)، ویجت مورد نظر خود را به صفحه اضافه نمایید.",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = Color(0xFF1E40AF),
                            lineHeight = 16.sp
                        )
                    }
                }

                listOf(
                    "۱. شیفت امروز" to "ابعاد 4x2 / 5x2 - شمارش معکوس و رنگ‌بندی استاندارد شیفت",
                    "۲. شیفت بعدی" to "ابعاد 3x2 - نمایش فاصله زمانی تا شروع نوبت بعدی",
                    "۳. چند روز آینده" to "ابعاد 4x3 - جدول ۵ روز آینده و نوبت کاری",
                    "۴. تقویم + شیفت" to "ابعاد 3x2 - تاریخ شمسی، مناسبت‌ها و نوبت کاری",
                    "۵. حقوق و دستمزد" to "ابعاد 3x2 - کارکرد ماه، اضافه‌کاری و حقوق برآوردی"
                ).forEach { (title, desc) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(desc, style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    // 1. Backup Confirmation Dialog
    if (showBackupConfirmDialog) {
        SettingsModalDialog(
            onDismissRequest = { if (!isBackingUp) showBackupConfirmDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.CloudDownload,
                iconColor = Color(0xFF0284C7),
                iconBgColor = Color(0xFFE0F2FE),
                title = "پشتیبان‌گیری از اطلاعات",
                subtitle = "تهیه نسخه پشتیبان از کلیه داده‌های برنامه"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "• شامل کلیه شیفت‌های کاری، اضافه کارها، مرخصی‌ها، یادداشت‌ها، تسک‌ها و تنظیمات.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "• فایل پشتیبان به صورت خودکار در پوشه دانلودها (Downloads) با نام اختصاصی ذخیره خواهد شد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        showBackupConfirmDialog = false
                        coroutineScope.launch {
                            isBackingUp = true
                            val result = onPerformBackup(context)
                            isBackingUp = false
                            if (result.isSuccess) {
                                backupResultFileName = result.getOrNull() ?: "ShiftMan_Backup.json"
                                showBackupSuccessDialog = true
                            } else {
                                Toast.makeText(context, "خطا در پشتیبان‌گیری: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("شروع پشتیبان‌گیری", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }

    // 2. Backup Success Dialog
    if (showBackupSuccessDialog) {
        SettingsModalDialog(
            onDismissRequest = { showBackupSuccessDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.CheckCircle,
                iconColor = Color(0xFF16A34A),
                iconBgColor = Color(0xFFDCFCE7),
                title = "پشتیبان‌گیری موفقیت‌آمیز",
                subtitle = "فایل با موفقیت در پوشه دانلود ذخیره گردید"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF16A34A).copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color(0xFF16A34A).copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "محل ذخیره فایل پشتیبان:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Downloads / ShiftMan / $backupResultFileName",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    // 3. Restore Options Dialog
    if (showRestoreOptionsDialog) {
        SettingsModalDialog(
            onDismissRequest = { showRestoreOptionsDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.Restore,
                iconColor = Color(0xFF6366F1),
                iconBgColor = Color(0xFFEEF2FF),
                title = "بازیابی نسخه پشتیبان",
                subtitle = "نحوه بازیابی اطلاعات را انتخاب کنید"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Option A: Auto restore from Downloads
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            coroutineScope.launch {
                                val latestName = onGetLatestBackupName(context)
                                if (latestName != null) {
                                    pendingRestoreFileName = latestName
                                    isAutoRestoreMode = true
                                    showRestoreOptionsDialog = false
                                    showRestoreConfirmDialog = true
                                } else {
                                    Toast.makeText(context, "فایل پشتیبانی در پوشه دانلودها یافت نشد. لطفاً از گزینه انتخاب دستی استفاده کنید.", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "بازیابی خودکار از حافظه",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "شناسایی سریع آخرین فایل ذخیره شده در پوشه دانلود",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Option B: Manual File Selection via File Picker
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            try {
                                filePickerLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                            } catch (e: Exception) {
                                Toast.makeText(context, "خطا در باز کردن انتخاب‌گر فایل: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6366F1).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = Color(0xFF6366F1),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "انتخاب دستی فایل پشتیبان",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "انتخاب فایل JSON از حافظه داخلی، پیام‌رسان‌ها و...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // 4. Restore Confirmation Dialog
    if (showRestoreConfirmDialog) {
        SettingsModalDialog(
            onDismissRequest = { if (!isRestoring) showRestoreConfirmDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.Warning,
                iconColor = Color(0xFFDC2626),
                iconBgColor = Color(0xFFFEE2E2),
                title = "تأیید بازیابی اطلاعات",
                subtitle = "جایگزینی اطلاعات فعلی با فایل پشتیبان"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "فایل انتخاب شده: ${pendingRestoreFileName ?: "نسخه پشتیبان"}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "توجه: اطلاعات فعلی برنامه با اطلاعات موجود در فایل پشتیبان جایگزین خواهند شد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        showRestoreConfirmDialog = false
                        coroutineScope.launch {
                            isRestoring = true
                            val result = if (isAutoRestoreMode) {
                                onPerformAutoRestore(context)
                            } else {
                                pendingRestoreJson?.let { onPerformRestoreJson(it) } ?: Result.failure(Exception("محتوای فایل خالی است"))
                            }
                            isRestoring = false
                            if (result.isSuccess) {
                                restoredItemsCount = result.getOrNull() ?: 0
                                showRestoreSuccessDialog = true
                            } else {
                                Toast.makeText(context, "خطا در بازیابی: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    enabled = !isRestoring,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تأیید و بازیابی اطلاعات", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }

    // 5. Restore Success Dialog
    if (showRestoreSuccessDialog) {
        SettingsModalDialog(
            onDismissRequest = { showRestoreSuccessDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.CheckCircle,
                iconColor = Color(0xFF16A34A),
                iconBgColor = Color(0xFFDCFCE7),
                title = "بازیابی موفقیت‌آمیز",
                subtitle = "داده‌ها با موفقیت بازگردانی شدند"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF16A34A).copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color(0xFF16A34A).copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "تمامی شیفت‌ها، تقویم کاری، یادداشت‌ها، اضافه‌کاری‌ها و تسک‌ها با موفقیت بازگردانی شدند.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    // Rename Shift Dialog
    if (showRenameDialog && activePattern != null) {
        SettingsModalDialog(
            onDismissRequest = { showRenameDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.Edit,
                iconColor = Color(0xFF0284C7),
                iconBgColor = Color(0xFFE0F2FE),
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
                    shape = RoundedCornerShape(14.dp)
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
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ذخیره تغییرات", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }

    // Comprehensive About & Features Showcase Modal
    if (showAboutFeaturesDialog) {
        AboutFeaturesDialog(onDismiss = { showAboutFeaturesDialog = false })
    }

    // 1. Modal Dialog: Appearance Settings
    if (showAppearanceDialog) {
        SettingsModalDialog(
            onDismissRequest = { showAppearanceDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.Palette,
                iconColor = Color(0xFF0284C7),
                iconBgColor = Color(0xFFE0F2FE),
                title = "تم‌های رنگی و استایل ظاهری",
                subtitle = "شخصی‌سازی پالت رنگ و حالت شب/روز"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 2x2 Grid of Theme Styles matching the user's reference design
                val styles = AppThemeStyle.entries
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (i in styles.indices step 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val style1 = styles[i]
                            ThemeStyleCard(
                                style = style1,
                                isSelected = themeStyle == style1,
                                onClick = { onSelectThemeStyle(style1) },
                                modifier = Modifier.weight(1f)
                            )
                            if (i + 1 < styles.size) {
                                val style2 = styles[i + 1]
                                ThemeStyleCard(
                                    style = style2,
                                    isSelected = themeStyle == style2,
                                    onClick = { onSelectThemeStyle(style2) },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                Text(
                    text = "حالت تم برنامه (شب / روز / سیستم):",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val isSelected = themeMode == mode
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectThemeMode(mode) }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = mode.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 2. Modal Dialog: Typography Settings
    if (showTypographyDialog) {
        SettingsModalDialog(
            onDismissRequest = { showTypographyDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.FormatSize,
                iconColor = Color(0xFF7C3AED),
                iconBgColor = Color(0xFFF5F3FF),
                title = "تنظیمات قلم و فونت",
                subtitle = "انتخاب فونت فارسی دلخواه و اندازه متن"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "انتخاب قلم (فونت):",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                AppFont.entries.forEach { fontOption ->
                    val isSelected = appFont == fontOption
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent)
                            .clickable { onSelectAppFont(fontOption) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectAppFont(fontOption) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = fontOption.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = fontOption.family),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Text(
                    text = "اندازه قلم:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FontSizeOption.entries.forEach { sizeOption ->
                        val isSelected = fontSizeOption == sizeOption
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectFontSize(sizeOption) }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = sizeOption.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }



    // 4. Modal Dialog: Shift Pattern Settings
    if (showShiftPatternDialog) {
        SettingsModalDialog(
            onDismissRequest = { showShiftPatternDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.Schedule,
                iconColor = Color(0xFF0D9488),
                iconBgColor = Color(0xFFCCFBF1),
                title = "نوع و الگوی شیفت کاری",
                subtitle = "مدیریت ساختار شیفت و الگوهای آماده"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("شیفت فعال:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = activePattern?.let {
                                    if (it.groupCode.isNotBlank() && it.groupCode != "G") "${it.shiftName} (گروه ${it.groupCode})" else it.shiftName
                                } ?: "تعریف نشده",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (activePattern != null) {
                            TextButton(onClick = {
                                renameInput = activePattern.shiftName
                                showRenameDialog = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ویرایش نام", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        showShiftPatternDialog = false
                        onOpenShiftTypeSelector()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تغییر ساختار / نوع شیفت", fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "بارگذاری الگوهای سریع:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onLoadGenericPreset(GenericPresetType.ROTATION_2_2_1_2_1)
                            Toast.makeText(context, "الگوی ۲-۲-۱-۲-۱ بارگذاری شد.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("۲-۲-۱-۲-۱", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            onLoadGenericPreset(GenericPresetType.ROTATION_2_2_2_2)
                            Toast.makeText(context, "الگوی ۲-۲-۲-۲ بارگذاری شد.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("۲-۲-۲-۲", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            onLoadGenericPreset(GenericPresetType.ROTATION_12_24_48)
                            Toast.makeText(context, "الگوی ۱۲-۲۴-۴۸ بارگذاری شد.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("۱۲-۲۴-۴۸", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            onLoadGenericPreset(GenericPresetType.GENERAL_DAY_SHIFT)
                            Toast.makeText(context, "الگوی روزکار بارگذاری شد.", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("روزکار", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // 5. Modal Dialog: Backup & Restore
    if (showBackupDialog) {
        SettingsModalDialog(
            onDismissRequest = { showBackupDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.CloudDownload,
                iconColor = Color(0xFF4F46E5),
                iconBgColor = Color(0xFFEEF2FF),
                title = "پشتیبان‌گیری و بازیابی داده‌ها",
                subtitle = "ذخیره یا بازگردانی کامل اطلاعات برنامه"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ذخیره‌سازی اطلاعات کلیه کارها، یادآوری‌ها و تنظیمات شیفت‌نگار جهت بازگردانی در آینده.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Button(
                    onClick = {
                        if (!LicenseManager.isFeatureUnlocked(context)) {
                            showBackupDialog = false
                            showPurchaseDialog = true
                            return@Button
                        }
                        showBackupDialog = false
                        showBackupConfirmDialog = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ایجاد فایل پشتیبان جدید", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        if (!LicenseManager.isFeatureUnlocked(context)) {
                            showBackupDialog = false
                            showPurchaseDialog = true
                            return@OutlinedButton
                        }
                        showBackupDialog = false
                        showRestoreOptionsDialog = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("بازیابی اطلاعات قبلی", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // 6. Modal Dialog: Exit Confirmation
    if (showExitDialog) {
        SettingsModalDialog(
            onDismissRequest = { showExitDialog = false }
        ) {
            SettingsDialogHeader(
                icon = Icons.Default.PowerSettingsNew,
                iconColor = Color(0xFFDC2626),
                iconBgColor = Color(0xFFFEE2E2),
                title = "خروج از برنامه",
                subtitle = "بستن کامل برنامه «شیفت‌نگار»"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "آیا مایل به خروج کامل از اپلیکیشن «شیفت‌نگار» هستید؟",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Button(
                    onClick = {
                        showExitDialog = false
                        (context as? Activity)?.finish()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("خروج کامل از برنامه", fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
                // Top Navigation Header Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 6.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        Color(0xFF0F2922)
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // Top Right: Back Arrow Button (In Persian RTL layout, Start is on the Right)
                        Row(
                            modifier = Modifier.align(Alignment.CenterStart),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.22f), CircleShape)
                                    .size(42.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "بازگشت و خروج",
                                    tint = Color.White
                                )
                            }
                        }

                        // Top Center Title
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "درباره «شیفت‌نگار»",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "شناسه، قابلیت‌ها و مشخصات فنی",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Scrollable Content Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Hero Brand Header Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(18.dp),
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(68.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = "لوگو شیفت‌نگار",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "شیفت‌نگار (ShiftNegar)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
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
                                    color = Color(0xFF10B981).copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "۱۰۰٪ آفلاین و امن",
                                        color = Color(0xFF059669),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Quick Highlights 2x2 Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickStatCard(
                            icon = Icons.Default.CalendarMonth,
                            title = "تقویم جلالی",
                            value = "۱۰۰۰ ساله نجومی",
                            color = Color(0xFF2563EB),
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            icon = Icons.Default.Layers,
                            title = "ویجت‌های زنده",
                            value = "۵ ویجت کاربردی",
                            color = Color(0xFF7C3AED),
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
                            color = Color(0xFFD97706),
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            icon = Icons.Default.Security,
                            title = "حریم خصوصی",
                            value = "ذخیره‌سازی محلی",
                            color = Color(0xFF059669),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Category 1: Shift & Calendar Engine
                    FeatureCategoryHeader(
                        title = "۱. تقویم و شیفت‌بندی چرخشی (Shift Engine)",
                        icon = Icons.Default.CalendarMonth,
                        color = Color(0xFF2563EB)
                    )

                    FeatureItemCard(
                        icon = Icons.Default.CalendarMonth,
                        iconColor = Color(0xFF2563EB),
                        title = "تقویم هوشمند نوبت‌کاری و مناسبت‌ها",
                        description = "موتور محاسباتی جلالی ۱۰۰۰ ساله با ۳ حالت نمایش: تقویم گرافیکی، کاردکس ماهانه و تقویم ۴ گروهه همزمان (الف، ب، ج، د)."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Tune,
                        iconColor = Color(0xFF2563EB),
                        title = "پشتیبانی از تمام الگوهای شیفت",
                        description = "پشتیبانی کامل از ۲ شیفت، ۳ شیفت، ۴ شیفت، ۱۲ ساعته، ۲۴/۴۸، روزکار/شب‌کار و الگوهای چرخشی سفارشی."
                    )

                    // Category 2: Widgets & Live Notifications
                    FeatureCategoryHeader(
                        title = "۲. ویجت‌ها و سرویس‌های زنده (Widgets & Notifications)",
                        icon = Icons.Default.Layers,
                        color = Color(0xFF7C3AED)
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Layers,
                        iconColor = Color(0xFF7C3AED),
                        title = "۵ ویجت کاربردی صفحه اصلی (App Widgets)",
                        description = "شامل ویجت شیفت امروز، ویجت شیفت بعدی، ویجت تقویم و مناسبت‌ها، ویجت برنامه چند روز آینده و ویجت تخمین حقوق."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Notifications,
                        iconColor = Color(0xFFEA580C),
                        title = "اعلان دائمی نوار وضعیت (Persistent Notification)",
                        description = "نمایش زنده شیفت امروز، ساعت شروع و پایان و مناسبت‌ها روی نوار وضعیت و قفل صفحه بدون مصرف باتری."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Schedule,
                        iconColor = Color(0xFF7C3AED),
                        title = "سیستم هوشمند یادآوری شیفت فردا",
                        description = "اعلان خودکار یادآوری نوبت کاری فردا در ساعت دلخواه شب قبل با پشتیبانی کامل از اندروید ۱۳+."
                    )

                    // Category 3: Labor Law Salary Calculator
                    FeatureCategoryHeader(
                        title = "۳. محاسبه‌گر حقوق و دستمزد قانون کار (Salary Calculator)",
                        icon = Icons.Default.Calculate,
                        color = Color(0xFFD97706)
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Calculate,
                        iconColor = Color(0xFFD97706),
                        title = "محاسبه کامل حقوق و اضافه کاری",
                        description = "محاسبه دقیق دستمزد پایه، اضافه‌کاری عادی (۴۰٪)، جمعه‌کاری (۴۰٪)، شب‌کاری (۳۵٪) و مانده مرخصی."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Business,
                        iconColor = Color(0xFFD97706),
                        title = "انواع فوق‌العاده نوبت‌کاری (Shift Allowances)",
                        description = "محاسبه خودکار و دقیق فوق‌العاده شیفت‌های ۱۰٪، ۱۵٪، ۲۲.۵٪ و ۳۵٪ مطابق با آخرین مصوبات وزارت کار."
                    )

                    // Category 4: Swapping, Tasks & Notes
                    FeatureCategoryHeader(
                        title = "۴. جابجایی شیفت، وظایف و یادداشت‌ها (Swapping & Tasks)",
                        icon = Icons.Default.SwapHoriz,
                        color = Color(0xFF059669)
                    )

                    FeatureItemCard(
                        icon = Icons.Default.SwapHoriz,
                        iconColor = Color(0xFF059669),
                        title = "مدیریت تعویض و جابجایی شیفت",
                        description = "دکمه دسترسی سریع برای ثبت جابجایی شیفت با همکاران، تعیین وضعیت تسویه و آرشیو کامل تعویض‌ها."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.AssignmentTurnedIn,
                        iconColor = Color(0xFF059669),
                        title = "مدیریت کارهای روزانه و چک‌لیست (To-Do List)",
                        description = "ثبت وظایف شیفت کاری، اولویت‌بندی (فوری، مهم، عادی) و یادآوری دقیق زمان انجام کارها."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.EventNote,
                        iconColor = Color(0xFF0891B2),
                        title = "ثبت یادداشت و گزارش تحویل شیفت",
                        description = "ثبت وقایع روزانه، یادداشت‌های تحویل کاری به شیفت بعدی و جستجوی سریع در تاریخچه یادداشت‌ها."
                    )

                    // Category 5: Analytics & Export
                    FeatureCategoryHeader(
                        title = "۵. گزارش‌گیری تحلیلی و اکسل (Analytics & Reports)",
                        icon = Icons.Default.QueryStats,
                        color = Color(0xFFE11D48)
                    )

                    FeatureItemCard(
                        icon = Icons.Default.QueryStats,
                        iconColor = Color(0xFFE11D48),
                        title = "نمودارها و گزارشات تفکیکی ماهانه",
                        description = "نمودارهای دایره‌ای و خطی تفکیک ساعات کارکرد واقعی، استراحت، مرخصی استحقاقی/استعلاجی و غیبت."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.UploadFile,
                        iconColor = Color(0xFFE11D48),
                        title = "خروجی فایل اکسل (CSV Export)",
                        description = "امکان استخراج فاکتور کارکرد ماهانه به‌صورت فایل استاندارد اکسل جهت ارائه به بخش حسابداری."
                    )

                    // Category 6: Security & Themes
                    FeatureCategoryHeader(
                        title = "۶. امنیت، پشتیبان‌گیری و شخصی‌سازی (Security & Themes)",
                        icon = Icons.Default.Security,
                        color = Color(0xFF4F46E5)
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Backup,
                        iconColor = Color(0xFF4F46E5),
                        title = "پشتیبان‌گیری و بازیابی آفلاین (JSON)",
                        description = "ذخیره‌سازی ۱۰۰٪ محلی اطلاعات با قابلیت استخراج فایل پشتیبان و انتقال آسان به گوشی دیگر."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.Palette,
                        iconColor = Color(0xFF0284C7),
                        title = "شخصی‌سازی ظاهری و قلم‌های فارسی",
                        description = "پشتیبانی کامل از تم تاریک و روشن، سفارشی‌سازی رنگ شیفت‌ها و انتخاب قلم‌های محبوب (وزیرمتن، ایران‌یکان، شبنم)."
                    )

                    FeatureItemCard(
                        icon = Icons.Default.School,
                        iconColor = Color(0xFF8B5CF6),
                        title = "مرکز آموزش و راهنمای تعاملی (Learning Hub)",
                        description = "آموزش‌های متنی و تصویری تمام بخش‌های برنامه، ترفندهای استفاده و قوانین مربوط به نوبت‌کاری."
                    )

                    // Privacy & Security Banner
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تضمین حریم خصوصی و امنیت داده‌ها",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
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
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "بازگشت به برنامه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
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
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = color.copy(alpha = 0.15f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(36.dp)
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
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    fontWeight = FontWeight.Bold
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
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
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
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = iconColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(38.dp)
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

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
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
private fun SettingsGridCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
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
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(gradientColors)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Surface(
                    color = gradientColors.first().copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = gradientColors.first(),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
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
private fun ThemeStyleCard(
    style: AppThemeStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) Color(0xFFC59B27) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val backgroundColor = if (isSelected) Color(0xFFFFFBEB) else MaterialTheme.colorScheme.surface

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        modifier = modifier.height(130.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Top-left: Selection circle or checkmark badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Top-left selection
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color(0xFFC59B27) else Color.Transparent)
                        .border(1.5.dp, if (isSelected) Color(0xFFC59B27) else MaterialTheme.colorScheme.outline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Top-right icon
                val icon = when (style) {
                    AppThemeStyle.GLASSY -> Icons.Default.Layers
                    AppThemeStyle.LUXURY -> Icons.Default.Star
                    AppThemeStyle.CLASSIC -> Icons.Default.Palette
                    AppThemeStyle.HEAVY -> Icons.Default.Security
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color(0xFFC59B27) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Center / Bottom content
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
            ) {
                Text(
                    text = style.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Subtitle badge pill
                    Surface(
                        color = if (isSelected) Color(0xFFFEF3C7) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = style.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Color circles preview (3 overlapping circles)
                    val colors = when (style) {
                        AppThemeStyle.GLASSY -> listOf(Color(0xFF8B5CF6), Color(0xFF148677), Color(0xFF3B82F6))
                        AppThemeStyle.LUXURY -> listOf(Color(0xFF148677), Color(0xFFB45309), Color(0xFFD97706))
                        AppThemeStyle.CLASSIC -> listOf(Color(0xFFEA580C), Color(0xFF148677), Color(0xFF1E3A8A))
                        AppThemeStyle.HEAVY -> listOf(Color(0xFF9F1239), Color(0xFF475569), Color(0xFF0F172A))
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy((-6).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        colors.forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        }
                    }
                }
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
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(onClick = onDismissRequest)
                .windowInsetsPadding(WindowInsets.systemBars)
                .imePadding()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxAllowedHeight = maxHeight * 0.85f
            Surface(
                modifier = modifier
                    .fillMaxWidth(0.95f)
                    .heightIn(max = maxAllowedHeight)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(enabled = false) {}, // consume click to prevent auto-close
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 12.dp,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp)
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.size(42.dp),
            shape = CircleShape,
            color = iconBgColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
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
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 5.dp),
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
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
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

