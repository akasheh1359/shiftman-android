package com.example.core.licensing

import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import ir.cafebazaar.poolakey.Connection
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import ir.cafebazaar.poolakey.request.PurchaseRequest

class CafeBazaarPaymentProvider : PaymentProvider {
    override val storeType: StoreType = StoreType.CAFE_BAZAAR
    override val storeDisplayName: String = "کافه‌بازار"
    override val skuFullVersion: String = BazaarKeys.PRODUCT_ID
    override val priceToman: Int = 199000

    @Volatile
    private var paymentInstance: Payment? = null
    @Volatile
    private var connection: Connection? = null
    @Volatile
    private var isConnected: Boolean = false

    override fun isStoreInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo("com.farsitel.bazaar", 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun getOrCreatePayment(context: Context): Payment {
        val current = paymentInstance
        if (current != null) return current

        return synchronized(this) {
            paymentInstance ?: run {
                val config = PaymentConfiguration(
                    localSecurityCheck = SecurityCheck.Disable
                )
                val newPayment = Payment(context.applicationContext, config)
                paymentInstance = newPayment
                newPayment
            }
        }
    }

    private fun ensureConnection(context: Context, onReady: (Payment) -> Unit, onError: (String) -> Unit) {
        val payment = getOrCreatePayment(context)
        if (isConnected) {
            onReady(payment)
            return
        }

        try {
            connection?.disconnect()
            connection = payment.connect {
                connectionSucceed {
                    isConnected = true
                    Log.d(TAG, "Connected to Cafe Bazaar Poolakey successfully")
                    onReady(payment)
                }
                connectionFailed { throwable ->
                    isConnected = false
                    val errorMsg = throwable.message ?: "اتصال به بازار برقرار نشد. لطفاً کافه‌بازار را به‌روزرسانی کنید."
                    Log.e(TAG, "Failed to connect to Cafe Bazaar: $errorMsg", throwable)
                    onError(errorMsg)
                }
                disconnected {
                    isConnected = false
                    Log.d(TAG, "Disconnected from Cafe Bazaar")
                }
            }
        } catch (e: Exception) {
            isConnected = false
            val msg = e.message ?: "خطای اتصال به کافه‌بازار"
            Log.e(TAG, msg, e)
            onError(msg)
        }
    }

    override fun launchPurchaseFlow(context: Context, onResult: (PaymentResult) -> Unit) {
        val activity = findActivity(context) as? ComponentActivity
        if (activity == null) {
            onResult(PaymentResult(PaymentResultStatus.ERROR, storeType, null, "امکان دریافت Activity مناسب برای اجرای پرداخت وجود ندارد."))
            return
        }

        ensureConnection(
            context,
            onReady = { payment ->
                try {
                    val request = PurchaseRequest(
                        productId = skuFullVersion,
                        payload = "shiftman_bazaar_payload_${System.currentTimeMillis()}"
                    )
                    payment.purchaseProduct(
                        registry = activity.activityResultRegistry,
                        request = request
                    ) {
                        purchaseFlowBegan {
                            Log.d(TAG, "Cafe Bazaar purchase flow began")
                        }
                        failedToBeginFlow { throwable ->
                            val msg = throwable.message ?: "شروع فرآیند خرید ناموفق بود."
                            Log.e(TAG, "Failed to begin purchase flow: $msg", throwable)
                            onResult(PaymentResult(PaymentResultStatus.FAILED, storeType, null, msg))
                        }
                        purchaseSucceed { entity ->
                            Log.d(TAG, "Purchase succeeded: orderId=${entity.orderId}, token=${entity.purchaseToken}")
                            LicenseManager.verifyPurchaseWithServer(
                                context = context,
                                store = storeType,
                                purchaseToken = entity.purchaseToken,
                                productId = skuFullVersion,
                                originalJson = entity.originalJson,
                                signature = entity.dataSignature
                            ) { isVerified, verifyMsg ->
                                if (isVerified) {
                                    onResult(
                                        PaymentResult(
                                            status = PaymentResultStatus.SUCCESS,
                                            store = storeType,
                                            purchaseToken = entity.purchaseToken,
                                            message = "خرید نسخه کامل با موفقیت انجام شد."
                                        )
                                    )
                                } else {
                                    onResult(
                                        PaymentResult(
                                            status = PaymentResultStatus.ERROR,
                                            store = storeType,
                                            purchaseToken = entity.purchaseToken,
                                            message = verifyMsg ?: "تأیید خرید با سرور ناموفق بود."
                                        )
                                    )
                                }
                            }
                        }
                        purchaseCanceled {
                            Log.d(TAG, "Purchase canceled by user")
                            onResult(PaymentResult(PaymentResultStatus.CANCELLED, storeType, null, "خرید توسط کاربر لغو شد."))
                        }
                        purchaseFailed { throwable ->
                            val msg = throwable.message ?: "فرآیند خرید با خطا مواجه شد."
                            Log.e(TAG, "Purchase failed: $msg", throwable)
                            onResult(PaymentResult(PaymentResultStatus.FAILED, storeType, null, msg))
                        }
                    }
                } catch (e: Exception) {
                    val msg = e.message ?: "خطای غیرمنتظره در آغاز خرید کافه‌بازار"
                    Log.e(TAG, msg, e)
                    onResult(PaymentResult(PaymentResultStatus.ERROR, storeType, null, msg))
                }
            },
            onError = { errorMsg ->
                onResult(PaymentResult(PaymentResultStatus.FAILED, storeType, null, errorMsg))
            }
        )
    }

    override fun restorePurchase(context: Context, onResult: (PaymentResult) -> Unit) {
        ensureConnection(
            context,
            onReady = { payment ->
                try {
                    payment.getPurchasedProducts {
                        querySucceed { purchasedList ->
                            val matchedPurchase = purchasedList.firstOrNull { it.productId == skuFullVersion }
                            if (matchedPurchase != null) {
                                Log.d(TAG, "Found existing purchase: token=${matchedPurchase.purchaseToken}")
                                LicenseManager.verifyPurchaseWithServer(
                                    context = context,
                                    store = storeType,
                                    purchaseToken = matchedPurchase.purchaseToken,
                                    productId = skuFullVersion,
                                    originalJson = matchedPurchase.originalJson,
                                    signature = matchedPurchase.dataSignature
                                ) { isVerified, verifyMsg ->
                                    if (isVerified) {
                                        onResult(
                                            PaymentResult(
                                                status = PaymentResultStatus.SUCCESS,
                                                store = storeType,
                                                purchaseToken = matchedPurchase.purchaseToken,
                                                message = "خرید قبلی شما از کافه‌بازار بازیابی و فعال گردید."
                                            )
                                        )
                                    } else {
                                        onResult(
                                            PaymentResult(
                                                status = PaymentResultStatus.ERROR,
                                                store = storeType,
                                                purchaseToken = matchedPurchase.purchaseToken,
                                                message = verifyMsg ?: "تأیید بازیابی خرید ناموفق بود."
                                            )
                                        )
                                    }
                                }
                            } else {
                                Log.d(TAG, "No active purchase found in Cafe Bazaar account")
                                onResult(PaymentResult(PaymentResultStatus.FAILED, storeType, null, "خریدی برای این حساب در کافه‌بازار ثبت نشده است."))
                            }
                        }
                        queryFailed { throwable ->
                            val msg = throwable.message ?: "خطا در استعلام خریدهای کافه‌بازار"
                            Log.e(TAG, msg, throwable)
                            onResult(PaymentResult(PaymentResultStatus.ERROR, storeType, null, msg))
                        }
                    }
                } catch (e: Exception) {
                    val msg = e.message ?: "خطا در بازیابی خرید"
                    Log.e(TAG, msg, e)
                    onResult(PaymentResult(PaymentResultStatus.ERROR, storeType, null, msg))
                }
            },
            onError = { errorMsg ->
                onResult(PaymentResult(PaymentResultStatus.FAILED, storeType, null, errorMsg))
            }
        )
    }

    companion object {
        private const val TAG = "CafeBazaarPayment"
    }
}
