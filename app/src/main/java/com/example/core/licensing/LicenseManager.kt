package com.example.core.licensing

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.BuildConfig
import java.util.UUID
import java.util.concurrent.Executors
import java.net.HttpURLConnection
import java.net.URL
import android.os.Handler
import android.os.Looper
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Central License & Trial Manager for Shift Negar (شیفت‌نگار).
 *
 * Architecture Highlights:
 * - 30-Day Full Unrestricted Trial for new installations.
 * - Store-Agnostic Licensing (CafeBazaar & Myket integration ready).
 * - Offline-First Execution (Works 100% offline; syncs when online).
 * - Anti-Clock-Tampering Protection (Tracks maximum observed system time).
 * - Safe Installation ID (UUID-based; no sensitive hardware identifiers).
 * - Data Preserving Guarantee (Trial expiration never deletes or alters user data/shifts).
 */
object LicenseManager {

    private const val PREFS_NAME = "shift_negar_licensing_prefs"

    private const val KEY_INSTALLATION_ID = "key_installation_id"
    private const val KEY_TRIAL_STARTED_AT = "key_trial_started_at"
    private const val KEY_TRIAL_EXPIRES_AT = "key_trial_expires_at"
    private const val KEY_LAST_KNOWN_TIME = "key_last_known_time"
    private const val KEY_LAST_SERVER_SYNC_TIME = "key_last_server_sync_time"
    private const val KEY_IS_PENDING_SYNC = "key_is_pending_sync"
    private const val KEY_IS_PRO_PURCHASED = "key_is_pro_purchased"
    private const val KEY_PURCHASE_STORE = "key_purchase_store"
    private const val KEY_PURCHASE_TOKEN = "key_purchase_token"

    /** 30 Days in Milliseconds: 30 * 24 * 60 * 60 * 1000 = 2,592,000,000 ms */
    const val TRIAL_DURATION_MS: Long = 30L * 24L * 60L * 60L * 1000L

    private val executor = Executors.newSingleThreadExecutor()

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Indicates whether the app is compiled in DEBUG mode.
     */
    val isDebugBuild: Boolean
        get() = BuildConfig.DEBUG || BuildConfig.IS_DEVELOPER_DEBUG

    /**
     * Indicates whether this is an official commercial RELEASE build.
     */
    val isCommercialRelease: Boolean
        get() = !isDebugBuild && BuildConfig.IS_COMMERCIAL_RELEASE

    /**
     * Retrieves or generates a secure, anonymous installation UUID.
     * Complies strictly with Android privacy guidelines (no IMEI, MAC, or Serial Number).
     */
    fun getInstallationId(context: Context): String {
        val prefs = getPrefs(context)
        var installId = prefs.getString(KEY_INSTALLATION_ID, null)
        if (installId.isNull_or_blank()) {
            val newId = UUID.randomUUID().toString()
            prefs.edit().putString(KEY_INSTALLATION_ID, newId).apply()
            return newId
        }
        return installId!!
    }

    private fun String?.isNull_or_blank(): Boolean {
        return this == null || this.trim().isEmpty()
    }

