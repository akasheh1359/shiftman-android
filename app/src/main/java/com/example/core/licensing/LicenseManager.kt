package com.example.core.licensing

import android.content.Context
import android.content.SharedPreferences
import com.example.BuildConfig
import java.util.UUID

/**
 * Central License & In-App Purchase Manager for Shift Negar (شیفت‌نگار).
 *
 * Architecture Highlights:
 * - Simple Binary Model: FREE (all standard features permanently free) vs PRO (advanced features).
 * - One-time permanent PRO purchase (Product ID: shiftneghar_full_version).
 * - Store-Agnostic Licensing (CafeBazaar & Myket integration).
 * - Direct local SDK verification without external server/network dependencies.
 * - Safe Installation ID (UUID-based; no sensitive hardware identifiers).
 * - Data Preserving Guarantee (Never deletes or alters user data/shifts).
 */
object LicenseManager {

    private const val PREFS_NAME = "shift_negar_licensing_prefs"

    private const val KEY_INSTALLATION_ID = "key_installation_id"
    private const val KEY_IS_PRO_PURCHASED = "key_is_pro_purchased"
    private const val KEY_PURCHASE_STORE = "key_purchase_store"
    private const val KEY_PURCHASE_TOKEN = "key_purchase_token"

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
        if (installId.isNullOrBlank()) {
            val newId = UUID.randomUUID().toString()
            prefs.edit().putString(KEY_INSTALLATION_ID, newId).apply()
            return newId
        }
        return installId!!
    }

    /**
     * Evaluates whether PRO features are purchased or unlocked.
     */
    fun isProPurchased(context: Context): Boolean {
        if (isDebugBuild) return true
        val prefs = getPrefs(context)
        return prefs.getBoolean(KEY_IS_PRO_PURCHASED, false) || AppBillingManager.isPurchaseVerified(context)
    }

    /**
     * Checks if PRO features (PDF export, Excel export, Backups, etc.) are currently unlocked.
     * In DEBUG mode, returns true to allow developer testing.
     */
    fun isFeatureUnlocked(context: Context): Boolean {
        if (isDebugBuild) return true
        return isProPurchased(context)
    }

    /**
     * Evaluates current License State snapshot (FREE or PRO).
     */
    fun getLicenseInfo(context: Context): LicenseInfo {
        val prefs = getPrefs(context)
        val installId = getInstallationId(context)
        val isPro = isProPurchased(context)

        if (isPro) {
            val storeStr = prefs.getString(KEY_PURCHASE_STORE, StoreType.CAFE_BAZAAR.name)
            val storeType = try { StoreType.valueOf(storeStr ?: StoreType.CAFE_BAZAAR.name) } catch (e: Exception) { StoreType.CAFE_BAZAAR }
            val token = prefs.getString(KEY_PURCHASE_TOKEN, "")
            return LicenseInfo(
                state = LicenseState.PRO,
                isPro = true,
                purchaseStore = storeType,
                purchaseToken = token,
                installationId = installId
            )
        }

        return LicenseInfo(
            state = LicenseState.FREE,
            isPro = false,
            purchaseStore = null,
            purchaseToken = null,
            installationId = installId
        )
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
