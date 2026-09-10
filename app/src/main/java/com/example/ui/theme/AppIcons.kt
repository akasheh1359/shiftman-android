package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.PublishedWithChanges
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkHistory
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Modern, unified visual Icon System for "شیفت من" (My Shift).
 * Provides consistent, professional vectors for navigation, shifts, operations, and status indicators.
 */
object AppIcons {
    // Primary Navigation
    val DashboardNav: ImageVector = Icons.Outlined.Home
    val CalendarNav: ImageVector = Icons.Outlined.CalendarMonth
    val ShiftsNav: ImageVector = Icons.Outlined.Restore
    val CalculatorNav: ImageVector = Icons.Outlined.Calculate
    val ReportsNav: ImageVector = Icons.Outlined.Analytics
    val SettingsNav: ImageVector = Icons.Outlined.Settings

    // Shift Categories
    val ShiftDay: ImageVector = Icons.Default.WbSunny
    val ShiftEvening: ImageVector = Icons.Default.WbTwilight
    val ShiftNight: ImageVector = Icons.Default.Nightlight
    val ShiftRest: ImageVector = Icons.Default.LocalCafe

    // Calendar Actions & Operations
    val Overtime: ImageVector = Icons.Default.MoreTime
    val Leave: ImageVector = Icons.Default.FlightTakeoff
    val RestDay: ImageVector = Icons.Default.Bedtime
    val SwapShift: ImageVector = Icons.Default.SwapHoriz
    val DailyNote: ImageVector = Icons.Default.EditNote
    val Tasks: ImageVector = Icons.AutoMirrored.Filled.Assignment
    val OfficialHoliday: ImageVector = Icons.Default.Star
    val Holiday: ImageVector = Icons.Default.Star

    // Calendar Views
    val ViewCardex: ImageVector = Icons.Default.ViewAgenda
    val ViewGraphical: ImageVector = Icons.Default.ViewModule
    val ViewFourShifts: ImageVector = Icons.Default.Group

    // Tools & Utility
    val TodayQuick: ImageVector = Icons.Default.Today
    val JumpDate: ImageVector = Icons.Default.DateRange
    val HistoryAnalytics: ImageVector = Icons.Default.WorkHistory
    val TrendGrowth: ImageVector = Icons.AutoMirrored.Filled.TrendingUp
    val PieBreakdown: ImageVector = Icons.Default.PieChart
    val ExportData: ImageVector = Icons.Default.CloudDownload
    val ImportData: ImageVector = Icons.Default.CloudUpload
    val Notifications: ImageVector = Icons.Default.Notifications
    val NotificationBell: ImageVector = Icons.Default.NotificationsActive
    val ThemePalette: ImageVector = Icons.Default.Palette
    val FontSizeIcon: ImageVector = Icons.Default.FormatSize
    val AboutApp: ImageVector = Icons.Default.Info
    val SparkleModern: ImageVector = Icons.Default.AutoAwesome
}
