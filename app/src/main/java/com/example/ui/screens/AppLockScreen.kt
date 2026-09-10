package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
import com.example.core.calendar.toPersianDigits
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
    val userName by securityPrefs.userName.collectAsState()

    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var isChecking by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val isDark = isSystemInDarkTheme()

    // Shake animation for error state
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(isError) {
        if (isError) {
            shakeOffset.animateTo(16f, animationSpec = tween(45))
            shakeOffset.animateTo(-16f, animationSpec = tween(45))
            shakeOffset.animateTo(12f, animationSpec = tween(45))
            shakeOffset.animateTo(-12f, animationSpec = tween(45))
            shakeOffset.animateTo(6f, animationSpec = tween(45))
            shakeOffset.animateTo(0f, animationSpec = tween(45))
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
                        title = "ورود به شیفت من",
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

    // Dynamic Color Palette for Delightful Ambiance
    val bgColors = if (isDark) {
        listOf(
            Color(0xFF041C16), // Deep Night Emerald
            Color(0xFF082B23), // Forest Twilight
            Color(0xFF02110D)  // Deep Obsidian Teal
        )
    } else {
        listOf(
            Color(0xFFEBF7F2), // Crisp Mint Mist
            Color(0xFFF6FBF9), // Soft Pearl White
            Color(0xFFE2F3EC)  // Gentle Jade Cream
        )
    }

    val primaryAccent = if (isDark) Color(0xFF34D399) else Color(0xFF0F6E5B)
    val secondaryAccent = if (isDark) Color(0xFF10B981) else Color(0xFF059669)
    val textPrimary = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F362C)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF4B6B60)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Ambient decorative glow orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Top ambient glowing halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryAccent.copy(alpha = if (isDark) 0.16f else 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(canvasWidth * 0.5f, canvasHeight * 0.16f),
                    radius = canvasWidth * 0.55f
                )
            )

            // Bottom subtle corner ambient aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryAccent.copy(alpha = if (isDark) 0.10f else 0.07f),
                        Color.Transparent
                    ),
                    center = Offset(canvasWidth * 0.85f, canvasHeight * 0.88f),
                    radius = canvasWidth * 0.5f
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // ==========================================
            // 1. Top Section: Glowing Shield/Lock Badge & Title
            // ==========================================
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Outer glowing emblem ring
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    primaryAccent.copy(alpha = 0.8f),
                                    secondaryAccent.copy(alpha = 0.3f),
                                    primaryAccent.copy(alpha = 0.9f)
                                )
                            )
                        )
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = CircleShape,
                        color = if (isDark) Color(0xFF0D2D25) else Color.White,
                        shadowElevation = 8.dp
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "قفل برنامه",
                                tint = primaryAccent,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "ورود امن به شیفت من",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = textPrimary,
                    fontSize = 22.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                val subtitleText = if (userName.isNotBlank() && userName != "کاربر شیفت من") {
                    "سلام $userName، رمز ۴ رقمی خود را وارد کنید"
                } else {
                    "لطفاً رمز عبور ۴ رقمی خود را وارد کنید"
                }

                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 13.sp,
                    color = textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))

                // ==========================================
                // 2. PIN Dots Indicator (Strictly LTR sequence)
                // ==========================================
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                    ) {
                        repeat(4) { index ->
                            val isFilled = index < enteredPin.length
                            val dotSize by animateDpAsState(
                                targetValue = if (isFilled) 18.dp else 14.dp,
                                animationSpec = tween(150),
                                label = "dotSize"
                            )

                            Box(
                                modifier = Modifier
                                    .size(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(dotSize)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isError -> Brush.linearGradient(
                                                    listOf(Color(0xFFEF4444), Color(0xFFDC2626))
                                                )
                                                isFilled -> Brush.linearGradient(
                                                    listOf(primaryAccent, secondaryAccent)
                                                )
                                                else -> Brush.linearGradient(
                                                    if (isDark) {
                                                        listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f))
                                                    } else {
                                                        listOf(Color.Black.copy(alpha = 0.04f), Color.Black.copy(alpha = 0.02f))
                                                    }
                                                )
                                            }
                                        )
                                        .border(
                                            width = if (isFilled || isError) 0.dp else 1.5.dp,
                                            brush = when {
                                                isError -> Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFF87171)))
                                                isFilled -> Brush.linearGradient(listOf(primaryAccent, secondaryAccent))
                                                else -> Brush.linearGradient(
                                                    if (isDark) {
                                                        listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.15f))
                                                    } else {
                                                        listOf(primaryAccent.copy(alpha = 0.45f), primaryAccent.copy(alpha = 0.2f))
                                                    }
                                                )
                                            },
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }

                // Error Message Pill
                AnimatedVisibility(
                    visible = isError,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    Surface(
                        modifier = Modifier.padding(top = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEF4444).copy(alpha = if (isDark) 0.15f else 0.10f),
                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "رمز ورود وارد شده اشتباه است",
                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ==========================================
            // 3. Ergonomic Keypad Section (Strictly LTR: 1 2 3 / 4 5 6 / 7 8 9 / Bio 0 Back)
            // ==========================================
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    val keys = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("bio", "0", "back")
                    )

                    keys.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(22.dp),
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
                                                        imageVector = Icons.Default.Fingerprint,
                                                        contentDescription = "ورود با اثر انگشت",
                                                        tint = primaryAccent,
                                                        modifier = Modifier.size(34.dp)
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
                                            // Empty balanced placeholder
                                            Spacer(modifier = Modifier.size(74.dp))
                                        }
                                    }

                                    "back" -> {
                                        KeypadActionButton(
                                            isDark = isDark,
                                            primaryAccent = primaryAccent,
                                            enabled = enteredPin.isNotEmpty(),
                                            content = {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                    contentDescription = "پاک کردن",
                                                    tint = if (enteredPin.isNotEmpty()) {
                                                        textPrimary
                                                    } else {
                                                        textSecondary.copy(alpha = 0.3f)
                                                    },
                                                    modifier = Modifier.size(26.dp)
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
                                        KeypadNumberButton(
                                            digit = key,
                                            isDark = isDark,
                                            primaryAccent = primaryAccent,
                                            textPrimary = textPrimary,
                                            textSecondary = textSecondary,
                                            onClick = {
                                                if (enteredPin.length < 4 && !isChecking && !isError) {
                                                    val newPin = enteredPin + key
                                                    enteredPin = newPin
                                                    isError = false

                                                    if (newPin.length == 4) {
                                                        isChecking = true
                                                        coroutineScope.launch {
                                                            delay(120) // Smooth micro-delay to let 4th dot light up
                                                            if (securityPrefs.verifyPin(newPin)) {
                                                                onUnlock()
                                                            } else {
                                                                isError = true
                                                                isChecking = false
                                                                delay(650)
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
 * Standard Phone & Security Keypad Number Button (LTR Layout) with Sub-label Letters
 */
@Composable
private fun KeypadNumberButton(
    digit: String,
    isDark: Boolean,
    primaryAccent: Color,
    textPrimary: Color,
    textSecondary: Color,
    onClick: () -> Unit
) {
    val subText = when (digit) {
        "2" -> "ABC"
        "3" -> "DEF"
        "4" -> "GHI"
        "5" -> "JKL"
        "6" -> "MNO"
        "7" -> "PQRS"
        "8" -> "TUV"
        "9" -> "WXYZ"
        "0" -> "+"
        else -> ""
    }

    val buttonBg = if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.White.copy(alpha = 0.90f)
    }

    val buttonBorder = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                primaryAccent.copy(alpha = 0.20f),
                primaryAccent.copy(alpha = 0.08f)
            )
        )
    }

    Surface(
        modifier = Modifier
            .size(74.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = primaryAccent),
                onClick = onClick
            ),
        shape = CircleShape,
        color = buttonBg,
        shadowElevation = if (isDark) 0.dp else 3.dp,
        border = BorderStroke(1.dp, buttonBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = digit.toPersianDigits(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                lineHeight = 28.sp
            )
            if (subText.isNotBlank()) {
                Text(
                    text = subText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    color = textSecondary.copy(alpha = 0.85f)
                )
            }
        }
    }
}

/**
 * Action Button for Keypad (Biometric and Backspace)
 */
@Composable
private fun KeypadActionButton(
    isDark: Boolean,
    primaryAccent: Color,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val buttonBg = if (isDark) {
        Color.White.copy(alpha = 0.06f)
    } else {
        Color.White.copy(alpha = 0.85f)
    }

    val buttonBorder = if (isDark) {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
    } else {
        BorderStroke(1.dp, primaryAccent.copy(alpha = 0.15f))
    }

    Surface(
        modifier = Modifier
            .size(74.dp)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = primaryAccent),
                onClick = onClick
            ),
        shape = CircleShape,
        color = buttonBg,
        shadowElevation = if (isDark || !enabled) 0.dp else 2.dp,
        border = if (enabled) buttonBorder else null
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

