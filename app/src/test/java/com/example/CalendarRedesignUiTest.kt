package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.calendar.JalaliDate
import com.example.core.shift.MainShiftType
import com.example.core.shift.ShiftGroup
import com.example.core.shift.ShiftPattern
import com.example.core.shift.ShiftType
import com.example.data.local.entities.LeaveEntity
import com.example.data.local.entities.NoteEntity
import com.example.data.local.entities.OvertimeEntity
import com.example.data.local.entities.RestEntity
import com.example.data.local.entities.ShiftSwapEntity
import com.example.ui.screens.CalendarScreen
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.FontWeightPreset
import com.example.ui.theme.MyShiftTheme
import com.example.ui.theme.ThemeMode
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
class CalendarRedesignUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun buildPattern(startDate: JalaliDate): ShiftPattern = ShiftPattern(
        id = 1L,
        companyName = "نمونه",
        shiftName = "چرخشی ۴گانه",
        startDate = startDate,
        cycle = listOf(ShiftType.DAY, ShiftType.EVENING, ShiftType.NIGHT, ShiftType.REST),
        isActive = true
    )

    @Test
    fun `calendar cells are uniform 1to1 squares with rounded shift pills and RTL weekday order`() {
        val today = JalaliDate.today()
        val monthStart = JalaliDate(today.year, today.month, 1)
        val busyDay = JalaliDate(today.year, today.month, 5)
        val busyIso = busyDay.toIsoString()

        val overtimes = listOf(
            OvertimeEntity(id = 1, date = busyIso, startTime = "15:00", endTime = "18:00", durationMinutes = 180, description = "اضافه‌کاری ۱", patternId = 1),
            OvertimeEntity(id = 2, date = busyIso, startTime = "18:00", endTime = "20:00", durationMinutes = 120, description = "اضافه‌کاری ۲", patternId = 1)
        )
        val leaves = listOf(
            LeaveEntity(id = 1, date = busyIso, isHourly = true, startTime = "08:00", endTime = "10:00", durationMinutes = 120, description = "مرخصی", patternId = 1)
        )
        val rests = listOf(
            RestEntity(id = 1, date = busyIso, description = "استراحت", patternId = 1)
        )
        val swaps = listOf(
            ShiftSwapEntity(id = 1, date = busyIso, originalShift = "روزکار", newShift = "شبکار", coworkerName = "مهدی کریمی", patternId = 1)
        )
        val notes = listOf(
            NoteEntity(id = 1, date = busyIso, text = "یادداشت شیفت", patternId = 1)
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    themeMode = ThemeMode.LIGHT,
                    themeStyle = AppThemeStyle.CLASSIC,
                    appFont = AppFont.VAZIRMATN,
                    fontSizeOption = FontSizeOption.MEDIUM,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    CalendarScreen(
                        activePattern = buildPattern(monthStart),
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

        // RTL: Saturday (index 0) must sit to the right of Friday (index 6)
        val satBounds = composeTestRule.onNodeWithTag("weekday_header_0").getUnclippedBoundsInRoot()
        val friBounds = composeTestRule.onNodeWithTag("weekday_header_6").getUnclippedBoundsInRoot()
        assertTrue(
            "RTL weekday order violated: Saturday left=${satBounds.left.value}, Friday right=${friBounds.right.value}",
            satBounds.left.value > friBounds.right.value
        )

        // All visible day cells must be 1:1 square and identical in width & height regardless of events/selection/today
        val daysToMeasure = listOf(1, 2, 3, 4, 5, 6, 15, today.day).distinct()
        val firstBounds = composeTestRule.onNodeWithTag("day_cell_${daysToMeasure.first()}").getUnclippedBoundsInRoot()
        val refW = (firstBounds.right - firstBounds.left).value
        val refH = (firstBounds.bottom - firstBounds.top).value
        assertTrue("Expected positive square cell size, got ${refW}x${refH}", refW >= 40f && refH >= 40f)
        assertTrue("Day cell must be 1:1 square (w=$refW, h=$refH)", abs(refW - refH) <= 1.5f)

        daysToMeasure.forEach { d ->
            val b = composeTestRule.onNodeWithTag("day_cell_$d").getUnclippedBoundsInRoot()
            val w = (b.right - b.left).value
            val h = (b.bottom - b.top).value
            assertTrue("Cell $d must stay square (w=$w, h=$h)", abs(w - h) <= 1.5f)
            assertEquals("Cell $d width must match reference cell", refW, w, 1.5f)
            assertEquals("Cell $d height must match reference cell", refH, h, 1.5f)
            assertTrue("Cell $d left (${b.left.value}) must fit inside screen", b.left.value >= 0f)
            assertTrue("Cell $d right (${b.right.value}) must fit inside 411dp screen", b.right.value <= 411f)
            composeTestRule.onNodeWithTag("day_cell_pill_$d", useUnmergedTree = true).assertIsDisplayed()
        }

        // Verify all 4 shift pill labels & legend bar render visibly
        composeTestRule.onNodeWithTag("calendar_shift_legend").assertIsDisplayed()
        composeTestRule.onNodeWithText("+۴", useUnmergedTree = true).assertIsDisplayed()

        // Clicking a busy date selects it without changing cell height and does NOT open any popup/bottom sheet
        composeTestRule.onNodeWithTag("day_cell_5").performClick()
        composeTestRule.waitForIdle()
        val selectedBusyBounds = composeTestRule.onNodeWithTag("day_cell_5").getUnclippedBoundsInRoot()
        assertEquals(
            "Selecting day must not change cell height",
            refH,
            (selectedBusyBounds.bottom - selectedBusyBounds.top).value,
            1.5f
        )
        composeTestRule.onNodeWithTag("day_details_bottom_sheet").assertDoesNotExist()
        composeTestRule.onNodeWithTag("calendar_today_button").assertDoesNotExist()
        composeTestRule.onNode(
            hasText("یادداشت شیفت", substring = true) and hasAnyAncestor(hasTestTag("selected_day_operations_card"))
        ).performScrollTo().assertIsDisplayed()

        // Selecting an empty date updates the bottom operations card inline without opening a popup
        composeTestRule.onNodeWithTag("day_cell_6").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("day_details_bottom_sheet").assertDoesNotExist()
        composeTestRule.onNode(
            hasText("هیچ عملیاتی برای این تاریخ ثبت نشده است") and hasAnyAncestor(hasTestTag("selected_day_operations_card"))
        ).performScrollTo().assertIsDisplayed()

        // Verify all 4 unboxed outline summary tile icons exist in Monthly Summary
        listOf("روزهای کاری", "روزهای استراحت", "اضافه کاری", "مرخصی").forEach { label ->
            composeTestRule.onNodeWithTag("summary_tile_icon_$label", useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h640dp-mdpi")
    fun `narrow 320dp screen with EXTRA_LARGE font fits all 7 square columns without overflow or distortion`() {
        val today = JalaliDate.today()
        val monthStart = JalaliDate(today.year, today.month, 1)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    themeMode = ThemeMode.DARK,
                    themeStyle = AppThemeStyle.OCEAN_BLUE,
                    appFont = AppFont.SHABNAM,
                    fontSizeOption = FontSizeOption.EXTRA_LARGE,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    CalendarScreen(
                        activePattern = buildPattern(monthStart),
                        mainShiftType = MainShiftType.IRREGULAR_THREE_SHIFT,
                        shiftGroup = ShiftGroup.A,
                        overtimeList = listOf(
                            OvertimeEntity(id = 1, date = JalaliDate(today.year, today.month, 4).toIsoString(), startTime = "14:00", endTime = "16:00", durationMinutes = 120, description = "تست", patternId = 1)
                        ),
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
            }
        }
        composeTestRule.waitForIdle()

        listOf(1, 2, 3, 4, 8, 12).forEach { d ->
            val bounds = composeTestRule.onNodeWithTag("day_cell_$d").getUnclippedBoundsInRoot()
            val w = (bounds.right - bounds.left).value
            val h = (bounds.bottom - bounds.top).value
            assertTrue("Narrow 320dp cell $d must fit horizontally (right=${bounds.right.value})", bounds.left.value >= 0f && bounds.right.value <= 320f)
            assertTrue("Narrow 320dp cell $d must keep 1:1 square ratio (w=$w, h=$h)", abs(w - h) <= 1.5f)
            composeTestRule.onNodeWithTag("day_cell_pill_$d", useUnmergedTree = true).assertIsDisplayed()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h1200dp-xhdpi")
    fun `tablet screen caps calendar grid cleanly with square cells across all 7 themes`() {
        val today = JalaliDate.today()
        val monthStart = JalaliDate(today.year, today.month, 1)
        var activeStyle by mutableStateOf(AppThemeStyle.CLASSIC)
        var activeDark by mutableStateOf(false)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = activeDark,
                    themeStyle = activeStyle,
                    appFont = AppFont.VAZIRMATN,
                    fontSizeOption = FontSizeOption.MEDIUM,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        CalendarScreen(
                            activePattern = buildPattern(monthStart),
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
                }
            }
        }

        AppThemeStyle.entries.forEach { style ->
            listOf(false, true).forEach { isDark ->
                composeTestRule.runOnIdle {
                    activeStyle = style
                    activeDark = isDark
                }
                composeTestRule.waitForIdle()

                val day1 = composeTestRule.onNodeWithTag("day_cell_1").getUnclippedBoundsInRoot()
                val w = (day1.right - day1.left).value
                val h = (day1.bottom - day1.top).value
                assertTrue("Tablet cell must be 1:1 square for $style/$isDark (w=$w, h=$h)", abs(w - h) <= 1.5f)
                assertTrue("Tablet cell width must stay capped nicely (<=85dp, got $w)", w <= 85f)
                composeTestRule.onNodeWithTag("day_cell_pill_1", useUnmergedTree = true).assertIsDisplayed()
                composeTestRule.onNodeWithTag("calendar_shift_legend").assertIsDisplayed()
            }
        }
    }
}
