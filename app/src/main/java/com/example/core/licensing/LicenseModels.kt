package com.example.core.licensing

import android.content.Intent

/**
 * License states for Shift Negar (شیفت‌نگار).
 * Simple binary model: FREE (all standard features permanently free) or PRO (full advanced features unlocked).
 */
enum class LicenseState {
    FREE,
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
    val isPro: Boolean = state == LicenseState.PRO,
    val purchaseStore: StoreType? = null,
    val purchaseToken: String? = null,
    val installationId: String
) {
    val isUnlocked: Boolean
        get() = true

    val isProUnlocked: Boolean
        get() = state == LicenseState.PRO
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
    const val PRODUCT_ID = "shiftneghar_full_version"
}

object MyketKeys {
    const val PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDhh0LYGZACtEuJZO8BQ4a/sd5vphNX43wSzg+/o8JdFWq+HWWUFUeFy+LiWxh/lv+Ru3V+oo4yFC2TSIhGH9KSyoDvbH+5tR0mOapPx6d7NAJQX3IpVLOFihF8ta6QcJe9LLvNZ8RWPPt/9XNZ3OC104MjtZXk9NcZ/OLCcTxDfQIDAQAB"
    const val PRODUCT_ID = "shiftneghar_full_version"
}


