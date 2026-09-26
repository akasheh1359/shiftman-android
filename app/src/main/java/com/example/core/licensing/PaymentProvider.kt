package com.example.core.licensing

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import androidx.activity.ComponentActivity
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import ir.cafebazaar.poolakey.request.PurchaseRequest
import ir.myket.billingclient.IabHelper

/**
 * Clean abstraction interface for Store Payment Providers (CafeBazaar & Myket).
 * Ensures zero store SDK leakage into UI and main application logic.
 */
interface PaymentProvider {
    val storeType: StoreType
    val storeDisplayName: String
    val skuFullVersion: String
    val priceToman: Int

    /**
     * Checks whether the target store application is installed on the device.
     */
    fun isStoreInstalled(context: Context): Boolean

    /**
     * Initiates purchase flow for full version lifetime license.
     */
    fun launchPurchaseFlow(context: Context, onResult: (PaymentResult) -> Unit)

    /**
     * Queries and restores existing verified purchases from store account.
     */
    fun restorePurchase(context: Context, onResult: (PaymentResult) -> Unit)
}

/**
 * Extension function to safely extract Activity from Context hierarchy.
 */
fun findActivity(context: Context): Activity? {
    var ctx = context
    while (ctx is ContextWrapper) {
        if (ctx is Activity) {
            return ctx
        }
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Production-ready Cafe Bazaar Payment Provider utilizing the official Poolakey SDK (v2.2.0).
 * Completely isolated from Myket implementation.
 */
class CafeBazaarPaymentProvider : PaymentProvider {

    override val storeType: StoreType = StoreType.CAFE_BAZAAR
    override val storeDisplayName: String = "کافه‌بازار"
    override val skuFullVersion: String = BazaarKeys.PRODUCT_ID
    override val priceToman: Int = 199000

    @Volatile
    private var paymentInstance: Payment? = null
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

        synchronized(this) {
            val existing = paymentInstance
            if (existing != null) return existing

            val config = PaymentConfiguration(
                localSecurityCheck = SecurityCheck.Enable(rsaPublicKey = BazaarKeys.PUBLIC_KEY)
            )
            val newPayment = Payment(context.applicationContext, config)
            paymentInstance = newPayment
            return newPayment
        }
    }

    private fun ensureConnection(context: Context, onReady: (Payment) -> Unit, onError: (String) -> Unit) {
        val payment = getOrCreatePayment(context)
        if (isConnected) {
            onReady(payment)
            return
        }

        payment.connect {
            connectionSucceed {
                isConnected = true
                onReady(payment)
            }
            connectionFailed { throwable ->
                isConnected = false
                onError(throwable.message ?: "اتصال به سرویس پرداخت کافه‌بازار برقرار نشد.")
            }
            disconnected {
                isConnected = false
            }
        }
    }

    override fun launchPurchaseFlow(context: Context, onResult: (PaymentResult) -> Unit) {
        val activity = findActivity(context) as? ComponentActivity
        if (activity == null) {
            onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.CAFE_BAZAAR, message = "امکان دریافت Activity مناسب برای اجرای پرداخت وجود ندارد."))
            return
        }

        ensureConnection(context, onReady = { payment ->
            val request = PurchaseRequest(
                productId = BazaarKeys.PRODUCT_ID,
                payload = "shiftneghar_bazaar_purchase"
            )

            payment.purchaseProduct(
                activity.activityResultRegistry,
                request
            ) {
                purchaseSucceed { purchaseInfo ->
                    val token = purchaseInfo.purchaseToken
                    LicenseManager.verifyPurchaseWithServer(
                        context = context,
                        store = StoreType.CAFE_BAZAAR,
                        purchaseToken = token,
                        productId = BazaarKeys.PRODUCT_ID
                    ) { verified, serverMsg ->
                        if (verified) {
                            onResult(PaymentResult(PaymentResultStatus.SUCCESS, store = StoreType.CAFE_BAZAAR, purchaseToken = token, message = "خرید نسخه کامل از کافه‌بازار با موفقیت انجام شد."))
                        } else {
                            onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.CAFE_BAZAAR, message = if (serverMsg.isNotEmpty()) serverMsg else "تأیید خرید کافه‌بازار توسط سرور رد شد."))
                        }
                    }
                }
                purchaseCanceled {
                    onResult(PaymentResult(PaymentResultStatus.CANCELLED, store = StoreType.CAFE_BAZAAR, message = "خرید توسط کاربر لغو شد."))
                }
                purchaseFailed { throwable ->
                    onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.CAFE_BAZAAR, message = throwable.message ?: "خطا در انجام خرید از کافه‌بازار."))
                }
                failedToBeginFlow { throwable ->
                    onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.CAFE_BAZAAR, message = throwable.message ?: "خطا در آغاز فرایند پرداخت کافه‌بازار."))
                }
            }
        }, onError = { errorMsg ->
            onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.CAFE_BAZAAR, message = errorMsg))
        })
    }

    override fun restorePurchase(context: Context, onResult: (PaymentResult) -> Unit) {
        ensureConnection(context, onReady = { payment ->
            payment.getPurchasedProducts {
                querySucceed { purchaseList ->
                    val match = purchaseList.firstOrNull { it.productId == BazaarKeys.PRODUCT_ID }
                    if (match != null) {
                        val token = match.purchaseToken
                        LicenseManager.verifyPurchaseWithServer(
                            context = context,
                            store = StoreType.CAFE_BAZAAR,
                            purchaseToken = token,
                            productId = BazaarKeys.PRODUCT_ID
                        ) { verified, serverMsg ->
                            if (verified) {
                                onResult(PaymentResult(PaymentResultStatus.SUCCESS, store = StoreType.CAFE_BAZAAR, purchaseToken = token, message = "خرید قبلی شما از کافه‌بازار با موفقیت بازیابی شد."))
                            } else {
                                onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.CAFE_BAZAAR, message = if (serverMsg.isNotEmpty()) serverMsg else "تأیید سروری برای بازیابی خرید کافه‌بازار ناموفق بود."))
                            }
                        }
                    } else {
                        onResult(PaymentResult(PaymentResultStatus.FAILED, store = StoreType.CAFE_BAZAAR, message = "خریدی برای این حساب کاربری در کافه‌بازار یافت نشد."))
                    }
                }
                queryFailed { throwable ->
                    onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.CAFE_BAZAAR, message = throwable.message ?: "خطا در استعلام خریدهای کافه‌بازار."))
                }
            }
        }, onError = { errorMsg ->
            onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.CAFE_BAZAAR, message = errorMsg))
        })
    }
}

