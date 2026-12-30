package com.example.core.licensing

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.StateFlow

class PaymentManager(
    val provider: PaymentProvider
) {
    val storeType: StoreType get() = provider.storeType
    val isConnected: StateFlow<Boolean> get() = provider.isConnected

    fun initialize(context: Context) = provider.initialize(context)

    fun startPurchase(
        activity: Activity,
        productId: String = LicensingConstants.PRODUCT_ID,
        onResult: (PurchaseResult) -> Unit
    ) = provider.startPurchase(activity, productId, onResult)

    fun queryPurchases(onResult: (Boolean) -> Unit) = provider.queryPurchases(onResult)

    fun disconnect() = provider.disconnect()

    companion object {
        @Volatile
        private var instance: PaymentManager? = null

        fun getInstance(context: Context): PaymentManager {
            return instance ?: synchronized(this) {
                instance ?: PaymentManager(createFlavorPaymentProvider(context.applicationContext)).also {
                    instance = it
                }
            }
        }
    }
}
