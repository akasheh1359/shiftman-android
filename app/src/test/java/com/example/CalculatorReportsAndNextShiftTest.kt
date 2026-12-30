package com.example

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import com.example.core.calendar.JalaliDate
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftSchedule
import com.example.core.shift.ShiftType
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftReportEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.ui.components.NextShiftCalculator
import com.example.ui.components.NextShiftCardState
import com.example.ui.components.SmartNextShiftCard
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.MyShiftTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class CalculatorReportsAndNextShiftTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun irregularGroupAPattern() = ShiftPattern(
        id = 1L,
        companyName = "فولاد",
        shiftName = "سه نوبتی نامنظم گروه A",
        groupCode = "A",
        startDate = JalaliDate(1405, 1, 1),
        cycle = ShiftSchedule.SCHEDULE_GROUP_A,
        isActive = true
    )

    private fun generalDayPattern() = ShiftPattern(
        id = 2L,
        companyName = "اداری",
        shiftName = "جنرال شیفت روزکار دائم",
        groupCode = "A",
        startDate = JalaliDate(1405, 1, 1),
        cycle = listOf(ShiftType.DAY),
        isActive = true
    )

    private fun shift2222Pattern() = ShiftPattern(
        id = 3L,
        companyName = "پتروشیمی",
        shiftName = "نوبتکاری ۲-۲-۲-۲",
        groupCode = "A",
        startDate = JalaliDate(1405, 1, 1),
        cycle = ShiftSchedule.SCHEDULE_2_2_2_2,
        isActive = true
    )

    @Test
    fun `NextShiftCalculator returns honest fallback when no pattern is active`() {
        val state = NextShiftCalculator.compute(null, LocalDateTime.of(2026, 12, 23, 10, 0))
        assertEquals(NextShiftCardState.NoActivePattern, state)
    }

    @Test
    fun `NextShiftCalculator handles general permanent day skipping Thursday and Friday`() {
        // 1405-10-03 = 2026-12-24 (Thursday, weekend for General Shift)
        val thursday = LocalDateTime.of(2026, 12, 24, 10, 0)
        val state = NextShiftCalculator.compute(generalDayPattern(), thursday)
        assertTrue(state is NextShiftCardState.Ready)
        val ready = state as NextShiftCardState.Ready
        assertTrue(ready.isGeneralPermanentDay)
        assertFalse(ready.todayIsWork)
        assertTrue(ready.todayStatusLabel.contains("پایان هفته"))
        assertEquals("روزکار", ready.nextShiftTitle)
        assertEquals(JalaliDate(1405, 10, 5), ready.nextShiftDate) // Saturday
        assertEquals(2L, ready.daysUntil)
    }

    @Test
    fun `NextShiftCalculator detects active overnight night shift and points to next shift`() {
        // 1405-01-01 = 2026-03-21 (Group A is NIGHT 23:00-07:00)
        // Check 1405-01-02 02:30 (2026-03-22 02:30): inside 1405-01-01 overnight shift,
        // and 1405-01-02 is also NIGHT starting at 23:00.
        val now = LocalDateTime.of(2026, 3, 22, 2, 30)
        val state = NextShiftCalculator.compute(irregularGroupAPattern(), now) as NextShiftCardState.Ready
        assertTrue("Should detect active overnight shift", state.isCurrentlyOnShift)
        assertEquals(JalaliDate(1405, 1, 2), state.nextShiftDate)
        assertEquals(ShiftType.NIGHT.title, state.nextShiftTitle)
        assertTrue(state.countdownText.contains("۲۰") && state.countdownText.contains("ساعت"))
    }

    @Test
    fun `NextShiftCalculator switches immediately between rotating and 2-2-2-2 patterns`() {
        val now = LocalDateTime.of(2026, 3, 21, 5, 0) // 1405-01-01 05:00
        val irregularState = NextShiftCalculator.compute(irregularGroupAPattern(), now) as NextShiftCardState.Ready
        val s2222State = NextShiftCalculator.compute(shift2222Pattern(), now) as NextShiftCardState.Ready

        assertEquals(ShiftType.NIGHT.title, irregularState.nextShiftTitle)
        assertEquals(ShiftType.DAY.title, s2222State.nextShiftTitle)
    }

    @Test
    fun `SmartNextShiftCard renders cleanly across all 7 themes in light and dark with EXTRA_LARGE font`() {
        val fixedNow = LocalDateTime.of(2026, 12, 23, 6, 15)
        val pattern = generalDayPattern()
        val themeState = androidx.compose.runtime.mutableStateOf(AppThemeStyle.entries.first() to false)
        composeTestRule.setContent {
            val (style, isDark) = themeState.value
            MyShiftTheme(
                darkTheme = isDark,
                themeStyle = style,
                fontSizeOption = FontSizeOption.EXTRA_LARGE
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SmartNextShiftCard(
                        activePattern = pattern,
                        onClick = {},
                        fixedNowForPreview = fixedNow
                    )
                }
            }
        }
        AppThemeStyle.entries.forEach { style ->
            listOf(false, true).forEach { isDark ->
                themeState.value = style to isDark
                composeTestRule.waitForIdle()
                composeTestRule.onNodeWithTag("smart_next_shift_card", useUnmergedTree = true).assertIsDisplayed()
                composeTestRule.onNodeWithTag("smart_next_shift_title", useUnmergedTree = true).assertIsDisplayed()
                composeTestRule.onNodeWithTag("smart_next_shift_countdown", useUnmergedTree = true).assertIsDisplayed()
            }
        }
    }

    @Test
    fun `CalculatorScreen what-if overtime and leave steppers update net hours statelessly`() {
        composeTestRule.setContent {
            MyShiftTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    CalculatorScreen(
                        activePattern = irregularGroupAPattern(),
                        currentMainType = MainShiftType.IRREGULAR_THREE_SHIFT,
                        currentGroup = ShiftGroup.A
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("calc_tool_range_and_hours").performClick()
        composeTestRule.onNodeWithTag("calculator_what_if_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("موقت • بدون ثبت").assertIsDisplayed()

        val initialText = composeTestRule.onNodeWithTag("calculator_net_hours_value")
            .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text]
            .joinToString("")

        composeTestRule.onNodeWithTag("calculator_overtime_plus").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("calculator_overtime_plus").performClick()
        composeTestRule.onNodeWithTag("calculator_leave_plus").performClick()

        val updatedText = composeTestRule.onNodeWithTag("calculator_net_hours_value")
            .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text]
            .joinToString("")

        assertTrue("Net hours should change after +2 overtime and +1 leave ($initialText -> $updatedText)",
            initialText != updatedText)
    }

    @Test
    fun `ReportsScreen shows real logged records for selected range and honest empty state when none exist`() {
        val today = JalaliDate.today()
        val inRangeIso = today.toIsoString()
        val outOfRangeIso = JalaliDate(1400, 1, 1).toIsoString()

        composeTestRule.setContent {
            MyShiftTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ReportsScreen(
                        activePattern = irregularGroupAPattern(),
                        currentMainType = MainShiftType.IRREGULAR_THREE_SHIFT,
                        currentGroup = ShiftGroup.A,
                        overtimeList = listOf(
                            OvertimeEntity(id = 1, date = inRangeIso, startTime = "15:00", endTime = "17:30", durationMinutes = 150, description = "اضافه‌کاری تعمیر خط"),
                            OvertimeEntity(id = 2, date = outOfRangeIso, startTime = "15:00", endTime = "19:00", durationMinutes = 240, description = "خارج بازه")
                        ),
                        leavesList = listOf(
                            LeaveEntity(id = 1, date = inRangeIso, isHourly = true, durationMinutes = 120, description = "مرخصی ساعتی")
                        ),
                        restList = listOf(
                            RestEntity(id = 1, date = inRangeIso, description = "استراحت تشویقی")
                        ),
                        swapsList = listOf(
                            ShiftSwapEntity(id = 1, date = inRangeIso, originalShift = "روز", newShift = "عصر", coworkerName = "رضا")
                        ),
                        notesList = listOf(
                            NoteEntity(id = 1, date = inRangeIso, text = "یادداشت تستی")
                        ),
                        shiftReportsList = listOf(
                            ShiftReportEntity(id = 1, date = inRangeIso, title = "گزارش شیفت امروز")
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("reports_real_records_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("۲:۳۰ س").assertIsDisplayed()
        composeTestRule.onNodeWithTag("reports_donut_chart").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("reports_range_details_toggle").performScrollTo().performClick()
        composeTestRule.onNodeWithText("اضافه‌کاری تعمیر خط", substring = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("گزارش شیفت امروز", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `ReportsScreen displays honest zero state with no fake numbers when records are empty`() {
        composeTestRule.setContent {
            MyShiftTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ReportsScreen(
                        activePattern = irregularGroupAPattern(),
                        currentMainType = MainShiftType.IRREGULAR_THREE_SHIFT,
                        currentGroup = ShiftGroup.A
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("reports_real_records_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("هیچ سابقه ثبت‌شده‌ای در این بازه وجود ندارد.").assertIsDisplayed()
    }
}
