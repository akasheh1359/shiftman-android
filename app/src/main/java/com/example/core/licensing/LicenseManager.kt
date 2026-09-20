package com.example.core.licensing

import android.content.Context
import com.example.BuildConfig

/**
 * LicenseManager handles build-type specific commercial & licensing logic for Shift Negar (شیفت‌نگار).
 *
 * DEBUG Build:
 * - Built using debug signing.
 * - Entirely free and unrestricted for developer testing.
 * - Bypasses all commercial limits, paywalls, and feature locks automatically via [BuildConfig.DEBUG].
 *
 * RELEASE Build:
 * - Official commercial release signed with official Shift Negar Release Keystore.
 * - Commercial logic and in-app billing verification are enforced.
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
     * Returns true if all features, export options, and unlimited entries are unlocked.
     *
     * In DEBUG mode:
     * - ALWAYS returns true (100% free and unlocked for developer testing).
     *
     * In RELEASE mode:
     * - Returns true if the user has purchased the full license or local verified purchase state.
     */
    fun isFeatureUnlocked(context: Context): Boolean {
        if (isDebugBuild) {
            // DEBUG mode is strictly for developer testing - completely free and unlocked
            return true
        }

        // RELEASE mode: Enforce commercial licensing check
        return AppBillingManager.isPurchaseVerified(context)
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
            "نسخه Release - امضا شده با کلید رسمی جهت انتشار رسمی"
        }
    }
}
