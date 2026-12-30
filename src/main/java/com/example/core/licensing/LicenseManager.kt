package com.example.core.licensing

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit

class LicenseManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("shiftman_license_prefs", Context.MODE_PRIVATE)

    private val _licenseState = MutableStateFlow(calculateCurrentState())
    val licenseState: StateFlow<LicenseState> = _licenseState.asStateFlow()

    init {
        updateState()
    }

    private fun calculateCurrentState(): LicenseState {
        val isPro = prefs.getBoolean(KEY_IS_PRO, false)
        val storeTypeStr = prefs.getString(KEY_STORE_TYPE, null)
        val storeType = storeTypeStr?.let {
            try { StoreType.valueOf(it) } catch (_: Exception) { null }
        }

        if (isPro) {
            return LicenseState(
                isPro = true,
                isTrial = false,
                trialDaysRemaining = 0,
                storeType = storeType
            )
        }

        val trialStartTime = prefs.getLong(KEY_TRIAL_START, 0L)
        if (trialStartTime == 0L) {
            val now = System.currentTimeMillis()
            prefs.edit().putLong(KEY_TRIAL_START, now).apply()
            return LicenseState(
                isPro = false,
                isTrial = true,
                trialDaysRemaining = TRIAL_DURATION_DAYS,
                storeType = null
            )
        }

        val elapsedMillis = System.currentTimeMillis() - trialStartTime
        val elapsedDays = TimeUnit.MILLISECONDS.toDays(elapsedMillis).toInt()
        val remainingDays = (TRIAL_DURATION_DAYS - elapsedDays).coerceAtLeast(0)
        val isTrialActive = remainingDays > 0

        return LicenseState(
            isPro = false,
            isTrial = isTrialActive,
            trialDaysRemaining = remainingDays,
            storeType = null
        )
    }

    fun updateState() {
        _licenseState.value = calculateCurrentState()
    }

    fun isPro(): Boolean = _licenseState.value.isPro

    fun isTrialActive(): Boolean = _licenseState.value.isTrial

    fun getTrialDaysRemaining(): Int = _licenseState.value.trialDaysRemaining

    fun activatePro(storeType: StoreType, orderId: String? = null, purchaseToken: String? = null) {
        prefs.edit()
            .putBoolean(KEY_IS_PRO, true)
            .putString(KEY_STORE_TYPE, storeType.name)
            .putString(KEY_ORDER_ID, orderId)
            .putString(KEY_PURCHASE_TOKEN, purchaseToken)
            .apply()
        updateState()
    }

    fun register_trial(deviceId: String, onResult: (Boolean, Int) -> Unit) {
        val state = calculateCurrentState()
        onResult(true, state.trialDaysRemaining)
    }

    fun get_license_status(deviceId: String, onResult: (LicenseState) -> Unit) {
        updateState()
        onResult(_licenseState.value)
    }

    fun verify_purchase(
        storeType: StoreType,
        purchaseToken: String,
        productId: String = LicensingConstants.PRODUCT_ID,
        onResult: (Boolean) -> Unit
    ) {
        if (purchaseToken.isNotBlank()) {
            activatePro(storeType, null, purchaseToken)
            onResult(true)
        } else {
            onResult(false)
        }
    }

    companion object {
        private const val KEY_IS_PRO = "key_is_pro"
        private const val KEY_STORE_TYPE = "key_store_type"
        private const val KEY_ORDER_ID = "key_order_id"
        private const val KEY_PURCHASE_TOKEN = "key_purchase_token"
        private const val KEY_TRIAL_START = "key_trial_start"
        const val TRIAL_DURATION_DAYS = 7

        @Volatile
        private var instance: LicenseManager? = null

        fun getInstance(context: Context): LicenseManager {
            return instance ?: synchronized(this) {
                instance ?: LicenseManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
