package com.example.core.licensing

import android.content.Intent

object PaymentManager {
    private val providers: Map<StoreType, PaymentProvider> by lazy {
        createFlavorPaymentProviders()
    }

    fun getProvider(store: StoreType): PaymentProvider? {
        return providers[store]
    }

    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        for (provider in providers.values) {
            if (provider.handleActivityResult(requestCode, resultCode, data)) {
                return true
            }
        }
        return false
    }
}
