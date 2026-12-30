package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.calendar.JalaliDate
import com.example.core.calendar.toPersianDigits
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.ui.components.ModernBottomNavigationBar
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.FontWeightPreset
import com.example.ui.theme.MyShiftTheme
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class HomeScreenRedesignUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun samplePattern() = ShiftPattern(
        id = 1L,
        companyName = "فولاد",
        shiftName = "سه نوبتی نامنظم گروه A",
        groupCode = "A",
        startDate = JalaliDate(1405, 1, 1),
        cycle = ShiftSchedule.SCHEDULE_GROUP_A,
        isActive = true
    )

    @Test
    fun `home screen follows new vertical order with spacious content and compact header and bottom quick access`() {
        var reportsOpened = 0
        var tasksOpened = 0

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = false,
                    themeStyle = AppThemeStyle.CLASSIC,
                    appFont = AppFont.VAZIRMATN
                ) {
                    DashboardScreen(
                        activePattern = samplePattern(),
                        allPatterns = listOf(samplePattern()),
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
                        onNavigateToShiftBuilder = {},
                        onNavigateToReports = { reportsOpened++ },
                        onNavigateToTasks = { tasksOpened++ }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        val headerBounds = composeTestRule.onNodeWithTag("home_user_info_header_card").getUnclippedBoundsInRoot()
        val nextShiftBounds = composeTestRule.onNodeWithTag("smart_next_shift_card").getUnclippedBoundsInRoot()
        val tabsBounds = composeTestRule.onNodeWithTag("tab_cardex").getUnclippedBoundsInRoot()
        val quickBounds = composeTestRule.onNodeWithTag("quick_access_section").getUnclippedBoundsInRoot()
        val pickerBounds = composeTestRule.onNodeWithTag("dashboard_month_switcher_bar").getUnclippedBoundsInRoot()

        // 1. Exact vertical order: Header -> NextShift -> Tabs -> Content -> QuickAccess
        assertTrue("Header should sit above SmartNextShiftCard", headerBounds.bottom <= nextShiftBounds.top + 1.dp)
        assertTrue("SmartNextShiftCard should sit above Cardex/Four-Shifts tabs", nextShiftBounds.bottom <= tabsBounds.top + 2.dp)
        assertTrue("Tabs should sit well above bottom QuickAccess dock", tabsBounds.bottom + 360.dp <= quickBounds.top)

        // 2. Date picker pill sits INSIDE header bounds (not under tabs)
        assertTrue(
            "Date picker pill must reside inside Home header card",
            pickerBounds.top >= headerBounds.top - 1.dp && pickerBounds.bottom <= headerBounds.bottom + 1.dp
        )

        // 3. Compact Quick Access dock height & generous Cardex/Four-Shifts viewing area
        val quickHeight = (quickBounds.bottom - quickBounds.top).value
        assertTrue("Bottom quick access dock should be compact (<=128dp), got ${quickHeight}dp", quickHeight <= 128f)
        val availableContentHeight = (quickBounds.top - tabsBounds.bottom).value
        assertTrue("Cardex/Four-Shifts content area should be spacious (>=440dp), got ${availableContentHeight}dp", availableContentHeight >= 440f)

        // 4. Quick access title sits above the horizontal scrollable row, and all 9 square shortcuts are reachable via scroll
        val titleBounds = composeTestRule.onNodeWithTag("quick_access_title").assertIsDisplayed().getUnclippedBoundsInRoot()
        val rowBounds = composeTestRule.onNodeWithTag("quick_access_row").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue("Quick access title should sit above horizontal row", titleBounds.bottom <= rowBounds.top + 1.dp)

        val allQuickTags = listOf(
            "quick_access_leave",
            "quick_access_overtime",
            "quick_access_rest",
            "quick_access_swap",
            "quick_access_note",
            "quick_access_reports",
            "quick_access_tasks",
            "quick_access_pattern",
            "quick_access_backup"
        )
        allQuickTags.forEach { tag ->
            composeTestRule.onNodeWithTag("quick_access_row")
                .performScrollToNode(hasTestTag(tag))
            composeTestRule.waitForIdle()
            val node = composeTestRule.onNodeWithTag(tag)
                .assertIsDisplayed()
                .assertHeightIsAtLeast(48.dp)
            val bounds = node.getUnclippedBoundsInRoot()
            val widthDp = (bounds.right - bounds.left).value
            val heightDp = (bounds.bottom - bounds.top).value
            assertTrue(
                "Quick access button $tag should be a rounded square (width~=height), got ${widthDp}x${heightDp}dp",
                abs(widthDp - heightDp) <= 1.5f
            )
            assertTrue(
                "Quick access button $tag must be at least 48x48dp, got ${widthDp}x${heightDp}dp",
                widthDp >= 48f && heightDp >= 48f
            )
        }

        // Verify navigation callbacks still work after scrolling horizontally
        composeTestRule.onNodeWithTag("quick_access_row")
            .performScrollToNode(hasTestTag("quick_access_reports"))
        composeTestRule.onNodeWithTag("quick_access_reports").performClick()
        composeTestRule.onNodeWithTag("quick_access_row")
            .performScrollToNode(hasTestTag("quick_access_tasks"))
        composeTestRule.onNodeWithTag("quick_access_tasks").performClick()
        assertEquals(1, reportsOpened)
        assertEquals(1, tasksOpened)
    }

    @Test
    fun `quick access row does not overlap navigation bar and renders cleanly across all 7 light and dark themes`() {
        var activeStyle by mutableStateOf(AppThemeStyle.CLASSIC)
        var activeDark by mutableStateOf(false)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = activeDark,
                    themeStyle = activeStyle,
                    appFont = AppFont.VAZIRMATN
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            ModernBottomNavigationBar(
                                currentRoute = "dashboard",
                                onNavigate = {}
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = innerPadding.calculateBottomPadding())
                        ) {
                            DashboardScreen(
                                activePattern = samplePattern(),
                                allPatterns = listOf(samplePattern()),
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
        composeTestRule.waitForIdle()

        val quickBounds = composeTestRule.onNodeWithTag("quick_access_section").getUnclippedBoundsInRoot()
        val navBounds = composeTestRule.onNodeWithTag("nav_dashboard").getUnclippedBoundsInRoot()
        assertTrue(
            "Quick access section must sit strictly above Navigation Bar with no overlap (quickBottom=${quickBounds.bottom}, navTop=${navBounds.top})",
            quickBounds.bottom <= navBounds.top + 1.dp
        )

        // Verify all 7 theme styles in both light and dark modes
        AppThemeStyle.entries.forEach { style ->
            listOf(false, true).forEach { dark ->
                composeTestRule.runOnIdle {
                    activeStyle = style
                    activeDark = dark
                }
                composeTestRule.waitForIdle()
                composeTestRule.onNodeWithTag("quick_access_title").assertIsDisplayed()
                composeTestRule.onNodeWithTag("quick_access_row").assertIsDisplayed()
                composeTestRule.onNodeWithTag("nav_dashboard").assertIsDisplayed()
            }
        }
    }

    @Test
    fun `header date selector changes browsed month independently from real today and four shifts header is compact`() {
        val today = JalaliDate.today()
        val expectedTodayText = "${today.dayOfWeekName} ${today.day.toPersianDigits()} ${today.monthName} ${today.year.toPersianDigits()}"
        val nextMonth = if (today.month < 12) today.month + 1 else 1
        val nextYear = if (today.month < 12) today.year else today.year + 1
        val expectedNextLabel = "${JalaliDate.MONTH_NAMES[nextMonth - 1]} ${nextYear.toPersianDigits()}"

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.OCEAN_BLUE) {
                    DashboardScreen(
                        activePattern = samplePattern(),
                        allPatterns = listOf(samplePattern()),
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
        composeTestRule.waitForIdle()

        // Today label visible and "بازگشت به امروز" hidden while on current month
        composeTestRule.onNodeWithText(expectedTodayText).assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_go_to_today_btn").assertDoesNotExist()

        // Browse next month: header pill updates, today's fixed date stays unchanged, reset chip appears
        composeTestRule.onNodeWithTag("dashboard_next_month_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(expectedNextLabel).assertIsDisplayed()
        composeTestRule.onNodeWithText(expectedTodayText).assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_go_to_today_btn").assertIsDisplayed()

        // Tap reset chip to jump back to current month
        composeTestRule.onNodeWithTag("dashboard_go_to_today_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dashboard_go_to_today_btn").assertDoesNotExist()

        // Switch to Four-Shifts tab and verify compact header bar
        composeTestRule.onNodeWithTag("tab_four_shifts").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(500)
        composeTestRule.waitForIdle()

        val fourHeaderBounds = composeTestRule.onNodeWithTag("four_shifts_header_bar").getUnclippedBoundsInRoot()
        val fourHeaderHeight = (fourHeaderBounds.bottom - fourHeaderBounds.top).value
        assertTrue("Four-shifts header bar should be compact (<=42dp), got ${fourHeaderHeight}dp", fourHeaderHeight <= 42f)
        composeTestRule.onNodeWithTag("four_shifts_header_group_A").assertIsDisplayed()
        composeTestRule.onNodeWithTag("four_shifts_header_group_D").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h640dp-mdpi")
    fun `redesigned home screen fits cleanly on narrow 320dp screen with EXTRA_LARGE font across light and dark themes`() {
        var activeStyle by mutableStateOf(AppThemeStyle.ROYAL_PURPLE)
        var activeDark by mutableStateOf(false)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = activeDark,
                    themeStyle = activeStyle,
                    appFont = AppFont.VAZIRMATN,
                    fontSizeOption = FontSizeOption.EXTRA_LARGE,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    DashboardScreen(
                        activePattern = samplePattern(),
                        allPatterns = listOf(samplePattern()),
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
        composeTestRule.waitForIdle()

        val headerBounds = composeTestRule.onNodeWithTag("home_user_info_header_card").getUnclippedBoundsInRoot()
        val pickerBounds = composeTestRule.onNodeWithTag("dashboard_month_switcher_bar").getUnclippedBoundsInRoot()
        val quickBounds = composeTestRule.onNodeWithTag("quick_access_section").getUnclippedBoundsInRoot()
        assertTrue("Header must fit 320dp width", headerBounds.left.value >= 0f && headerBounds.right.value <= 320f)
        assertTrue("Picker pill must fit 320dp width", pickerBounds.left.value >= 0f && pickerBounds.right.value <= 320f)
        assertTrue("Quick access dock must fit 320dp width", quickBounds.left.value >= 0f && quickBounds.right.value <= 320f)

        // Check dark mode + another theme style
        composeTestRule.runOnIdle {
            activeStyle = AppThemeStyle.TEAL_FRESH
            activeDark = true
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_user_info_header_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("tab_four_shifts").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("four_shifts_header_bar").assertIsDisplayed()
    }
}
