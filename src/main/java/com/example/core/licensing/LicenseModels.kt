package com.example.core.licensing

data class PurchaseResult(
    val isSuccess: Boolean,
    val orderId: String? = null,
    val purchaseToken: String? = null,
    val errorMessage: String? = null
)

data class LicenseState(
    val isPro: Boolean = false,
    val isTrial: Boolean = false,
    val trialDaysRemaining: Int = 0,
    val storeType: StoreType? = null
)

object LicensingConstants {
    const val PRODUCT_ID = "shiftman_full_version"
    const val MYKET_PUBLIC_KEY = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDhh0LYGZACtEuJZO8BQ4a/sd5vphNX43wSzg+/o8JdFWq+HWWUFUeFy+LiWxh/lv+Ru3V+oo4yFC2TSIhGH9KSyoDvbH+5tR0mOapPx6d7NAJQX3IpVLOFihF8ta6QcJe9LLvNZ8RWPPt/9XNZ3OC104MjtZXk9NcZ/OLCcTxDfQIDAQAB"
}

object MyketKeys {
    const val PUBLIC_KEY = LicensingConstants.MYKET_PUBLIC_KEY
    const val PRODUCT_ID = LicensingConstants.PRODUCT_ID
}

object BazaarKeys {
    const val PRODUCT_ID = LicensingConstants.PRODUCT_ID
}
