package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.licensing.LicenseManager
import com.example.core.licensing.LicenseState
import com.example.core.licensing.PaymentManager
import com.example.core.licensing.StoreType
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LicenseManagerTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Clear licensing SharedPreferences before each test
        val prefs = context.getSharedPreferences("shift_negar_licensing_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val billingPrefs = context.getSharedPreferences("shift_negar_billing_prefs", Context.MODE_PRIVATE)
        billingPrefs.edit().clear().commit()
    }

    @Test
    fun testInstallationIdGeneration_isAnonymousAndPersistent() {
        val installId1 = LicenseManager.getInstallationId(context)
        assertNotNull(installId1)
        assertTrue("Installation ID must be a valid UUID string", installId1.length > 20)

        val installId2 = LicenseManager.getInstallationId(context)
        assertEquals("Installation ID must remain identical on subsequent reads", installId1, installId2)
    }

    @Test
    fun testInitialRun_startsInTrialPendingSyncWithoutDeviceClockAnchor() {
        val info = LicenseManager.getLicenseInfo(context)
        assertNotNull(info)
        assertEquals("Installation ID must be present", LicenseManager.getInstallationId(context), info.installationId)
        assertEquals("Initial offline run must be TRIAL_PENDING_SYNC", LicenseState.TRIAL_PENDING_SYNC, info.state)
        assertEquals("Days remaining in pending sync should be 30", 30, info.daysRemaining)
        assertEquals("Trial start timestamp must remain 0L until server time is received", 0L, info.trialStartedAt)
        assertTrue("App features must remain unlocked during TRIAL_PENDING_SYNC", info.isUnlocked)
    }

    @Test
    fun testServerSync_anchorsTrialWithServerTime() {
        val prefs = context.getSharedPreferences("shift_negar_licensing_prefs", Context.MODE_PRIVATE)
        val mockServerTime = System.currentTimeMillis()
        val mockExpiresAt = mockServerTime + LicenseManager.TRIAL_DURATION_MS

        prefs.edit()
            .putLong("key_trial_started_at", mockServerTime)
            .putLong("key_trial_expires_at", mockExpiresAt)
            .putLong("key_last_known_time", mockServerTime)
            .putBoolean("key_is_pending_sync", false)
            .commit()

        val info = LicenseManager.getLicenseInfo(context)
        assertEquals("License state must transition to TRIAL after server sync", LicenseState.TRIAL, info.state)
        assertEquals("Trial start timestamp must match server time", mockServerTime, info.trialStartedAt)
        assertTrue("Days remaining should be 30", info.daysRemaining in 29..30)
    }

    @Test
    fun testStoreProviders_cafeBazaarAndMyketAreConfigured() {
        val bazaarProvider = PaymentManager.getProvider(StoreType.CAFE_BAZAAR)
        assertNotNull("CafeBazaar payment provider must be available", bazaarProvider)
        assertEquals("کافه‌بازار", bazaarProvider?.storeDisplayName)

        val myketProvider = PaymentManager.getProvider(StoreType.MYKET)
        assertNotNull("Myket payment provider must be available", myketProvider)
        assertEquals("مایکت", myketProvider?.storeDisplayName)
    }

    @Test
    fun testProPurchase_activatesProPermanently() {
        LicenseManager.setProPurchased(context, StoreType.CAFE_BAZAAR, "verified_test_token_123")
        val info = LicenseManager.getLicenseInfo(context)
        assertEquals("License state should be PRO after purchase", LicenseState.PRO, info.state)
        assertEquals(StoreType.CAFE_BAZAAR, info.purchaseStore)
        assertEquals("verified_test_token_123", info.purchaseToken)
    }

    @Test
    fun testClockTamperCheck_preventsExtendingTrialByWindingClockBack() {
        val prefs = context.getSharedPreferences("shift_negar_licensing_prefs", Context.MODE_PRIVATE)
        val mockServerTime = System.currentTimeMillis()
        val mockExpiresAt = mockServerTime + LicenseManager.TRIAL_DURATION_MS

        prefs.edit()
            .putLong("key_trial_started_at", mockServerTime)
            .putLong("key_trial_expires_at", mockExpiresAt)
            .commit()

        // Simulate setting last known time forward by 15 days
        val futureTime = mockServerTime + (15L * 24L * 60L * 60L * 1000L)
        prefs.edit().putLong("key_last_known_time", futureTime).commit()

        // Read license info again (now current time < last known time)
        val infoAfterWindBack = LicenseManager.getLicenseInfo(context)
        assertTrue("Clock tamper should be detected", infoAfterWindBack.isClockSuspicious)
        assertTrue("Days remaining should use maximum observed time", infoAfterWindBack.daysRemaining <= 16)
    }
}
