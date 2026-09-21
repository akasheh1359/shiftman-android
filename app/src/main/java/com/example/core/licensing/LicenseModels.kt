package com.example.core.licensing

/**
 * License states for Shift Negar (شیفت‌نگار).
 */
enum class LicenseState {
    /**
     * Active 30-day trial period initialized locally or confirmed by server.
     */
    TRIAL,

    /**
     * Trial active locally, awaiting background server timestamp verification when network becomes available.
     */
    TRIAL_PENDING_SYNC,

    /**
     * 30-day trial period expired. Pro features require purchasing a full version license.
     * Note: All user data, shifts, database records, and settings remain 100% intact.
     */
    EXPIRED,

    /**
     * Lifetime full version unlocked via CafeBazaar, Myket, or verified purchase token.
     */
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
    STORE_NOT_INSTALLED,
    ALREADY_OWNED
}

data class PaymentResult(
    val status: PaymentResultStatus,
    val store: StoreType,
    val purchaseToken: String? = null,
    val message: String? = null
)
