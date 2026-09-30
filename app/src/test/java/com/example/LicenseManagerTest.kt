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
    fun testInitialRun_startsInFreeState() {
        val info = LicenseManager.getLicenseInfo(context)
        assertNotNull(info)
        assertEquals("Installation ID must be present", LicenseManager.getInstallationId(context), info.installationId)
        assertEquals("Default unpurchased state must be FREE", LicenseState.FREE, info.state)
        assertFalse("Unpurchased state should not be PRO", LicenseManager.isProPurchased(context))
        assertTrue("Standard app features must remain unlocked forever in FREE mode", info.isUnlocked)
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
        assertTrue("isProPurchased should return true", LicenseManager.isProPurchased(context))
        assertTrue("isProUnlocked should return true", info.isProUnlocked)
        assertEquals(StoreType.CAFE_BAZAAR, info.purchaseStore)
        assertEquals("verified_test_token_123", info.purchaseToken)
    }
}

