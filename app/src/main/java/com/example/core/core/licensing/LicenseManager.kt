package com.example.core.licensing

import android.content.Context
import com.example.BuildConfig

/**
 * LicenseManager handles build-type specific commercial & licensing logic for Shift Man (شیفت من).
 *
 * DEBUG Build:
 * - Built using debug signing.
 * - Entirely free and unrestricted for developer testing.
 * - Bypasses all commercial limits, paywalls, and feature locks automatically via [BuildConfig.DEBUG].
 *
 * RELEASE Build:
 * - Official commercial release for Cafe Bazaar signed with official Shift Man Release Keystore.
 * - Commercial logic and Cafe Bazaar in-app billing verification are enforced.
 * - Price is managed via Cafe Bazaar catalog (199,000 Toman / SKU: shiftman_full_version).
 */
object LicenseManager {

    /**
     * Indicates whether the app is compiled in DEBUG mode.
     */
    val isDebugBuild: Boolean
        get() = BuildConfig.DEBUG || BuildConfig.IS_DEVELOPER_DEBUG

    /**
     * Indicates whether this is an official commercial RELEASE build.
     */
    val isCommercialRelease: Boolean
        get() = !isDebugBuild && BuildConfig.IS_COMMERCIAL_RELEASE

    /**
     * SKU identifier for Cafe Bazaar in-app billing.
     */
    val bazaarSkuFullVersion: String
        get() = BuildConfig.BAZAAR_SKU_FULL_VERSION

    /**
     * Package name of Cafe Bazaar store app.
     */
    val bazaarPackageName: String
        get() = BuildConfig.BAZAAR_PACKAGE_NAME

    /**
     * Target selling price on Cafe Bazaar (199,000 Toman).
     * Managed by Bazaar payment system.
     */
    val targetPriceToman: String
        get() = BuildConfig.CAFE_BAZAAR_PRICE_TOMAN

    /**
     * Returns true if all features, export options, and unlimited entries are unlocked.
     *
     * In DEBUG mode:
     * - ALWAYS returns true (100% free and unlocked for developer testing).
     *
     * In RELEASE mode:
     * - Returns true if the user has purchased the full license via Cafe Bazaar or local verified purchase state.
     */
    fun isFeatureUnlocked(context: Context): Boolean {
        if (isDebugBuild) {
            // DEBUG mode is strictly for developer testing - completely free and unlocked
            return true
        }

        // RELEASE mode: Enforce commercial licensing check
        return BazaarBillingManager.isPurchaseVerified(context)
    }

    /**
     * Human readable build type label for diagnostic and about dialogs.
     */
    fun getBuildTypeBadge(): String {
        return if (isDebugBuild) {
            "توسعه (Debug)"
        } else {
            "انتشار رسمی (Release)"
        }
    }

    /**
     * Returns build info summary.
     */
    fun getBuildTypeDetails(): String {
        return if (isDebugBuild) {
            "نسخه Debug - مخصوص تست و توسعه‌دهنده (بدون محدودیت تجاری)"
        } else {
            "نسخه Release - امضا شده با کلید رسمی جهت انتشار در کافه بازار"
        }
    }
}