    /**
     * Evaluates current License State with Anti-Clock-Tampering protection.
     */
    fun getLicenseInfo(context: Context): LicenseInfo {
        val prefs = getPrefs(context)
        val installId = getInstallationId(context)
        val isProPurchased = prefs.getBoolean(KEY_IS_PRO_PURCHASED, false) || AppBillingManager.isPurchaseVerified(context)

        if (isProPurchased) {
            val storeStr = prefs.getString(KEY_PURCHASE_STORE, StoreType.CAFE_BAZAAR.name)
            val storeType = try { StoreType.valueOf(storeStr ?: StoreType.CAFE_BAZAAR.name) } catch (e: Exception) { StoreType.CAFE_BAZAAR }
            val token = prefs.getString(KEY_PURCHASE_TOKEN, "")
            return LicenseInfo(
                state = LicenseState.PRO,
                daysRemaining = 9999,
                trialStartedAt = prefs.getLong(KEY_TRIAL_STARTED_AT, System.currentTimeMillis()),
                trialExpiresAt = prefs.getLong(KEY_TRIAL_EXPIRES_AT, System.currentTimeMillis() + TRIAL_DURATION_MS),
                purchaseStore = storeType,
                purchaseToken = token,
                installationId = installId
            )
        }

        val currentTime = System.currentTimeMillis()
        var trialStartedAt = prefs.getLong(KEY_TRIAL_STARTED_AT, 0L)
        var trialExpiresAt = prefs.getLong(KEY_TRIAL_EXPIRES_AT, 0L)
        var lastKnownTime = prefs.getLong(KEY_LAST_KNOWN_TIME, 0L)
        var isPendingSync = prefs.getBoolean(KEY_IS_PENDING_SYNC, true)

        // First launch initialization without server sync:
        // Do NOT anchor trial start time using local device clock!
        // Keep state in TRIAL_PENDING_SYNC until server time is received via syncTrialWithServer.
        if (trialStartedAt == 0L) {
            return LicenseInfo(
                state = LicenseState.TRIAL_PENDING_SYNC,
                daysRemaining = 30,
                trialStartedAt = 0L,
                trialExpiresAt = 0L,
                installationId = installId,
                isClockSuspicious = false,
                isPendingSync = true
            )
        }

        // Clock Tampering Check: If device system clock went backwards by more than 5 minutes
        var isClockSuspicious = false
        var effectiveTime = currentTime
        if (currentTime < lastKnownTime - 300_000L) {
            isClockSuspicious = true
            // Use maximum observed time to prevent extending trial by winding clock back
            effectiveTime = lastKnownTime
        } else if (currentTime > lastKnownTime) {
            // Update last known time
            prefs.edit().putLong(KEY_LAST_KNOWN_TIME, currentTime).apply()
            effectiveTime = currentTime
        }

        val remainingMs = trialExpiresAt - effectiveTime
        val daysRemaining = if (remainingMs > 0) {
            Math.ceil(remainingMs.toDouble() / (24L * 60L * 60L * 1000L)).toInt().coerceAtLeast(1)
        } else {
            0
        }

        val licenseState = when {
            remainingMs <= 0 -> LicenseState.EXPIRED
            isPendingSync -> LicenseState.TRIAL_PENDING_SYNC
            else -> LicenseState.TRIAL
        }

        return LicenseInfo(
            state = licenseState,
            daysRemaining = daysRemaining,
            trialStartedAt = trialStartedAt,
            trialExpiresAt = trialExpiresAt,
            installationId = installId,
            isClockSuspicious = isClockSuspicious,
            isPendingSync = isPendingSync
        )
    }

    /**
     * Checks if all features (PDF export, Excel export, Backups, etc.) are currently unlocked.
     */
    fun isFeatureUnlocked(context: Context): Boolean {
        if (isDebugBuild) return true
        val info = getLicenseInfo(context)
        return info.isUnlocked
    }

    /**
     * Persists permanent PRO purchase state.
     */
    fun setProPurchased(context: Context, store: StoreType, token: String = "") {
        getPrefs(context).edit()
            .putBoolean(KEY_IS_PRO_PURCHASED, true)
            .putString(KEY_PURCHASE_STORE, store.name)
            .putString(KEY_PURCHASE_TOKEN, token)
            .apply()

        AppBillingManager.setPurchaseVerified(context, true, token)
    }

    /**
     * Parses ISO-8601 date string (e.g. "2026-09-30T09:36:13.643+00:00")
     * or millisecond timestamp to Epoch milliseconds.
     */
    private fun parseIsoOrMillis(raw: Any?, fallbackMillis: Long): Long {
        if (raw == null) return fallbackMillis
        if (raw is Number) return raw.toLong()
        val str = raw.toString().trim()
        if (str.isEmpty()) return fallbackMillis

        str.toLongOrNull()?.let { return it }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            try {
                return java.time.OffsetDateTime.parse(str).toInstant().toEpochMilli()
            } catch (e: Throwable) {
                try {
                    return java.time.Instant.parse(str).toEpochMilli()
                } catch (t: Throwable) {
                    // fallback to SimpleDateFormat below
                }
            }
        }

        val patterns = arrayOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        for (pattern in patterns) {
            try {
                val sdf = java.text.SimpleDateFormat(pattern, java.util.Locale.US)
                sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
                val date = sdf.parse(str)
                if (date != null) return date.time
            } catch (ignored: Throwable) {}
        }

