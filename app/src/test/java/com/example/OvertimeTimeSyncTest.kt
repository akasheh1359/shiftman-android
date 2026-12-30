package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import com.example.core.calendar.JalaliDate
import com.example.core.notification.ShiftNotificationScheduler
import com.example.data.local.entities.OvertimeEntity
import com.example.ui.components.OvertimeDialog
import com.example.ui.components.calculateDurationMinutesSafe
import com.example.ui.components.formatMinutesToTime
import com.example.ui.components.parseTimeToMinutes
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.MyShiftTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class OvertimeTimeSyncTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `time helper functions handle Persian digits and midnight crossing`() {
        assertEquals(15 * 60 + 30, parseTimeToMinutes("۱۵:۳۰"))
        assertEquals(0, parseTimeToMinutes("00:00"))
        assertNull(parseTimeToMinutes("25:00"))
        assertEquals("01:30", formatMinutesToTime(23 * 60 + 30 + 120))
        assertEquals("23:00", formatMinutesToTime(-60))
        assertEquals(240, calculateDurationMinutesSafe("22:00", "02:00"))
        assertEquals(180, calculateDurationMinutesSafe("۰۷:۰۰", "۱۰:۰۰"))
    }

    @Test
    fun `recurring task occurrence calculation handles daily weekly and monthly rollover`() {
        assertEquals("1405/01/02", ShiftNotificationScheduler.computeNextOccurrence("1405/01/01", "DAILY"))
        assertEquals("1405/01/08", ShiftNotificationScheduler.computeNextOccurrence("1405/01/01", "WEEKLY"))
        assertEquals("1406/01/29", ShiftNotificationScheduler.computeNextOccurrence("1405/12/29", "MONTHLY"))
        assertEquals("1405/07/30", ShiftNotificationScheduler.computeNextOccurrence("1405/06/31", "MONTHLY"))
        assertNull(ShiftNotificationScheduler.computeNextOccurrence("1405/01/01", "NONE"))
    }

    @Test
    fun `overtime quick presets update end time display immediately without losing start time`() {
        var saved: OvertimeEntity? = null
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC, appFont = AppFont.VAZIRMATN) {
                    OvertimeDialog(
                        date = JalaliDate(1405, 1, 15),
                        isDateEditable = false,
                        onSave = { saved = it },
                        onDismiss = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Tap 2-hour quick preset -> end time updates visually from 19:00 to 17:00
        composeTestRule.onNodeWithTag("overtime_preset_2h").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overtime_end_time_btn").assertTextContains("۱۷:۰۰", substring = true)
        composeTestRule.onNodeWithTag("overtime_duration_text", useUnmergedTree = true).assertTextContains("۲:۰۰", substring = true)

        // Now change start time to 22:00 using modern time picker -> 2-hour preset keeps duration and crosses midnight to 00:00
        composeTestRule.onNodeWithTag("overtime_start_time_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("time_picker_hour_22").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_time_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("overtime_end_time_btn").assertTextContains("۰۰:۰۰", substring = true)
        composeTestRule.onNodeWithTag("overtime_midnight_badge", useUnmergedTree = true).assertIsDisplayed()

        // Save and verify exact payload
        composeTestRule.onNodeWithTag("save_overtime_btn").performClick()
        composeTestRule.waitForIdle()

        assertNotNull(saved)
        assertEquals("22:00", saved?.startTime)
        assertEquals("00:00", saved?.endTime)
        assertEquals(120, saved?.durationMinutes)
    }
}
