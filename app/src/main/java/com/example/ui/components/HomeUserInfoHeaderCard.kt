package com.example.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.company.PredefinedCompanies
import com.example.core.security.SecurityPreferences
import com.example.core.update.AppUpdateManager
import com.example.ui.screens.CompanyLogoView
import com.example.ui.theme.AppTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.isAppInDarkTheme
import kotlinx.coroutines.delay
import java.io.File
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Pure presentation model filtering out blank values and the legacy placeholder default
 * so no guessed or sample identity data is ever rendered on the Home card.
 */
data class HomeUserProfileDisplay(
    val displayName: String?,
    val displayPersonnelCode: String?,
    val displayCompanyName: String?
) {
    val hasAnyField: Boolean
        get() = displayName != null || displayPersonnelCode != null || displayCompanyName != null

    companion object {
        const val LEGACY_DEFAULT_USER_NAME = "کاربر شیفت‌نگار"

        fun from(
            userName: String,
            personnelCode: String,
            organizationName: String,
            presetCompanyName: String? = null
        ): HomeUserProfileDisplay {
            val cleanName = userName.trim().takeUnless {
                it.isEmpty() || it == LEGACY_DEFAULT_USER_NAME
            }
            val cleanCode = personnelCode.trim().takeIf { it.isNotEmpty() }
            val cleanOrg = organizationName.trim()
                .ifEmpty { presetCompanyName?.trim().orEmpty() }
                .takeIf { it.isNotEmpty() }

            return HomeUserProfileDisplay(
                displayName = cleanName,
                displayPersonnelCode = cleanCode,
                displayCompanyName = cleanOrg
            )
        }
    }
}

/**
 * Formats the primary Jalali date prominently without leading zero on single-digit days.
 * Example: "چهارشنبه ۲ دی ۱۴۰۵"
 */
fun formatHeroJalaliDate(date: JalaliDate): String {
    return "${date.dayOfWeekName} ${date.day.toPersianDigits()} ${date.monthName} ${date.year.toPersianDigits()}"
}

private fun formatLocalDeviceClock(timeZoneId: String? = null): String {
    val tz = if (!timeZoneId.isNullOrBlank()) {
        TimeZone.getTimeZone(timeZoneId)
    } else {
        TimeZone.getDefault()
    }
    val calendar = Calendar.getInstance(tz)
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = calendar.get(Calendar.MINUTE)
    val second = calendar.get(Calendar.SECOND)
    return String.format(Locale.US, "%02d:%02d:%02d", hour, minute, second).toPersianDigits()
}

@Composable
private fun HomeHeaderLiveClock(
    onHero: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var activeTimeZoneId by remember { mutableStateOf<String?>(null) }
    var currentTimeText by remember { mutableStateOf(formatLocalDeviceClock()) }

    DisposableEffect(context, lifecycleOwner) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_TIMEZONE_CHANGED) {
                    activeTimeZoneId = intent.getStringExtra("time-zone")?.takeIf { it.isNotBlank() }
                }
                currentTimeText = formatLocalDeviceClock(activeTimeZoneId)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_TIME_TICK)
        }
        runCatching {
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        }

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                currentTimeText = formatLocalDeviceClock(activeTimeZoneId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    LaunchedEffect(lifecycleOwner, activeTimeZoneId) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                currentTimeText = formatLocalDeviceClock(activeTimeZoneId)
                val delayMs = (1_000L - (System.currentTimeMillis() % 1_000L)).coerceIn(50L, 1_000L)
                delay(delayMs)
            }
        }
    }

    Row(
        modifier = modifier.testTag("home_header_live_clock"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = "ساعت فعلی",
            tint = onHero.copy(alpha = 0.78f),
            modifier = Modifier
                .size(11.5.dp)
                .testTag("home_header_live_clock_icon")
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = currentTimeText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFeatureSettings = "tnum",
                    lineHeight = MaterialTheme.typography.labelSmall.fontSize * 1.15f
                ),
                color = onHero.copy(alpha = 0.80f),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.testTag("home_header_live_clock_text")
            )
        }
    }
}

