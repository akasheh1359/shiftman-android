package com.example.core.licensing

import android.app.Activity
import android.content.Context
import android.util.Log
import ir.myket.billingclient.IabHelper
import ir.myket.billingclient.util.IabResult
import ir.myket.billingclient.util.Purchase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MyketPaymentProvider(private val context: Context) : PaymentProvider {
    override val storeType: StoreType = StoreType.MYKET
    private val _isConnected = MutableStateFlow(false)
    override val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private var iabHelper: IabHelper? = null

    init {
        initialize(context)
    }

    override fun initialize(context: Context) {
        if (iabHelper != null) return
        try {
            val helper = IabHelper(context, LicensingConstants.MYKET_PUBLIC_KEY)
            iabHelper = helper
            helper.startSetup { result ->
                if (result != null && result.isSuccess) {
                    _isConnected.value = true
                    Log.d(TAG, "Myket billing setup successful")
                } else {
                    _isConnected.value = false
                    Log.e(TAG, "Myket billing setup failed: ${result?.message}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing Myket billing", e)
            _isConnected.value = false
        }
    }

    override fun startPurchase(
        activity: Activity,
        productId: String,
        onResult: (PurchaseResult) -> Unit
    ) {
        val helper = iabHelper
        if (helper == null || !_isConnected.value) {
            onResult(PurchaseResult(isSuccess = false, errorMessage = "Billing service not connected"))
            return
        }
        try {
            helper.launchPurchaseFlow(
                activity,
                productId,
                { result: IabResult?, purchase: Purchase? ->
                    if (result != null && result.isSuccess && purchase != null) {
                        Log.d(TAG, "Myket purchase succeeded: ${purchase.orderId}")
                        onResult(
                            PurchaseResult(
                                isSuccess = true,
                                orderId = purchase.orderId,
                                purchaseToken = purchase.token
                            )
                        )
                    } else {
                        val errorMsg = result?.message ?: "Purchase failed"
                        Log.e(TAG, "Myket purchase failed: $errorMsg")
                        onResult(
                            PurchaseResult(
                                isSuccess = false,
                                errorMessage = errorMsg
                            )
                        )
                    }
                },
                "shiftman_payload"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Exception during launchPurchaseFlow", e)
            onResult(PurchaseResult(isSuccess = false, errorMessage = e.message ?: "Failed to start purchase flow"))
        }
    }

    override fun queryPurchases(onResult: (Boolean) -> Unit) {
        val helper = iabHelper
        if (helper == null || !_isConnected.value) {
            onResult(false)
            return
        }
        try {
            helper.queryInventoryAsync { result, inventory ->
                if (result != null && result.isSuccess && inventory != null) {
                    val hasPurchased = inventory.hasPurchase(LicensingConstants.PRODUCT_ID)
                    Log.d(TAG, "Myket query purchases: hasPurchased=$hasPurchased")
                    onResult(hasPurchased)
                } else {
                    Log.e(TAG, "Myket query inventory failed: ${result?.message}")
                    onResult(false)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception querying Myket inventory", e)
            onResult(false)
        }
    }

    override fun disconnect() {
        try {
            iabHelper?.dispose()
        } catch (e: Exception) {
            Log.e(TAG, "Error disposing Myket helper", e)
        }
        iabHelper = null
        _isConnected.value = false
    }

    companion object {
        private const val TAG = "MyketPayment"
    }
}