        return fallbackMillis
    }

    /**
     * Background Server Time Sync (Offline-Safe).
     * Synchronizes trial status and official server timestamp with Supabase Edge Functions.
     * Connected to project: shiftneghar (vbusaborijfjpzmybhrv)
     */
    fun syncTrialWithServer(context: Context, onComplete: ((Boolean) -> Unit)? = null) {
        if (isDebugBuild) {
            onComplete?.invoke(true)
            return
        }

        executor.execute {
            try {
                val prefs = getPrefs(context)
                val installId = getInstallationId(context)

                // 1. Obtain or reuse Supabase Anonymous Auth JWT Token
                var accessToken = prefs.getString("key_supabase_access_token", null)
                if (accessToken.isNull_or_blank()) {
                    accessToken = performAnonymousAuth(context)
                    if (!accessToken.isNull_or_blank()) {
                        prefs.edit().putString("key_supabase_access_token", accessToken).apply()
                    }
                }

                // If performAnonymousAuth failed or did not return a valid JWT, do not proceed without authorization
                if (accessToken.isNull_or_blank()) {
                    Log.e("ShiftNeghar_License", "Anonymous auth failed; cannot register trial without valid JWT.")
                    onComplete?.invoke(false)
                    return@execute
                }

                // 2. Invoke register_trial Edge Function with Authorization & apikey
                val url = URL(SupabaseBackendConfig.ENDPOINT_REGISTER_TRIAL)
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
                if (apiKey.isNotEmpty()) {
                    connection.setRequestProperty("apikey", apiKey)
                }
                connection.setRequestProperty("Authorization", "Bearer $accessToken")

                val body = "{\"installation_id\":\"$installId\"}"
                connection.doOutput = true
                connection.outputStream.use { os ->
                    os.write(body.toByteArray(Charsets.UTF_8))
                }

                val responseCode = connection.responseCode
                var success = false

                if (responseCode in 200..299) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    connection.disconnect()

                    val json = org.json.JSONObject(responseText)
                    val isSuccess = json.optBoolean("success", true)
                    val status = json.optString("status", json.optString("purchase_status", "TRIAL"))

                    val rawStarted = when {
                        json.has("trialStartedAt") -> json.get("trialStartedAt")
                        json.has("trial_started_at") -> json.get("trial_started_at")
                        else -> null
                    }
                    val rawExpires = when {
                        json.has("trialExpiresAt") -> json.get("trialExpiresAt")
                        json.has("trial_expires_at") -> json.get("trial_expires_at")
                        else -> null
                    }

                    val now = System.currentTimeMillis()
                    val trialStartedMs = parseIsoOrMillis(rawStarted, now)
                    val trialExpiresMs = parseIsoOrMillis(rawExpires, trialStartedMs + TRIAL_DURATION_MS)
                    val serverTimeMs = parseIsoOrMillis(json.opt("server_time"), trialStartedMs)

                    if (isSuccess && trialStartedMs > 0L && trialExpiresMs > trialStartedMs) {
                        prefs.edit()
                            .putLong(KEY_TRIAL_STARTED_AT, trialStartedMs)
                            .putLong(KEY_TRIAL_EXPIRES_AT, trialExpiresMs)
                            .putLong(KEY_LAST_SERVER_SYNC_TIME, serverTimeMs)
                            .putLong(KEY_LAST_KNOWN_TIME, serverTimeMs)
                            .putBoolean(KEY_IS_PENDING_SYNC, false)
                            .apply()

                        if (status.equals("PRO", ignoreCase = true)) {
                            prefs.edit().putBoolean(KEY_IS_PRO_PURCHASED, true).apply()
                        }

                        success = true
                    } else {
                        Log.w("ShiftNeghar_License", "register_trial returned success=false or invalid dates: $responseText")
                    }
                } else {
                    connection.disconnect()
                    Log.e("ShiftNeghar_License", "register_trial HTTP error: $responseCode")
                }

                onComplete?.invoke(success)
            } catch (e: Exception) {
                Log.e("ShiftNeghar_License", "Network/sync error in syncTrialWithServer", e)
                onComplete?.invoke(false)
            }
        }
    }

    /**
     * Queries get_license_status Edge Function for current authenticated user.
     */
    fun fetchLicenseStatusFromServer(context: Context, onResult: ((LicenseState?) -> Unit)? = null) {
        if (isDebugBuild) {
            onResult?.invoke(LicenseState.PRO)
            return
        }

        executor.execute {
            try {
                val prefs = getPrefs(context)
                var accessToken = prefs.getString("key_supabase_access_token", null)
                if (accessToken.isNull_or_blank()) {
                    accessToken = performAnonymousAuth(context)
                    if (!accessToken.isNull_or_blank()) {
                        prefs.edit().putString("key_supabase_access_token", accessToken).apply()
                    }
                }

                val url = URL(SupabaseBackendConfig.ENDPOINT_GET_LICENSE_STATUS)
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
                if (apiKey.isNotEmpty()) {
                    connection.setRequestProperty("apikey", apiKey)
                }
                if (!accessToken.isNull_or_blank()) {
                    connection.setRequestProperty("Authorization", "Bearer $accessToken")
                }

                val installId = getInstallationId(context)
                val body = "{\"installation_id\":\"$installId\"}"
                connection.doOutput = true
                connection.outputStream.use { os ->
                    os.write(body.toByteArray(Charsets.UTF_8))
                }

                if (connection.responseCode in 200..299) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    connection.disconnect()

                    val json = org.json.JSONObject(responseText)
                    val statusStr = json.optString("purchase_status", "TRIAL")
                    val state = try { LicenseState.valueOf(statusStr) } catch (e: Exception) { LicenseState.TRIAL }

                    if (state == LicenseState.PRO) {
                        prefs.edit().putBoolean(KEY_IS_PRO_PURCHASED, true).apply()
                    }
                    onResult?.invoke(state)
                } else {
                    connection.disconnect()
                    onResult?.invoke(null)
                }
            } catch (e: Exception) {
                onResult?.invoke(null)
            }
        }
    }

    /**
     * Verifies purchase with verify_purchase Edge Function server-to-server.
     */
    fun verifyPurchaseWithServer(
        context: Context,
        store: StoreType,
        purchaseToken: String,
        productId: String,
        originalJson: String = "",
        signature: String = "",
        onResult: (Boolean, String) -> Unit
    ) {
        val appContext = context.applicationContext ?: context
        val mainHandler = Handler(Looper.getMainLooper())
        val callbackDispatched = AtomicBoolean(false)

        fun dispatchResult(success: Boolean, message: String) {
            if (callbackDispatched.compareAndSet(false, true)) {
                mainHandler.post {
                    try {
                        onResult(success, message)
                    } catch (t: Throwable) {
                        Log.e("ShiftNeghar_Verify", "Error executing onResult callback", t)
                    }
                }
            }
        }

        executor.execute {
            try {
                Log.d("ShiftNeghar_Verify", "Server verification initiated: store=${store.name}, tokenLen=${purchaseToken.length}, productId=$productId, hasJson=${originalJson.isNotEmpty()}, hasSig=${signature.isNotEmpty()}")
                val prefs = getPrefs(appContext)
                var accessToken = prefs.getString("key_supabase_access_token", null)
                if (accessToken.isNull_or_blank()) {
                    Log.d("ShiftNeghar_Verify", "No cached accessToken found. Performing anon signup...")
                    accessToken = performAnonymousAuth(appContext)
                    if (!accessToken.isNull_or_blank()) {
                        prefs.edit().putString("key_supabase_access_token", accessToken).apply()
                    }
                }
                Log.d("ShiftNeghar_Verify", "AccessToken available: ${!accessToken.isNull_or_blank()}")

                val url = URL(SupabaseBackendConfig.ENDPOINT_VERIFY_PURCHASE)
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout = 8000
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
                if (apiKey.isNotEmpty()) {
                    connection.setRequestProperty("apikey", apiKey)
                }
                if (!accessToken.isNull_or_blank()) {
                    connection.setRequestProperty("Authorization", "Bearer $accessToken")
                }

                val installId = getInstallationId(appContext)
                val jsonPayload = org.json.JSONObject().apply {
                    put("installation_id", installId)
                    put("store", store.name)
                    put("purchase_store", store.name)
                    put("purchase_token", purchaseToken)
                    put("token", purchaseToken)
                    put("product_id", productId)
                    put("sku", productId)
                    if (originalJson.isNotEmpty()) put("original_json", originalJson)
                    if (signature.isNotEmpty()) put("signature", signature)
                }
                val body = jsonPayload.toString()
                Log.d("ShiftNeghar_Verify", "Sending payload to ${SupabaseBackendConfig.ENDPOINT_VERIFY_PURCHASE}")

                connection.doOutput = true
                connection.outputStream.use { os ->
                    os.write(body.toByteArray(Charsets.UTF_8))
                }

                val responseCode = connection.responseCode
                Log.d("ShiftNeghar_Verify", "Server HTTP response code: $responseCode")

                if (responseCode in 200..299) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    connection.disconnect()
                    Log.d("ShiftNeghar_Verify", "Server HTTP response body: $responseText")

                    val json = org.json.JSONObject(responseText)
                    val isVerified = json.optBoolean("verified", false) ||
                                     json.optBoolean("success", false) ||
                                     json.optString("purchase_status", "").equals("PRO", ignoreCase = true) ||
                                     json.optString("status", "").equals("PRO", ignoreCase = true)
                    val msg = json.optString("message", if (isVerified) "خرید با موفقیت تایید شد." else "تایید خرید ناموفق بود.")

                    if (isVerified) {
                        Log.d("ShiftNeghar_Verify", "Purchase verified successfully by server!")
                        setProPurchased(appContext, store, purchaseToken)
                        dispatchResult(true, msg)
                    } else {
                        Log.e("ShiftNeghar_Verify", "Server returned verified=false with message: $msg")
                        dispatchResult(false, msg)
                    }
                } else {
                    val errorStreamText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                    connection.disconnect()
                    Log.e("ShiftNeghar_Verify", "Server HTTP error $responseCode: $errorStreamText")
                    dispatchResult(false, "پاسخ معتبری از سرور دریافت نشد ($responseCode).")
                }
            } catch (e: Exception) {
                Log.e("ShiftNeghar_Verify", "Exception in verifyPurchaseWithServer", e)
                dispatchResult(false, "خطا در برقراری ارتباط با سرور تایید خرید.")
            }
        }
    }

    /**
     * Performs Anonymous Auth signup with Supabase backend.
     */
    private fun performAnonymousAuth(context: Context? = null): String? {
        return try {
            val url = URL(SupabaseBackendConfig.ENDPOINT_ANON_SIGNUP)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
            if (apiKey.isNotEmpty()) {
                connection.setRequestProperty("apikey", apiKey)
            }
            connection.doOutput = true

            val body = "{\"gotrue_meta_security\":{}}"
            connection.outputStream.use { os ->
                os.write(body.toByteArray(Charsets.UTF_8))
            }

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val json = org.json.JSONObject(responseText)
                val token = json.optString("access_token", null)
                if (!token.isNull_or_blank()) {
                    if (context != null) {
                        getPrefs(context).edit().putString("key_supabase_access_token", token).apply()
                    }
                    token
                } else {
                    null
                }
            } else {
                connection.disconnect()
                Log.e("ShiftNeghar_License", "performAnonymousAuth failed: HTTP $responseCode")
                null
            }
        } catch (e: Exception) {
            Log.e("ShiftNeghar_License", "performAnonymousAuth exception", e)
            null
        }
    }

    /**
     * Restores purchase from selected store provider.
     */
    fun restorePurchase(context: Context, store: StoreType, onResult: (Boolean, String) -> Unit) {
        val provider = PaymentManager.getProvider(store)
        if (provider != null) {
            provider.restorePurchase(context) { result ->
                if (result.status == PaymentResultStatus.SUCCESS) {
                    onResult(true, result.message ?: "خرید نسخه کامل با موفقیت بازیابی شد.")
                } else {
                    onResult(false, result.message ?: "خریدی برای این حساب کاربری یافت نشد.")
                }
            }
        } else {
            onResult(false, "فروشگاه انتخاب شده پشتیبانی نمی‌شود.")
        }
    }

    /**
     * Human readable build type label for diagnostic and about dialogs.
     */
    fun getBuildTypeBadge(): String {
        return if (isDebugBuild) {
            "توسعه (Debug)"
        } else {
            "انتشار رسمی (Release)"
        }
    }

    /**
     * Returns build info summary.
     */
    fun getBuildTypeDetails(): String {
        return if (isDebugBuild) {
            "نسخه Debug - مخصوص تست و توسعه‌دهنده (بدون محدودیت تجاری)"
        } else {
            "نسخه Release - امضا شده با کلید رسمی جهت انتشار رسمی"
        }
    }
}
