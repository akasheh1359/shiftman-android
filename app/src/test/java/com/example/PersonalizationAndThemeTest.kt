package com.example

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.core.haptic.HapticIntensity
import com.example.core.haptic.HapticPreferences
import com.example.core.shift.ShiftCategory
import com.example.ui.screens.PersonalizationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.FontWeightPreset
import com.example.ui.theme.MyShiftTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.createAppTypography
import com.example.ui.theme.createExtendedColors
import com.example.ui.theme.getShiftCellColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class PersonalizationAndThemeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("app_theme_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("app_haptic_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        // Reset singleton caches so each Robolectric test gets a fresh instance bound to its Context
        ThemePreferences::class.java.getDeclaredField("INSTANCE").apply {
            isAccessible = true
            set(null, null)
        }
        HapticPreferences::class.java.getDeclaredField("INSTANCE").apply {
            isAccessible = true
            set(null, null)
        }
    }

    @Test
    fun `build version matches 1_0_6 and versionCode 107`() {
        assertEquals(107, BuildConfig.VERSION_CODE)
        assertEquals("1.0.6", BuildConfig.VERSION_NAME)
        assertEquals("com.shahab.shiftneghar.app", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun `all 7 theme styles produce distinct light and dark palettes`() {
        val styles = AppThemeStyle.entries
        assertEquals(7, styles.size)

        val lightPrimaries = styles.map { createExtendedColors(darkTheme = false, themeStyle = it).primaryAccent }.toSet()
        val darkPrimaries = styles.map { createExtendedColors(darkTheme = true, themeStyle = it).primaryAccent }.toSet()
        assertEquals("Each light theme should have a distinct primaryAccent", 7, lightPrimaries.size)
        assertEquals("Each dark theme should have a distinct primaryAccent", 7, darkPrimaries.size)

        styles.forEach { style ->
            val light = createExtendedColors(darkTheme = false, themeStyle = style)
            val dark = createExtendedColors(darkTheme = true, themeStyle = style)

            assertTrue("Light screenBg should be bright for $style", light.screenBg.luminance() > 0.7f)
            assertTrue("Dark screenBg should be dark for $style", dark.screenBg.luminance() < 0.15f)
            assertTrue("Light textPrimary should be dark for $style", light.textPrimary.luminance() < 0.2f)
            assertTrue("Dark textPrimary should be bright for $style", dark.textPrimary.luminance() > 0.6f)
            assertNotEquals("Light and dark cardBg should differ for $style", light.cardBg, dark.cardBg)
        }
    }

    @Test
    fun `shift cell colors adapt cleanly to light and dark modes`() {
        ShiftCategory.entries.forEach { category ->
            val (lightBg, lightText) = getShiftCellColors(category, isDark = false)
            val (darkBg, darkText) = getShiftCellColors(category, isDark = true)
            assertNotEquals("Bg should differ between light/dark for $category", lightBg, darkBg)
            assertNotEquals("Text should differ between light/dark for $category", lightText, darkText)
            assertTrue("Light text should contrast on light bg for $category", lightBg.luminance() > lightText.luminance())
            assertTrue("Dark text should contrast on dark bg for $category", darkText.luminance() > darkBg.luminance())
        }
    }

    @Test
    fun `all 9 Persian fonts and legacy migrations are configured properly`() {
        assertEquals(9, AppFont.entries.size)
        AppFont.entries.forEach { font ->
            assertNotNull(font.family)
            assertTrue(font.title.isNotBlank())
            assertEquals(font, AppFont.fromPrefName(font.name))
        }

        // Legacy font migrations
        assertEquals(AppFont.VAZIRMATN, AppFont.fromPrefName("IRANSANSX"))
        assertEquals(AppFont.VAZIRMATN, AppFont.fromPrefName("NOTO_SANS"))
        assertEquals(AppFont.ESTEDAD, AppFont.fromPrefName("READEX_PRO"))
        assertEquals(AppFont.SHABNAM, AppFont.fromPrefName("RUBIK"))
        assertEquals(AppFont.VAZIRMATN, AppFont.fromPrefName("UNKNOWN_LEGACY"))

        // Legacy theme migrations
        assertEquals(AppThemeStyle.OCEAN_BLUE, AppThemeStyle.fromPrefName("GLASSY"))
        assertEquals(AppThemeStyle.WARM_SAND, AppThemeStyle.fromPrefName("LUXURY"))
        assertEquals(AppThemeStyle.GRAPHITE, AppThemeStyle.fromPrefName("HEAVY"))
        assertEquals(AppThemeStyle.CLASSIC, AppThemeStyle.fromPrefName("UNKNOWN_STYLE"))
    }

    @Test
    fun `font size options and weight presets behave as specified`() {
        assertEquals(listOf(0.90f, 1.00f, 1.10f, 1.20f), FontSizeOption.entries.map { it.scale })

        val standard = createAppTypography(AppFont.VAZIRMATN.family, 1.0f, FontWeightPreset.STANDARD)
        val readable = createAppTypography(AppFont.VAZIRMATN.family, 1.0f, FontWeightPreset.READABLE)

        assertTrue(
            "READABLE preset should have heavier bodyMedium weight than STANDARD",
            (readable.bodyMedium.fontWeight?.weight ?: 0) > (standard.bodyMedium.fontWeight?.weight ?: 0)
        )
        assertTrue(
            "READABLE preset should have heavier labelLarge weight than STANDARD",
            (readable.labelLarge.fontWeight?.weight ?: 0) > (standard.labelLarge.fontWeight?.weight ?: 0)
        )
    }

    @Test
    fun `theme and haptic preferences persist across fresh instances and reset cleanly`() {
        val prefs1 = ThemePreferences(context)
        prefs1.setThemeMode(ThemeMode.DARK)
        prefs1.setThemeStyle(AppThemeStyle.ROYAL_PURPLE)
        prefs1.setAppFont(AppFont.ESTEDAD)
        prefs1.setFontSizeOption(FontSizeOption.EXTRA_LARGE)
        prefs1.setFontWeightPreset(FontWeightPreset.STANDARD)

        // Fresh instance simulates app restart reading from SharedPreferences
        val prefs2 = ThemePreferences(context)
        assertEquals(ThemeMode.DARK, prefs2.themeMode.value)
        assertEquals(AppThemeStyle.ROYAL_PURPLE, prefs2.themeStyle.value)
        assertEquals(AppFont.ESTEDAD, prefs2.appFont.value)
        assertEquals(FontSizeOption.EXTRA_LARGE, prefs2.fontSizeOption.value)
        assertEquals(FontWeightPreset.STANDARD, prefs2.fontWeightPreset.value)

        prefs2.resetPersonalizationToDefaults()
        val prefs3 = ThemePreferences(context)
        assertEquals(ThemeMode.LIGHT, prefs3.themeMode.value)
        assertEquals(AppThemeStyle.CLASSIC, prefs3.themeStyle.value)
        assertEquals(AppFont.VAZIRMATN, prefs3.appFont.value)
        assertEquals(FontSizeOption.MEDIUM, prefs3.fontSizeOption.value)
        assertEquals(FontWeightPreset.READABLE, prefs3.fontWeightPreset.value)

        val hapticPrefs = HapticPreferences.getInstance(context)
        hapticPrefs.setHapticEnabled(false)
        hapticPrefs.setHapticIntensity(HapticIntensity.STRONG)
        assertEquals(false, hapticPrefs.isHapticEnabled.value)
        assertEquals(HapticIntensity.STRONG, hapticPrefs.hapticIntensity.value)
        assertEquals(
            false,
            context.getSharedPreferences("app_haptic_prefs", Context.MODE_PRIVATE)
                .getBoolean("key_haptic_enabled", true)
        )
        assertEquals(
            HapticIntensity.STRONG.name,
            context.getSharedPreferences("app_haptic_prefs", Context.MODE_PRIVATE)
                .getString("key_haptic_intensity", null)
        )
    }

    @Test
    fun `settings screen merges the 3 old items into single personalization row`() {
        var navigatedToPersonalization = false

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    themeMode = ThemeMode.LIGHT,
                    themeStyle = AppThemeStyle.OCEAN_BLUE,
                    appFont = AppFont.VAZIRMATN,
                    fontSizeOption = FontSizeOption.MEDIUM,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    SettingsScreen(
                        activePattern = null,
                        onNavigateToPersonalization = { navigatedToPersonalization = true }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_personalization_item").assertIsDisplayed()
        composeTestRule.onNodeWithText("شخصی‌سازی").assertIsDisplayed()

        // Ensure the 3 legacy menu items are no longer present in Settings
        assertEquals(0, composeTestRule.onAllNodesWithText("تنظیمات ظاهری").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("انتخاب فونت برنامه").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("بازخورد لمسی").fetchSemanticsNodes().size)

        composeTestRule.onNodeWithTag("settings_personalization_item").performClick()
        composeTestRule.waitForIdle()
        assertTrue(navigatedToPersonalization)
    }

    @Test
    fun `personalization screen renders all controls and triggers callbacks in dark extra large mode`() {
        var selectedMode: ThemeMode? = null
        var selectedStyle: AppThemeStyle? = null
        var selectedFont: AppFont? = null
        var selectedSize: FontSizeOption? = null
        var selectedWeight: FontWeightPreset? = null
        var resetClicked = false

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyShiftTheme(
                    themeMode = ThemeMode.DARK,
                    themeStyle = AppThemeStyle.MIDNIGHT_SLATE,
                    appFont = AppFont.SHABNAM,
                    fontSizeOption = FontSizeOption.EXTRA_LARGE,
                    fontWeightPreset = FontWeightPreset.READABLE
                ) {
                    PersonalizationScreen(
                        themeMode = ThemeMode.DARK,
                        themeStyle = AppThemeStyle.MIDNIGHT_SLATE,
                        appFont = AppFont.SHABNAM,
                        fontSizeOption = FontSizeOption.EXTRA_LARGE,
                        fontWeightPreset = FontWeightPreset.READABLE,
                        onSelectThemeMode = { selectedMode = it },
                        onSelectThemeStyle = { selectedStyle = it },
                        onSelectAppFont = { selectedFont = it },
                        onSelectFontSize = { selectedSize = it },
                        onSelectFontWeightPreset = { selectedWeight = it },
                        onResetDefaults = { resetClicked = true },
                        onBack = {},
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("personalization_live_preview_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_mode_LIGHT").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(ThemeMode.LIGHT, selectedMode)

        composeTestRule.onNodeWithTag("theme_card_ROYAL_PURPLE").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppThemeStyle.ROYAL_PURPLE, selectedStyle)

        composeTestRule.onNodeWithTag("font_size_LARGE").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(FontSizeOption.LARGE, selectedSize)

        composeTestRule.onNodeWithTag("font_weight_STANDARD").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(FontWeightPreset.STANDARD, selectedWeight)

        composeTestRule.onNodeWithTag("font_card_ESTEDAD").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppFont.ESTEDAD, selectedFont)

        composeTestRule.onNodeWithTag("personalization_reset_header_btn").performClick()
        composeTestRule.waitForIdle()
        assertTrue(resetClicked)
    }
}
