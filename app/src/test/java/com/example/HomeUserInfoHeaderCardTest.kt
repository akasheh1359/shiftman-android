package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.calendar.JalaliDate
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.ui.components.HomeUserInfoHeaderCard
import com.example.ui.components.HomeUserProfileDisplay
import com.example.ui.components.formatHeroJalaliDate
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.MyShiftTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class HomeUserInfoHeaderCardTest {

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
    fun `formatHeroJalaliDate displays weekday day month and year in Persian digits without leading zero`() {
        assertEquals("چهارشنبه ۲ دی ۱۴۰۵", formatHeroJalaliDate(JalaliDate(1405, 10, 2)))
        assertEquals("جمعه ۴ دی ۱۴۰۵", formatHeroJalaliDate(JalaliDate(1405, 10, 4)))
        assertEquals("شنبه ۱ فروردین ۱۴۰۵", formatHeroJalaliDate(JalaliDate(1405, 1, 1)))
    }

    @Test
    fun `HomeUserProfileDisplay filters out blank fields and legacy placeholder name`() {
        val empty = HomeUserProfileDisplay.from(
            userName = HomeUserProfileDisplay.LEGACY_DEFAULT_USER_NAME,
            personnelCode = "   ",
            organizationName = ""
        )
        assertNull(empty.displayName)
        assertNull(empty.displayPersonnelCode)
        assertNull(empty.displayCompanyName)
        assertFalse(empty.hasAnyField)

        val partial = HomeUserProfileDisplay.from(
            userName = "",
            personnelCode = "12345",
            organizationName = ""
        )
        assertNull(partial.displayName)
        assertEquals("12345", partial.displayPersonnelCode)
        assertNull(partial.displayCompanyName)

        val full = HomeUserProfileDisplay.from(
            userName = "علی رضایی",
            personnelCode = "45089",
            organizationName = "پتروشیمی جم"
        )
        assertEquals("علی رضایی", full.displayName)
        assertEquals("45089", full.displayPersonnelCode)
        assertEquals("پتروشیمی جم", full.displayCompanyName)
    }

    @Test
    fun `header displays full real user profile and holiday accurately`() {
        composeTestRule.setContent {
            MyShiftTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HomeUserInfoHeaderCard(
                        today = JalaliDate(1405, 10, 2),
                        holidayTitle = "ولادت حضرت علی (ع) و روز پدر",
                        isOfficialHoliday = true,
                        showMenu = false,
                        onToggleMenu = {},
                        onGoToToday = {},
                        onJumpToDate = {},
                        onQuickShiftSwitch = {},
                        onNavigateToTasks = {},
                        onAddNewShift = {},
                        profileOverride = HomeUserProfileDisplay(
                            displayName = "مهدی محمدی",
                            displayPersonnelCode = "98765",
                            displayCompanyName = "فولاد مبارکه"
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("home_header_jalali_date").assertIsDisplayed()
        composeTestRule.onNodeWithText("چهارشنبه ۲ دی ۱۴۰۵").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_header_holiday_title").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_header_identity_row").assertIsDisplayed()
        composeTestRule.onNodeWithText("مهدی محمدی").assertIsDisplayed()
        composeTestRule.onNodeWithText("کد: ۹۸۷۶۵").assertIsDisplayed()
        composeTestRule.onNodeWithText("فولاد مبارکه").assertIsDisplayed()
    }

    @Test
    fun `header hides identity row completely when profile has no real data`() {
        composeTestRule.setContent {
            MyShiftTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HomeUserInfoHeaderCard(
                        today = JalaliDate(1405, 10, 4),
                        holidayTitle = null,
                        isOfficialHoliday = false,
                        showMenu = false,
                        onToggleMenu = {},
                        onGoToToday = {},
                        onJumpToDate = {},
                        onQuickShiftSwitch = {},
                        onNavigateToTasks = {},
                        onAddNewShift = {},
                        profileOverride = HomeUserProfileDisplay(
                            displayName = null,
                            displayPersonnelCode = null,
                            displayCompanyName = null
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("home_header_jalali_date").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_header_identity_row").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_header_holiday_title").assertDoesNotExist()
        composeTestRule.onNodeWithText(HomeUserProfileDisplay.LEGACY_DEFAULT_USER_NAME).assertDoesNotExist()
    }

    @Test
    fun `header renders cleanly on 320dp narrow screen across all 7 themes in light and dark with EXTRA_LARGE font and all fonts`() {
        val state = mutableStateOf(Triple(AppThemeStyle.entries.first(), false, AppFont.entries.first()))
        composeTestRule.setContent {
            val (style, isDark, font) = state.value
            MyShiftTheme(
                darkTheme = isDark,
                themeStyle = style,
                appFont = font,
                fontSizeOption = FontSizeOption.EXTRA_LARGE
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(modifier = Modifier.width(320.dp)) {
                        HomeUserInfoHeaderCard(
                            today = JalaliDate(1405, 10, 2),
                            holidayTitle = "ولادت حضرت علی (ع) و روز پدر",
                            isOfficialHoliday = true,
                            showMenu = false,
                            onToggleMenu = {},
                            onGoToToday = {},
                            onJumpToDate = {},
                            onQuickShiftSwitch = {},
                            onNavigateToTasks = {},
                            onAddNewShift = {},
                            profileOverride = HomeUserProfileDisplay(
                                displayName = "محمدرضا کریمی",
                                displayPersonnelCode = "123456",
                                displayCompanyName = "شرکت پالایش نفت اصفهان"
                            )
                        )
                    }
                }
            }
        }

        // Verify all 7 themes x light/dark
        AppThemeStyle.entries.forEach { style ->
            listOf(false, true).forEach { isDark ->
                state.value = Triple(style, isDark, AppFont.VAZIRMATN)
                composeTestRule.waitForIdle()
                composeTestRule.onNodeWithTag("home_header_jalali_date").assertIsDisplayed()
                composeTestRule.onNodeWithTag("home_header_identity_row").assertIsDisplayed()
                composeTestRule.onNodeWithTag("home_header_menu_button").assertIsDisplayed()
            }
        }

        // Verify all available Persian fonts
        AppFont.entries.forEach { font ->
            state.value = Triple(AppThemeStyle.CLASSIC, false, font)
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("home_header_jalali_date").assertIsDisplayed()
        }
    }

    @Test
    fun `DashboardScreen has no old collapsible header behavior and keeps NextShiftCard separate`() {
        composeTestRule.setContent {
            MyShiftTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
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

        // New static card, separate SmartNextShiftCard, and month switcher are all visible
        composeTestRule.onNodeWithTag("home_user_info_header_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("smart_next_shift_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_month_switcher_bar").assertIsDisplayed()

        // Old collapsible expand/collapse affordances are completely gone
        composeTestRule.onNodeWithText("برای جزئیات شیفت لمس کنید").assertDoesNotExist()
        composeTestRule.onNodeWithText("بستن جزئیات").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("نمایش جزئیات").assertDoesNotExist()

        // Preserved actions remain accessible via overflow menu
        composeTestRule.onNodeWithTag("home_header_menu_button").performClick()
        composeTestRule.onNodeWithText("بازگشت به تاریخ امروز").assertIsDisplayed()
        composeTestRule.onNodeWithText("انتخاب سریع تاریخ").assertIsDisplayed()
        composeTestRule.onNodeWithText("تغییر الگوی شیفت").assertIsDisplayed()
        composeTestRule.onNodeWithText("مدیریت کارها و یادآوری‌ها").assertIsDisplayed()
        composeTestRule.onNodeWithText("تعریف شیفت کاری جدید").assertIsDisplayed()
        composeTestRule.onNodeWithText("ارتباط با پشتیبانی").assertIsDisplayed()
    }

    @Test
    fun `overflow menu renders across all 7 themes light and dark, all fonts, EXTRA_LARGE, and preserves callbacks`() {
        val state = mutableStateOf(Triple(AppThemeStyle.entries.first(), false, AppFont.entries.first()))
        var goTodayClicks = 0
        var jumpDateClicks = 0
        var quickSwitchClicks = 0
        var tasksClicks = 0
        var addShiftClicks = 0
        var menuOpen = mutableStateOf(true)

        composeTestRule.setContent {
            val (style, isDark, font) = state.value
            MyShiftTheme(
                darkTheme = isDark,
                themeStyle = style,
                appFont = font,
                fontSizeOption = FontSizeOption.EXTRA_LARGE
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(modifier = Modifier.width(320.dp)) {
                        HomeUserInfoHeaderCard(
                            today = JalaliDate(1405, 10, 2),
                            holidayTitle = null,
                            isOfficialHoliday = false,
                            showMenu = menuOpen.value,
                            onToggleMenu = { menuOpen.value = it },
                            onGoToToday = { goTodayClicks++ },
                            onJumpToDate = { jumpDateClicks++ },
                            onQuickShiftSwitch = { quickSwitchClicks++ },
                            onNavigateToTasks = { tasksClicks++ },
                            onAddNewShift = { addShiftClicks++ }
                        )
                    }
                }
            }
        }

        // All 7 themes x Light & Dark
        AppThemeStyle.entries.forEach { style ->
            listOf(false, true).forEach { isDark ->
                state.value = Triple(style, isDark, AppFont.VAZIRMATN)
                composeTestRule.waitForIdle()
                composeTestRule.onNodeWithTag("home_header_overflow_menu").assertIsDisplayed()
                composeTestRule.onNodeWithText("بازگشت به تاریخ امروز").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
                composeTestRule.onNodeWithText("ارتباط با پشتیبانی").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
            }
        }

        // All Persian fonts
        AppFont.entries.forEach { font ->
            state.value = Triple(AppThemeStyle.CLASSIC, false, font)
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("home_header_overflow_menu").assertIsDisplayed()
        }

        // Verify callbacks fire and close the menu
        composeTestRule.onNodeWithText("بازگشت به تاریخ امروز").performClick()
        assertEquals(1, goTodayClicks)
        assertFalse(menuOpen.value)

        menuOpen.value = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("انتخاب سریع تاریخ").performClick()
        assertEquals(1, jumpDateClicks)

        menuOpen.value = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("تغییر الگوی شیفت").performClick()
        assertEquals(1, quickSwitchClicks)

        menuOpen.value = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("مدیریت کارها و یادآوری‌ها").performClick()
        assertEquals(1, tasksClicks)

        menuOpen.value = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("تعریف شیفت کاری جدید").performClick()
        assertEquals(1, addShiftClicks)
    }
}
