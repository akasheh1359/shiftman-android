package com.example.core.licensing

import android.content.Context

fun createFlavorPaymentProvider(context: Context): PaymentProvider {
    return CafeBazaarPaymentProvider(context)
}
