package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.calendar.JalaliDate
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftCalculationEngine
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftType
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.ui.components.GraphicalShiftCalendar
import com.example.ui.components.MainNavItems
import com.example.ui.components.ModernBottomNavigationBar
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PersonalizationScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShiftsScreen
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.FontWeightPreset
import com.example.ui.theme.MyShiftTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class NavigationAndStartupLayoutTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("app_theme_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        ThemePreferences::class.java.getDeclaredField("INSTANCE").apply {
            isAccessible = true
            set(null, null)
        }
    }

    @Test
    fun `bottom navigation bar stays compact and pinned to bottom across all 7 themes in light and dark mode`() {
        var currentThemeMode by mutableStateOf(ThemeMode.LIGHT)
        var currentThemeStyle by mutableStateOf(AppThemeStyle.CLASSIC)
        var currentFont by mutableStateOf(AppFont.VAZIRMATN)
        var currentFontSize by mutableStateOf(FontSizeOption.MEDIUM)

        var rootSize = IntSize.Zero
        var contentSize = IntSize.Zero
        var navBarSize = IntSize.Zero
        var densityPx = 1f

        composeTestRule.setContent {
            densityPx = LocalDensity.current.density
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    themeMode = currentThemeMode,
                    themeStyle = currentThemeStyle,
                    appFont = currentFont,
                    fontSizeOption = currentFontSize,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned { rootSize = it.size },
                        containerColor = AppTheme.colors.screenBg,
                        contentColor = AppTheme.colors.textPrimary,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            ModernBottomNavigationBar(
                                currentRoute = "dashboard",
                                items = MainNavItems,
                                onNavigate = {},
                                modifier = Modifier
                                    .testTag("bottom_nav_bar")
                                    .onGloballyPositioned { navBarSize = it.size }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = innerPadding.calculateBottomPadding())
                                .testTag("main_content_slot")
                                .onGloballyPositioned { contentSize = it.size }
                        ) {
                            DashboardScreen(
                                activePattern = null,
                                allPatterns = emptyList(),
                                overtimeList = emptyList(),
                                leavesList = emptyList(),
                                restList = emptyList(),
                                swapsList = emptyList(),
                                notesList = emptyList(),
                                onSelectPattern = {},
                                onSaveOvertime = {},
                                onDeleteOvertime = {},
                                onSaveLeave = {},
                                onDeleteLeave = {},
                                onSaveRest = {},
                                onDeleteRest = {},
                                onSaveSwap = {},
                                onDeleteSwap = {},
                                onSaveNote = { _, _ -> },
                                onNavigateToShiftBuilder = {}
                            )
                        }
                    }
                }
            }
        }

        // Verify ALL 7 themes in BOTH Light and Dark mode
        for (mode in listOf(ThemeMode.LIGHT, ThemeMode.DARK)) {
            for (style in AppThemeStyle.entries) {
                composeTestRule.runOnIdle {
                    currentThemeMode = mode
                    currentThemeStyle = style
                    currentFont = AppFont.VAZIRMATN
                    currentFontSize = FontSizeOption.MEDIUM
                }
                composeTestRule.waitForIdle()

                val navBounds = composeTestRule.onNodeWithTag("bottom_nav_bar").getUnclippedBoundsInRoot()
                val navHeightDp = (navBounds.bottom - navBounds.top).value
                val rootHeightDp = rootSize.height / densityPx
                val contentHeightDp = contentSize.height / densityPx

                assertTrue(
                    "Nav bar should be compact (<=120dp) for $style/$mode but was ${navHeightDp}dp",
                    navHeightDp in 58f..120f
                )
                assertTrue(
                    "Nav bar top (${navBounds.top.value}dp) must be near bottom of screen (${rootHeightDp}dp) for $style/$mode",
                    navBounds.top.value >= rootHeightDp * 0.80f
                )
                assertTrue(
                    "Content area (${contentHeightDp}dp) must fill >=75% of screen (${rootHeightDp}dp) for $style/$mode",
                    contentHeightDp >= rootHeightDp * 0.75f
                )
                composeTestRule.onNodeWithTag("nav_dashboard").assertIsDisplayed()
                composeTestRule.onNodeWithTag("main_content_slot").assertIsDisplayed()
            }
        }

        // Verify ALL 9 Persian fonts at EXTRA_LARGE (1.20f) scale don't inflate the bottom bar
        for (font in AppFont.entries) {
            composeTestRule.runOnIdle {
                currentThemeMode = ThemeMode.DARK
                currentThemeStyle = AppThemeStyle.OCEAN_BLUE
                currentFont = font
                currentFontSize = FontSizeOption.EXTRA_LARGE
            }
            composeTestRule.waitForIdle()

            val navBounds = composeTestRule.onNodeWithTag("bottom_nav_bar").getUnclippedBoundsInRoot()
            val navHeightDp = (navBounds.bottom - navBounds.top).value
            assertTrue(
                "Nav bar should stay compact (<=130dp) with font $font at EXTRA_LARGE, got ${navHeightDp}dp",
                navHeightDp in 58f..130f
            )
            assertTrue(
                "Nav bar height in px (${navBarSize.height}) must be well below screen height (${rootSize.height})",
                navBarSize.height < rootSize.height / 4
            )
        }
    }

    @Test
    fun `graphical shift calendar keeps empty week cells compact`() {
        val samplePattern = ShiftPattern(
            id = 1L,
            companyName = "نمونه",
            shiftName = "شیفت نمونه",
            startDate = JalaliDate(1404, 1, 1),
            cycle = listOf(ShiftType.DAY, ShiftType.DAY, ShiftType.NIGHT, ShiftType.REST),
            isActive = true
        )
        val days = ShiftCalculationEngine.getDaysForMonth(samplePattern, 1404, 1)
        val today = JalaliDate(1404, 1, 10)
        var calendarHeightPx = 0

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    themeMode = ThemeMode.DARK,
                    themeStyle = AppThemeStyle.ROYAL_PURPLE,
                    fontSizeOption = FontSizeOption.EXTRA_LARGE
                ) {
                    GraphicalShiftCalendar(
                        days = days,
                        today = today,
                        activePattern = samplePattern,
                        onDayClick = {},
                        modifier = Modifier.onGloballyPositioned { calendarHeightPx = it.size.height }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        assertTrue("Calendar must render with positive bounded height", calendarHeightPx > 0)
        assertTrue("Calendar must not explode vertically due to empty placeholder cells", calendarHeightPx < 5000)
    }

    @Test
    fun `corrupted shared preferences fall back safely to defaults without crashing`() {
        context.getSharedPreferences("app_theme_prefs", Context.MODE_PRIVATE).edit()
            .putInt("key_theme_mode", 999)
            .putInt("key_theme_style", 123)
            .putInt("key_app_font", 456)
            .putInt("key_font_size", 789)
            .putInt("key_font_weight_preset", 321)
            .putString("key_has_completed_onboarding", "not_a_boolean")
            .putString("key_initial_shift_setup_done", "not_a_boolean")
            .putInt("key_selected_preset_id", 111)
            .putInt("key_main_shift_type", 222)
            .putInt("key_shift_group", 333)
            .commit()

        val prefs = ThemePreferences(context)
        assertEquals(ThemeMode.LIGHT, prefs.themeMode.value)
        assertEquals(AppThemeStyle.CLASSIC, prefs.themeStyle.value)
        assertEquals(AppFont.VAZIRMATN, prefs.appFont.value)
        assertEquals(FontSizeOption.MEDIUM, prefs.fontSizeOption.value)
        assertEquals(FontWeightPreset.READABLE, prefs.fontWeightPreset.value)
        assertEquals(false, prefs.hasCompletedOnboarding.value)
        assertEquals(false, prefs.isInitialShiftSetupDone.value)
    }

    @Test
    fun `all 6 navigation destinations and personalization render visibly with bottom bar pinned`() {
        val samplePattern = ShiftPattern(
            id = 1L,
            companyName = "نمونه",
            shiftName = "شیفت نمونه",
            startDate = JalaliDate(1404, 1, 1),
            cycle = listOf(ShiftType.DAY, ShiftType.DAY, ShiftType.NIGHT, ShiftType.REST),
            isActive = true
        )
        var rootSize = IntSize.Zero
        var contentSize = IntSize.Zero
        var densityPx = 1f

        composeTestRule.setContent {
            densityPx = LocalDensity.current.density
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route ?: "dashboard"

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    themeMode = ThemeMode.DARK,
                    themeStyle = AppThemeStyle.CLASSIC,
                    appFont = AppFont.VAZIRMATN,
                    fontSizeOption = FontSizeOption.MEDIUM,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned { rootSize = it.size },
                        containerColor = AppTheme.colors.screenBg,
                        contentColor = AppTheme.colors.textPrimary,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            ModernBottomNavigationBar(
                                currentRoute = currentRoute,
                                items = MainNavItems,
                                onNavigate = { route ->
                                    navController.navigate(route) {
                                        popUpTo("dashboard") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                modifier = Modifier.testTag("bottom_nav_bar")
                            )
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "dashboard",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = innerPadding.calculateBottomPadding())
                                .onGloballyPositioned { contentSize = it.size }
                                .testTag("nav_host_container")
                        ) {
                            composable("dashboard") {
                                DashboardScreen(
                                    activePattern = samplePattern,
                                    allPatterns = listOf(samplePattern),
                                    overtimeList = emptyList(),
                                    leavesList = emptyList(),
                                    restList = emptyList(),
                                    swapsList = emptyList(),
                                    notesList = emptyList(),
                                    onSelectPattern = {},
                                    onSaveOvertime = {},
                                    onDeleteOvertime = {},
                                    onSaveLeave = {},
                                    onDeleteLeave = {},
                                    onSaveRest = {},
                                    onDeleteRest = {},
                                    onSaveSwap = {},
                                    onDeleteSwap = {},
                                    onSaveNote = { _, _ -> },
                                    onNavigateToShiftBuilder = {}
                                )
                            }
                            composable("calendar") {
                                CalendarScreen(
                                    activePattern = samplePattern,
                                    mainShiftType = MainShiftType.IRREGULAR_THREE_SHIFT,
                                    shiftGroup = ShiftGroup.A,
                                    overtimeList = emptyList(),
                                    leavesList = emptyList(),
                                    restList = emptyList(),
                                    swapsList = emptyList(),
                                    notesList = emptyList(),
                                    onSaveOvertime = {},
                                    onDeleteOvertime = {},
                                    onSaveLeave = {},
                                    onDeleteLeave = {},
                                    onSaveRest = {},
                                    onDeleteRest = {},
                                    onSaveSwap = {},
                                    onDeleteSwap = {},
                                    onSaveNote = { _, _ -> }
                                )
                            }
                            composable("shifts") {
                                ShiftsScreen(
                                    allPatterns = listOf(samplePattern),
                                    activePattern = samplePattern,
                                    currentMainType = MainShiftType.IRREGULAR_THREE_SHIFT,
                                    currentGroup = ShiftGroup.A,
                                    openBuilderDirectly = false,
                                    onBuilderClosed = {},
                                    onSelectShiftSchedule = { _, _ -> },
                                    onSelectActive = {},
                                    onSavePattern = {},
                                    onDeletePattern = {}
                                )
                            }
                            composable("calculator") {
                                CalculatorScreen(
                                    allPatterns = listOf(samplePattern),
                                    activePattern = samplePattern,
                                    currentMainType = MainShiftType.IRREGULAR_THREE_SHIFT,
                                    currentGroup = ShiftGroup.A,
                                    overtimeList = emptyList(),
                                    leavesList = emptyList(),
                                    restList = emptyList(),
                                    onNavigateToShifts = {},
                                    onSelectShiftSchedule = { _, _ -> }
                                )
                            }
                            composable("reports") {
                                ReportsScreen(
                                    activePattern = samplePattern,
                                    currentMainType = MainShiftType.IRREGULAR_THREE_SHIFT,
                                    currentGroup = ShiftGroup.A,
                                    overtimeList = emptyList(),
                                    leavesList = emptyList(),
                                    restList = emptyList(),
                                    swapsList = emptyList(),
                                    notesList = emptyList(),
                                    tasksList = emptyList(),
                                    shiftReportsList = emptyList(),
                                    onSaveShiftReport = {},
                                    onDeleteShiftReport = {}
                                )
                            }
                            composable("settings") {
                                SettingsScreen(
                                    activePattern = samplePattern,
                                    onNavigateToPersonalization = {
                                        navController.navigate("personalization")
                                    }
                                )
                            }
                            composable("personalization") {
                                PersonalizationScreen(
                                    themeMode = ThemeMode.DARK,
                                    themeStyle = AppThemeStyle.CLASSIC,
                                    appFont = AppFont.VAZIRMATN,
                                    fontSizeOption = FontSizeOption.MEDIUM,
                                    fontWeightPreset = FontWeightPreset.READABLE,
                                    onSelectThemeMode = {},
                                    onSelectThemeStyle = {},
                                    onSelectAppFont = {},
                                    onSelectFontSize = {},
                                    onSelectFontWeightPreset = {},
                                    onResetDefaults = {},
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }

        val tabs = listOf("nav_dashboard", "nav_calendar", "nav_shifts", "nav_calculator", "nav_reports", "nav_settings")
        for (tab in tabs) {
            composeTestRule.onNodeWithTag(tab).performClick()
            composeTestRule.waitForIdle()

            val navBounds = composeTestRule.onNodeWithTag("bottom_nav_bar").getUnclippedBoundsInRoot()
            val navHeightDp = (navBounds.bottom - navBounds.top).value
            val rootHeightDp = rootSize.height / densityPx
            val contentHeightDp = contentSize.height / densityPx

            assertTrue("Tab $tab: nav bar height should be <=120dp (was ${navHeightDp}dp)", navHeightDp in 58f..120f)
            assertTrue("Tab $tab: nav bar must stay anchored at bottom", navBounds.top.value >= rootHeightDp * 0.80f)
            assertTrue("Tab $tab: NavHost content height must be >=75% of screen", contentHeightDp >= rootHeightDp * 0.75f)
            composeTestRule.onNodeWithTag("nav_host_container").assertIsDisplayed()
        }

        // Enter Personalization from Settings and confirm it renders cleanly above the bottom bar
        composeTestRule.onNodeWithTag("settings_personalization_item").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("personalization_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("personalization_live_preview_card").assertIsDisplayed()
        val navBounds = composeTestRule.onNodeWithTag("bottom_nav_bar").getUnclippedBoundsInRoot()
        assertTrue(
            "Personalization: nav bar must stay anchored at bottom",
            navBounds.top.value >= (rootSize.height / densityPx) * 0.80f
        )
    }

    @Test
    fun `home nav item displays خانه and calendar cells stay uniform with bottom sheet details`() {
        assertEquals("خانه", MainNavItems.first().title)

        val today = JalaliDate.today()
        val busyDay = JalaliDate(today.year, today.month, 5)
        val emptyDay = JalaliDate(today.year, today.month, 6)
        val busyIso = busyDay.toIsoString()

        val samplePattern = ShiftPattern(
            id = 1L,
            companyName = "نمونه",
            shiftName = "شیفت نمونه",
            startDate = JalaliDate(today.year, today.month, 1),
            cycle = listOf(ShiftType.DAY, ShiftType.EVENING, ShiftType.NIGHT, ShiftType.REST),
            isActive = true
        )

        val overtimes = listOf(
            OvertimeEntity(id = 1, date = busyIso, startTime = "15:00", endTime = "18:00", durationMinutes = 180, description = "اضافه‌کاری خط ۲", patternId = 1),
            OvertimeEntity(id = 2, date = busyIso, startTime = "18:00", endTime = "20:00", durationMinutes = 120, description = "اضافه‌کاری شب", patternId = 1)
        )
        val leaves = listOf(
            LeaveEntity(id = 1, date = busyIso, isHourly = true, startTime = "08:00", endTime = "10:00", durationMinutes = 120, description = "کار اداری", patternId = 1)
        )
        val rests = listOf(
            RestEntity(id = 1, date = busyIso, description = "استراحت جبرانی", patternId = 1)
        )
        val swaps = listOf(
            ShiftSwapEntity(id = 1, date = busyIso, originalShift = "روزکار", newShift = "شبکار", coworkerName = "علی رضایی", patternId = 1)
        )
        val notes = listOf(
            NoteEntity(id = 1, date = busyIso, text = "تحویل کلید واحد", patternId = 1)
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    themeMode = ThemeMode.LIGHT,
                    themeStyle = AppThemeStyle.OCEAN_BLUE,
                    appFont = AppFont.VAZIRMATN,
                    fontSizeOption = FontSizeOption.MEDIUM,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    CalendarScreen(
                        activePattern = samplePattern,
                        mainShiftType = MainShiftType.IRREGULAR_THREE_SHIFT,
                        shiftGroup = ShiftGroup.A,
                        overtimeList = overtimes,
                        leavesList = leaves,
                        restList = rests,
                        swapsList = swaps,
                        notesList = notes,
                        onSaveOvertime = {},
                        onDeleteOvertime = {},
                        onSaveLeave = {},
                        onDeleteLeave = {},
                        onSaveRest = {},
                        onDeleteRest = {},
                        onSaveSwap = {},
                        onDeleteSwap = {},
                        onSaveNote = { _, _ -> }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Day with 6 events and day with 0 events must keep identical height!
        val busyBounds = composeTestRule.onNodeWithTag("day_cell_5").getUnclippedBoundsInRoot()
        val emptyBounds = composeTestRule.onNodeWithTag("day_cell_6").getUnclippedBoundsInRoot()
        val busyHeight = (busyBounds.bottom - busyBounds.top).value
        val emptyHeight = (emptyBounds.bottom - emptyBounds.top).value
        assertEquals("Busy day cell and empty day cell must have uniform height", emptyHeight, busyHeight, 1f)

        // Overflow count (+۴ for 6 events with 2 dots shown)
        composeTestRule.onNodeWithText("+۴").assertIsDisplayed()

        // Tap busy day -> updates inline operations card without opening any bottom sheet/dialog
        composeTestRule.onNodeWithTag("day_cell_5").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("day_details_bottom_sheet").assertDoesNotExist()
        composeTestRule.onNode(
            hasText("اضافه‌کاری خط ۲", substring = true) and hasAnyAncestor(hasTestTag("selected_day_operations_card"))
        ).performScrollTo().assertIsDisplayed()
        composeTestRule.onNode(
            hasText("علی رضایی", substring = true) and hasAnyAncestor(hasTestTag("selected_day_operations_card"))
        ).performScrollTo().assertIsDisplayed()
        composeTestRule.onNode(
            hasText("تحویل کلید واحد", substring = true) and hasAnyAncestor(hasTestTag("selected_day_operations_card"))
        ).performScrollTo().assertIsDisplayed()
    }
}
