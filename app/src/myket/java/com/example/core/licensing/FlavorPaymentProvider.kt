package com.example.core.licensing

fun createFlavorPaymentProviders(): Map<StoreType, PaymentProvider> {
    return mapOf(
        StoreType.MYKET to MyketPaymentProvider(),
        StoreType.CAFE_BAZAAR to DisabledPaymentProvider(StoreType.CAFE_BAZAAR, "کافه‌بازار")
    )
}
