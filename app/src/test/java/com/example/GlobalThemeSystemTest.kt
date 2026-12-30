package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.core.shift.GenericPresetType
import com.example.core.shift.ShiftCategory
import com.example.ui.components.AppPrimaryButton
import com.example.ui.components.ModernBottomNavigationBar
import com.example.ui.components.ShiftCyclePreviewStrip
import com.example.ui.theme.AppExtendedColors
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.FontWeightPreset
import com.example.ui.theme.MyShiftTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.createExtendedColors
import com.example.ui.theme.readableOnColor
import com.example.ui.theme.shiftCategoryTextColor
import com.example.ui.theme.shiftCellColors
import com.example.ui.theme.shiftPillColors
import com.example.widget.WidgetThemeHelper
import kotlin.math.max
import kotlin.math.min
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class GlobalThemeSystemTest {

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

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = fg.luminance().toDouble()
        val l2 = bg.luminance().toDouble()
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    @Test
    fun `all 7 light and dark palettes have distinct primary tertiary and surface separation`() {
        val styles = AppThemeStyle.entries
        assertEquals(7, styles.size)

        listOf(false, true).forEach { isDark ->
            val modeLabel = if (isDark) "DARK" else "LIGHT"
            val palettes = styles.map { createExtendedColors(darkTheme = isDark, themeStyle = it) }

            assertEquals(
                "All 7 $modeLabel themes must have distinct primaryAccent",
                7,
                palettes.map { it.primaryAccent }.toSet().size
            )
            assertEquals(
                "All 7 $modeLabel themes must have distinct tertiaryAccent",
                7,
                palettes.map { it.tertiaryAccent }.toSet().size
            )

            palettes.forEach { p ->
                assertNotEquals(
                    "screenBg and cardBg must differ for ${p.themeStyle} ($modeLabel)",
                    p.screenBg,
                    p.cardBg
                )
                assertNotEquals(
                    "navBarBg and navActiveBg must differ for ${p.themeStyle} ($modeLabel)",
                    p.navBarBg,
                    p.navActiveBg
                )
                assertNotEquals(
                    "cardBg and cardSubtleBg must differ for ${p.themeStyle} ($modeLabel)",
                    p.cardBg,
                    p.cardSubtleBg
                )
            }
        }
    }

    @Test
    fun `all 14 theme palettes meet readability contrast thresholds`() {
        val failures = mutableListOf<String>()

        AppThemeStyle.entries.forEach { style ->
            listOf(false, true).forEach { isDark ->
                val c = createExtendedColors(darkTheme = isDark, themeStyle = style)
                val tag = "${style.name}_${if (isDark) "DARK" else "LIGHT"}"

                fun check(name: String, fg: Color, bg: Color, minRatio: Double) {
                    val ratio = contrastRatio(fg, bg)
                    if (ratio < minRatio) {
                        failures.add("$tag $name: ${"%.2f".format(ratio)} < $minRatio")
                    }
                }

                check("textPrimary/cardBg", c.textPrimary, c.cardBg, 4.5)
                check("textPrimary/screenBg", c.textPrimary, c.screenBg, 4.5)
                check("textSecondary/cardBg", c.textSecondary, c.cardBg, 3.5)
                check("onHero/heroStart", c.onHero, c.heroStart, 4.5)
                check("onPrimaryAccent/primaryAccent", c.onPrimaryAccent, c.primaryAccent, 3.0)
                check("onSecondaryAccent/secondaryAccent", c.onSecondaryAccent, c.secondaryAccent, 3.0)
                check("onTertiaryAccent/tertiaryAccent", c.onTertiaryAccent, c.tertiaryAccent, 3.0)
                check("onSuccess/success", c.onSuccess, c.success, 3.0)
                check("onWarning/warning", c.onWarning, c.warning, 3.0)
                check("onDanger/danger", c.onDanger, c.danger, 3.0)
                check("onInfo/info", c.onInfo, c.info, 3.0)
                check("onSuccessBg/successBg", c.onSuccessBg, c.successBg, 4.5)
                check("onWarningBg/warningBg", c.onWarningBg, c.warningBg, 4.5)
                check("onDangerBg/dangerBg", c.onDangerBg, c.dangerBg, 4.5)
                check("onInfoBg/infoBg", c.onInfoBg, c.infoBg, 4.5)
                check("todayText/todayBg", c.todayText, c.todayBg, 4.5)
                val resolvedNavActiveBg = c.navActiveBg.compositeOver(c.navBarBg)
                val resolvedNavActiveText = c.navActiveText.compositeOver(resolvedNavActiveBg)
                check("navActiveText/navActiveBg", resolvedNavActiveText, resolvedNavActiveBg, 3.5)

                ShiftCategory.entries.forEach { cat ->
                    val (bg, fg) = c.shiftCellColors(cat)
                    val resolvedBg = bg.compositeOver(c.cardBg)
                    val resolvedFg = fg.compositeOver(resolvedBg)
                    check("shiftCell($cat)", resolvedFg, resolvedBg, 3.5)
                    assertTrue(
                        "$tag shiftCategoryTextColor($cat) should have alpha == 1",
                        c.shiftCategoryTextColor(cat).alpha == 1f
                    )

                    val (pillBg, pillFg) = c.shiftPillColors(cat)
                    check("shiftPill($cat)", pillFg, pillBg, 4.5)
                    assertNotEquals(
                        "$tag shiftPill($cat) background must differ from calendarCellBg",
                        c.calendarCellBg,
                        pillBg
                    )
                }

                assertNotEquals(
                    "$tag calendarCellBg must not be pure white",
                    Color.White,
                    c.calendarCellBg
                )
                assertNotEquals(
                    "$tag calendarCellBg must differ from screenBg",
                    c.screenBg,
                    c.calendarCellBg
                )
                assertNotEquals(
                    "$tag calendarSelectedBg must differ from calendarCellBg",
                    c.calendarCellBg,
                    c.calendarSelectedBg
                )
                check("textPrimary/calendarCellBg", c.textPrimary, c.calendarCellBg, 4.5)
                check("textPrimary/calendarSelectedBg", c.textPrimary, c.calendarSelectedBg, 4.5)
                assertEquals(
                    "$tag all 4 shift pill backgrounds must be distinct",
                    4,
                    ShiftCategory.entries.map { c.shiftPillColors(it).first }.toSet().size
                )
            }
        }

        assertTrue("Contrast failures:\n${failures.joinToString("\n")}", failures.isEmpty())
    }

    @Test
    fun `MyShiftTheme maps all Material 3 roles accurately to extended theme tokens`() {
        var activeStyle by mutableStateOf(AppThemeStyle.CLASSIC)
        var activeDark by mutableStateOf(false)
        var capturedPrimary = Color.Unspecified
        var capturedOnPrimary = Color.Unspecified
        var capturedSecondary = Color.Unspecified
        var capturedSecondaryContainer = Color.Unspecified
        var capturedTertiary = Color.Unspecified
        var capturedOnTertiary = Color.Unspecified
        var capturedTertiaryContainer = Color.Unspecified
        var capturedSurfaceContainerHigh = Color.Unspecified
        var capturedScrim = Color.Unspecified
        var capturedError = Color.Unspecified
        var capturedExt: AppExtendedColors? = null

        composeTestRule.setContent {
            MyShiftTheme(darkTheme = activeDark, themeStyle = activeStyle) {
                capturedPrimary = MaterialTheme.colorScheme.primary
                capturedOnPrimary = MaterialTheme.colorScheme.onPrimary
                capturedSecondary = MaterialTheme.colorScheme.secondary
                capturedSecondaryContainer = MaterialTheme.colorScheme.secondaryContainer
                capturedTertiary = MaterialTheme.colorScheme.tertiary
                capturedOnTertiary = MaterialTheme.colorScheme.onTertiary
                capturedTertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
                capturedSurfaceContainerHigh = MaterialTheme.colorScheme.surfaceContainerHigh
                capturedScrim = MaterialTheme.colorScheme.scrim
                capturedError = MaterialTheme.colorScheme.error
                capturedExt = AppTheme.colors
            }
        }

        AppThemeStyle.entries.forEach { style ->
            listOf(false, true).forEach { isDark ->
                composeTestRule.runOnIdle {
                    activeStyle = style
                    activeDark = isDark
                }
                composeTestRule.waitForIdle()

                val expected = createExtendedColors(darkTheme = isDark, themeStyle = style)
                val tag = "${style.name}_${if (isDark) "DARK" else "LIGHT"}"
                assertEquals("$tag primary", expected.primaryAccent, capturedPrimary)
                assertEquals("$tag onPrimary", expected.onPrimaryAccent, capturedOnPrimary)
                assertEquals("$tag secondary", expected.secondaryAccent, capturedSecondary)
                assertEquals("$tag secondaryContainer", expected.secondarySoftBg, capturedSecondaryContainer)
                assertEquals("$tag tertiary", expected.tertiaryAccent, capturedTertiary)
                assertEquals("$tag onTertiary", expected.onTertiaryAccent, capturedOnTertiary)
                assertEquals("$tag tertiaryContainer", expected.tertiaryBg, capturedTertiaryContainer)
                assertEquals(
                    "$tag surfaceContainerHigh",
                    if (isDark) expected.cardElevatedBg else expected.cardSubtleBg,
                    capturedSurfaceContainerHigh
                )
                assertEquals("$tag scrim", expected.scrim, capturedScrim)
                assertEquals("$tag error", expected.danger, capturedError)
                assertEquals("$tag extended", expected, capturedExt)
            }
        }
    }

    @Test
    fun `runtime theme switch updates tokens and preserves font settings across persistence`() {
        val prefs = ThemePreferences(context)
        prefs.setAppFont(AppFont.SHABNAM)
        prefs.setFontSizeOption(FontSizeOption.LARGE)
        prefs.setFontWeightPreset(FontWeightPreset.STANDARD)

        var activeStyle by mutableStateOf(AppThemeStyle.CLASSIC)
        var activeDark by mutableStateOf(false)
        var observedPrimary = Color.Unspecified
        var observedTertiary = Color.Unspecified

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    darkTheme = activeDark,
                    themeStyle = activeStyle,
                    appFont = prefs.appFont.value,
                    fontSizeOption = prefs.fontSizeOption.value,
                    fontWeightPreset = prefs.fontWeightPreset.value
                ) {
                    observedPrimary = AppTheme.colors.primaryAccent
                    observedTertiary = AppTheme.colors.tertiaryAccent
                    Column {
                        Text("پیش‌نمایش تم")
                        AppPrimaryButton(
                            text = "تأیید",
                            onClick = {},
                            icon = Icons.Default.Home
                        )
                        ShiftCyclePreviewStrip(GenericPresetType.ROTATION_2_2_1_2_1)
                        ModernBottomNavigationBar(
                            currentRoute = "dashboard",
                            onNavigate = {}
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
                    prefs.setThemeStyle(style)
                    prefs.setThemeMode(if (isDark) ThemeMode.DARK else ThemeMode.LIGHT)
                }
                composeTestRule.waitForIdle()

                val expected = createExtendedColors(darkTheme = isDark, themeStyle = style)
                assertEquals(expected.primaryAccent, observedPrimary)
                assertEquals(expected.tertiaryAccent, observedTertiary)
                assertEquals(expected.primaryAccent, WidgetThemeHelper.getWidgetColors(context).primaryAccent)
            }
        }

        // Verify fresh ThemePreferences instance retains both final theme & untouched typography prefs
        ThemePreferences::class.java.getDeclaredField("INSTANCE").apply {
            isAccessible = true
            set(null, null)
        }
        val reloaded = ThemePreferences(context)
        assertEquals(AppThemeStyle.GRAPHITE, reloaded.themeStyle.value)
        assertEquals(ThemeMode.DARK, reloaded.themeMode.value)
        assertEquals(AppFont.SHABNAM, reloaded.appFont.value)
        assertEquals(FontSizeOption.LARGE, reloaded.fontSizeOption.value)
        assertEquals(FontWeightPreset.STANDARD, reloaded.fontWeightPreset.value)
    }

    @Test
    fun `readableOnColor selects crisp dark ink for light accents and white ink for dark accents`() {
        val graphiteDark = createExtendedColors(darkTheme = true, themeStyle = AppThemeStyle.GRAPHITE)
        val warmSandDark = createExtendedColors(darkTheme = true, themeStyle = AppThemeStyle.WARM_SAND)
        val classicLight = createExtendedColors(darkTheme = false, themeStyle = AppThemeStyle.CLASSIC)

        assertTrue(
            "Graphite Dark accent should use dark readable foreground",
            readableOnColor(graphiteDark.primaryAccent).luminance() < 0.2f
        )
        assertTrue(
            "Warm Sand Dark accent should use dark readable foreground",
            readableOnColor(warmSandDark.primaryAccent).luminance() < 0.2f
        )
        assertTrue(
            "Classic Light accent should use white foreground",
            readableOnColor(classicLight.primaryAccent).luminance() > 0.9f
        )
    }
}
