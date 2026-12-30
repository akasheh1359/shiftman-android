package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.example.ui.theme.AppTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Work
import com.example.core.company.CompanyItem
import com.example.core.company.PredefinedCompanies
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import coil.compose.AsyncImage
import com.example.core.calendar.toPersianDigits
import com.example.core.security.BiometricAuthHelper
import com.example.core.security.BiometricAvailability
import com.example.core.security.SecurityPreferences
import com.example.core.shift.ShiftPattern
import java.io.File

private fun saveProfileImageFromUri(context: android.content.Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val profileFile = File(context.filesDir, "user_profile_avatar_${System.currentTimeMillis()}.jpg")
        context.filesDir.listFiles { file -> file.name.startsWith("user_profile_avatar_") }?.forEach {
            it.delete()
        }
        profileFile.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        profileFile.absolutePath
    } catch (e: Exception) {
        null
    }
}

@Composable
fun AccountSecurityScreen(
    activePattern: ShiftPattern?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val securityPrefs = remember { SecurityPreferences.getInstance(context) }

    val userName by securityPrefs.userName.collectAsState()
    val personnelCode by securityPrefs.personnelCode.collectAsState()
    val organizationName by securityPrefs.organizationName.collectAsState()
    val phoneNumber by securityPrefs.phoneNumber.collectAsState()
    val jobTitle by securityPrefs.jobTitle.collectAsState()
    val profileImagePath by securityPrefs.profileImagePath.collectAsState()

    val companyPresetId by securityPrefs.companyPresetId.collectAsState()
    val companyLogoType by securityPrefs.companyLogoType.collectAsState()
    val companyLogoCustomPath by securityPrefs.companyLogoCustomPath.collectAsState()

    val isPinEnabled by securityPrefs.isPinEnabled.collectAsState()
    val isBiometricEnabled by securityPrefs.isBiometricEnabled.collectAsState()
    val requireLockOnStart by securityPrefs.requireLockOnAppStart.collectAsState()

    var showProfileDialog by remember { mutableStateOf(false) }
    var showPhotoDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showBiometricDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = saveProfileImageFromUri(context, uri)
            if (savedPath != null) {
                securityPrefs.setProfileImagePath(savedPath)
                Toast.makeText(context, "عکس پروفایل با موفقیت به‌روزرسانی شد.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Calculate Overall Security Level
    val securityLevel = when {
        isPinEnabled && isBiometricEnabled -> SecurityLevel.HIGH
        isPinEnabled || isBiometricEnabled -> SecurityLevel.MEDIUM
        else -> SecurityLevel.BASIC
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // 1. Premium Header
            AccountSecurityHeader(
                onBack = onBack
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Account Identity Card
            AccountIdentityCard(
                userName = userName,
                jobTitle = jobTitle,
                organizationName = organizationName,
                personnelCode = personnelCode,
                profileImagePath = profileImagePath,
                activePatternName = activePattern?.shiftName,
                securityLevel = securityLevel,
                companyPresetId = companyPresetId,
                companyLogoType = companyLogoType,
                companyLogoCustomPath = companyLogoCustomPath,
                onEditProfile = { showProfileDialog = true },
                onChangePhoto = { showPhotoDialog = true }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Section Label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp, 16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "تنظیمات حساب و دسترسی",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Three Main Feature Tiles
            // Tile 1: Profile
            val secColors = AppTheme.colors
            AccountFeatureTile(
                title = "پروفایل",
                description = "مدیریت اطلاعات شخصی و شغلی",
                badgeText = if (personnelCode.isNotBlank()) "کد: ${personnelCode.toPersianDigits()}" else "ویرایش",
                badgeColor = secColors.primaryAccent,
                icon = Icons.Default.Badge,
                iconGradient = listOf(secColors.primaryAccent, secColors.info),
                onClick = { showProfileDialog = true }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tile 2: Security & PIN Code
            AccountFeatureTile(
                title = "امنیت و رمز ورود",
                description = "محافظت از دسترسی به برنامه",
                badgeText = if (isPinEnabled) "فعال" else "غیرفعال",
                badgeColor = if (isPinEnabled) secColors.success else secColors.disabledContent,
                icon = Icons.Default.Lock,
                iconGradient = listOf(secColors.violet, secColors.primaryAccent),
                onClick = { showPinDialog = true }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tile 3: Biometric / Fingerprint
            AccountFeatureTile(
                title = "اثر انگشت",
                description = "ورود سریع و امن به برنامه",
                badgeText = if (isBiometricEnabled) "فعال" else "غیرفعال",
                badgeColor = if (isBiometricEnabled) secColors.success else secColors.disabledContent,
                icon = Icons.Default.Fingerprint,
                iconGradient = listOf(secColors.tertiaryAccent, secColors.secondaryAccent),
                onClick = { showBiometricDialog = true }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Security Status Summary Card
            SecurityStatusSummaryCard(
                securityLevel = securityLevel,
                isPinEnabled = isPinEnabled,
                isBiometricEnabled = isBiometricEnabled,
                requireLockOnStart = requireLockOnStart
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // --- Dialogs ---

    // 0. Profile Photo Dialog
    if (showPhotoDialog) {
        ChangeProfilePhotoDialog(
            hasCustomPhoto = profileImagePath != null,
            onPickFromGallery = {
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                showPhotoDialog = false
            },
            onRemovePhoto = {
                securityPrefs.removeProfileImage()
                Toast.makeText(context, "عکس پروفایل حذف شد.", Toast.LENGTH_SHORT).show()
                showPhotoDialog = false
            },
            onDismiss = { showPhotoDialog = false }
        )
    }

    // 1. Profile Edit Dialog
    if (showProfileDialog) {
        ProfileEditDialog(
            currentName = userName,
            currentJobTitle = jobTitle,
            currentOrg = organizationName,
            currentPersonnelCode = personnelCode,
            currentPhone = phoneNumber,
            profileImagePath = profileImagePath,
            currentPresetId = companyPresetId,
            currentLogoType = companyLogoType,
            currentLogoCustomPath = companyLogoCustomPath,
            onChangePhoto = { showPhotoDialog = true },
            onSave = { name, title, org, code, phone, presetId, logoType, customLogoPath ->
                securityPrefs.updateProfile(
                    name = name,
                    code = code,
                    org = org,
                    phone = phone,
                    title = title
                )
                securityPrefs.setCompany(
                    orgName = org,
                    presetId = presetId,
                    logoType = logoType,
                    customLogoPath = customLogoPath
                )
                showProfileDialog = false
                Toast.makeText(context, "اطلاعات حساب با موفقیت ذخیره شد.", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showProfileDialog = false }
        )
    }

    // 2. PIN / Password Management Dialog
    if (showPinDialog) {
        PinManagementDialog(
            isPinEnabled = isPinEnabled,
            requireLockOnStart = requireLockOnStart,
            onSetPin = { newPin ->
                val success = securityPrefs.setPin(newPin)
                if (success) {
                    Toast.makeText(context, "رمز ورود ۴ رقمی با موفقیت فعال شد.", Toast.LENGTH_SHORT).show()
                    showPinDialog = false
                }
            },
            onVerifyAndChangePin = { oldPin, newPin ->
                if (securityPrefs.verifyPin(oldPin)) {
                    securityPrefs.setPin(newPin)
                    Toast.makeText(context, "رمز ورود با موفقیت تغییر یافت.", Toast.LENGTH_SHORT).show()
                    showPinDialog = false
                } else {
                    Toast.makeText(context, "رمز فعلی اشتباه است.", Toast.LENGTH_SHORT).show()
                }
            },
            onRemovePin = { currentPin ->
                if (securityPrefs.verifyPin(currentPin)) {
                    securityPrefs.removePin()
                    Toast.makeText(context, "رمز ورود و قفل برنامه غیرفعال شد.", Toast.LENGTH_SHORT).show()
                    showPinDialog = false
                } else {
                    Toast.makeText(context, "رمز فعلی اشتباه است.", Toast.LENGTH_SHORT).show()
                }
            },
            onToggleLockOnStart = { require ->
                securityPrefs.setRequireLockOnAppStart(require)
            },
            onDismiss = { showPinDialog = false }
        )
    }

    // 3. Biometric / Fingerprint Setup Dialog
    if (showBiometricDialog) {
        BiometricSettingsDialog(
            isBiometricEnabled = isBiometricEnabled,
            isPinEnabled = isPinEnabled,
            onToggleBiometric = { enable ->
                if (enable) {
                    val availability = BiometricAuthHelper.checkBiometricAvailability(context)
                    if (availability is BiometricAvailability.Available) {
                        val activity = context as? FragmentActivity
                        if (activity != null) {
                            BiometricAuthHelper.authenticate(
                                activity = activity,
                                title = "فعال‌سازی ورود با اثر انگشت",
                                subtitle = "برای تأیید، حسگر اثر انگشت را لمس کنید",
                                negativeButtonText = "انصراف",
                                onSuccess = {
                                    securityPrefs.setBiometricEnabled(true)
                                    Toast.makeText(context, "ورود با اثر انگشت فعال شد.", Toast.LENGTH_SHORT).show()
                                    showBiometricDialog = false
                                },
                                onError = { _, errString ->
                                    Toast.makeText(context, "خطا: $errString", Toast.LENGTH_SHORT).show()
                                },
                                onFailed = {
                                    Toast.makeText(context, "اثر انگشت شناسایی نشد.", Toast.LENGTH_SHORT).show()
                                }
                            )
                        } else {
                            securityPrefs.setBiometricEnabled(true)
                            showBiometricDialog = false
                        }
                    } else {
                        Toast.makeText(context, "حسگر اثر انگشت فعال نیست یا اثری ثبت نشده است.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    securityPrefs.setBiometricEnabled(false)
                    Toast.makeText(context, "ورود با اثر انگشت غیرفعال شد.", Toast.LENGTH_SHORT).show()
                    showBiometricDialog = false
                }
            },
            onOpenSecuritySettings = {
                try {
                    context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                } catch (e: Exception) {
                    Toast.makeText(context, "امکان باز کردن تنظیمات امنیت وجود ندارد.", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showBiometricDialog = false }
        )
    }
}

// ==========================================
// User Profile Dedicated Screen (حساب کاربری)
// ==========================================
@Composable
fun UserProfileScreen(
    activePattern: ShiftPattern?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true) { onBack() }

    val context = LocalContext.current
    val securityPrefs = remember { SecurityPreferences.getInstance(context) }

    val savedUserName by securityPrefs.userName.collectAsState()
    val savedPersonnelCode by securityPrefs.personnelCode.collectAsState()
    val savedOrganizationName by securityPrefs.organizationName.collectAsState()
    val savedPhoneNumber by securityPrefs.phoneNumber.collectAsState()
    val savedJobTitle by securityPrefs.jobTitle.collectAsState()
    val savedProfileImagePath by securityPrefs.profileImagePath.collectAsState()

    val savedCompanyPresetId by securityPrefs.companyPresetId.collectAsState()
    val savedCompanyLogoType by securityPrefs.companyLogoType.collectAsState()
    val savedCompanyLogoCustomPath by securityPrefs.companyLogoCustomPath.collectAsState()

    // Editable form states initialized with saved values
    var name by remember(savedUserName) { mutableStateOf(savedUserName) }
    var jobTitle by remember(savedJobTitle) { mutableStateOf(savedJobTitle) }
    var org by remember(savedOrganizationName) { mutableStateOf(savedOrganizationName) }
    var personnelCode by remember(savedPersonnelCode) { mutableStateOf(savedPersonnelCode) }
    var phone by remember(savedPhoneNumber) { mutableStateOf(savedPhoneNumber) }

    var profileImagePath by remember(savedProfileImagePath) { mutableStateOf(savedProfileImagePath) }
    var selectedPresetId by remember(savedCompanyPresetId) { mutableStateOf(savedCompanyPresetId) }
    var selectedLogoType by remember(savedCompanyLogoType) { mutableStateOf(savedCompanyLogoType) }
    var selectedCustomLogoPath by remember(savedCompanyLogoCustomPath) { mutableStateOf(savedCompanyLogoCustomPath) }

    var showCompanySelectDialog by remember { mutableStateOf(false) }
    var showLogoPickerDialog by remember { mutableStateOf(false) }
    var showAddCustomDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = saveProfileImageFromUri(context, uri)
            if (savedPath != null) {
                profileImagePath = savedPath
                Toast.makeText(context, "عکس پروفایل انتخاب شد.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val companyGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = saveCompanyLogoFromUri(context, uri)
            if (savedPath != null) {
                selectedCustomLogoPath = savedPath
                selectedLogoType = "GALLERY"
                selectedPresetId = null
                Toast.makeText(context, "لوگوی شرکت از گالری انتخاب شد.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val activePreset = remember(selectedPresetId, org) {
        PredefinedCompanies.findById(selectedPresetId) ?: PredefinedCompanies.findByName(org)
    }

    val appColors = AppTheme.colors
    val isDark = appColors.isDark

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(appColors.screenBg)
    ) {
        // Standard full-width header matching app design with centered title and right back-arrow
        Surface(
            color = appColors.heroStart,
            border = if (isDark) BorderStroke(0.85.dp, appColors.cardBorder) else null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = appColors.onHero,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = "حساب کاربری",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = appColors.onHero,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = appColors.cardBg,
                border = BorderStroke(0.85.dp, appColors.cardBorder),
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val profileFile = remember(profileImagePath) {
                        profileImagePath?.let { File(it) }?.takeIf { it.exists() }
                    }

                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.tertiary
                                    )
                                )
                            )
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profileFile != null) {
                                AsyncImage(
                                    model = profileFile,
                                    contentDescription = "عکس پروفایل",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "بدون تصویر",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = if (profileFile != null) "تصویر پروفایل انتخاب شده" else "تصویر پروفایل (اختیاری)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (profileFile != null) "تغییر عکس" else "انتخاب عکس",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                        }

                        if (profileFile != null) {
                            OutlinedButton(
                                onClick = {
                                    profileImagePath = null
                                    Toast.makeText(context, "عکس پروفایل حذف شد.", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("حذف", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Section 2: مشخصات فردی و شغلی
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = appColors.cardBg,
                border = BorderStroke(0.85.dp, appColors.cardBorder),
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(4.dp, 16.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "مشخصات فردی و شغلی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("نام و نام خانوادگی") },
                        placeholder = { Text("مثال: علی رضایی") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = jobTitle,
                        onValueChange = { jobTitle = it },
                        label = { Text("سمت / عنوان شغلی") },
                        placeholder = { Text("مثال: کارشناس اتاق کنترل") },
                        leadingIcon = { Icon(Icons.Default.Work, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = personnelCode,
                        onValueChange = { personnelCode = it },
                        label = { Text("کد پرسنلی") },
                        placeholder = { Text("مثال: ۱۲۳۴۵") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("شماره تماس") },
                        placeholder = { Text("مثال: ۰۹۱۲۳۴۵۶۷۸۹") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            // Section 3: اطلاعات شرکت و لوگوی سازمانی
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = appColors.cardBg,
                border = BorderStroke(0.85.dp, appColors.cardBorder),
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(3.5.dp, 15.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(AppTheme.colors.primaryAccent)
                        )
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            tint = AppTheme.colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "شرکت و لوگوی سازمانی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = appColors.cardSubtleBg,
                        border = BorderStroke(0.75.dp, appColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                CompanyLogoView(
                                    logoResId = if (selectedLogoType != "GALLERY") activePreset?.logoResId else null,
                                    customLogoPath = selectedCustomLogoPath,
                                    companyName = org,
                                    size = 48.dp,
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Column {
                                    Text(
                                        text = "لوگوی سازمانی",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val logoSubtitle = when {
                                        selectedCustomLogoPath != null -> "لوگوی انتخابی از گالری"
                                        selectedLogoType == "PRESET" && activePreset != null -> "لوگوی رسمی ${activePreset.name}"
                                        activePreset != null -> "لوگوی رسمی شرکت"
                                        org.isNotBlank() -> "بدون لوگوی مشخص"
                                        else -> "انتخاب از لیست یا گالری"
                                    }
                                    Text(
                                        text = logoSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalButton(
                                    onClick = { showLogoPickerDialog = true },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Image,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("انتخاب لوگو", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                if (selectedCustomLogoPath != null || selectedLogoType != "NONE") {
                                    IconButton(
                                        onClick = {
                                            selectedPresetId = null
                                            selectedLogoType = "NONE"
                                            selectedCustomLogoPath = null
                                            Toast.makeText(context, "لوگو حذف شد.", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "حذف لوگو",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Company Name input with dropdown picker
                    OutlinedTextField(
                        value = org,
                        onValueChange = {
                            org = it
                            val matchedPreset = PredefinedCompanies.findByName(it)
                            if (matchedPreset != null) {
                                selectedPresetId = matchedPreset.id
                                selectedLogoType = "PRESET"
                            }
                        },
                        label = { Text("نام شرکت یا سازمان") },
                        placeholder = { Text("انتخاب از لیست یا وارد کردن نام شرکت...") },
                        leadingIcon = { Icon(Icons.Default.Domain, contentDescription = null) },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (org.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            org = ""
                                            selectedPresetId = null
                                            selectedLogoType = "NONE"
                                            selectedCustomLogoPath = null
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "حذف نام شرکت",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { showCompanySelectDialog = true }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "انتخاب از لیست شرکت‌ها",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Helper button to open full predefined company list
                    OutlinedButton(
                        onClick = { showCompanySelectDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.85.dp, appColors.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (org.isNotBlank()) "تغییر یا انتخاب شرکت از لیست جامع" else "انتخاب شرکت از لیست شرکت‌های آماده",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Section 4: Action Buttons (دکمه‌های ذخیره و انصراف)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Secondary Button: انصراف
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.85.dp, appColors.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "انصراف",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                }

                Button(
                    onClick = {
                        if (profileImagePath != savedProfileImagePath) {
                            if (profileImagePath != null) {
                                securityPrefs.setProfileImagePath(profileImagePath!!)
                            } else {
                                securityPrefs.removeProfileImage()
                            }
                        }

                        securityPrefs.updateProfile(
                            name = name.trim(),
                            code = personnelCode.trim(),
                            org = org.trim(),
                            phone = phone.trim(),
                            title = jobTitle.trim()
                        )

                        securityPrefs.setCompany(
                            orgName = org.trim(),
                            presetId = selectedPresetId,
                            logoType = selectedLogoType,
                            customLogoPath = selectedCustomLogoPath
                        )

                        Toast.makeText(context, "اطلاعات حساب با موفقیت ذخیره شد.", Toast.LENGTH_SHORT).show()
                        onBack()
                    },
                    shape = RoundedCornerShape(14.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ذخیره تغییرات",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }

    // Sub-dialogs
    if (showCompanySelectDialog) {
        CompanySelectDialog(
            currentSelectedId = selectedPresetId,
            currentSelectedName = org,
            customCompanies = securityPrefs.getCustomCompanies(),
            onSelectCompany = { company ->
                org = company.name
                if (company.isCustom) {
                    selectedPresetId = null
                    if (company.customLogoPath != null) {
                        selectedLogoType = "GALLERY"
                        selectedCustomLogoPath = company.customLogoPath
                    } else {
                        selectedLogoType = "NONE"
                        selectedCustomLogoPath = null
                    }
                } else {
                    selectedPresetId = company.id
                    selectedLogoType = "PRESET"
                    selectedCustomLogoPath = null
                }
                showCompanySelectDialog = false
            },
            onAddNewCompany = {
                showCompanySelectDialog = false
                showAddCustomDialog = true
            },
            onDeleteCustomCompany = { customCompany ->
                securityPrefs.deleteCustomCompany(customCompany.id)
                if (org == customCompany.name) {
                    org = ""
                    selectedPresetId = null
                    selectedLogoType = "NONE"
                    selectedCustomLogoPath = null
                }
                Toast.makeText(context, "شرکت «${customCompany.name}» حذف شد", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showCompanySelectDialog = false }
        )
    }

    if (showLogoPickerDialog) {
        CompanyLogoPickerDialog(
            currentPresetId = selectedPresetId,
            currentCustomLogoPath = selectedCustomLogoPath,
            activeCompanyName = org,
            onSelectPresetLogo = { item ->
                selectedPresetId = item.id
                selectedLogoType = "PRESET"
                selectedCustomLogoPath = null
                if (org.isBlank()) {
                    org = item.name
                }
                showLogoPickerDialog = false
            },
            onPickFromGallery = {
                companyGalleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
                showLogoPickerDialog = false
            },
            onRestoreOriginalLogo = {
                val preset = PredefinedCompanies.findById(selectedPresetId) ?: PredefinedCompanies.findByName(org)
                if (preset != null) {
                    selectedPresetId = preset.id
                    selectedLogoType = "PRESET"
                    selectedCustomLogoPath = null
                }
                showLogoPickerDialog = false
            },
            onDismiss = { showLogoPickerDialog = false }
        )
    }

    if (showAddCustomDialog) {
        AddCustomCompanyDialog(
            onSave = { newName, newLogoPath ->
                val newCompany = securityPrefs.addCustomCompany(newName, newLogoPath)
                org = newCompany.name
                selectedPresetId = null
                if (newCompany.customLogoPath != null) {
                    selectedLogoType = "GALLERY"
                    selectedCustomLogoPath = newCompany.customLogoPath
                } else {
                    selectedLogoType = "NONE"
                    selectedCustomLogoPath = null
                }
                showAddCustomDialog = false
                Toast.makeText(context, "شرکت «$newName» به لیست افزوده شد", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showAddCustomDialog = false }
        )
    }
}

// ==========================================
// App Lock Dedicated Settings Screen (قفل برنامه)
// ==========================================
@Composable
fun AppLockSettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val securityPrefs = remember { SecurityPreferences.getInstance(context) }

    val isPinEnabled by securityPrefs.isPinEnabled.collectAsState()
    val isBiometricEnabled by securityPrefs.isBiometricEnabled.collectAsState()
    val requireLockOnStart by securityPrefs.requireLockOnAppStart.collectAsState()

    var showPinDialog by remember { mutableStateOf(false) }
    var showBiometricDialog by remember { mutableStateOf(false) }

    val securityLevel = when {
        isPinEnabled && isBiometricEnabled -> SecurityLevel.HIGH
        isPinEnabled || isBiometricEnabled -> SecurityLevel.MEDIUM
        else -> SecurityLevel.BASIC
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Header for App Lock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AppTheme.colors.cardSubtleBg)
                            .border(0.85.dp, AppTheme.colors.cardBorder, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت",
                            tint = AppTheme.colors.textPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "قفل برنامه",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.size(42.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Security Status Summary Card
            SecurityStatusSummaryCard(
                securityLevel = securityLevel,
                isPinEnabled = isPinEnabled,
                isBiometricEnabled = isBiometricEnabled,
                requireLockOnStart = requireLockOnStart
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Section Label
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp, 16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "روش‌های قفل‌گذاری و احراز هویت",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tile 1: PIN Code
            val secTabColors = AppTheme.colors
            AccountFeatureTile(
                title = "رمز ورود ۴ رقمی (PIN)",
                description = if (isPinEnabled) "رمز ورود فعال است. جهت تغییر یا غیرفعال‌سازی لمس کنید." else "تنظیم رمز ۴ رقمی جهت حفاظت از اطلاعات برنامه",
                badgeText = if (isPinEnabled) "فعال" else "غیرفعال",
                badgeColor = if (isPinEnabled) secTabColors.success else secTabColors.disabledContent,
                icon = Icons.Default.Lock,
                iconGradient = listOf(secTabColors.violet, secTabColors.primaryAccent),
                onClick = { showPinDialog = true }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tile 2: Biometric
            AccountFeatureTile(
                title = "احراز هویت با اثر انگشت",
                description = if (isBiometricEnabled) "ورود با اثر انگشت فعال است." else "ورود سریع و بیومتریک با حسگر اثر انگشت دستگاه",
                badgeText = if (isBiometricEnabled) "فعال" else "غیرفعال",
                badgeColor = if (isBiometricEnabled) secTabColors.success else secTabColors.disabledContent,
                icon = Icons.Default.Fingerprint,
                iconGradient = listOf(secTabColors.tertiaryAccent, secTabColors.secondaryAccent),
                onClick = { showBiometricDialog = true }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showPinDialog) {
        PinManagementDialog(
            isPinEnabled = isPinEnabled,
            requireLockOnStart = requireLockOnStart,
            onSetPin = { newPin ->
                val success = securityPrefs.setPin(newPin)
                if (success) {
                    Toast.makeText(context, "رمز ورود ۴ رقمی با موفقیت فعال شد.", Toast.LENGTH_SHORT).show()
                    showPinDialog = false
                }
            },
            onVerifyAndChangePin = { oldPin, newPin ->
                if (securityPrefs.verifyPin(oldPin)) {
                    securityPrefs.setPin(newPin)
                    Toast.makeText(context, "رمز ورود با موفقیت تغییر یافت.", Toast.LENGTH_SHORT).show()
                    showPinDialog = false
                } else {
                    Toast.makeText(context, "رمز فعلی اشتباه است.", Toast.LENGTH_SHORT).show()
                }
            },
            onRemovePin = { currentPin ->
                if (securityPrefs.verifyPin(currentPin)) {
                    securityPrefs.removePin()
                    Toast.makeText(context, "رمز ورود و قفل برنامه غیرفعال شد.", Toast.LENGTH_SHORT).show()
                    showPinDialog = false
                } else {
                    Toast.makeText(context, "رمز فعلی اشتباه است.", Toast.LENGTH_SHORT).show()
                }
            },
            onToggleLockOnStart = { require ->
                securityPrefs.setRequireLockOnAppStart(require)
            },
            onDismiss = { showPinDialog = false }
        )
    }

    if (showBiometricDialog) {
        BiometricSettingsDialog(
            isBiometricEnabled = isBiometricEnabled,
            isPinEnabled = isPinEnabled,
            onToggleBiometric = { enable ->
                if (enable) {
                    val availability = BiometricAuthHelper.checkBiometricAvailability(context)
                    if (availability is BiometricAvailability.Available) {
                        val activity = context as? FragmentActivity
                        if (activity != null) {
                            BiometricAuthHelper.authenticate(
                                activity = activity,
                                title = "فعال‌سازی ورود با اثر انگشت",
                                subtitle = "برای تأیید، حسگر اثر انگشت را لمس کنید",
                                negativeButtonText = "انصراف",
                                onSuccess = {
                                    securityPrefs.setBiometricEnabled(true)
                                    Toast.makeText(context, "ورود با اثر انگشت فعال شد.", Toast.LENGTH_SHORT).show()
                                    showBiometricDialog = false
                                },
                                onError = { _, errString ->
                                    Toast.makeText(context, "خطا: $errString", Toast.LENGTH_SHORT).show()
                                },
                                onFailed = {
                                    Toast.makeText(context, "اثر انگشت شناسایی نشد.", Toast.LENGTH_SHORT).show()
                                }
                            )
                        } else {
                            securityPrefs.setBiometricEnabled(true)
                            showBiometricDialog = false
                        }
                    } else {
                        Toast.makeText(context, "حسگر اثر انگشت فعال نیست یا اثری ثبت نشده است.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    securityPrefs.setBiometricEnabled(false)
                    Toast.makeText(context, "ورود با اثر انگشت غیرفعال شد.", Toast.LENGTH_SHORT).show()
                    showBiometricDialog = false
                }
            },
            onOpenSecuritySettings = {
                try {
                    context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                } catch (e: Exception) {
                    Toast.makeText(context, "امکان باز کردن تنظیمات امنیت وجود ندارد.", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showBiometricDialog = false }
        )
    }
}

// ==========================================
// 1. Header Component
// ==========================================
@Composable
private fun AccountSecurityHeader(
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppTheme.colors.primarySoftBg)
                    .border(
                        0.85.dp,
                        AppTheme.colors.cardBorder,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "حساب و امنیت",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "مدیریت حساب و محافظت از اطلاعات شما",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IconButton(onClick = onBack) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AppTheme.colors.cardSubtleBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = AppTheme.colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ==========================================
// 2. Account Identity Card
// ==========================================
@Composable
private fun AccountIdentityCard(
    userName: String,
    jobTitle: String,
    organizationName: String,
    personnelCode: String,
    profileImagePath: String?,
    activePatternName: String?,
    securityLevel: SecurityLevel,
    companyPresetId: String? = null,
    companyLogoType: String = "NONE",
    companyLogoCustomPath: String? = null,
    onEditProfile: () -> Unit,
    onChangePhoto: () -> Unit
) {
    val appColors = AppTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = appColors.cardBg,
        shadowElevation = 0.dp,
        border = BorderStroke(0.85.dp, appColors.cardBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        radius = 450f
                    )
                )
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top Row: Avatar & Security Status Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Avatar with Gradient Ring and Camera Edit Badge
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clickable(onClick = onChangePhoto),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.tertiary
                                        )
                                    )
                                )
                                .padding(2.5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                val imageFile = remember(profileImagePath) {
                                    profileImagePath?.let { File(it) }?.takeIf { it.exists() }
                                }
                                if (imageFile != null) {
                                    AsyncImage(
                                        model = imageFile,
                                        contentDescription = "عکس پروفایل",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                            }
                        }

                        // Camera Edit Badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "تغییر عکس",
                                tint = AppTheme.colors.onPrimaryAccent,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    // Status Badge
                    val levelColor = securityLevel.themedColor()
                    Surface(
                        color = levelColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, levelColor.copy(alpha = 0.35f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(levelColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = securityLevel.badgeLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = levelColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // User Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = jobTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (organizationName.isNotBlank()) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                val activePreset = remember(companyPresetId, organizationName) {
                                    PredefinedCompanies.findById(companyPresetId) ?: PredefinedCompanies.findByName(organizationName)
                                }

                                CompanyLogoView(
                                    logoResId = if (companyLogoType != "GALLERY") activePreset?.logoResId else null,
                                    customLogoPath = companyLogoCustomPath,
                                    companyName = organizationName,
                                    size = 18.dp,
                                    shape = RoundedCornerShape(4.dp)
                                )

                                Text(
                                    text = organizationName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Text(
                                    text = "هنوز شرکتی انتخاب نشده",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    IconButton(onClick = onEditProfile) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "ویرایش مشخصات",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                    thickness = 0.8.dp
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Metadata Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Shift Pattern Chip
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Work,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = activePatternName ?: "شیفت عمومی",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Personnel Code Chip
                    if (personnelCode.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Badge,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "پرسنلی: ${personnelCode.toPersianDigits()}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. Feature Tile Component
// ==========================================
@Composable
private fun AccountFeatureTile(
    title: String,
    description: String,
    badgeText: String,
    badgeColor: Color,
    icon: ImageVector,
    iconGradient: List<Color>,
    onClick: () -> Unit
) {
    val appColors = AppTheme.colors
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = RoundedCornerShape(14.dp),
        color = appColors.cardBg,
        shadowElevation = 0.dp,
        border = BorderStroke(0.85.dp, appColors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Icon Box
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(iconGradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = com.example.ui.theme.readableOnColor(iconGradient.firstOrNull() ?: AppTheme.colors.primaryAccent),
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = badgeColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.75.dp, badgeColor.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

// ==========================================
// 4. Security Status Summary Card
// ==========================================
@Composable
private fun SecurityStatusSummaryCard(
    securityLevel: SecurityLevel,
    isPinEnabled: Boolean,
    isBiometricEnabled: Boolean,
    requireLockOnStart: Boolean
) {
    val appColors = AppTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = appColors.cardSubtleBg,
        shadowElevation = 0.dp,
        border = BorderStroke(0.85.dp, appColors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header with Protection Level
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val summaryLevelColor = securityLevel.themedColor()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = summaryLevelColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "وضعیت امنیت",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = securityLevel.summaryTitle,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = summaryLevelColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(
                color = appColors.divider,
                thickness = 0.75.dp
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Summary Rows
            SecurityStatusRow(
                label = "رمز ورود",
                isActive = isPinEnabled,
                activeText = "فعال (۴ رقمی)",
                inactiveText = "غیرفعال"
            )

            Spacer(modifier = Modifier.height(8.dp))

            SecurityStatusRow(
                label = "اثر انگشت",
                isActive = isBiometricEnabled,
                activeText = "فعال و متصل به سیستم",
                inactiveText = "غیرفعال"
            )

            Spacer(modifier = Modifier.height(8.dp))

            SecurityStatusRow(
                label = "قفل هنگام اجرای برنامه",
                isActive = requireLockOnStart && (isPinEnabled || isBiometricEnabled),
                activeText = "فعال",
                inactiveText = "غیرفعال"
            )
        }
    }
}

@Composable
private fun SecurityStatusRow(
    label: String,
    isActive: Boolean,
    activeText: String,
    inactiveText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (isActive) AppTheme.colors.success else AppTheme.colors.disabledContent)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isActive) activeText else inactiveText,
                fontSize = 11.5.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                color = if (isActive) AppTheme.colors.success else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ==========================================
// Dialog 0: Change Profile Photo Dialog
// ==========================================
@Composable
private fun ChangeProfilePhotoDialog(
    hasCustomPhoto: Boolean,
    onPickFromGallery: () -> Unit,
    onRemovePhoto: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "عکس پروفایل",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "روش تغییر عکس پروفایل خود را انتخاب کنید:",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Option 1: Gallery / Photo Picker
                Surface(
                    onClick = onPickFromGallery,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = AppTheme.colors.onPrimaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "انتخاب از گالری تصاویر",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "انتخاب عکس از گالری گوشی",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Option 2: Remove Photo (if custom photo is set)
                if (hasCustomPhoto) {
                    Surface(
                        onClick = onRemovePhoto,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                        border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = AppTheme.colors.onDanger,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "حذف عکس فعلی",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "بازگشت به آیکون پیش‌فرض",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        },
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(18.dp)
    )
}

// ==========================================
// Dialog 1: Profile Edit Dialog
// ==========================================
@Composable
private fun ProfileEditDialog(
    currentName: String,
    currentJobTitle: String,
    currentOrg: String,
    currentPersonnelCode: String,
    currentPhone: String,
    profileImagePath: String?,
    currentPresetId: String? = null,
    currentLogoType: String = "NONE",
    currentLogoCustomPath: String? = null,
    onChangePhoto: () -> Unit,
    onSave: (
        name: String,
        title: String,
        org: String,
        code: String,
        phone: String,
        presetId: String?,
        logoType: String,
        customLogoPath: String?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val securityPrefs = remember { SecurityPreferences.getInstance(context) }

    var name by remember { mutableStateOf(currentName) }
    var jobTitle by remember { mutableStateOf(currentJobTitle) }
    var org by remember { mutableStateOf(currentOrg) }
    var personnelCode by remember { mutableStateOf(currentPersonnelCode) }
    var phone by remember { mutableStateOf(currentPhone) }

    var selectedPresetId by remember { mutableStateOf(currentPresetId) }
    var selectedLogoType by remember { mutableStateOf(currentLogoType) }
    var selectedCustomLogoPath by remember { mutableStateOf(currentLogoCustomPath) }

    var showCompanySelectDialog by remember { mutableStateOf(false) }
    var showLogoPickerDialog by remember { mutableStateOf(false) }
    var showAddCustomDialog by remember { mutableStateOf(false) }

    val companyGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = saveCompanyLogoFromUri(context, uri)
            if (savedPath != null) {
                selectedCustomLogoPath = savedPath
                selectedLogoType = "GALLERY"
                selectedPresetId = null
                Toast.makeText(context, "لوگوی شرکت از گالری انتخاب شد.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val activePreset = remember(selectedPresetId, org) {
        PredefinedCompanies.findById(selectedPresetId) ?: PredefinedCompanies.findByName(org)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Badge,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ویرایش اطلاعات حساب",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Profile Photo Row Inside Dialog
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppTheme.colors.cardSubtleBg)
                        .border(0.85.dp, AppTheme.colors.cardBorder, RoundedCornerShape(12.dp))
                        .clickable(onClick = onChangePhoto)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val imageFile = remember(profileImagePath) {
                            profileImagePath?.let { File(it) }?.takeIf { it.exists() }
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (imageFile != null) {
                                AsyncImage(
                                    model = imageFile,
                                    contentDescription = "عکس پروفایل",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "عکس پروفایل",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (profileImagePath != null) "برای تغییر یا حذف لمس کنید" else "برای انتخاب تصویر لمس کنید",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onChangePhoto,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تغییر", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام و نام خانوادگی") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = jobTitle,
                    onValueChange = { jobTitle = it },
                    label = { Text("سمت / عنوان شغلی") },
                    leadingIcon = { Icon(Icons.Default.Work, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                // Workplace & Company Section
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AppTheme.colors.cardSubtleBg,
                    border = BorderStroke(0.85.dp, AppTheme.colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "شرکت محل کار",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Logo Row
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    CompanyLogoView(
                                        logoResId = if (selectedLogoType != "GALLERY") activePreset?.logoResId else null,
                                        customLogoPath = selectedCustomLogoPath,
                                        companyName = org,
                                        size = 44.dp,
                                        shape = RoundedCornerShape(10.dp)
                                    )

                                    Column {
                                        Text(
                                            text = "لوگوی شرکت",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val logoLabel = when {
                                            selectedCustomLogoPath != null -> "انتخاب از گالری"
                                            selectedLogoType == "PRESET" && activePreset != null -> "لوگوی رسمی ${activePreset.name}"
                                            activePreset != null -> "لوگوی رسمی شرکت"
                                            else -> "لمس برای انتخاب لوگو"
                                        }
                                        Text(
                                            text = logoLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                FilledTonalButton(
                                    onClick = { showLogoPickerDialog = true },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Image,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("انتخاب لوگو", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Company Name Field
                        Surface(
                            onClick = { showCompanySelectDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Domain,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "نام شرکت",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = org.ifBlank { "انتخاب شرکت محل کار..." },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (org.isNotBlank()) FontWeight.Bold else FontWeight.Normal,
                                            color = if (org.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (org.isNotBlank()) {
                                        IconButton(
                                            onClick = {
                                                org = ""
                                                selectedPresetId = null
                                                selectedLogoType = "NONE"
                                                selectedCustomLogoPath = null
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "حذف انتخاب شرکت",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "انتخاب",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = personnelCode,
                    onValueChange = { personnelCode = it },
                    label = { Text("کد پرسنلی") },
                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("شماره تماس") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name,
                        jobTitle,
                        org,
                        personnelCode,
                        phone,
                        selectedPresetId,
                        selectedLogoType,
                        selectedCustomLogoPath
                    )
                },
                shape = RoundedCornerShape(14.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("ذخیره تغییرات", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        },
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(18.dp)
    )

    // Sub-Dialog 1: Company Selection Dialog
    if (showCompanySelectDialog) {
        CompanySelectDialog(
            currentSelectedId = selectedPresetId,
            currentSelectedName = org,
            customCompanies = securityPrefs.getCustomCompanies(),
            onSelectCompany = { company ->
                org = company.name
                if (company.isCustom) {
                    selectedPresetId = null
                    if (company.customLogoPath != null) {
                        selectedLogoType = "GALLERY"
                        selectedCustomLogoPath = company.customLogoPath
                    } else {
                        selectedLogoType = "NONE"
                        selectedCustomLogoPath = null
                    }
                } else {
                    selectedPresetId = company.id
                    selectedLogoType = "PRESET"
                    selectedCustomLogoPath = null
                }
                showCompanySelectDialog = false
            },
            onAddNewCompany = {
                showCompanySelectDialog = false
                showAddCustomDialog = true
            },
            onDeleteCustomCompany = { customCompany ->
                securityPrefs.deleteCustomCompany(customCompany.id)
                if (org == customCompany.name) {
                    org = ""
                    selectedPresetId = null
                    selectedLogoType = "NONE"
                    selectedCustomLogoPath = null
                }
                Toast.makeText(context, "شرکت «${customCompany.name}» حذف شد", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showCompanySelectDialog = false }
        )
    }

    // Sub-Dialog 2: Logo Picker Dialog
    if (showLogoPickerDialog) {
        CompanyLogoPickerDialog(
            currentPresetId = selectedPresetId,
            currentCustomLogoPath = selectedCustomLogoPath,
            activeCompanyName = org,
            onSelectPresetLogo = { item ->
                selectedPresetId = item.id
                selectedLogoType = "PRESET"
                selectedCustomLogoPath = null
                if (org.isBlank()) {
                    org = item.name
                }
            },
            onPickFromGallery = {
                companyGalleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onRestoreOriginalLogo = {
                val preset = PredefinedCompanies.findById(selectedPresetId) ?: PredefinedCompanies.findByName(org)
                if (preset != null) {
                    selectedPresetId = preset.id
                    selectedLogoType = "PRESET"
                    selectedCustomLogoPath = null
                }
            },
            onDismiss = { showLogoPickerDialog = false }
        )
    }

    // Sub-Dialog 3: Add Custom Company Dialog
    if (showAddCustomDialog) {
        AddCustomCompanyDialog(
            onSave = { newName, newLogoPath ->
                val customItem = securityPrefs.addCustomCompany(newName, newLogoPath)
                org = customItem.name
                selectedPresetId = null
                if (newLogoPath != null) {
                    selectedLogoType = "GALLERY"
                    selectedCustomLogoPath = newLogoPath
                } else {
                    selectedLogoType = "NONE"
                    selectedCustomLogoPath = null
                }
                showAddCustomDialog = false
                Toast.makeText(context, "شرکت «${newName}» با موفقیت اضافه و انتخاب شد.", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showAddCustomDialog = false }
        )
    }
}

// ==========================================
// Dialog 2: PIN Management Dialog
// ==========================================
@Composable
private fun PinManagementDialog(
    isPinEnabled: Boolean,
    requireLockOnStart: Boolean,
    onSetPin: (newPin: String) -> Unit,
    onVerifyAndChangePin: (oldPin: String, newPin: String) -> Unit,
    onRemovePin: (currentPin: String) -> Unit,
    onToggleLockOnStart: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var mode by remember { mutableStateOf(if (isPinEnabled) PinDialogMode.MANAGE else PinDialogMode.CREATE) }

    var currentPinInput by remember { mutableStateOf("") }
    var newPinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPinVisible by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (mode) {
                        PinDialogMode.CREATE -> "تعریف رمز ورود"
                        PinDialogMode.MANAGE -> "مدیریت رمز ورود"
                        PinDialogMode.CHANGE -> "تغییر رمز ورود"
                        PinDialogMode.REMOVE -> "غیرفعال‌سازی رمز ورود"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (mode) {
                    PinDialogMode.CREATE -> {
                        Text(
                            text = "لطفاً یک رمز ورود ۴ رقمی برای محافظت از برنامه وارد کنید:",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = newPinInput,
                            onValueChange = { if (it.length <= 6) newPinInput = it },
                            label = { Text("رمز ورود جدید (حداقل ۴ رقم)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = if (isPinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { isPinVisible = !isPinVisible }) {
                                    Icon(
                                        if (isPinVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = confirmPinInput,
                            onValueChange = { if (it.length <= 6) confirmPinInput = it },
                            label = { Text("تکرار رمز ورود") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = if (isPinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    PinDialogMode.MANAGE -> {
                        Surface(
                            color = AppTheme.colors.successBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.85.dp, AppTheme.colors.success.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = AppTheme.colors.success,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "رمز ورود برای برنامه فعال است.",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AppTheme.colors.onSuccessBg
                                )
                            }
                        }

                        // Toggle Lock on Start
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "درخواست رمز هنگام ورود به برنامه",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "قفل خودکار با باز شدن شیفت‌نگار",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = requireLockOnStart,
                                onCheckedChange = onToggleLockOnStart
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        OutlinedButton(
                            onClick = {
                                errorMessage = null
                                mode = PinDialogMode.CHANGE
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            border = BorderStroke(0.85.dp, AppTheme.colors.cardBorder),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Password, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تغییر رمز ورود", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = {
                                errorMessage = null
                                mode = PinDialogMode.REMOVE
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("حذف و غیرفعال‌سازی رمز", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    PinDialogMode.CHANGE -> {
                        OutlinedTextField(
                            value = currentPinInput,
                            onValueChange = { currentPinInput = it },
                            label = { Text("رمز عبور فعلی") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = newPinInput,
                            onValueChange = { if (it.length <= 6) newPinInput = it },
                            label = { Text("رمز ورود جدید") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = confirmPinInput,
                            onValueChange = { if (it.length <= 6) confirmPinInput = it },
                            label = { Text("تکرار رمز ورود جدید") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    PinDialogMode.REMOVE -> {
                        Text(
                            text = "برای غیرفعال‌سازی قفل، لطفاً رمز عبور فعلی را وارد کنید:",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = currentPinInput,
                            onValueChange = { currentPinInput = it },
                            label = { Text("رمز عبور فعلی") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            when (mode) {
                PinDialogMode.CREATE -> {
                    Button(
                        onClick = {
                            if (newPinInput.length < 4) {
                                errorMessage = "رمز ورود باید حداقل ۴ رقم باشد."
                            } else if (newPinInput != confirmPinInput) {
                                errorMessage = "تکرار رمز ورود مطابقت ندارد."
                            } else {
                                onSetPin(newPinInput)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("فعال‌سازی رمز", fontWeight = FontWeight.SemiBold)
                    }
                }

                PinDialogMode.CHANGE -> {
                    Button(
                        onClick = {
                            if (currentPinInput.isBlank()) {
                                errorMessage = "رمز فعلی را وارد کنید."
                            } else if (newPinInput.length < 4) {
                                errorMessage = "رمز جدید باید حداقل ۴ رقم باشد."
                            } else if (newPinInput != confirmPinInput) {
                                errorMessage = "تکرار رمز جدید مطابقت ندارد."
                            } else {
                                onVerifyAndChangePin(currentPinInput, newPinInput)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("ثبت رمز جدید", fontWeight = FontWeight.SemiBold)
                    }
                }

                PinDialogMode.REMOVE -> {
                    Button(
                        onClick = {
                            if (currentPinInput.isBlank()) {
                                errorMessage = "رمز فعلی را وارد کنید."
                            } else {
                                onRemovePin(currentPinInput)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        shape = RoundedCornerShape(14.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("غیرفعال‌سازی", fontWeight = FontWeight.SemiBold)
                    }
                }

                PinDialogMode.MANAGE -> {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("بستن", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        dismissButton = {
            if (mode != PinDialogMode.MANAGE) {
                TextButton(
                    onClick = {
                        if (isPinEnabled) mode = PinDialogMode.MANAGE else onDismiss()
                    }
                ) {
                    Text("انصراف")
                }
            }
        },
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(18.dp)
    )
}

// ==========================================
// Dialog 3: Biometric Settings Dialog
// ==========================================
@Composable
private fun BiometricSettingsDialog(
    isBiometricEnabled: Boolean,
    isPinEnabled: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onOpenSecuritySettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val availability = remember { BiometricAuthHelper.checkBiometricAvailability(context) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ورود با اثر انگشت",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "با فعال‌سازی این قابلیت، می‌توانید بدون وارد کردن رمز و با لمس سریع حسگر اثر انگشت وارد برنامه شوید.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                when (availability) {
                    is BiometricAvailability.Available -> {
                        Surface(
                            color = AppTheme.colors.cardSubtleBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.85.dp, AppTheme.colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "استفاده از اثر انگشت",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isBiometricEnabled) "قابلیت فعال است" else "قابلیت غیرفعال است",
                                        fontSize = 11.5.sp,
                                        color = if (isBiometricEnabled) AppTheme.colors.success else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Switch(
                                    checked = isBiometricEnabled,
                                    onCheckedChange = { onToggleBiometric(it) }
                                )
                            }
                        }
                    }

                    is BiometricAvailability.NotEnrolled -> {
                        Surface(
                            color = AppTheme.colors.warningBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.85.dp, AppTheme.colors.warning.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = AppTheme.colors.warning,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "اثر انگشتی ثبت نشده است",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AppTheme.colors.onWarningBg
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "حسگر در دستگاه شما وجود دارد اما اثر انگشتی در تنظیمات گوشی تعریف نشده است.",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = onOpenSecuritySettings,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    border = BorderStroke(0.85.dp, AppTheme.colors.cardBorder),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("رفتن به تنظیمات امنیت گوشی", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    is BiometricAvailability.NoHardware -> {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.85.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "دستگاه شما فاقد حسگر اثر انگشت است.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    is BiometricAvailability.Unavailable -> {
                        Text(
                            text = availability.message,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Surface(
                    color = AppTheme.colors.cardSubtleBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.75.dp, AppTheme.colors.cardBorder)
                ) {
                    Text(
                        text = "نکته امنیتی: اطلاعات اثر انگشت شما مستقیماً توسط پردازنده امنیتی اندروید پردازش می‌شود و هیچ داده بیومتریکی در برنامه ذخیره نمی‌گردد.",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp),
                        lineHeight = 15.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("تأیید و بازگشت", fontWeight = FontWeight.SemiBold)
            }
        },
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(18.dp)
    )
}

private enum class PinDialogMode {
    CREATE,
    MANAGE,
    CHANGE,
    REMOVE
}

enum class SecurityLevel(
    val badgeLabel: String,
    val summaryTitle: String
) {
    HIGH("حساب فوق‌العاده امن", "محافظت حساب: بالا"),
    MEDIUM("حساب محافظت‌شده", "محافظت حساب: متوسط"),
    BASIC("محافظت پایه", "محافظت حساب: پایه")
}

@Composable
private fun SecurityLevel.themedColor(): Color = when (this) {
    SecurityLevel.HIGH -> AppTheme.colors.success
    SecurityLevel.MEDIUM -> AppTheme.colors.info
    SecurityLevel.BASIC -> AppTheme.colors.warning
}
