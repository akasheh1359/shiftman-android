package com.example.core.licensing

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import ir.myket.billingclient.IabHelper
import ir.myket.billingclient.util.IabResult
import ir.myket.billingclient.util.Purchase

class MyketPaymentProvider : PaymentProvider {
    override val storeType: StoreType = StoreType.MYKET
    override val storeDisplayName: String = "مایکت"
    override val skuFullVersion: String = MyketKeys.PRODUCT_ID
    override val priceToman: Int = 199000

    @Volatile
    private var iabHelper: IabHelper? = null
    @Volatile
    private var isSetupDone: Boolean = false

    companion object {
        private const val TAG = "MyketPayment"
    }

    override fun isStoreInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo("ir.mservices.market", 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun ensureSetup(context: Context, onReady: (IabHelper) -> Unit, onError: (String) -> Unit) {
        val helper = iabHelper
        if (helper != null && isSetupDone) {
            onReady(helper)
            return
        }

        try {
            val newHelper = IabHelper(context.applicationContext, MyketKeys.PUBLIC_KEY)
            newHelper.enableDebugLogging(BuildConfig.DEBUG)
            iabHelper = newHelper

            newHelper.startSetup { result ->
                if (result != null && result.isSuccess) {
                    isSetupDone = true
                    Log.d(TAG, "Myket billing setup successful")
                    onReady(newHelper)
                } else {
                    isSetupDone = false
                    val msg = result?.message ?: "راه‌اندازی سیستم پرداخت مایکت ناموفق بود."
                    Log.e(TAG, "Myket setup failed: $msg")
                    try {
                        newHelper.dispose()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error disposing helper", e)
                    }
                    iabHelper = null
                    onError(msg)
                }
            }
        } catch (e: Exception) {
            isSetupDone = false
            iabHelper = null
            val msg = e.message ?: "خطا در راه‌اندازی مایکت"
            Log.e(TAG, msg, e)
            onError(msg)
        }
    }

    override fun launchPurchaseFlow(context: Context, onResult: (PaymentResult) -> Unit) {
        val activity = findActivity(context)
        if (activity == null) {
            onResult(PaymentResult(PaymentResultStatus.ERROR, storeType, null, "اکتیویتی برنامه یافت نشد."))
            return
        }

        ensureSetup(
            context,
            onReady = { helper ->
                try {
                    val purchaseListener = IabHelper.OnIabPurchaseFinishedListener { result: IabResult?, purchase: Purchase? ->
                        try {
                            if (result != null && result.isSuccess && purchase != null) {
                                val token = purchase.token ?: ""
                                Log.d(TAG, "Myket purchase succeeded: orderId=${purchase.orderId}, token=$token")
                                LicenseManager.verifyPurchaseWithServer(
                                    context = context.applicationContext,
                                    store = storeType,
                                    purchaseToken = token,
                                    productId = skuFullVersion,
                                    originalJson = purchase.originalJson ?: "",
                                    signature = purchase.signature ?: ""
                                ) { isVerified, verifyMsg ->
                                    val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
                                    mainHandler.post {
                                        try {
                                            if (isVerified) {
                                                onResult(
                                                    PaymentResult(
                                                        status = PaymentResultStatus.SUCCESS,
                                                        store = storeType,
                                                        purchaseToken = token,
                                                        message = "خرید نسخه کامل از مایکت با موفقیت انجام شد."
                                                    )
                                                )
                                            } else {
                                                onResult(
                                                    PaymentResult(
                                                        status = PaymentResultStatus.ERROR,
                                                        store = storeType,
                                                        purchaseToken = token,
                                                        message = verifyMsg ?: "تأیید خرید با سرور ناموفق بود."
                                                    )
                                                )
                                            }
                                        } catch (t: Throwable) {
                                            Log.e(TAG, "Error executing purchase verify onResult", t)
                                        }
                                    }
                                }
                            } else {
                                val response = result?.response ?: -1
                                val msg = result?.message ?: "خرید با خطا مواجه شد."
                                Log.e(TAG, "Myket purchase failed: response=$response, msg=$msg")
                                val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
                                mainHandler.post {
                                    try {
                                        when (response) {
                                            IabHelper.IABHELPER_USER_CANCELLED, IabHelper.BILLING_RESPONSE_RESULT_USER_CANCELED -> {
                                                onResult(PaymentResult(PaymentResultStatus.CANCELLED, storeType, null, "خرید توسط کاربر لغو شد."))
                                            }
                                            IabHelper.BILLING_RESPONSE_RESULT_ITEM_ALREADY_OWNED -> {
                                                restorePurchase(context, onResult)
                                            }
                                            else -> {
                                                onResult(PaymentResult(PaymentResultStatus.FAILED, storeType, null, msg))
                                            }
                                        }
                                    } catch (t: Throwable) {
                                        Log.e(TAG, "Error executing failure onResult", t)
                                    }
                                }
                            }
                        } catch (t: Throwable) {
                            Log.e(TAG, "Exception in Myket purchaseListener", t)
                            val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
                            mainHandler.post {
                                try {
                                    onResult(PaymentResult(PaymentResultStatus.ERROR, storeType, null, t.message ?: "خطا در پردازش نتیجه خرید"))
                                } catch (e: Throwable) {
                                    Log.e(TAG, "Error executing fallback onResult", e)
                                }
                            }
                        }
                    }

                    helper.launchPurchaseFlow(
                        activity,
                        skuFullVersion,
                        purchaseListener,
                        "shiftman_myket_payload_${System.currentTimeMillis()}"
                    )
                } catch (e: Exception) {
                    val msg = e.message ?: "خطای غیرمنتظره در آغاز خرید مایکت"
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
        ensureSetup(
            context,
            onReady = { helper ->
                try {
                    helper.queryInventoryAsync { result, inventory ->
                        if (result != null && result.isSuccess && inventory != null) {
                            if (inventory.hasPurchase(skuFullVersion)) {
                                val purchase = inventory.getPurchase(skuFullVersion)
                                val token = purchase?.token ?: ""
                                val orderId = purchase?.orderId
                                Log.d(TAG, "Found existing Myket purchase: token=$token, orderId=$orderId")
                                LicenseManager.verifyPurchaseWithServer(
                                    context = context,
                                    store = storeType,
                                    purchaseToken = token,
                                    productId = skuFullVersion,
                                    originalJson = purchase?.originalJson ?: "",
                                    signature = purchase?.signature ?: ""
                                ) { isVerified, verifyMsg ->
                                    if (isVerified) {
                                        onResult(
                                            PaymentResult(
                                                status = PaymentResultStatus.SUCCESS,
                                                store = storeType,
                                                purchaseToken = token,
                                                message = "خرید قبلی شما از مایکت بازیابی و فعال گردید."
                                            )
                                        )
                                    } else {
                                        onResult(
                                            PaymentResult(
                                                status = PaymentResultStatus.ERROR,
                                                store = storeType,
                                                purchaseToken = token,
                                                message = verifyMsg ?: "تأیید بازیابی خرید مایکت ناموفق بود."
                                            )
                                        )
                                    }
                                }
                            } else {
                                Log.d(TAG, "No active purchase found in Myket account")
                                onResult(PaymentResult(PaymentResultStatus.FAILED, storeType, null, "خریدی برای این حساب در مایکت ثبت نشده است."))
                            }
                        } else {
                            val msg = result?.message ?: "استعلام خریدهای مایکت با خطا مواجه شد."
                            Log.e(TAG, msg)
                            onResult(PaymentResult(PaymentResultStatus.ERROR, storeType, null, msg))
                        }
                    }
                } catch (e: Exception) {
                    val msg = e.message ?: "خطا در استعلام خرید مایکت"
                    Log.e(TAG, msg, e)
                    onResult(PaymentResult(PaymentResultStatus.ERROR, storeType, null, msg))
                }
            },
            onError = { errorMsg ->
                onResult(PaymentResult(PaymentResultStatus.FAILED, storeType, null, errorMsg))
            }
        )
    }

    override fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        return false
    }
}