/**
 * Production-ready Myket Payment Provider utilizing the official Myket Billing Client SDK.
 * Completely isolated from Cafe Bazaar / Poolakey implementation.
 */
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
        const val MYKET_REQUEST_CODE = 1002
    }

    private fun runOnMainThread(action: () -> Unit) {
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            action()
        } else {
            android.os.Handler(android.os.Looper.getMainLooper()).post(action)
        }
    }

    override fun isStoreInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo("ir.mservices.market", 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun initialize(context: Context, onResult: (Boolean, String?) -> Unit) {
        if (isSetupDone && iabHelper != null) {
            Log.d("ShiftNeghar_Myket", "Myket IabHelper already initialized successfully.")
            runOnMainThread { onResult(true, null) }
            return
        }

        try {
            if (iabHelper == null) {
                Log.d("ShiftNeghar_Myket", "Instantiating new IabHelper for Myket...")
                iabHelper = IabHelper(context.applicationContext, MyketKeys.PUBLIC_KEY)
                iabHelper?.enableDebugLogging(false)
            }

            Log.d("ShiftNeghar_Myket", "Starting Myket IabHelper setup...")
            iabHelper?.startSetup { result ->
                if (result != null && result.isSuccess) {
                    Log.d("ShiftNeghar_Myket", "Myket IabHelper setup completed successfully.")
                    isSetupDone = true
                    runOnMainThread { onResult(true, null) }
                } else {
                    Log.e("ShiftNeghar_Myket", "Myket IabHelper setup failed: ${result?.message}")
                    try { iabHelper?.dispose() } catch (e: Exception) { /* ignore cleanup */ }
                    iabHelper = null
                    isSetupDone = false
                    runOnMainThread { onResult(false, result?.message ?: "خطا در راه اندازی پرداخت درون برنامه‌ای مایکت") }
                }
            }
        } catch (e: Exception) {
            Log.e("ShiftNeghar_Myket", "Exception during Myket initialize", e)
            try { iabHelper?.dispose() } catch (ex: Exception) { /* ignore */ }
            iabHelper = null
            isSetupDone = false
            runOnMainThread { onResult(false, e.message ?: "استثنا در راه اندازی مایکت") }
        }
    }

    override fun launchPurchaseFlow(context: Context, onResult: (PaymentResult) -> Unit) {
        Log.d("ShiftNeghar_Myket", "launchPurchaseFlow triggered for Myket.")
        val activity = findActivity(context)
        if (activity == null) {
            Log.e("ShiftNeghar_Myket", "Activity context not found for launchPurchaseFlow.")
            runOnMainThread {
                onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.MYKET, message = "امکان دریافت Activity مناسب برای مایکت وجود ندارد."))
            }
            return
        }

        initialize(context) { success, errorMsg ->
            if (!success || iabHelper == null) {
                Log.e("ShiftNeghar_Myket", "Myket initialization failed before launchPurchaseFlow: $errorMsg")
                runOnMainThread {
                    onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.MYKET, message = errorMsg ?: "ارتباط با مایکت برقرار نشد."))
                }
                return@initialize
            }

            try {
                Log.d("ShiftNeghar_Myket", "Executing launchPurchaseFlow for product: ${MyketKeys.PRODUCT_ID}")
                iabHelper?.launchPurchaseFlow(
                    activity,
                    MyketKeys.PRODUCT_ID,
                    IabHelper.OnIabPurchaseFinishedListener { result, purchase ->
                        Log.d("ShiftNeghar_Myket", "Purchase finished listener: response=${result?.response}, isSuccess=${result?.isSuccess}, message=${result?.message}")
                        if (result != null && result.isSuccess && purchase != null) {
                            val token = purchase.token ?: ""
                            val originalJson = purchase.originalJson ?: ""
                            val signature = purchase.signature ?: ""
                            Log.d("ShiftNeghar_Myket", "Purchase succeeded. Token len=${token.length}, hasJson=${originalJson.isNotEmpty()}, hasSig=${signature.isNotEmpty()}")

                            LicenseManager.verifyPurchaseWithServer(
                                context = context,
                                store = StoreType.MYKET,
                                purchaseToken = token,
                                productId = MyketKeys.PRODUCT_ID,
                                originalJson = originalJson,
                                signature = signature
                            ) { verified, serverMsg ->
                                Log.d("ShiftNeghar_Myket", "Server verification callback: verified=$verified, msg=$serverMsg")
                                runOnMainThread {
                                    if (verified) {
                                        onResult(PaymentResult(PaymentResultStatus.SUCCESS, store = StoreType.MYKET, purchaseToken = token, message = "خرید نسخه کامل از مایکت با موفقیت انجام شد."))
                                    } else {
                                        onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.MYKET, message = if (serverMsg.isNotEmpty()) serverMsg else "تأیید خرید مایکت توسط سرور رد شد."))
                                    }
                                }
                            }
                        } else if (result != null && result.response == IabHelper.BILLING_RESPONSE_RESULT_USER_CANCELED) {
                            Log.d("ShiftNeghar_Myket", "Purchase flow canceled by user.")
                            runOnMainThread {
                                onResult(PaymentResult(PaymentResultStatus.CANCELLED, store = StoreType.MYKET, message = "خرید توسط کاربر لغو شد."))
                            }
                        } else if (result != null && result.response == IabHelper.BILLING_RESPONSE_RESULT_ITEM_ALREADY_OWNED) {
                            Log.d("ShiftNeghar_Myket", "Item already owned in Myket. Initiating restorePurchase...")
                            restorePurchase(context, onResult)
                        } else {
                            Log.e("ShiftNeghar_Myket", "Purchase flow failed: ${result?.message}")
                            runOnMainThread {
                                onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.MYKET, message = result?.message ?: "خطا در فرآیند خرید مایکت."))
                            }
                        }
                    },
                    "shiftneghar_myket_purchase"
                )
            } catch (e: Exception) {
                Log.e("ShiftNeghar_Myket", "Exception in launchPurchaseFlow", e)
                runOnMainThread {
                    onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.MYKET, message = e.message ?: "استثنا در اجرای فرایند خرید مایکت."))
                }
            }
        }
    }

    override fun restorePurchase(context: Context, onResult: (PaymentResult) -> Unit) {
        Log.d("ShiftNeghar_Myket", "restorePurchase triggered for Myket.")
        initialize(context) { success, errorMsg ->
            if (!success || iabHelper == null) {
                Log.e("ShiftNeghar_Myket", "Initialization failed before restorePurchase: $errorMsg")
                runOnMainThread {
                    onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.MYKET, message = errorMsg ?: "ارتباط با مایکت برقرار نشد."))
                }
                return@initialize
            }

            try {
                Log.d("ShiftNeghar_Myket", "Querying Myket inventory async...")
                iabHelper?.queryInventoryAsync(true, IabHelper.QueryInventoryFinishedListener { result, inventory ->
                    Log.d("ShiftNeghar_Myket", "Inventory query callback: isSuccess=${result?.isSuccess}, message=${result?.message}")
                    if (result != null && result.isSuccess && inventory != null) {
                        val purchase = inventory.getPurchase(MyketKeys.PRODUCT_ID)
                        Log.d("ShiftNeghar_Myket", "Purchase found in Myket inventory: ${purchase != null}")
                        if (purchase != null) {
                            val token = purchase.token ?: ""
                            val originalJson = purchase.originalJson ?: ""
                            val signature = purchase.signature ?: ""

                            LicenseManager.verifyPurchaseWithServer(
                                context = context,
                                store = StoreType.MYKET,
                                purchaseToken = token,
                                productId = MyketKeys.PRODUCT_ID,
                                originalJson = originalJson,
                                signature = signature
                            ) { verified, serverMsg ->
                                Log.d("ShiftNeghar_Myket", "Restore server verification callback: verified=$verified, msg=$serverMsg")
                                runOnMainThread {
                                    if (verified) {
                                        onResult(PaymentResult(PaymentResultStatus.SUCCESS, store = StoreType.MYKET, purchaseToken = token, message = "خرید قبلی شما از مایکت با موفقیت بازیابی شد."))
                                    } else {
                                        onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.MYKET, message = if (serverMsg.isNotEmpty()) serverMsg else "تأیید سروری برای بازیابی خرید مایکت ناموفق بود."))
                                    }
                                }
                            }
                        } else {
                            runOnMainThread {
                                onResult(PaymentResult(PaymentResultStatus.FAILED, store = StoreType.MYKET, message = "خریدی برای این حساب کاربری در مایکت یافت نشد."))
                            }
                        }
                    } else {
                        runOnMainThread {
                            onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.MYKET, message = result?.message ?: "خطا در استعلام خریدهای مایکت."))
                        }
                    }
                })
            } catch (e: Exception) {
                Log.e("ShiftNeghar_Myket", "Exception in restorePurchase", e)
                runOnMainThread {
                    onResult(PaymentResult(PaymentResultStatus.ERROR, store = StoreType.MYKET, message = e.message ?: "استثنا در استعلام خریدهای مایکت."))
                }
            }
        }
    }

    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        return false
    }
}
