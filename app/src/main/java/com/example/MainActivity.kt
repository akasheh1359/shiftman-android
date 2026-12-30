package com.example

import android.os.Bundle
import android.content.Intent
import com.example.core.licensing.PaymentManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.licensing.LicenseManager
import com.example.core.update.AppUpdateManager
import com.example.core.shift.GenericPresetType
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.MainNavItems
import com.example.ui.components.ModernBottomNavigationBar
import com.example.ui.components.ModernNavigationRail
import com.example.ui.components.WelcomeShiftDialog
import kotlinx.coroutines.launch
import com.example.ui.MainViewModel
import com.example.ui.screens.AccountSecurityScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.AppLockSettingsScreen
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LearningHubScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PersonalizationScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShiftsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.FontWeightPreset
import com.example.ui.theme.MyShiftTheme
import com.example.ui.theme.ThemeMode

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    data object Dashboard : Screen("dashboard", "خانه", AppIcons.DashboardNav)
    data object Calendar : Screen("calendar", "تقویم", AppIcons.CalendarNav)
    data object Shifts : Screen("shifts", "نوبت‌کاری", AppIcons.ShiftsNav)
    data object Calculator : Screen("calculator", "محاسبه‌گر", AppIcons.CalculatorNav)
    data object Reports : Screen("reports", "گزارش‌ها", AppIcons.ReportsNav)
    data object Settings : Screen("settings", "تنظیمات", AppIcons.SettingsNav)
}

class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val themeStyle by viewModel.themeStyle.collectAsState()
            val appFont by viewModel.appFont.collectAsState()
            val fontSizeOption by viewModel.fontSizeOption.collectAsState()
            val fontWeightPreset by viewModel.fontWeightPreset.collectAsState()

            MyShiftTheme(
                themeMode = themeMode,
                themeStyle = themeStyle,
                appFont = appFont,
                fontSizeOption = fontSizeOption,
                fontWeightPreset = fontWeightPreset
            ) {
                // Mandatory RTL layout direction for complete Persian language experience
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ShiftManApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (PaymentManager.handleActivityResult(requestCode, resultCode, data)) {
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
    }
}

