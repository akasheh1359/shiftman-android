package com.example.core.security

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom

class SecurityPreferences private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("shift_man_security_prefs", Context.MODE_PRIVATE)

    // --- Profile State Flows ---
    private val _userName = MutableStateFlow(
        prefs.getString(KEY_USER_NAME, "کاربر شیفت من") ?: "کاربر شیفت من"
    )
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _personnelCode = MutableStateFlow(
        prefs.getString(KEY_PERSONNEL_CODE, "") ?: ""
    )
    val personnelCode: StateFlow<String> = _personnelCode.asStateFlow()

    private val _organizationName = MutableStateFlow(
        prefs.getString(KEY_ORG_NAME, "") ?: ""
    )
    val organizationName: StateFlow<String> = _organizationName.asStateFlow()

    private val _phoneNumber = MutableStateFlow(
        prefs.getString(KEY_PHONE_NUMBER, "") ?: ""
    )
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()

    private val _jobTitle = MutableStateFlow(
        prefs.getString(KEY_JOB_TITLE, "نوبت‌کار") ?: "نوبت‌کار"
    )
    val jobTitle: StateFlow<String> = _jobTitle.asStateFlow()

    private val _profileImagePath = MutableStateFlow(
        prefs.getString(KEY_PROFILE_IMAGE_PATH, null)
    )
    val profileImagePath: StateFlow<String?> = _profileImagePath.asStateFlow()

    // --- Security & PIN State Flows ---
    private val _isPinEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_IS_PIN_ENABLED, false)
    )
    val isPinEnabled: StateFlow<Boolean> = _isPinEnabled.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_IS_BIOMETRIC_ENABLED, false)
    )
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    private val _requireLockOnAppStart = MutableStateFlow(
        prefs.getBoolean(KEY_REQUIRE_LOCK_ON_START, false)
    )
    val requireLockOnAppStart: StateFlow<Boolean> = _requireLockOnAppStart.asStateFlow()

    // --- Profile Updates ---
    fun updateProfile(
        name: String,
        code: String = _personnelCode.value,
        org: String = _organizationName.value,
        phone: String = _phoneNumber.value,
        title: String = _jobTitle.value
    ) {
        val cleanName = name.trim().ifEmpty { "کاربر شیفت من" }
        _userName.value = cleanName
        _personnelCode.value = code.trim()
        _organizationName.value = org.trim()
        _phoneNumber.value = phone.trim()
        _jobTitle.value = title.trim().ifEmpty { "نوبت‌کار" }

        prefs.edit()
            .putString(KEY_USER_NAME, _userName.value)
            .putString(KEY_PERSONNEL_CODE, _personnelCode.value)
            .putString(KEY_ORG_NAME, _organizationName.value)
            .putString(KEY_PHONE_NUMBER, _phoneNumber.value)
            .putString(KEY_JOB_TITLE, _jobTitle.value)
            .apply()
    }

    fun setProfileImagePath(path: String?) {
        _profileImagePath.value = path
        prefs.edit()
            .apply {
                if (path != null) {
                    putString(KEY_PROFILE_IMAGE_PATH, path)
                } else {
                    remove(KEY_PROFILE_IMAGE_PATH)
                }
            }
            .apply()
    }

    fun removeProfileImage() {
        setProfileImagePath(null)
    }

    // --- PIN Management ---
    fun setPin(pin: String): Boolean {
        if (pin.length < 4) return false
        val salt = generateSalt()
        val hash = hashString("$salt$pin")

        prefs.edit()
            .putBoolean(KEY_IS_PIN_ENABLED, true)
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hash)
            .putBoolean(KEY_REQUIRE_LOCK_ON_START, true)
            .apply()

        _isPinEnabled.value = true
        _requireLockOnAppStart.value = true
        return true
    }

    fun verifyPin(pin: String): Boolean {
        if (!_isPinEnabled.value) return true
        val salt = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val savedHash = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val calculatedHash = hashString("$salt$pin")
        return savedHash == calculatedHash
    }

    fun removePin() {
        prefs.edit()
            .putBoolean(KEY_IS_PIN_ENABLED, false)
            .remove(KEY_PIN_SALT)
            .remove(KEY_PIN_HASH)
            .putBoolean(KEY_IS_BIOMETRIC_ENABLED, false)
            .putBoolean(KEY_REQUIRE_LOCK_ON_START, false)
            .apply()

        _isPinEnabled.value = false
        _isBiometricEnabled.value = false
        _requireLockOnAppStart.value = false
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit()
            .putBoolean(KEY_IS_BIOMETRIC_ENABLED, enabled)
            .apply()
        _isBiometricEnabled.value = enabled
    }

    fun setRequireLockOnAppStart(require: Boolean) {
        prefs.edit()
            .putBoolean(KEY_REQUIRE_LOCK_ON_START, require)
            .apply()
        _requireLockOnAppStart.value = require
    }

    private fun generateSalt(): String {
        val random = SecureRandom()
        val saltBytes = ByteArray(16)
        random.nextBytes(saltBytes)
        return saltBytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashString(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_PERSONNEL_CODE = "key_personnel_code"
        private const val KEY_ORG_NAME = "key_org_name"
        private const val KEY_PHONE_NUMBER = "key_phone_number"
        private const val KEY_JOB_TITLE = "key_job_title"
        private const val KEY_PROFILE_IMAGE_PATH = "key_profile_image_path"

        private const val KEY_IS_PIN_ENABLED = "key_is_pin_enabled"
        private const val KEY_PIN_SALT = "key_pin_salt"
        private const val KEY_PIN_HASH = "key_pin_hash"
        private const val KEY_IS_BIOMETRIC_ENABLED = "key_is_biometric_enabled"
        private const val KEY_REQUIRE_LOCK_ON_START = "key_require_lock_on_start"

        @Volatile
        private var INSTANCE: SecurityPreferences? = null

        fun getInstance(context: Context): SecurityPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SecurityPreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
