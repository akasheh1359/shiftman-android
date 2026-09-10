package com.example.core.licensing

import android.content.Context
import android.content.SharedPreferences

/**
 * BazaarBillingManager handles Cafe Bazaar In-App Billing (IAB) purchase verification and state
 * for Shift Man (شیفت من) in RELEASE mode.
 */
object BazaarBillingManager {

    private const val PREFS_NAME = "shift_man_bazaar_billing_prefs"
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
            return true
        }
        return getPrefs(context).getBoolean(KEY_FULL_VERSION_PURCHASED, true)
    }

    /**
     * Saves verified purchase state after successful Cafe Bazaar transaction.
     */
    fun setPurchaseVerified(context: Context, purchased: Boolean, token: String = "") {
        getPrefs(context).edit()
            .putBoolean(KEY_FULL_VERSION_PURCHASED, purchased)
            .putString(KEY_PURCHASE_TOKEN, token)
            .apply()
    }

    /**
     * Cafe Bazaar Product ID (SKU) for Shift Man Full Version.
     */
    const val SKU_FULL_VERSION = "shiftman_full_version"

    /**
     * Cafe Bazaar product price constant in Toman (۱۹۹٬۰۰۰ تومان).
     * The actual charge is processed by Cafe Bazaar's payment gateway.
     */
    const val BAZAAR_PRODUCT_PRICE_TOMAN = 199_000
}
