package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.ui.theme.AppTheme
import com.example.ui.theme.isAppInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.core.security.BiometricAuthHelper
import com.example.core.security.BiometricAvailability
import com.example.core.security.SecurityPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AppLockScreen(
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val securityPrefs = remember { SecurityPreferences.getInstance(context) }
    val isBiometricEnabled by securityPrefs.isBiometricEnabled.collectAsState()

    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var isChecking by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val isDark = isAppInDarkTheme()

    // Smooth subtle shake animation for error state
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(isError) {
        if (isError) {
            shakeOffset.animateTo(14f, animationSpec = tween(40))
            shakeOffset.animateTo(-14f, animationSpec = tween(40))
            shakeOffset.animateTo(10f, animationSpec = tween(40))
            shakeOffset.animateTo(-10f, animationSpec = tween(40))
            shakeOffset.animateTo(5f, animationSpec = tween(40))
            shakeOffset.animateTo(0f, animationSpec = tween(40))
        }
    }

    // Auto-prompt Biometric Authentication if available and enabled
    LaunchedEffect(Unit) {
        if (isBiometricEnabled) {
            val availability = BiometricAuthHelper.checkBiometricAvailability(context)
            if (availability is BiometricAvailability.Available) {
                val activity = context as? FragmentActivity
                if (activity != null) {
                    BiometricAuthHelper.authenticate(
                        activity = activity,
                        title = "ورود به شیفت‌نگار",
                        subtitle = "برای باز کردن برنامه اثر انگشت خود را لمس کنید",
                        negativeButtonText = "استفاده از رمز ورود",
                        onSuccess = {
                            onUnlock()
                        },
                        onError = { _, _ -> },
                        onFailed = { }
                    )
                }
            }
        }
    }

    // Dynamic Color Palette synced with active theme & light/dark mode
    val appColors = AppTheme.colors
    val bgGradient = Brush.verticalGradient(
        listOf(
            appColors.screenBg,
            appColors.cardSubtleBg.copy(alpha = if (isDark) 0.55f else 0.72f),
            appColors.screenBg
        )
    )

    val primaryAccent = appColors.primaryAccent
    val textPrimary = appColors.textPrimary
    val textSecondary = appColors.textSecondary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // ==========================================
            // 1. Top Section: Minimalist Security Lock Icon & Title
            // ==========================================
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Sleek Outline Lock Badge
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDark) AppTheme.colors.cardSubtleBg
                            else AppTheme.colors.primarySoftBg
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "ورود به شیفت‌نگار",
                        tint = primaryAccent,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "ورود به شیفت‌نگار",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    fontSize = 22.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "برای ادامه، رمز ورود خود را وارد کنید",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 13.sp,
                    color = textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                // ==========================================
                // 2. Center Section: PIN Dots Indicator (LTR)
                // ==========================================
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                    ) {
                        repeat(4) { index ->
                            val isFilled = index < enteredPin.length
                            val dotSize by animateDpAsState(
                                targetValue = if (isFilled) 16.dp else 12.dp,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                                label = "dotSize"
                            )

                            Box(
                                modifier = Modifier.size(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(dotSize)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isError -> appColors.danger
                                                isFilled -> primaryAccent
                                                else -> Color.Transparent
                                            }
                                        )
                                        .border(
                                            width = if (isFilled || isError) 0.dp else 1.5.dp,
                                            color = when {
                                                isError -> appColors.danger
                                                isFilled -> Color.Transparent
                                                else -> textSecondary.copy(alpha = 0.45f)
                                            },
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }

                // Smooth Error Message Pill
                AnimatedVisibility(
                    visible = isError,
                    enter = fadeIn(tween(150)) + scaleIn(tween(150)),
                    exit = fadeOut(tween(150)) + scaleOut(tween(150))
                ) {
                    Surface(
                        modifier = Modifier.padding(top = 14.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = appColors.dangerBg,
                        border = BorderStroke(1.dp, appColors.danger.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = appColors.danger,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "رمز ورود وارد شده اشتباه است",
                                color = appColors.onDangerBg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 3. Bottom Section: Ergonomic Numeric Keypad (Strictly LTR)
            // ==========================================
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    val keys = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("bio", "0", "back")
                    )

                    keys.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            row.forEach { key ->
                                when (key) {
                                    "bio" -> {
                                        if (isBiometricEnabled) {
                                            KeypadActionButton(
                                                isDark = isDark,
                                                primaryAccent = primaryAccent,
                                                content = {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Fingerprint,
                                                        contentDescription = "ورود با اثر انگشت",
                                                        tint = primaryAccent,
                                                        modifier = Modifier.size(32.dp)
                                                    )
                                                },
                                                onClick = {
                                                    val activity = context as? FragmentActivity
                                                    if (activity != null) {
                                                        BiometricAuthHelper.authenticate(
                                                            activity = activity,
                                                            title = "ورود با اثر انگشت",
                                                            subtitle = "حسگر اثر انگشت را لمس کنید",
                                                            negativeButtonText = "انصراف",
                                                            onSuccess = onUnlock,
                                                            onError = { _, _ -> },
                                                            onFailed = { }
                                                        )
                                                    }
                                                }
                                            )
                                        } else {
                                            // Invisible balanced placeholder to preserve 3-column symmetry
                                            Spacer(modifier = Modifier.size(72.dp))
                                        }
                                    }

                                    "back" -> {
                                        KeypadActionButton(
                                            isDark = isDark,
                                            primaryAccent = primaryAccent,
                                            enabled = enteredPin.isNotEmpty(),
                                            content = {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                                    contentDescription = "حذف رقم",
                                                    tint = if (enteredPin.isNotEmpty()) {
                                                        textPrimary
                                                    } else {
                                                        textSecondary.copy(alpha = 0.25f)
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            },
                                            onClick = {
                                                if (enteredPin.isNotEmpty() && !isChecking) {
                                                    enteredPin = enteredPin.dropLast(1)
                                                    isError = false
                                                }
                                            }
                                        )
                                    }

                                     else -> {
                                        KeypadDigitButton(
                                            digit = key,
                                            isDark = isDark,
                                            primaryAccent = primaryAccent,
                                            textPrimary = textPrimary,
                                            onClick = {
                                                if (enteredPin.length < 4 && !isChecking && !isError) {
                                                    val newPin = enteredPin + key
                                                    enteredPin = newPin
                                                    isError = false

                                                    if (newPin.length == 4) {
                                                        isChecking = true
                                                        coroutineScope.launch {
                                                            delay(100) // Micro-delay so the 4th dot animates
                                                            if (securityPrefs.verifyPin(newPin)) {
                                                                onUnlock()
                                                            } else {
                                                                isError = true
                                                                isChecking = false
                                                                delay(600)
                                                                enteredPin = ""
                                                                isError = false
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modern Flagship Lock Screen Number Button with Smooth Micro-Interaction & Clean English Digits
 */
@Composable
private fun KeypadDigitButton(
    digit: String,
    isDark: Boolean,
    primaryAccent: Color,
    textPrimary: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "btnScale"
    )

    val buttonBg = if (isPressed) {
        AppTheme.colors.pressedBg
    } else {
        AppTheme.colors.cardSubtleBg
    }

    Box(
        modifier = Modifier
            .size(72.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(buttonBg)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = primaryAccent),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            fontSize = 30.sp,
            fontWeight = FontWeight.SemiBold,
            color = textPrimary,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Modern Action Button for Lock Screen (Biometric & Backspace)
 */
@Composable
private fun KeypadActionButton(
    isDark: Boolean,
    primaryAccent: Color,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "actionBtnScale"
    )

    val buttonBg = when {
        !enabled -> Color.Transparent
        isPressed -> AppTheme.colors.pressedBg
        else -> AppTheme.colors.cardSubtleBg.copy(alpha = 0.72f)
    }

    Surface(
        modifier = Modifier
            .size(72.dp)
            .scale(scale)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = primaryAccent),
                onClick = onClick
            ),
        shape = CircleShape,
        color = buttonBg,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
