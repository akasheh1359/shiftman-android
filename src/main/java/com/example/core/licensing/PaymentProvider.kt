package com.example.core.licensing

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.StateFlow

interface PaymentProvider {
    val storeType: StoreType
    val isConnected: StateFlow<Boolean>

    fun initialize(context: Context)
    fun startPurchase(activity: Activity, productId: String = LicensingConstants.PRODUCT_ID, onResult: (PurchaseResult) -> Unit)
    fun queryPurchases(onResult: (Boolean) -> Unit)
    fun disconnect()
}
