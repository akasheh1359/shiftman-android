package com.example.core.licensing

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent

/**
 * Clean abstraction interface for Store Payment Providers (CafeBazaar & Myket).
 * Ensures zero store SDK leakage into UI and main application logic.
 */
interface PaymentProvider {
    val storeType: StoreType
    val storeDisplayName: String
    val skuFullVersion: String
    val priceToman: Int

    /**
     * Checks whether the target store application is installed on the device.
     */
    fun isStoreInstalled(context: Context): Boolean

    /**
     * Initiates purchase flow for full version lifetime license.
     */
    fun launchPurchaseFlow(context: Context, onResult: (PaymentResult) -> Unit)

    /**
     * Queries and restores existing verified purchases from store account.
     */
    fun restorePurchase(context: Context, onResult: (PaymentResult) -> Unit)

    /**
     * Handles activity result for billing providers that require it.
     */
    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean = false
}

/**
 * Extension function to safely extract Activity from Context hierarchy.
 */
fun findActivity(context: Context): Activity? {
    var ctx = context
    while (ctx is ContextWrapper) {
        if (ctx is Activity) {
            return ctx
        }
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Fallback provider for store types not included in the active product flavor.
 */
class DisabledPaymentProvider(
    override val storeType: StoreType,
    override val storeDisplayName: String
) : PaymentProvider {
    override val skuFullVersion: String = LicensingConstants.PRODUCT_ID
    override val priceToman: Int = 199000

    override fun isStoreInstalled(context: Context): Boolean = false

    override fun launchPurchaseFlow(context: Context, onResult: (PaymentResult) -> Unit) {
        val activeStore = if (storeType == StoreType.CAFE_BAZAAR) "مایکت" else "کافه‌بازار"
        onResult(
            PaymentResult(
                status = PaymentResultStatus.FAILED,
                store = storeType,
                message = "این نسخه برای $activeStore آماده شده است. لطفاً از دکمه خرید $activeStore استفاده کنید."
            )
        )
    }

    override fun restorePurchase(context: Context, onResult: (PaymentResult) -> Unit) {
        val activeStore = if (storeType == StoreType.CAFE_BAZAAR) "مایکت" else "کافه‌بازار"
        onResult(
            PaymentResult(
                status = PaymentResultStatus.FAILED,
                store = storeType,
                message = "این نسخه مخصوص $activeStore می‌باشد."
            )
        )
    }
}