/**
 * Static, compact, non-collapsible Home header card showing today's Jalali date prominently
 * together with real user identity and company info (only when actually saved).
 * Preserves secondary dashboard actions inside a single compact overflow menu.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeUserInfoHeaderCard(
    today: JalaliDate,
    holidayTitle: String?,
    isOfficialHoliday: Boolean,
    showMenu: Boolean,
    onToggleMenu: (Boolean) -> Unit,
    onGoToToday: () -> Unit,
    onJumpToDate: () -> Unit,
    onQuickShiftSwitch: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onAddNewShift: () -> Unit,
    modifier: Modifier = Modifier,
    selectedYear: Int = today.year,
    selectedMonth: Int = today.month,
    profileOverride: HomeUserProfileDisplay? = null
) {
    val context = LocalContext.current
    val colors = AppTheme.colors
    val isDark = isAppInDarkTheme()

    val securityPrefs = remember(context) { SecurityPreferences.getInstance(context) }
    val userName by securityPrefs.userName.collectAsState()
    val personnelCode by securityPrefs.personnelCode.collectAsState()
    val organizationName by securityPrefs.organizationName.collectAsState()
    val profileImagePath by securityPrefs.profileImagePath.collectAsState()
    val companyPresetId by securityPrefs.companyPresetId.collectAsState()
    val companyLogoType by securityPrefs.companyLogoType.collectAsState()
    val companyLogoCustomPath by securityPrefs.companyLogoCustomPath.collectAsState()

    val themePreferences = remember(context) { ThemePreferences.getInstance(context) }
    val currentThemeMode by themePreferences.themeMode.collectAsState()
    var showSupportDialog by remember { mutableStateOf(false) }

    val activePreset = remember(companyPresetId, organizationName) {
        PredefinedCompanies.findById(companyPresetId) ?: PredefinedCompanies.findByName(organizationName)
    }

    val profile = profileOverride ?: remember(userName, personnelCode, organizationName, activePreset) {
        HomeUserProfileDisplay.from(
            userName = userName,
            personnelCode = personnelCode,
            organizationName = organizationName,
            presetCompanyName = activePreset?.name
        )
    }

    val imageFile = remember(profileImagePath) {
        profileImagePath?.let { File(it) }?.takeIf { it.exists() }
    }
    val customLogoFile = remember(companyLogoCustomPath) {
        companyLogoCustomPath?.let { File(it) }?.takeIf { it.exists() }
    }
    val hasActualCompanyLogo = profileOverride == null && (
        (companyLogoType == "GALLERY" && customLogoFile != null) ||
            (companyLogoType != "NONE" && activePreset?.logoResId != null && activePreset.logoResId != 0)
        )
    val logoResId = if (companyLogoType != "GALLERY") activePreset?.logoResId else null
    val customLogoPath = if (companyLogoType == "GALLERY") customLogoFile?.absolutePath else null

    val onHero = colors.onHero
    val safeMonthIndex = (selectedMonth - 1).coerceIn(0, JalaliDate.MONTH_NAMES.lastIndex)
    val selectedMonthLabel = "${JalaliDate.MONTH_NAMES[safeMonthIndex]} ${selectedYear.toPersianDigits()}"
    val isViewingCurrentMonth = selectedYear == today.year && selectedMonth == today.month

    Surface(
        color = colors.heroStart,
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_user_info_header_card")
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val canFitInlinePicker = maxWidth >= 360.dp

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Row 1: Fixed Today's Jalali Date + Compact Selected Date/Month Picker Pill + Overflow Menu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Today Identity (Photo if user uploaded one, otherwise clean unboxed outline icon)
                    if (imageFile != null && profileOverride == null) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(onHero.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = imageFile,
                                contentDescription = "عکس پروفایل",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Today,
                            contentDescription = "امروز",
                            tint = onHero.copy(alpha = 0.90f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Fixed Today's Date (independent from selected month/date!)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = formatHeroJalaliDate(today),
                            style = if (canFitInlinePicker) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = onHero,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("home_header_jalali_date")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HomeHeaderLiveClock(onHero = onHero)

                            if (!holidayTitle.isNullOrBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.5.dp)
                                            .clip(CircleShape)
                                            .background(if (isOfficialHoliday) colors.holiday else onHero.copy(alpha = 0.8f))
                                    )
                                    Text(
                                        text = holidayTitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            lineHeight = MaterialTheme.typography.labelSmall.fontSize * 1.15f
                                        ),
                                        fontWeight = FontWeight.SemiBold,
                                        color = onHero.copy(alpha = 0.90f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("home_header_holiday_title")
                                    )
                                }
                            } else if (!isViewingCurrentMonth) {
                                Text(
                                    text = "تاریخ امروز",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        lineHeight = MaterialTheme.typography.labelSmall.fontSize * 1.15f
                                    ),
                                    color = onHero.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Inline compact selected date/month picker pill on >= 360dp widths
                    if (canFitInlinePicker) {
                        HeaderDatePickerPill(
                            label = selectedMonthLabel,
                            isCurrentMonth = isViewingCurrentMonth,
                            onHero = onHero,
                            onClick = onJumpToDate
                        )
                    }

                    // Overflow Menu (48dp touch target preserved)
                    Box {
                        IconButton(
                            onClick = { onToggleMenu(true) },
                            modifier = Modifier.testTag("home_header_menu_button")
                        ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "منوی گزینه‌ها",
                            tint = onHero,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    val isDarkModeActive = when (currentThemeMode) {
                        ThemeMode.DARK -> true
                        ThemeMode.LIGHT -> false
                        ThemeMode.SYSTEM -> isDark
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { onToggleMenu(false) },
                        offset = DpOffset(x = 0.dp, y = 6.dp),
                        shape = RoundedCornerShape(20.dp),
                        containerColor = colors.cardBg,
                        tonalElevation = 0.dp,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.dp, colors.cardBorder.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .widthIn(min = 232.dp, max = 280.dp)
                            .testTag("home_header_overflow_menu")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                HeaderOverflowMenuItem(
                                    icon = Icons.Default.Today,
                                    label = "بازگشت به تاریخ امروز",
                                    onClick = {
                                        onToggleMenu(false)
                                        onGoToToday()
                                    }
                                )
                                HeaderOverflowMenuItem(
                                    icon = Icons.Default.CalendarMonth,
                                    label = "انتخاب سریع تاریخ",
                                    onClick = {
                                        onToggleMenu(false)
                                        onJumpToDate()
                                    }
                                )
                                HeaderOverflowMenuItem(
                                    icon = Icons.Default.SwapHoriz,
                                    label = "تغییر الگوی شیفت",
                                    onClick = {
                                        onToggleMenu(false)
                                        onQuickShiftSwitch()
                                    }
                                )
                                HeaderOverflowMenuItem(
                                    icon = Icons.Default.AssignmentTurnedIn,
                                    label = "مدیریت کارها و یادآوری‌ها",
                                    onClick = {
                                        onToggleMenu(false)
                                        onNavigateToTasks()
                                    }
                                )
                                HeaderOverflowMenuItem(
                                    icon = Icons.Default.AddCircleOutline,
                                    label = "تعریف شیفت کاری جدید",
                                    onClick = {
                                        onToggleMenu(false)
                                        onAddNewShift()
                                    }
                                )

                                HorizontalDivider(
                                    color = colors.divider.copy(alpha = 0.55f),
                                    thickness = 0.75.dp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )

                                HeaderOverflowMenuItem(
                                    icon = if (isDarkModeActive) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    label = if (isDarkModeActive) "تم روشن" else "تم تیره",
                                    onClick = {
                                        onToggleMenu(false)
                                        val nextMode = if (isDarkModeActive) ThemeMode.LIGHT else ThemeMode.DARK
                                        themePreferences.setThemeMode(nextMode)
                                    }
                                )
                                HeaderOverflowMenuItem(
                                    icon = Icons.Default.SupportAgent,
                                    label = "ارتباط با پشتیبانی",
                                    onClick = {
                                        onToggleMenu(false)
                                        showSupportDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }

                // Narrow-screen (<360dp) date selector row or "بازگشت به امروز" helper pill when browsing another month
                if (!canFitInlinePicker || !isViewingCurrentMonth) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!canFitInlinePicker) {
                            HeaderDatePickerPill(
                                label = selectedMonthLabel,
                                isCurrentMonth = isViewingCurrentMonth,
                                onHero = onHero,
                                onClick = onJumpToDate
                            )
                        }
                        if (!isViewingCurrentMonth) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onGoToToday)
                                    .testTag("dashboard_go_to_today_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.warningBg,
                                    border = BorderStroke(0.8.dp, colors.warning.copy(alpha = 0.75f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Today,
                                            contentDescription = null,
                                            tint = colors.onWarningBg,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "بازگشت به امروز",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.onWarningBg,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Row 2: Compact Static Personnel & Company Strip (rendered ONLY when real data exists)
                if (profile.hasAnyField) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = onHero.copy(alpha = 0.11f),
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_header_identity_row")
                    ) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (profile.displayName != null) {
                                HeaderIdentityItem(
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Person,
                                            contentDescription = "نام کاربر",
                                            tint = onHero.copy(alpha = 0.85f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    text = profile.displayName,
                                    textColor = onHero,
                                    testTag = "home_header_user_name"
                                )
                            }

                            if (profile.displayPersonnelCode != null) {
                                HeaderIdentityItem(
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Badge,
                                            contentDescription = "کد پرسنلی",
                                            tint = onHero.copy(alpha = 0.85f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    text = "کد: ${profile.displayPersonnelCode.toPersianDigits()}",
                                    textColor = onHero,
                                    testTag = "home_header_personnel_code"
                                )
                            }

                            if (profile.displayCompanyName != null) {
                                HeaderIdentityItem(
                                    icon = {
                                        if (hasActualCompanyLogo) {
                                            CompanyLogoView(
                                                logoResId = logoResId,
                                                customLogoPath = customLogoPath,
                                                companyName = profile.displayCompanyName,
                                                size = 16.dp,
                                                shape = RoundedCornerShape(4.dp),
                                                backgroundColor = onHero,
                                                borderColor = onHero.copy(alpha = 0.25f)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Outlined.Business,
                                                contentDescription = "نام شرکت",
                                                tint = onHero.copy(alpha = 0.85f),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    },
                                    text = profile.displayCompanyName,
                                    textColor = onHero,
                                    testTag = "home_header_company_name"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSupportDialog) {
        var supportMessage by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            shape = RoundedCornerShape(18.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SupportAgent,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "ارتباط با پشتیبانی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ارسال نظرات، پیشنهادات و گزارش مشکلات به توسعه‌دهنده:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = supportMessage,
                        onValueChange = { supportMessage = it },
                        label = { Text("متن پیام شما") },
                        placeholder = { Text("مشکل، پیشنهاد یا نظر خود را بنویسید...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 104.dp),
                        maxLines = 5,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val launched = AppUpdateManager.openSupportEmailComposer(context, supportMessage)
                        if (launched) showSupportDialog = false
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ارسال")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showSupportDialog = false },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("انصراف")
                }
            }
        )
    }
}

/**
 * Compact, rounded selected month/date selector pill displayed inside the Home header
 * alongside today's fixed date and the overflow menu. Visually distinct from today.
 */