@Composable
fun ShiftManApp(viewModel: MainViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route

    val allPatterns by viewModel.allPatterns.collectAsState()
    val activePattern by viewModel.activePattern.collectAsState()
    val overtimeList by viewModel.allOvertime.collectAsState()
    val leavesList by viewModel.allLeaves.collectAsState()
    val restList by viewModel.allRest.collectAsState()
    val swapsList by viewModel.allSwaps.collectAsState()
    val notesList by viewModel.allNotes.collectAsState()
    val allTasks by viewModel.allTasks.collectAsState()
    val shiftReportsList by viewModel.allShiftReports.collectAsState()
    val allCoworkers by viewModel.allCoworkers.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val themeStyle by viewModel.themeStyle.collectAsState()
    val appFont by viewModel.appFont.collectAsState()
    val fontSizeOption by viewModel.fontSizeOption.collectAsState()
    val fontWeightPreset by viewModel.fontWeightPreset.collectAsState()
    val hasCompletedOnboarding by viewModel.hasCompletedOnboarding.collectAsState()
    val isInitialShiftSetupDone by viewModel.isInitialShiftSetupDone.collectAsState()
    val mainShiftType by viewModel.mainShiftType.collectAsState()
    val shiftGroup by viewModel.shiftGroup.collectAsState()
    val isShiftReminderEnabled by viewModel.isShiftReminderEnabled.collectAsState()
    val shiftLeadTime by viewModel.shiftLeadTime.collectAsState()
    val isTaskReminderEnabled by viewModel.isTaskReminderEnabled.collectAsState()

    val isSecurityPinEnabled by viewModel.isSecurityPinEnabled.collectAsState()
    val requireLockOnAppStart by viewModel.requireLockOnAppStart.collectAsState()
    var isAppUnlocked by remember(isSecurityPinEnabled, requireLockOnAppStart) {
        mutableStateOf(!isSecurityPinEnabled || !requireLockOnAppStart)
    }

    var openShiftBuilderDirectly by remember { mutableStateOf(false) }
    var openShiftPatternDirectly by remember { mutableStateOf(false) }
    var openBackupHubDirectly by remember { mutableStateOf(false) }
    var showShiftTypeSelectorModal by remember { mutableStateOf(false) }
    var pendingUpdateInfo by remember { mutableStateOf<AppUpdateManager.UpdateInfo?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val runSmartUpdateCheck: (Boolean) -> Unit = remember(context, coroutineScope) {
        { isColdStart ->
            coroutineScope.launch {
                val updateInfo = AppUpdateManager.checkForUpdate(
                    context = context,
                    force = false,
                    isColdStart = isColdStart
                )
                if (AppUpdateManager.shouldShowAutoPrompt(context, updateInfo)) {
                    pendingUpdateInfo = updateInfo
                }
            }
        }
    }

    // 1. Automatic silent check on cold start when online
    LaunchedEffect(Unit) {
        runSmartUpdateCheck(true)
    }

    // 2. Re-check politely when returning from background (cooldown-protected)
    DisposableEffect(lifecycleOwner, runSmartUpdateCheck) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                runSmartUpdateCheck(false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 3. Re-check automatically when internet transitions from offline -> online
    DisposableEffect(context, runSmartUpdateCheck) {
        val unregisterNetwork = AppUpdateManager.registerNetworkReconnectListener(context) {
            runSmartUpdateCheck(true)
        }
        onDispose {
            unregisterNetwork()
        }
    }

    val canShowUpdatePrompt =
        isAppUnlocked && hasCompletedOnboarding && isInitialShiftSetupDone && !showShiftTypeSelectorModal

    val activeUpdate = pendingUpdateInfo
    if (canShowUpdatePrompt && activeUpdate != null && AppUpdateManager.shouldShowAutoPrompt(context, activeUpdate)) {
        LaunchedEffect(activeUpdate.updateKey) {
            AppUpdateManager.recordPromptShown(context, activeUpdate)
        }
        AppUpdateDialog(
            updateInfo = activeUpdate,
            onUpdateClick = {
                pendingUpdateInfo = null
                AppUpdateManager.openStoreUpdatePage(context, activeUpdate.storeType)
            },
            onLaterClick = {
                AppUpdateManager.recordLaterClicked(context, activeUpdate)
                pendingUpdateInfo = null
            }
        )
    }

    val navigateToRoute: (String) -> Unit = { targetRoute ->
        if (targetRoute == Screen.Dashboard.route) {
            val popped = navController.popBackStack(Screen.Dashboard.route, inclusive = false)
            if (!popped) {
                navController.navigate(Screen.Dashboard.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = false
                    }
                    launchSingleTop = true
                }
            }
        } else {
            navController.navigate(targetRoute) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    // App Security Lock Screen if enabled
    if (!isAppUnlocked && isSecurityPinEnabled && requireLockOnAppStart) {
        AppLockScreen(onUnlock = { isAppUnlocked = true })
        return
    }

    // First launch onboarding screen
    if (!hasCompletedOnboarding) {
        OnboardingScreen(
            onFinish = {
                viewModel.setHasCompletedOnboarding(true)
            }
        )
        return
    }

    // Initial Shift Setup modal (shown right after onboarding finishes)
    if (!isInitialShiftSetupDone) {
        WelcomeShiftDialog(
            isInitialOnboarding = true,
            onConfirmSelection = { preset, group ->
                viewModel.setInitialShiftSetupDone(true)
                viewModel.loadGenericPreset(preset, group)
            },
            onCreateCustomPattern = {
                viewModel.setInitialShiftSetupDone(true)
                openShiftBuilderDirectly = true
                navigateToRoute(Screen.Shifts.route)
            },
            onDismiss = {
                viewModel.setInitialShiftSetupDone(true)
            }
        )
    }

    // Modal when user clicks "تغییر نوع شیفت" in Settings
    if (showShiftTypeSelectorModal) {
        WelcomeShiftDialog(
            isInitialOnboarding = false,
            onConfirmSelection = { preset, group ->
                showShiftTypeSelectorModal = false
                viewModel.loadGenericPreset(preset, group)
            },
            onCreateCustomPattern = {
                showShiftTypeSelectorModal = false
                openShiftBuilderDirectly = true
                navigateToRoute(Screen.Shifts.route)
            },
            onDismiss = {
                showShiftTypeSelectorModal = false
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppTheme.colors.screenBg)
            ) {
                ModernNavigationRail(
                    currentRoute = currentRoute,
                    items = MainNavItems,
                    onNavigate = navigateToRoute
                )

                NavHost(
                    navController = navController,
                    startDestination = Screen.Dashboard.route,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    composable(Screen.Dashboard.route) {
                        DashboardScreen(
                            activePattern = activePattern,
                            allPatterns = allPatterns,
                            overtimeList = overtimeList,
                            leavesList = leavesList,
                            restList = restList,
                            swapsList = swapsList,
                            notesList = notesList,
                            onSelectPattern = { viewModel.setActivePattern(it) },
                            onSelectPreset = { preset, group -> viewModel.loadGenericPreset(preset, group) },
                            onSaveOvertime = { viewModel.saveOvertime(it) },
                            onDeleteOvertime = { viewModel.deleteOvertime(it) },
                            onSaveLeave = { viewModel.saveLeave(it) },
                            onDeleteLeave = { viewModel.deleteLeave(it) },
                            onSaveRest = { viewModel.saveRest(it) },
                            onDeleteRest = { viewModel.deleteRest(it) },
                            onSaveSwap = { viewModel.saveSwap(it) },
                            onDeleteSwap = { viewModel.deleteSwap(it) },
                            onSaveNote = { date, text -> viewModel.saveNote(date, text) },
                            onNavigateToShiftBuilder = {
                                openShiftBuilderDirectly = true
                                navigateToRoute(Screen.Shifts.route)
                            },
                            onNavigateToTasks = {
                                navController.navigate("tasks")
                            },
                            onNavigateToCalendar = {
                                navigateToRoute(Screen.Calendar.route)
                            },
                            onNavigateToReports = {
                                navigateToRoute(Screen.Reports.route)
                            },
                            onNavigateToSettings = {
                                navigateToRoute(Screen.Settings.route)
                            },
                            onOpenShiftPatternSettings = {
                                openShiftPatternDirectly = true
                                navigateToRoute(Screen.Settings.route)
                            },
                            onOpenBackupHub = {
                                openBackupHubDirectly = true
                                navigateToRoute(Screen.Settings.route)
                            },
                            coworkersList = allCoworkers,
                            onSaveCoworkerAndReturn = { coworker, onSaved ->
                                viewModel.saveCoworkerAndReturn(coworker, onSaved)
                            },
                            onPerformBackup = { ctx -> viewModel.saveBackupToDownloads(ctx) }
                        )
                    }

                    composable(Screen.Calendar.route) {
                        CalendarScreen(
                            activePattern = activePattern,
                            mainShiftType = mainShiftType,
                            shiftGroup = shiftGroup,
                            overtimeList = overtimeList,
                            leavesList = leavesList,
                            restList = restList,
                            swapsList = swapsList,
                            notesList = notesList,
                            onSaveOvertime = { viewModel.saveOvertime(it) },
                            onDeleteOvertime = { viewModel.deleteOvertime(it) },
                            onSaveLeave = { viewModel.saveLeave(it) },
                            onDeleteLeave = { viewModel.deleteLeave(it) },
                            onSaveRest = { viewModel.saveRest(it) },
                            onDeleteRest = { viewModel.deleteRest(it) },
                            onSaveSwap = { viewModel.saveSwap(it) },
                            onDeleteSwap = { viewModel.deleteSwap(it) },
                            onSaveNote = { date, text -> viewModel.saveNote(date, text) },
                            coworkersList = allCoworkers,
                            onSaveCoworkerAndReturn = { coworker, onSaved ->
                                viewModel.saveCoworkerAndReturn(coworker, onSaved)
                            }
                        )
                    }

                    composable(Screen.Shifts.route) {
                        ShiftsScreen(
                            allPatterns = allPatterns,
                            activePattern = activePattern,
                            currentMainType = mainShiftType,
                            currentGroup = shiftGroup,
                            openBuilderDirectly = openShiftBuilderDirectly,
                            onBuilderClosed = { openShiftBuilderDirectly = false },
                            onSelectShiftSchedule = { type, group ->
                                viewModel.selectShiftSchedule(type, group)
                            },
                            onSelectActive = { patternId ->
                                viewModel.setActivePattern(patternId)
                            },
                            onSavePattern = { pattern ->
                                viewModel.savePattern(pattern)
                            },
                            onDeletePattern = { pattern ->
                                viewModel.deletePattern(pattern)
                            }
                        )
                    }

                    composable(Screen.Calculator.route) {
                        CalculatorScreen(
                            allPatterns = allPatterns,
                            activePattern = activePattern,
                            currentMainType = mainShiftType,
                            currentGroup = shiftGroup,
                            overtimeList = overtimeList,
                            leavesList = leavesList,
                            restList = restList,
                            onNavigateToShifts = {
                                navController.navigate(Screen.Shifts.route) {
                                    popUpTo(Screen.Dashboard.route)
                                }
                            },
                            onSelectShiftSchedule = { type, group ->
                                viewModel.selectShiftSchedule(type, group)
                            }
                        )
                    }

                    composable(Screen.Reports.route) {
                        ReportsScreen(
                            activePattern = activePattern,
                            currentMainType = mainShiftType,
                            currentGroup = shiftGroup,
                            overtimeList = overtimeList,
                            leavesList = leavesList,
                            restList = restList,
                            swapsList = swapsList,
                            notesList = notesList,
                            tasksList = allTasks,
                            shiftReportsList = shiftReportsList,
                            onSaveShiftReport = { viewModel.saveShiftReport(it) },
                            onDeleteShiftReport = { viewModel.deleteShiftReport(it) }
                        )
                    }

                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navigateToRoute(Screen.Dashboard.route)
                                }
                            },
                            activePattern = activePattern,
                            onLoadGenericPreset = { preset -> viewModel.loadGenericPreset(preset) },
                            onOpenShiftTypeSelector = { showShiftTypeSelectorModal = true },
                            onRenameActivePattern = { id, newName -> viewModel.renamePattern(id, newName) },
                            themeMode = themeMode,
                            themeStyle = themeStyle,
                            appFont = appFont,
                            fontSizeOption = fontSizeOption,
                            isShiftReminderEnabled = isShiftReminderEnabled,
                            shiftLeadTime = shiftLeadTime,
                            isTaskReminderEnabled = isTaskReminderEnabled,
                            onSelectThemeMode = { viewModel.setThemeMode(it) },
                            onSelectThemeStyle = { viewModel.setThemeStyle(it) },
                            onSelectAppFont = { viewModel.setAppFont(it) },
                            onSelectFontSize = { viewModel.setFontSizeOption(it) },
                            onToggleShiftReminder = { viewModel.setShiftReminderEnabled(it) },
                            onSelectShiftLeadTime = { viewModel.setShiftReminderLeadTime(it) },
                            onToggleTaskReminder = { viewModel.setTaskReminderEnabled(it) },
                            onSendTestNotification = { viewModel.sendTestNotification() },
                            onNavigateToPersonalization = {
                                navController.navigate("personalization")
                            },
                            onNavigateToTasks = {
                                navController.navigate("tasks")
                            },
                            onNavigateToCoworkers = {
                                navController.navigate("coworkers")
                            },
                            onNavigateToUserProfile = {
                                navController.navigate("user_profile")
                            },
                            onNavigateToAppLock = {
                                navController.navigate("app_lock")
                            },
                            onNavigateToAccountSecurity = {
                                navController.navigate("user_profile")
                            },
                            onNavigateToLearningHub = {
                                navController.navigate("learning_center")
                            },
                            onPerformBackup = { ctx -> viewModel.saveBackupToDownloads(ctx) },
                            onPerformBackupToUri = { ctx, uri, name -> viewModel.saveBackupToUri(ctx, uri, name) },
                            onPerformRestoreJson = { json -> viewModel.restoreFromJson(json) },
                            onPerformAutoRestore = { ctx -> viewModel.autoRestoreFromLatest(ctx) },
                            onGetLatestBackupName = { ctx -> viewModel.getLatestBackupFileName(ctx) },
                            onGetLatestBackupWithContent = { ctx -> viewModel.getLatestBackupFileWithContent(ctx) },
                            openShiftPatternDirectly = openShiftPatternDirectly,
                            onShiftPatternDirectHandled = { openShiftPatternDirectly = false },
                            openBackupHubDirectly = openBackupHubDirectly,
                            onBackupHubDirectHandled = { openBackupHubDirectly = false }
                        )
                    }

                    composable("personalization") {
                        PersonalizationScreen(
                            themeMode = themeMode,
                            themeStyle = themeStyle,
                            appFont = appFont,
                            fontSizeOption = fontSizeOption,
                            fontWeightPreset = fontWeightPreset,
                            onSelectThemeMode = { viewModel.setThemeMode(it) },
                            onSelectThemeStyle = { viewModel.setThemeStyle(it) },
                            onSelectAppFont = { viewModel.setAppFont(it) },
                            onSelectFontSize = { viewModel.setFontSizeOption(it) },
                            onSelectFontWeightPreset = { viewModel.setFontWeightPreset(it) },
                            onResetDefaults = { viewModel.resetPersonalizationToDefaults() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("tasks") {
                        TasksScreen(
                            tasks = allTasks,
                            activePattern = activePattern,
                            mainShiftType = mainShiftType,
                            shiftGroup = shiftGroup,
                            onSaveTask = { viewModel.saveTask(it) },
                            onDeleteTask = { viewModel.deleteTask(it) },
                            onToggleTaskCompleted = { id, completed -> viewModel.setTaskCompleted(id, completed) },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("coworkers") {
                        com.example.ui.screens.CoworkersScreen(
                            coworkers = allCoworkers,
                            onSaveCoworker = { viewModel.saveCoworker(it) },
                            onDeleteCoworker = { viewModel.deleteCoworker(it) },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("user_profile") {
                        UserProfileScreen(
                            activePattern = activePattern,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("app_lock") {
                        AppLockSettingsScreen(
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("account_security") {
                        UserProfileScreen(
                            activePattern = activePattern,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("learning_center") {
                        LearningHubScreen(
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = AppTheme.colors.screenBg,
                contentColor = AppTheme.colors.textPrimary,
                contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    ModernBottomNavigationBar(
                        currentRoute = currentRoute,
                        items = MainNavItems,
                        onNavigate = navigateToRoute
                    )
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Screen.Dashboard.route,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    composable(Screen.Dashboard.route) {
                        DashboardScreen(
                            activePattern = activePattern,
                            allPatterns = allPatterns,
                            overtimeList = overtimeList,
                            leavesList = leavesList,
                            restList = restList,
                            swapsList = swapsList,
                            notesList = notesList,
                            onSelectPattern = { viewModel.setActivePattern(it) },
                            onSelectPreset = { preset, group -> viewModel.loadGenericPreset(preset, group) },
                            onSaveOvertime = { viewModel.saveOvertime(it) },
                            onDeleteOvertime = { viewModel.deleteOvertime(it) },
                            onSaveLeave = { viewModel.saveLeave(it) },
                            onDeleteLeave = { viewModel.deleteLeave(it) },
                            onSaveRest = { viewModel.saveRest(it) },
                            onDeleteRest = { viewModel.deleteRest(it) },
                            onSaveSwap = { viewModel.saveSwap(it) },
                            onDeleteSwap = { viewModel.deleteSwap(it) },
                            onSaveNote = { date, text -> viewModel.saveNote(date, text) },
                            onNavigateToShiftBuilder = {
                                openShiftBuilderDirectly = true
                                navigateToRoute(Screen.Shifts.route)
                            },
                            onNavigateToTasks = {
                                navController.navigate("tasks")
                            },
                            onNavigateToCalendar = {
                                navigateToRoute(Screen.Calendar.route)
                            },
                            onNavigateToReports = {
                                navigateToRoute(Screen.Reports.route)
                            },
                            onNavigateToSettings = {
                                navigateToRoute(Screen.Settings.route)
                            },
                            onOpenShiftPatternSettings = {
                                openShiftPatternDirectly = true
                                navigateToRoute(Screen.Settings.route)
                            },
                            onOpenBackupHub = {
                                openBackupHubDirectly = true
                                navigateToRoute(Screen.Settings.route)
                            },
                            coworkersList = allCoworkers,
                            onSaveCoworkerAndReturn = { coworker, onSaved ->
                                viewModel.saveCoworkerAndReturn(coworker, onSaved)
                            },
                            onPerformBackup = { ctx -> viewModel.saveBackupToDownloads(ctx) }
                        )
                    }

                    composable(Screen.Calendar.route) {
                        CalendarScreen(
                            activePattern = activePattern,
                            mainShiftType = mainShiftType,
                            shiftGroup = shiftGroup,
                            overtimeList = overtimeList,
                            leavesList = leavesList,
                            restList = restList,
                            swapsList = swapsList,
                            notesList = notesList,
                            onSaveOvertime = { viewModel.saveOvertime(it) },
                            onDeleteOvertime = { viewModel.deleteOvertime(it) },
                            onSaveLeave = { viewModel.saveLeave(it) },
                            onDeleteLeave = { viewModel.deleteLeave(it) },
                            onSaveRest = { viewModel.saveRest(it) },
                            onDeleteRest = { viewModel.deleteRest(it) },
                            onSaveSwap = { viewModel.saveSwap(it) },
                            onDeleteSwap = { viewModel.deleteSwap(it) },
                            onSaveNote = { date, text -> viewModel.saveNote(date, text) },
                            coworkersList = allCoworkers,
                            onSaveCoworkerAndReturn = { coworker, onSaved ->
                                viewModel.saveCoworkerAndReturn(coworker, onSaved)
                            }
                        )
                    }

                    composable(Screen.Shifts.route) {
                        ShiftsScreen(
                            allPatterns = allPatterns,
                            activePattern = activePattern,
                            currentMainType = mainShiftType,
                            currentGroup = shiftGroup,
                            openBuilderDirectly = openShiftBuilderDirectly,
                            onBuilderClosed = { openShiftBuilderDirectly = false },
                            onSelectShiftSchedule = { type, group ->
                                viewModel.selectShiftSchedule(type, group)
                            },
                            onSelectActive = { patternId ->
                                viewModel.setActivePattern(patternId)
                            },
                            onSavePattern = { pattern ->
                                viewModel.savePattern(pattern)
                            },
                            onDeletePattern = { pattern ->
                                viewModel.deletePattern(pattern)
                            }
                        )
                    }

                    composable(Screen.Calculator.route) {
                        CalculatorScreen(
                            allPatterns = allPatterns,
                            activePattern = activePattern,
                            currentMainType = mainShiftType,
                            currentGroup = shiftGroup,
                            overtimeList = overtimeList,
                            leavesList = leavesList,
                            restList = restList,
                            onNavigateToShifts = {
                                navController.navigate(Screen.Shifts.route) {
                                    popUpTo(Screen.Dashboard.route)
                                }
                            },
                            onSelectShiftSchedule = { type, group ->
                                viewModel.selectShiftSchedule(type, group)
                            }
                        )
                    }

                    composable(Screen.Reports.route) {
                        ReportsScreen(
                            activePattern = activePattern,
                            currentMainType = mainShiftType,
                            currentGroup = shiftGroup,
                            overtimeList = overtimeList,
                            leavesList = leavesList,
                            restList = restList,
                            swapsList = swapsList,
                            notesList = notesList,
                            tasksList = allTasks,
                            shiftReportsList = shiftReportsList,
                            onSaveShiftReport = { viewModel.saveShiftReport(it) },
                            onDeleteShiftReport = { viewModel.deleteShiftReport(it) }
                        )
                    }

                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navigateToRoute(Screen.Dashboard.route)
                                }
                            },
                            activePattern = activePattern,
                            onLoadGenericPreset = { preset -> viewModel.loadGenericPreset(preset) },
                            onOpenShiftTypeSelector = { showShiftTypeSelectorModal = true },
                            onRenameActivePattern = { id, newName -> viewModel.renamePattern(id, newName) },
                            themeMode = themeMode,
                            themeStyle = themeStyle,
                            appFont = appFont,
                            fontSizeOption = fontSizeOption,
                            isShiftReminderEnabled = isShiftReminderEnabled,
                            shiftLeadTime = shiftLeadTime,
                            isTaskReminderEnabled = isTaskReminderEnabled,
                            onSelectThemeMode = { viewModel.setThemeMode(it) },
                            onSelectThemeStyle = { viewModel.setThemeStyle(it) },
                            onSelectAppFont = { viewModel.setAppFont(it) },
                            onSelectFontSize = { viewModel.setFontSizeOption(it) },
                            onToggleShiftReminder = { viewModel.setShiftReminderEnabled(it) },
                            onSelectShiftLeadTime = { viewModel.setShiftReminderLeadTime(it) },
                            onToggleTaskReminder = { viewModel.setTaskReminderEnabled(it) },
                            onSendTestNotification = { viewModel.sendTestNotification() },
                            onNavigateToPersonalization = {
                                navController.navigate("personalization")
                            },
                            onNavigateToTasks = {
                                navController.navigate("tasks")
                            },
                            onNavigateToCoworkers = {
                                navController.navigate("coworkers")
                            },
                            onNavigateToUserProfile = {
                                navController.navigate("user_profile")
                            },
                            onNavigateToAppLock = {
                                navController.navigate("app_lock")
                            },
                            onNavigateToAccountSecurity = {
                                navController.navigate("user_profile")
                            },
                            onNavigateToLearningHub = {
                                navController.navigate("learning_center")
                            },
                            onPerformBackup = { ctx -> viewModel.saveBackupToDownloads(ctx) },
                            onPerformBackupToUri = { ctx, uri, name -> viewModel.saveBackupToUri(ctx, uri, name) },
                            onPerformRestoreJson = { json -> viewModel.restoreFromJson(json) },
                            onPerformAutoRestore = { ctx -> viewModel.autoRestoreFromLatest(ctx) },
                            onGetLatestBackupName = { ctx -> viewModel.getLatestBackupFileName(ctx) },
                            onGetLatestBackupWithContent = { ctx -> viewModel.getLatestBackupFileWithContent(ctx) },
                            openShiftPatternDirectly = openShiftPatternDirectly,
                            onShiftPatternDirectHandled = { openShiftPatternDirectly = false },
                            openBackupHubDirectly = openBackupHubDirectly,
                            onBackupHubDirectHandled = { openBackupHubDirectly = false }
                        )
                    }

                    composable("personalization") {
                        PersonalizationScreen(
                            themeMode = themeMode,
                            themeStyle = themeStyle,
                            appFont = appFont,
                            fontSizeOption = fontSizeOption,
                            fontWeightPreset = fontWeightPreset,
                            onSelectThemeMode = { viewModel.setThemeMode(it) },
                            onSelectThemeStyle = { viewModel.setThemeStyle(it) },
                            onSelectAppFont = { viewModel.setAppFont(it) },
                            onSelectFontSize = { viewModel.setFontSizeOption(it) },
                            onSelectFontWeightPreset = { viewModel.setFontWeightPreset(it) },
                            onResetDefaults = { viewModel.resetPersonalizationToDefaults() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("tasks") {
                        TasksScreen(
                            tasks = allTasks,
                            activePattern = activePattern,
                            mainShiftType = mainShiftType,
                            shiftGroup = shiftGroup,
                            onSaveTask = { viewModel.saveTask(it) },
                            onDeleteTask = { viewModel.deleteTask(it) },
                            onToggleTaskCompleted = { id, completed -> viewModel.setTaskCompleted(id, completed) },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("coworkers") {
                        com.example.ui.screens.CoworkersScreen(
                            coworkers = allCoworkers,
                            onSaveCoworker = { viewModel.saveCoworker(it) },
                            onDeleteCoworker = { viewModel.deleteCoworker(it) },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("user_profile") {
                        UserProfileScreen(
                            activePattern = activePattern,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("app_lock") {
                        AppLockSettingsScreen(
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("account_security") {
                        UserProfileScreen(
                            activePattern = activePattern,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("learning_center") {
                        LearningHubScreen(
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
