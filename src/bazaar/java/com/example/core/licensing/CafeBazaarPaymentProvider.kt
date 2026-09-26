package com.example.core.licensing

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultRegistryOwner
import ir.cafebazaar.poolakey.Connection
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import ir.cafebazaar.poolakey.request.PurchaseRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CafeBazaarPaymentProvider(private val context: Context) : PaymentProvider {
    override val storeType: StoreType = StoreType.CAFE_BAZAAR
    private val _isConnected = MutableStateFlow(false)
    override val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val payment: Payment by lazy {
        Payment(
            context = context,
            config = PaymentConfiguration(
                localSecurityCheck = SecurityCheck.Disable
            )
        )
    }
    private var connection: Connection? = null

    init {
        initialize(context)
    }

    override fun initialize(context: Context) {
        try {
            connection?.disconnect()
            connection = payment.connect {
                connectionSucceed {
                    _isConnected.value = true
                    Log.d(TAG, "CafeBazaar connected successfully")
                }
                connectionFailed { throwable ->
                    _isConnected.value = false
                    Log.e(TAG, "CafeBazaar connection failed: ${throwable.message}")
                }
                disconnected {
                    _isConnected.value = false
                    Log.d(TAG, "CafeBazaar disconnected")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing CafeBazaar payment", e)
            _isConnected.value = false
        }
    }

    override fun startPurchase(
        activity: Activity,
        productId: String,
        onResult: (PurchaseResult) -> Unit
    ) {
        val registryOwner = activity as? ActivityResultRegistryOwner
        if (registryOwner == null) {
            onResult(PurchaseResult(isSuccess = false, errorMessage = "Activity is not ActivityResultRegistryOwner"))
            return
        }

        val request = PurchaseRequest(
            productId = productId,
            payload = "shiftman_payload"
        )

        try {
            payment.purchaseProduct(
                registry = registryOwner.activityResultRegistry,
                request = request
            ) {
                purchaseFlowBegan {
                    Log.d(TAG, "Purchase flow started")
                }
                failedToBeginFlow { throwable ->
                    Log.e(TAG, "Failed to begin purchase flow: ${throwable.message}")
                    onResult(PurchaseResult(isSuccess = false, errorMessage = throwable.message))
                }
                purchaseSucceed { entity ->
                    Log.d(TAG, "Purchase succeeded: ${entity.orderId}")
                    onResult(
                        PurchaseResult(
                            isSuccess = true,
                            orderId = entity.orderId,
                            purchaseToken = entity.purchaseToken
                        )
                    )
                }
                purchaseCanceled {
                    Log.d(TAG, "Purchase canceled by user")
                    onResult(PurchaseResult(isSuccess = false, errorMessage = "Purchase cancelled"))
                }
                purchaseFailed { throwable ->
                    Log.e(TAG, "Purchase failed: ${throwable.message}")
                    onResult(PurchaseResult(isSuccess = false, errorMessage = throwable.message))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during purchaseProduct", e)
            onResult(PurchaseResult(isSuccess = false, errorMessage = e.message ?: "Failed to start purchase flow"))
        }
    }

    override fun queryPurchases(onResult: (Boolean) -> Unit) {
        try {
            payment.getPurchasedProducts {
                querySucceed { list ->
                    val hasPurchased = list.any { it.productId == LicensingConstants.PRODUCT_ID }
                    onResult(hasPurchased)
                }
                queryFailed { throwable ->
                    Log.e(TAG, "Query purchases failed: ${throwable.message}")
                    onResult(false)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception querying purchases", e)
            onResult(false)
        }
    }

    override fun disconnect() {
        try {
            connection?.disconnect()
        } catch (e: Exception) {
            Log.e(TAG, "Error disconnecting CafeBazaar", e)
        }
        connection = null
        _isConnected.value = false
    }

    companion object {
        private const val TAG = "CafeBazaarPayment"
    }
}