@Composable
private fun HeaderDatePickerPill(
    label: String,
    isCurrentMonth: Boolean,
    onHero: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val pillBg = if (isCurrentMonth) onHero.copy(alpha = 0.14f) else colors.warningBg
    val pillBorder = if (isCurrentMonth) onHero.copy(alpha = 0.30f) else colors.warning.copy(alpha = 0.80f)
    val pillFg = if (isCurrentMonth) onHero else colors.onWarningBg

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .testTag("dashboard_month_switcher_bar"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(11.dp),
            color = pillBg,
            border = BorderStroke(0.85.dp, pillBorder),
            shadowElevation = 0.dp,
            modifier = Modifier.testTag("dashboard_month_jump_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = "انتخاب تاریخ",
                    tint = pillFg,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = pillFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Outlined.ArrowDropDown,
                    contentDescription = null,
                    tint = pillFg.copy(alpha = 0.85f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun HeaderOverflowMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                role = Role.Button,
                interactionSource = null,
                indication = ripple(color = colors.primaryAccent.copy(alpha = 0.14f)),
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(colors.primarySoftBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primaryAccent,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HeaderIdentityItem(
    icon: @Composable () -> Unit,
    text: String,
    textColor: Color,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        icon()
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = textColor.copy(alpha = 0.94f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag(testTag)
        )
    }
}

/**
 * Slim month switcher placed directly alongside the Cardex / FourShifts tabs it controls.
 */
@Composable
fun DashboardMonthSwitcherBar(
    year: Int,
    month: Int,
    today: JalaliDate,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToDate: () -> Unit,
    onGoToToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val isCurrentMonth = year == today.year && month == today.month

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .testTag("dashboard_month_switcher_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = onPrevMonth,
                modifier = Modifier.testTag("dashboard_prev_month_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "ماه قبل",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .clickable(onClick = onJumpToDate)
                    .testTag("dashboard_month_jump_btn"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = colors.cardBg,
                    border = BorderStroke(0.85.dp, colors.cardBorder)
                ) {
                    Text(
                        text = "${JalaliDate.MONTH_NAMES[month - 1]} ${year.toPersianDigits()}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            IconButton(
                onClick = onNextMonth,
                modifier = Modifier.testTag("dashboard_next_month_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "ماه بعد",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (!isCurrentMonth) {
            TextButton(
                onClick = onGoToToday,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("dashboard_go_to_today_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Today,
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "امروز",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primaryAccent
                )
            }
        }
    }
}
