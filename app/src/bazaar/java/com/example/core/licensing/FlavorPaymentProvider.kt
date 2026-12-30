package com.example.core.licensing

fun createFlavorPaymentProviders(): Map<StoreType, PaymentProvider> {
    return mapOf(
        StoreType.CAFE_BAZAAR to CafeBazaarPaymentProvider(),
        StoreType.MYKET to DisabledPaymentProvider(StoreType.MYKET, "مایکت")
    )
}
