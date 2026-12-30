package com.example

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.core.licensing.StoreType
import com.example.core.update.AppUpdateManager
import com.example.core.update.AppUpdateManager.UpdateCheckStatus
import com.example.ui.components.AppUpdateDialog
import com.example.ui.theme.AppFont
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.FontWeightPreset
import com.example.ui.theme.MyShiftTheme
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class AppUpdateManagerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var cm: ConnectivityManager

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        AppUpdateManager.resetStateForTesting(app)
        AppUpdateManager.installedVersionCodeProvider = { 106 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.5" }
        AppUpdateManager.buildFlavorProvider = { "bazaar" }
        AppUpdateManager.bazaarUpdateCheckUrlProvider = { "https://example.org/shiftneghar/bazaar.json" }
        AppUpdateManager.clockMsProvider = { 1_000_000_000L }
        setNetworkOnline(true)
    }

    @After
    fun tearDown() {
        AppUpdateManager.resetStateForTesting(app)
    }

    private fun setNetworkOnline(online: Boolean) {
        val shadowCm = shadowOf(cm)
        val network: Network? = cm.activeNetwork
        if (online) {
            val caps = ShadowNetworkCapabilities.newInstance()
            shadowOf(caps).addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            shadowCm.setNetworkCapabilities(network, caps)
        } else {
            val caps = ShadowNetworkCapabilities.newInstance()
            shadowCm.setNetworkCapabilities(network, caps)
        }
    }

    private fun installPackage(pkgName: String) {
        val info = PackageInfo().apply { packageName = pkgName }
        shadowOf(app.packageManager).installPackage(info)
    }

    @Test
    fun scenario01_onlineAndUpToDate_doesNotShowPrompt() = runTest {
        AppUpdateManager.remotePayloadFetcher = {
            """{"store":"bazaar","versionCode":106,"versionName":"1.0.5","releaseNotes":"بدون تغییر"}"""
        }

        val info = AppUpdateManager.checkForUpdate(app, force = false, isColdStart = true)
        assertNotNull(info)
        assertFalse(info!!.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UP_TO_DATE, info.status)
        assertFalse(AppUpdateManager.shouldShowAutoPrompt(app, info))
    }

    @Test
    fun scenario02_onlineAndNewVersion_returnsUpdateInfoAndShowsPrompt() = runTest {
        AppUpdateManager.remotePayloadFetcher = {
            """
            {
              "store": "bazaar",
              "versionCode": 107,
              "versionName": "1.0.6",
              "releaseNotes": "بهبود سرعت تقویم و رفع چند خطای جزئی"
            }
            """.trimIndent()
        }

        val info = AppUpdateManager.checkForUpdate(app, force = false, isColdStart = true)
        assertNotNull(info)
        assertTrue(info!!.isUpdateAvailable)
        assertEquals(107, info.latestVersionCode)
        assertEquals("1.0.6", info.latestVersionName)
        assertEquals("بهبود سرعت تقویم و رفع چند خطای جزئی", info.releaseNotes)
        assertEquals(UpdateCheckStatus.UPDATE_AVAILABLE, info.status)
        assertTrue(AppUpdateManager.shouldShowAutoPrompt(app, info))
    }

    @Test
    fun scenario02b_unconfiguredRemoteSource_reportsHonestlyWithoutFakingUpdate() = runTest {
        AppUpdateManager.updateCheckUrlProvider = { "" }
        AppUpdateManager.bazaarUpdateCheckUrlProvider = { "" }
        AppUpdateManager.myketUpdateCheckUrlProvider = { "" }
        AppUpdateManager.remotePayloadFetcher = null

        val info = AppUpdateManager.checkForUpdate(app, force = true)
        assertNotNull(info)
        assertFalse(info!!.isUpdateAvailable)
        assertFalse(info.isEndpointConfigured)
        assertEquals(UpdateCheckStatus.NO_SOURCE_CONFIGURED, info.status)
        assertFalse(AppUpdateManager.shouldShowAutoPrompt(app, info))
    }

    @Test
    fun scenario03_offline_failsGracefullyAndSilently() = runTest {
        setNetworkOnline(false)
        AppUpdateManager.remotePayloadFetcher = {
            throw AssertionError("Network fetcher must not be called while offline")
        }

        val autoResult = AppUpdateManager.checkForUpdate(app, force = false, isColdStart = true)
        assertNull(autoResult)

        val manualResult = AppUpdateManager.checkForUpdate(app, force = true)
        assertNotNull(manualResult)
        assertFalse(manualResult!!.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.OFFLINE, manualResult.status)
    }

    @Test
    fun scenario04_networkReconnectListener_firesOnlyOnOfflineToOnlineTransition() {
        val reconnectCount = AtomicInteger(0)

        // Start online: registering callback and receiving onAvailable should NOT fire
        setNetworkOnline(true)
        val unregisterOnline = AppUpdateManager.registerNetworkReconnectListener(app) {
            reconnectCount.incrementAndGet()
        }
        val callbacksOnline = shadowOf(cm).networkCallbacks
        assertTrue(callbacksOnline.isNotEmpty())
        val activeNetwork = cm.activeNetwork!!
        callbacksOnline.forEach { it.onAvailable(activeNetwork) }
        assertEquals(0, reconnectCount.get())

        // Simulate losing internet -> regaining internet -> triggers exactly once
        setNetworkOnline(false)
        callbacksOnline.forEach { it.onLost(activeNetwork) }
        setNetworkOnline(true)
        callbacksOnline.forEach { it.onAvailable(activeNetwork) }
        assertEquals(1, reconnectCount.get())

        // Repeated onAvailable while already online must NOT double-fire
        callbacksOnline.forEach { it.onAvailable(activeNetwork) }
        assertEquals(1, reconnectCount.get())

        unregisterOnline()
    }

    @Test
    fun scenario05_laterButtonSuppressesSameSessionAndAllowsNextSession() = runTest {
        AppUpdateManager.remotePayloadFetcher = {
            """{"store":"bazaar","versionCode":108,"versionName":"1.0.7","releaseNotes":"ویژگی‌های جدید"}"""
        }

        val info = AppUpdateManager.checkForUpdate(app, force = true)!!
        assertTrue(AppUpdateManager.shouldShowAutoPrompt(app, info))

        AppUpdateManager.recordPromptShown(app, 108)
        assertEquals(108, AppUpdateManager.getLastNotifiedVersionCode(app))

        AppUpdateManager.recordLaterClicked(app, 108)
        assertEquals(108, AppUpdateManager.getDismissedVersionCode(app))
        // Suppressed during same session
        assertFalse(AppUpdateManager.shouldShowAutoPrompt(app, info))

        // Fresh app launch resets only in-memory session flag while preserving prefs
        AppUpdateManager.resetStateForTesting(context = null)
        AppUpdateManager.installedVersionCodeProvider = { 106 }
        assertEquals(108, AppUpdateManager.getDismissedVersionCode(app))
        assertTrue(AppUpdateManager.shouldShowAutoPrompt(app, info))
    }

    @Test
    fun scenario06_storeDetectionAndUrls_bazaarAndMyket() {
        val shadowPm = shadowOf(app.packageManager)

        // 1. Installer package wins over flavor
        AppUpdateManager.buildFlavorProvider = { "bazaar" }
        shadowPm.setInstallSourceInfo(
            app.packageName,
            StoreType.MYKET.packageName,
            StoreType.MYKET.packageName
        )
        assertEquals(StoreType.MYKET, AppUpdateManager.detectStoreSource(app))
        assertEquals(
            "https://myket.ir/app/${app.packageName}",
            AppUpdateManager.getStoreUrl(app)
        )

        // 2. Fallback to build flavor when installer is absent
        shadowPm.setInstallSourceInfo(app.packageName, null, null, null, null, null, 0)
        AppUpdateManager.buildFlavorProvider = { "bazaar" }
        assertEquals(StoreType.CAFE_BAZAAR, AppUpdateManager.detectStoreSource(app))
        assertEquals(
            "https://cafebazaar.ir/app/${app.packageName}",
            AppUpdateManager.getStoreUrl(app)
        )

        AppUpdateManager.buildFlavorProvider = { "myket" }
        assertEquals(StoreType.MYKET, AppUpdateManager.detectStoreSource(app))

        // 3. Fallback to installed store app when both installer and flavor are unknown
        AppUpdateManager.buildFlavorProvider = { "" }
        installPackage(StoreType.MYKET.packageName)
        assertEquals(StoreType.MYKET, AppUpdateManager.detectStoreSource(app))
    }

    @Test
    fun scenario07_openStoreUpdatePage_launchesMatchingDirectIntentOrWebFallback() {
        // Bazaar installed -> direct bazaar:// intent
        installPackage(StoreType.CAFE_BAZAAR.packageName)
        val bazaarOpened = AppUpdateManager.openStoreUpdatePage(app, StoreType.CAFE_BAZAAR)
        assertTrue(bazaarOpened)
        val bazaarIntent = shadowOf(app).nextStartedActivity
        assertNotNull(bazaarIntent)
        assertEquals(Intent.ACTION_VIEW, bazaarIntent.action)
        assertEquals(Uri.parse("bazaar://details?id=${app.packageName}"), bazaarIntent.data)
        assertEquals(StoreType.CAFE_BAZAAR.packageName, bazaarIntent.`package`)

        // Myket installed -> direct myket:// intent
        installPackage(StoreType.MYKET.packageName)
        val myketOpened = AppUpdateManager.openStoreUpdatePage(app, StoreType.MYKET)
        assertTrue(myketOpened)
        val myketIntent = shadowOf(app).nextStartedActivity
        assertNotNull(myketIntent)
        assertEquals(Uri.parse("myket://details?id=${app.packageName}"), myketIntent.data)
        assertEquals(StoreType.MYKET.packageName, myketIntent.`package`)
    }

    @Test
    fun scenario08_manualCheckBypassesCooldownWhileAutoRespectsIt() = runTest {
        var fetchCalls = 0
        var nowMs = 1_000_000_000L
        AppUpdateManager.clockMsProvider = { nowMs }
        AppUpdateManager.remotePayloadFetcher = {
            fetchCalls++
            """{"store":"bazaar","versionCode":106,"versionName":"1.0.5"}"""
        }

        // First auto check runs
        val first = AppUpdateManager.checkForUpdate(app, force = false, isColdStart = true)
        assertNotNull(first)
        assertEquals(1, fetchCalls)

        // Second auto resume check 10 minutes later is skipped due to cooldown
        nowMs += 10L * 60L * 1000L
        val skipped = AppUpdateManager.checkForUpdate(app, force = false, isColdStart = false)
        assertNull(skipped)
        assertEquals(1, fetchCalls)

        // Manual check bypasses cooldown immediately
        val manual = AppUpdateManager.checkForUpdate(app, force = true)
        assertNotNull(manual)
        assertEquals(2, fetchCalls)

        // After full cooldown passes, auto check runs again
        nowMs += AppUpdateManager.AUTO_CHECK_COOLDOWN_MS + 1000L
        val afterCooldown = AppUpdateManager.checkForUpdate(app, force = false, isColdStart = false)
        assertNotNull(afterCooldown)
        assertEquals(3, fetchCalls)
    }

    @Test
    fun scenario09_appUpdateDialog_rendersAcrossAll7LightAndDarkThemes() {
        val sampleUpdate = AppUpdateManager.UpdateInfo(
            isUpdateAvailable = true,
            latestVersionName = "1.0.6",
            latestVersionCode = 107,
            releaseNotes = "بهبود عملکرد تقویم و اضافه شدن بررسی خودکار بروزرسانی",
            storeUrl = "https://cafebazaar.ir/app/${app.packageName}",
            storeType = StoreType.CAFE_BAZAAR,
            status = UpdateCheckStatus.UPDATE_AVAILABLE,
            isEndpointConfigured = true
        )

        var activeThemeStyle by mutableStateOf(AppThemeStyle.entries.first())
        var activeThemeMode by mutableStateOf(ThemeMode.LIGHT)
        var updateClicked = 0
        var laterClicked = 0

        composeRule.setContent {
            MyShiftTheme(
                themeMode = activeThemeMode,
                themeStyle = activeThemeStyle,
                appFont = AppFont.VAZIRMATN,
                fontSizeOption = FontSizeOption.EXTRA_LARGE,
                fontWeightPreset = FontWeightPreset.entries.first()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AppUpdateDialog(
                        updateInfo = sampleUpdate,
                        installedVersionName = "1.0.5",
                        onUpdateClick = { updateClicked++ },
                        onLaterClick = { laterClicked++ }
                    )
                }
            }
        }

        for (style in AppThemeStyle.entries) {
            for (mode in listOf(ThemeMode.LIGHT, ThemeMode.DARK)) {
                composeRule.runOnIdle {
                    activeThemeStyle = style
                    activeThemeMode = mode
                }
                composeRule.waitForIdle()
                composeRule.onNodeWithTag("app_update_dialog").assertIsDisplayed()
                composeRule.onNodeWithText("نسخه جدید شیفت نگار منتشر شد").assertIsDisplayed()
                composeRule.onNodeWithTag("update_installed_version").assertIsDisplayed()
                composeRule.onNodeWithTag("update_latest_version").assertIsDisplayed()
                composeRule.onNodeWithTag("update_release_notes_box").assertIsDisplayed()
                composeRule.onNodeWithTag("update_now_button")
                    .assertIsDisplayed()
                    .assertHeightIsAtLeast(48.dp)
                composeRule.onNodeWithTag("update_later_button")
                    .assertIsDisplayed()
                    .assertHeightIsAtLeast(48.dp)
            }
        }

        composeRule.onNodeWithTag("update_later_button").performClick()
        assertEquals(1, laterClicked)
        composeRule.onNodeWithTag("update_now_button").performClick()
        assertEquals(1, updateClicked)
    }

    @Test
    fun scenario10_afterUpdatingToLatestVersion_promptNeverShowsAgain() = runTest {
        AppUpdateManager.installedVersionCodeProvider = { 107 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.6" }
        AppUpdateManager.remotePayloadFetcher = {
            """{"store":"bazaar","versionCode":107,"versionName":"1.0.6","releaseNotes":"منتشر شده"}"""
        }

        val info = AppUpdateManager.checkForUpdate(app, force = false, isColdStart = true)
        assertNotNull(info)
        assertFalse(info!!.isUpdateAvailable)
        assertFalse(AppUpdateManager.shouldShowAutoPrompt(app, info))

        // Even if a stale UpdateInfo for version 107 is passed, it is blocked
        val staleInfo = info.copy(isUpdateAvailable = true, latestVersionCode = 107)
        assertFalse(AppUpdateManager.shouldShowAutoPrompt(app, staleInfo))
    }

    @Test
    fun scenario11_independentStoreEndpoints_bazaarAndMyketNeverCross() {
        // Default Cafe Bazaar endpoint is intentionally blank (no undocumented internal API)
        AppUpdateManager.bazaarUpdateCheckUrlProvider = { AppUpdateManager.DEFAULT_BAZAAR_UPDATE_CHECK_URL }
        assertNull(AppUpdateManager.resolveEndpoint(StoreType.CAFE_BAZAAR))

        val myketResolved = AppUpdateManager.resolveEndpoint(StoreType.MYKET)
        assertNotNull(myketResolved)
        assertEquals(AppUpdateManager.DEFAULT_MYKET_UPDATE_CHECK_URL, myketResolved!!.url)
        assertEquals(AppUpdateManager.SourceKind.MYKET_APP_PAGE, myketResolved.sourceKind)

        // Independent custom HTTPS JSON overrides remain isolated
        AppUpdateManager.bazaarUpdateCheckUrlProvider = { "https://example.org/shiftneghar/bazaar.json" }
        AppUpdateManager.myketUpdateCheckUrlProvider = { "https://example.org/shiftneghar/myket.json" }
        val customBazaar = AppUpdateManager.resolveEndpoint(StoreType.CAFE_BAZAAR)!!
        val customMyket = AppUpdateManager.resolveEndpoint(StoreType.MYKET)!!
        assertEquals("https://example.org/shiftneghar/bazaar.json", customBazaar.url)
        assertEquals(AppUpdateManager.SourceKind.CUSTOM_JSON, customBazaar.sourceKind)
        assertEquals("https://example.org/shiftneghar/myket.json", customMyket.url)
        assertEquals(AppUpdateManager.SourceKind.CUSTOM_JSON, customMyket.sourceKind)

        // Unknown / unsupported store never falls back to another store
        assertNull(AppUpdateManager.resolveEndpoint(null))
        assertNull(AppUpdateManager.resolveEndpoint(StoreType.LOCAL_KEY))
    }

    @Test
    fun scenario12_httpsSecurityAndPayloadValidation() = runTest {
        // Strict HTTPS & public host validation
        assertFalse(AppUpdateManager.isValidHttpsRemoteUrl(""))
        assertFalse(AppUpdateManager.isValidHttpsRemoteUrl("http://example.org/bazaar.json"))
        assertFalse(AppUpdateManager.isValidHttpsRemoteUrl("javascript:alert(1)"))
        assertFalse(AppUpdateManager.isValidHttpsRemoteUrl("file:///etc/passwd"))
        assertFalse(AppUpdateManager.isValidHttpsRemoteUrl("https://user:pass@example.org/v.json"))
        assertFalse(AppUpdateManager.isValidHttpsRemoteUrl("https://localhost/v.json"))
        assertFalse(AppUpdateManager.isValidHttpsRemoteUrl("https://127.0.0.1/v.json"))
        assertFalse(AppUpdateManager.isValidHttpsRemoteUrl("https://169.254.169.254/latest/meta-data"))
        assertFalse(AppUpdateManager.isValidHttpsRemoteUrl("https://10.0.0.5/v.json"))
        assertFalse(AppUpdateManager.isValidHttpsRemoteUrl("https://192.168.1.10/v.json"))
        assertTrue(AppUpdateManager.isValidHttpsRemoteUrl("https://example.org/shiftneghar/bazaar.json"))
        assertTrue(AppUpdateManager.isValidHttpsRemoteUrl(AppUpdateManager.DEFAULT_MYKET_UPDATE_CHECK_URL))

        // Reject untrusted or cross-store storeUrl inside JSON and fall back to verified official URL
        val tamperedJson = """
            {
              "packageName": "com.shahab.shiftneghar.app",
              "store": "bazaar",
              "versionCode": 107,
              "versionName": "1.0.6",
              "releaseNotes": "آپدیت آزمایشی",
              "storeUrl": "https://evil.example.org/fake.apk"
            }
        """.trimIndent()
        val parsed = AppUpdateManager.parseUpdateJson(tamperedJson, app, StoreType.CAFE_BAZAAR)
        assertNotNull(parsed)
        assertEquals("https://cafebazaar.ir/app/${app.packageName}", parsed!!.storeUrl)

        val crossStoreJson = tamperedJson.replace(
            "https://evil.example.org/fake.apk",
            "https://myket.ir/app/com.shahab.shiftneghar.app"
        )
        val crossStoreParsed = AppUpdateManager.parseUpdateJson(crossStoreJson, app, StoreType.CAFE_BAZAAR)
        assertEquals("https://cafebazaar.ir/app/${app.packageName}", crossStoreParsed!!.storeUrl)

        // Reject mismatched package, invalid JSON, negative/non-numeric versionCode
        val wrongPkg = """{"packageName":"com.other.app","store":"bazaar","versionCode":200,"versionName":"2.0.0"}"""
        assertNull(AppUpdateManager.parseUpdateJson(wrongPkg, app, StoreType.CAFE_BAZAAR))
        assertNull(AppUpdateManager.parseUpdateJson("{not valid json", app, StoreType.CAFE_BAZAAR))
        assertNull(AppUpdateManager.parseUpdateJson("""{"store":"bazaar","versionCode":-5,"versionName":"1.0.6"}""", app, StoreType.CAFE_BAZAAR))
        assertNull(AppUpdateManager.parseUpdateJson("""{"store":"bazaar","versionCode":"abc","versionName":"1.0.6"}""", app, StoreType.CAFE_BAZAAR))

        // Malformed payload in manual check fails gracefully with ERROR
        AppUpdateManager.remotePayloadFetcher = { "<<<corrupted>>>" }
        val errResult = AppUpdateManager.checkForUpdate(app, force = true)
        assertNotNull(errResult)
        assertFalse(errResult!!.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.ERROR, errResult.status)

        // Network exception in auto check fails silently without crashing
        AppUpdateManager.remotePayloadFetcher = { throw java.io.IOException("Simulated timeout") }
        val silentErr = AppUpdateManager.checkForUpdate(app, force = false, isColdStart = true)
        assertNull(silentErr)
    }

    @Test
    fun scenario13_bazaarStaticJsonSchema_handlesPersianDigitsHtmlAndPackageMismatch() {
        val sampleBazaarJson = """
            {
              "packageName": "com.shahab.shiftneghar.app",
              "store": "bazaar",
              "versionCode": 107,
              "versionName": "۱.۰.۶",
              "releaseNotes": "<p>تغییرات نسخه جدید<br/>- بهبود سرعت &amp; پایداری</p>",
              "storeUrl": "https://cafebazaar.ir/app/com.shahab.shiftneghar.app"
            }
        """.trimIndent()

        val parsed = AppUpdateManager.parseUpdateJson(sampleBazaarJson, app, StoreType.CAFE_BAZAAR)
        assertNotNull(parsed)
        assertTrue(parsed!!.isUpdateAvailable)
        assertEquals(107, parsed.latestVersionCode)
        assertEquals("1.0.6", parsed.latestVersionName)
        assertEquals(StoreType.CAFE_BAZAAR, parsed.storeType)
        assertFalse(parsed.releaseNotes.contains("<p>"))
        assertFalse(parsed.releaseNotes.contains("<br"))
        assertTrue(parsed.releaseNotes.contains("بهبود سرعت & پایداری"))

        // Mismatched package name is strictly rejected
        val wrongPkgJson = sampleBazaarJson.replace("com.shahab.shiftneghar.app", "com.evil.clone")
        assertNull(AppUpdateManager.parseUpdateJson(wrongPkgJson, app, StoreType.CAFE_BAZAAR))
    }

    @Test
    fun scenario14_myketParser_comparesSemanticVersionAndDismissesWithoutFakeVersionCode() {
        val sampleMyketHtml = """
            <html><head>
              <script type="application/ld+json">{"@context":"https://schema.org","@type":"WebSite","name":"مایکت"}</script>
              <script type="application/ld+json">{"@context":"https://schema.org","@type":"SoftwareApplication","url":"https://myket.ir/app/com.shahab.shiftneghar.app","softwareVersion":"1.0.6"}</script>
            </head><body>
              <div class="whats-new">بهبود جدید مایکت<br>- رفع مشکل تقویم</div>
            </body></html>
        """.trimIndent()

        val parsed = AppUpdateManager.parseMyketAppPageHtml(sampleMyketHtml, app, "com.shahab.shiftneghar.app")
        assertNotNull(parsed)
        assertTrue(parsed!!.isUpdateAvailable)
        assertEquals(0, parsed.latestVersionCode) // never fabricated
        assertEquals("1.0.6", parsed.latestVersionName)
        assertEquals("ver:1.0.6", parsed.updateKey)
        assertEquals(StoreType.MYKET, parsed.storeType)
        assertTrue(parsed.releaseNotes.contains("بهبود جدید مایکت"))
        assertFalse(parsed.releaseNotes.contains("<br"))

        // Prompt shows initially, then dismisses cleanly for this session using updateKey
        assertTrue(AppUpdateManager.shouldShowAutoPrompt(app, parsed))
        AppUpdateManager.recordLaterClicked(app, parsed)
        assertEquals("ver:1.0.6", AppUpdateManager.getDismissedKey(app))
        assertFalse(AppUpdateManager.shouldShowAutoPrompt(app, parsed))

        // After updating installed version to 1.0.6, never prompts again
        AppUpdateManager.resetStateForTesting(context = null)
        AppUpdateManager.installedVersionNameProvider = { "1.0.6" }
        val afterUpdate = AppUpdateManager.parseMyketAppPageHtml(sampleMyketHtml, app, "com.shahab.shiftneghar.app")
        assertNotNull(afterUpdate)
        assertFalse(afterUpdate!!.isUpdateAvailable)
        assertFalse(AppUpdateManager.shouldShowAutoPrompt(app, afterUpdate))

        // Semantic version ordering check
        assertTrue(AppUpdateManager.compareVersionNames("1.0.10", "1.0.9")!! > 0)
        assertTrue(AppUpdateManager.compareVersionNames("1.1.0", "1.0.9")!! > 0)
        assertEquals(0, AppUpdateManager.compareVersionNames("۱.۰.۵", "1.0.5"))
        assertTrue(AppUpdateManager.compareVersionNames("1.0.4", "1.0.5")!! < 0)
        assertNull(AppUpdateManager.compareVersionNames("invalid", "1.0.5"))
    }

    @Test
    fun scenario15_defaultBazaarEndpoint_doesNotCallUndocumentedApiAndReportsHonestly() = runTest {
        AppUpdateManager.resetStateForTesting(app)
        AppUpdateManager.remotePayloadFetcher = null
        AppUpdateManager.buildFlavorProvider = { "bazaar" }
        AppUpdateManager.installedVersionCodeProvider = { 109 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.8" }

        assertEquals("", AppUpdateManager.DEFAULT_BAZAAR_UPDATE_CHECK_URL)
        assertNull(AppUpdateManager.resolveEndpoint(StoreType.CAFE_BAZAAR))

        val autoResult = AppUpdateManager.checkForUpdate(app, force = false, isColdStart = true)
        assertNull(autoResult)

        val manualResult = AppUpdateManager.checkForUpdate(app, force = true)
        assertNotNull(manualResult)
        assertEquals(UpdateCheckStatus.NO_SOURCE_CONFIGURED, manualResult!!.status)
        assertFalse(manualResult.isUpdateAvailable)
        assertFalse(manualResult.isEndpointConfigured)
        assertEquals("https://cafebazaar.ir/app/${app.packageName}", manualResult.storeUrl)
    }

    @Test
    fun scenario16_liveIntegration_myketEndpoint_fetchesRealPublishedVersion() = kotlinx.coroutines.runBlocking {
        AppUpdateManager.resetStateForTesting(app)
        AppUpdateManager.remotePayloadFetcher = null
        AppUpdateManager.buildFlavorProvider = { "myket" }
        AppUpdateManager.installedVersionCodeProvider = { 106 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.5" }

        val upToDate = AppUpdateManager.checkForUpdate(app, force = true)
        assertNotNull("Expected live Myket response", upToDate)
        assertEquals(StoreType.MYKET, upToDate!!.storeType)
        assertEquals(AppUpdateManager.DEFAULT_MYKET_UPDATE_CHECK_URL, upToDate.sourceUrl)
        assertTrue("Expected valid live status, got ${upToDate.status}", upToDate.status == UpdateCheckStatus.UP_TO_DATE || upToDate.status == UpdateCheckStatus.UPDATE_AVAILABLE)
        assertEquals(0, upToDate.latestVersionCode) // never fabricated
        assertTrue("Expected non-blank live versionName", upToDate.latestVersionName.isNotBlank())
        assertTrue("Expected clean non-HTML release notes", upToDate.releaseNotes.isNotBlank() && !upToDate.releaseNotes.contains("<br"))

        // Simulate an older installed version (105 / 1.0.4) -> must detect update available from live response
        AppUpdateManager.resetStateForTesting(app)
        AppUpdateManager.remotePayloadFetcher = null
        AppUpdateManager.buildFlavorProvider = { "myket" }
        AppUpdateManager.installedVersionCodeProvider = { 105 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.4" }

        val updateDetected = AppUpdateManager.checkForUpdate(app, force = true)
        assertNotNull(updateDetected)
        assertEquals(UpdateCheckStatus.UPDATE_AVAILABLE, updateDetected!!.status)
        assertTrue(updateDetected.isUpdateAvailable)
        assertTrue(AppUpdateManager.shouldShowAutoPrompt(app, updateDetected))
    }

    @Test
    fun scenario17_repoUpdateJsonFiles_parseCleanlyForEachStore() {
        fun readRepoFile(relativePath: String): String {
            val candidates = listOf(
                java.io.File(relativePath),
                java.io.File("..", relativePath)
            )
            val file = candidates.firstOrNull { it.isFile }
                ?: error("Could not locate $relativePath from ${java.io.File(".").absolutePath}")
            return file.readText(Charsets.UTF_8)
        }

        val bazaarRaw = readRepoFile("updates/bazaar.json")
        val myketRaw = readRepoFile("updates/myket.json")

        // Bazaar: versionName=1.0.7 (versionCode omitted until verified in Pishkhan)
        AppUpdateManager.installedVersionCodeProvider = { 107 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.6" }
        val bazaarForOlder = AppUpdateManager.parseUpdateJson(
            rawJson = bazaarRaw,
            context = app,
            storeType = StoreType.CAFE_BAZAAR
        )
        assertNotNull(bazaarForOlder)
        assertEquals("1.0.7", bazaarForOlder!!.latestVersionName)
        assertEquals(0, bazaarForOlder.latestVersionCode)
        assertTrue(bazaarForOlder.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UPDATE_AVAILABLE, bazaarForOlder.status)
        assertEquals("https://cafebazaar.ir/app/com.shahab.shiftneghar.app", bazaarForOlder.storeUrl)

        AppUpdateManager.installedVersionCodeProvider = { 108 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.7" }
        val bazaarForSame = AppUpdateManager.parseUpdateJson(
            rawJson = bazaarRaw,
            context = app,
            storeType = StoreType.CAFE_BAZAAR
        )
        assertNotNull(bazaarForSame)
        assertFalse(bazaarForSame!!.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UP_TO_DATE, bazaarForSame.status)

        AppUpdateManager.installedVersionCodeProvider = { 109 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.8" }
        val bazaarForNewer = AppUpdateManager.parseUpdateJson(
            rawJson = bazaarRaw,
            context = app,
            storeType = StoreType.CAFE_BAZAAR
        )
        assertNotNull(bazaarForNewer)
        assertFalse(bazaarForNewer!!.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UP_TO_DATE, bazaarForNewer.status)

        // Myket: live verified versionName=1.0.5 (versionCode omitted until confirmed in Myket panel)
        AppUpdateManager.installedVersionCodeProvider = { 105 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.4" }
        val myketForOlder = AppUpdateManager.parseUpdateJson(
            rawJson = myketRaw,
            context = app,
            storeType = StoreType.MYKET
        )
        assertNotNull(myketForOlder)
        assertEquals("1.0.5", myketForOlder!!.latestVersionName)
        assertEquals(0, myketForOlder.latestVersionCode)
        assertTrue(myketForOlder.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UPDATE_AVAILABLE, myketForOlder.status)
        assertEquals("https://myket.ir/app/com.shahab.shiftneghar.app", myketForOlder.storeUrl)

        AppUpdateManager.installedVersionCodeProvider = { 106 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.5" }
        val myketForSame = AppUpdateManager.parseUpdateJson(
            rawJson = myketRaw,
            context = app,
            storeType = StoreType.MYKET
        )
        assertNotNull(myketForSame)
        assertFalse(myketForSame!!.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UP_TO_DATE, myketForSame.status)

        AppUpdateManager.installedVersionCodeProvider = { 109 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.8" }
        val myketForNewer = AppUpdateManager.parseUpdateJson(
            rawJson = myketRaw,
            context = app,
            storeType = StoreType.MYKET
        )
        assertNotNull(myketForNewer)
        assertFalse(myketForNewer!!.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UP_TO_DATE, myketForNewer.status)

        // Cross-store rejection on real repo JSON files
        assertNull(AppUpdateManager.parseUpdateJson(bazaarRaw, app, StoreType.MYKET))
        assertNull(AppUpdateManager.parseUpdateJson(myketRaw, app, StoreType.CAFE_BAZAAR))
    }

    @Test
    fun scenario18_storeFieldMatching_invalidJsonAndVersionComparisons() = runTest {
        val bazaarJson = """
            {
              "packageName": "com.shahab.shiftneghar.app",
              "store": "bazaar",
              "versionCode": 107,
              "versionName": "1.0.6",
              "storeUrl": "https://cafebazaar.ir/app/com.shahab.shiftneghar.app"
            }
        """.trimIndent()
        val myketJson = """
            {
              "packageName": "com.shahab.shiftneghar.app",
              "store": "myket",
              "versionCode": 107,
              "versionName": "1.0.6",
              "storeUrl": "https://myket.ir/app/com.shahab.shiftneghar.app"
            }
        """.trimIndent()

        // 1. Strict matching succeeds only for the matching store
        assertNotNull(AppUpdateManager.parseUpdateJson(bazaarJson, app, StoreType.CAFE_BAZAAR))
        assertNotNull(AppUpdateManager.parseUpdateJson(myketJson, app, StoreType.MYKET))

        // 2. Cross-store JSON is strictly rejected
        assertNull(AppUpdateManager.parseUpdateJson(bazaarJson, app, StoreType.MYKET))
        assertNull(AppUpdateManager.parseUpdateJson(myketJson, app, StoreType.CAFE_BAZAAR))

        // 3. Missing, blank, non-string, or unknown store fields are strictly rejected
        assertNull(
            AppUpdateManager.parseUpdateJson(
                """{"packageName":"com.shahab.shiftneghar.app","versionCode":107,"versionName":"1.0.6"}""",
                app,
                StoreType.CAFE_BAZAAR
            )
        )
        assertNull(
            AppUpdateManager.parseUpdateJson(
                """{"packageName":"com.shahab.shiftneghar.app","store":"","versionCode":107,"versionName":"1.0.6"}""",
                app,
                StoreType.MYKET
            )
        )
        assertNull(
            AppUpdateManager.parseUpdateJson(
                """{"packageName":"com.shahab.shiftneghar.app","store":123,"versionCode":107,"versionName":"1.0.6"}""",
                app,
                StoreType.CAFE_BAZAAR
            )
        )
        assertNull(
            AppUpdateManager.parseUpdateJson(
                """{"packageName":"com.shahab.shiftneghar.app","store":"google_play","versionCode":107,"versionName":"1.0.6"}""",
                app,
                StoreType.CAFE_BAZAAR
            )
        )
        assertNull(AppUpdateManager.parseUpdateJson(bazaarJson, app, null))
        assertNull(AppUpdateManager.parseUpdateJson(bazaarJson, app, StoreType.LOCAL_KEY))

        // 4. Case/whitespace normalization works
        assertNotNull(
            AppUpdateManager.parseUpdateJson(
                bazaarJson.replace("\"bazaar\"", "\" BAZAAR \""),
                app,
                StoreType.CAFE_BAZAAR
            )
        )
        assertNotNull(
            AppUpdateManager.parseUpdateJson(
                myketJson.replace("\"myket\"", "\" Myket \""),
                app,
                StoreType.MYKET
            )
        )

        // 5. Invalid JSON payloads are strictly rejected
        for (bad in listOf("", "   ", "{bad json", "[]", "null")) {
            assertNull("Expected null for bad JSON '$bad'", AppUpdateManager.parseUpdateJson(bad, app, StoreType.CAFE_BAZAAR))
            assertNull("Expected null for bad JSON '$bad'", AppUpdateManager.parseUpdateJson(bad, app, StoreType.MYKET))
        }

        // 6. End-to-end checkForUpdate returns ERROR when a wrong-store JSON is served
        AppUpdateManager.buildFlavorProvider = { "bazaar" }
        AppUpdateManager.bazaarUpdateCheckUrlProvider = { "https://example.org/shiftneghar/bazaar.json" }
        AppUpdateManager.remotePayloadFetcher = { myketJson }
        val wrongForBazaar = AppUpdateManager.checkForUpdate(app, force = true)
        assertNotNull(wrongForBazaar)
        assertEquals(UpdateCheckStatus.ERROR, wrongForBazaar!!.status)
        assertFalse(wrongForBazaar.isUpdateAvailable)

        AppUpdateManager.resetStateForTesting(app)
        AppUpdateManager.buildFlavorProvider = { "myket" }
        AppUpdateManager.myketUpdateCheckUrlProvider = { "https://example.org/shiftneghar/myket.json" }
        AppUpdateManager.installedVersionCodeProvider = { 106 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.5" }
        AppUpdateManager.remotePayloadFetcher = { bazaarJson }
        val wrongForMyket = AppUpdateManager.checkForUpdate(app, force = true)
        assertNotNull(wrongForMyket)
        assertEquals(UpdateCheckStatus.ERROR, wrongForMyket!!.status)
        assertFalse(wrongForMyket.isUpdateAvailable)

        // 7. Equal, newer, and older version comparisons (both with versionCode and versionName-only)
        val versionNameOnly = """{"packageName":"com.shahab.shiftneghar.app","store":"bazaar","versionName":"1.0.7"}"""
        AppUpdateManager.installedVersionCodeProvider = { 107 }
        AppUpdateManager.installedVersionNameProvider = { "1.0.6" }
        val newerName = AppUpdateManager.parseUpdateJson(versionNameOnly, app, StoreType.CAFE_BAZAAR)!!
        assertTrue(newerName.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UPDATE_AVAILABLE, newerName.status)

        AppUpdateManager.installedVersionNameProvider = { "1.0.7" }
        val equalName = AppUpdateManager.parseUpdateJson(versionNameOnly, app, StoreType.CAFE_BAZAAR)!!
        assertFalse(equalName.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UP_TO_DATE, equalName.status)

        AppUpdateManager.installedVersionNameProvider = { "1.0.8" }
        val olderName = AppUpdateManager.parseUpdateJson(versionNameOnly, app, StoreType.CAFE_BAZAAR)!!
        assertFalse(olderName.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UP_TO_DATE, olderName.status)

        // With versionCode
        AppUpdateManager.installedVersionCodeProvider = { 106 }
        val newerCode = AppUpdateManager.parseUpdateJson(myketJson, app, StoreType.MYKET)!!
        assertTrue(newerCode.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UPDATE_AVAILABLE, newerCode.status)

        AppUpdateManager.installedVersionCodeProvider = { 107 }
        val equalCode = AppUpdateManager.parseUpdateJson(myketJson, app, StoreType.MYKET)!!
        assertFalse(equalCode.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UP_TO_DATE, equalCode.status)

        AppUpdateManager.installedVersionCodeProvider = { 109 }
        val olderCode = AppUpdateManager.parseUpdateJson(myketJson, app, StoreType.MYKET)!!
        assertFalse(olderCode.isUpdateAvailable)
        assertEquals(UpdateCheckStatus.UP_TO_DATE, olderCode.status)
    }
}
