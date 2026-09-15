package com.example.core.security

import android.content.Context
import android.content.SharedPreferences
import com.example.core.company.CompanyItem
import com.example.core.company.PredefinedCompanies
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
        prefs.getString(KEY_USER_NAME, "کاربر شیفت‌نگار") ?: "کاربر شیفت‌نگار"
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

    private val _companyPresetId = MutableStateFlow(
        prefs.getString(KEY_COMPANY_PRESET_ID, null)
    )
    val companyPresetId: StateFlow<String?> = _companyPresetId.asStateFlow()

    private val _companyLogoType = MutableStateFlow(
        prefs.getString(KEY_COMPANY_LOGO_TYPE, "NONE") ?: "NONE"
    )
    val companyLogoType: StateFlow<String> = _companyLogoType.asStateFlow()

    private val _companyLogoCustomPath = MutableStateFlow(
        prefs.getString(KEY_COMPANY_LOGO_CUSTOM_PATH, null)
    )
    val companyLogoCustomPath: StateFlow<String?> = _companyLogoCustomPath.asStateFlow()

    private val _customCompaniesJson = MutableStateFlow(
        prefs.getString(KEY_CUSTOM_COMPANIES, "[]") ?: "[]"
    )
    val customCompaniesJson: StateFlow<String> = _customCompaniesJson.asStateFlow()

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
        val cleanName = name.trim().ifEmpty { "کاربر شیفت‌نگار" }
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

    // --- Company & Logo Management ---
    fun setCompany(
        orgName: String,
        presetId: String?,
        logoType: String, // "PRESET", "GALLERY", "NONE"
        customLogoPath: String?
    ) {
        val cleanName = orgName.trim()
        _organizationName.value = cleanName
        _companyPresetId.value = presetId
        _companyLogoType.value = logoType
        _companyLogoCustomPath.value = customLogoPath

        prefs.edit()
            .putString(KEY_ORG_NAME, cleanName)
            .apply {
                if (presetId != null) putString(KEY_COMPANY_PRESET_ID, presetId) else remove(KEY_COMPANY_PRESET_ID)
                putString(KEY_COMPANY_LOGO_TYPE, logoType)
                if (customLogoPath != null) putString(KEY_COMPANY_LOGO_CUSTOM_PATH, customLogoPath) else remove(KEY_COMPANY_LOGO_CUSTOM_PATH)
            }
            .apply()
    }

    fun setCompanyLogoOnly(
        logoType: String,
        presetId: String?,
        customLogoPath: String?
    ) {
        _companyLogoType.value = logoType
        _companyPresetId.value = presetId
        _companyLogoCustomPath.value = customLogoPath

        prefs.edit()
            .putString(KEY_COMPANY_LOGO_TYPE, logoType)
            .apply {
                if (presetId != null) putString(KEY_COMPANY_PRESET_ID, presetId) else remove(KEY_COMPANY_PRESET_ID)
                if (customLogoPath != null) putString(KEY_COMPANY_LOGO_CUSTOM_PATH, customLogoPath) else remove(KEY_COMPANY_LOGO_CUSTOM_PATH)
            }
            .apply()
    }

    fun addCustomCompany(name: String, customLogoPath: String?): CompanyItem {
        val currentList = PredefinedCompanies.customCompaniesFromJson(_customCompaniesJson.value).toMutableList()
        val cleanName = name.trim()
        val existingIndex = currentList.indexOfFirst { it.name.equals(cleanName, ignoreCase = true) }
        val item = if (existingIndex >= 0) {
            val updated = currentList[existingIndex].copy(
                customLogoPath = customLogoPath ?: currentList[existingIndex].customLogoPath
            )
            currentList[existingIndex] = updated
            updated
        } else {
            val newItem = CompanyItem(
                id = "custom_${System.currentTimeMillis()}",
                name = cleanName,
                customLogoPath = customLogoPath,
                isCustom = true
            )
            currentList.add(newItem)
            newItem
        }
        val json = PredefinedCompanies.customCompaniesToJson(currentList)
        _customCompaniesJson.value = json
        prefs.edit().putString(KEY_CUSTOM_COMPANIES, json).apply()
        return item
    }

    fun getCustomCompanies(): List<CompanyItem> {
        return PredefinedCompanies.customCompaniesFromJson(_customCompaniesJson.value)
    }

    fun deleteCustomCompany(id: String) {
        val currentList = PredefinedCompanies.customCompaniesFromJson(_customCompaniesJson.value).toMutableList()
        val removed = currentList.removeAll { it.id == id }
        if (removed) {
            val json = PredefinedCompanies.customCompaniesToJson(currentList)
            _customCompaniesJson.value = json
            prefs.edit().putString(KEY_CUSTOM_COMPANIES, json).apply()
        }
    }

    fun updateCustomCompanyLogo(id: String, newLogoPath: String?) {
        val currentList = PredefinedCompanies.customCompaniesFromJson(_customCompaniesJson.value).toMutableList()
        val index = currentList.indexOfFirst { it.id == id }
        if (index >= 0) {
            currentList[index] = currentList[index].copy(customLogoPath = newLogoPath)
            val json = PredefinedCompanies.customCompaniesToJson(currentList)
            _customCompaniesJson.value = json
            prefs.edit().putString(KEY_CUSTOM_COMPANIES, json).apply()
        }
    }

    fun clearCompany() {
        _organizationName.value = ""
        _companyPresetId.value = null
        _companyLogoType.value = "NONE"
        _companyLogoCustomPath.value = null

        prefs.edit()
            .remove(KEY_ORG_NAME)
            .remove(KEY_COMPANY_PRESET_ID)
            .putString(KEY_COMPANY_LOGO_TYPE, "NONE")
            .remove(KEY_COMPANY_LOGO_CUSTOM_PATH)
            .apply()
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
        private const val KEY_COMPANY_PRESET_ID = "key_company_preset_id"
        private const val KEY_COMPANY_LOGO_TYPE = "key_company_logo_type"
        private const val KEY_COMPANY_LOGO_CUSTOM_PATH = "key_company_logo_custom_path"
        private const val KEY_CUSTOM_COMPANIES = "key_custom_companies"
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
