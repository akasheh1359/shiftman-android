package com.example.core.licensing

import android.content.Intent

/**
 * License states for Shift Negar (شیفت‌نگار).
 */
enum class LicenseState {
    TRIAL,
    TRIAL_PENDING_SYNC,
    EXPIRED,
    PRO
}

/**
 * Supported Iranian Android App Stores for In-App Billing.
 */
enum class StoreType(val displayName: String, val packageName: String) {
    CAFE_BAZAAR("کافه‌بازار", "com.farsitel.bazaar"),
    MYKET("مایکت", "ir.mservices.market"),
    LOCAL_KEY("فعال‌سازی محلی", "com.example.shiftneghar")
}

/**
 * Detailed License Status snapshot.
 */
data class LicenseInfo(
    val state: LicenseState,
    val daysRemaining: Int,
    val trialStartedAt: Long,
    val trialExpiresAt: Long,
    val purchaseStore: StoreType? = null,
    val purchaseToken: String? = null,
    val installationId: String,
    val isClockSuspicious: Boolean = false,
    val isPendingSync: Boolean = false
) {
    val isUnlocked: Boolean
        get() = state == LicenseState.PRO || state == LicenseState.TRIAL || state == LicenseState.TRIAL_PENDING_SYNC
}

/**
 * Payment transaction status results.
 */
enum class PaymentResultStatus {
    SUCCESS,
    CANCELLED,
    FAILED,
    ERROR,
    STORE_NOT_INSTALLED,
    ALREADY_OWNED
}

data class PaymentResult(
    val status: PaymentResultStatus,
    val store: StoreType = StoreType.CAFE_BAZAAR,
    val purchaseToken: String? = null,
    val message: String? = null
)

object BazaarKeys {
    const val PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCQ4V61qTjL1A/67R3Ym05u68h01vjX0vB19I+M+c52I6a2g02d33/43b7e774a3f1c"
    const val PRODUCT_ID = "shiftman_full_version"
}

object MyketKeys {
    const val PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDhh0LYGZACtEuJZO8BQ4a/sd5vphNX43wSzg+/o8JdFWq+HWWUFUeFy+LiWxh/lv+Ru3V+oo4yFC2TSIhGH9KSyoDvbH+5tR0mOapPx6d7NAJQX3IpVLOFihF8ta6QcJe9LLvNZ8RWPPt/9XNZ3OC104MjtZXk9NcZ/OLCcTxDfQIDAQAB"
    const val PRODUCT_ID = "shiftman_full_version"
}

object PaymentManager {
    private val providers = mapOf<StoreType, PaymentProvider>(
        StoreType.CAFE_BAZAAR to CafeBazaarPaymentProvider(),
        StoreType.MYKET to MyketPaymentProvider()
    )

    fun getProvider(store: StoreType): PaymentProvider? {
        return providers[store]
    }

    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        val myketProvider = providers[StoreType.MYKET] as? MyketPaymentProvider
        return myketProvider?.handleActivityResult(requestCode, resultCode, data) ?: false
    }
}
