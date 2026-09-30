package com.example.core.licensing

import android.content.Context
import android.content.SharedPreferences

/**
 * AppBillingManager handles app purchase verification and license state
 * for Shift Negar (شیفت‌نگار) in RELEASE mode.
 */
object AppBillingManager {

    private const val PREFS_NAME = "shift_negar_billing_prefs"
    private const val KEY_FULL_VERSION_PURCHASED = "key_full_version_purchased"
    private const val KEY_PURCHASE_TOKEN = "key_purchase_token"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Checks whether the user has verified purchase of full version license in Release mode.
     */
    fun isPurchaseVerified(context: Context): Boolean {
        if (LicenseManager.isDebugBuild) {
            return getPrefs(context).getBoolean(KEY_FULL_VERSION_PURCHASED, false)
        }
        return getPrefs(context).getBoolean(KEY_FULL_VERSION_PURCHASED, false)
    }

    /**
     * Saves verified purchase state after successful license transaction.
     */
    fun setPurchaseVerified(context: Context, purchased: Boolean, token: String = "") {
        getPrefs(context).edit()
            .putBoolean(KEY_FULL_VERSION_PURCHASED, purchased)
            .putString(KEY_PURCHASE_TOKEN, token)
            .apply()
    }

    /**
     * Product ID (SKU) for Full Version.
     */
    const val SKU_FULL_VERSION = "shiftneghar_full_version"

    /**
     * Product price constant in Toman (۱۹۹٬۰۰۰ تومان).
     */
    const val APP_PRODUCT_PRICE_TOMAN = 199_000
}
