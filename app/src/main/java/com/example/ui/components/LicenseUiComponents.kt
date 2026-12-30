package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.licensing.*
import com.example.ui.theme.AppTheme

/**
 * Professional Licensing Status Banner Card.
 */
@Composable
fun TrialBannerCard(
    licenseInfo: LicenseInfo,
    onOpenPurchaseDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPro = licenseInfo.isPro
    val colors = AppTheme.colors

    val bgGradient = if (isPro) {
        listOf(colors.success, colors.success.copy(alpha = 0.85f))
    } else {
        listOf(colors.heroStart, colors.heroEnd)
    }
    val contentOnBanner = if (isPro) colors.onSuccess else colors.onHero

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { if (!isPro) onOpenPurchaseDialog() },
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(0.85.dp, contentOnBanner.copy(alpha = 0.18f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(bgGradient))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(contentOnBanner.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPro) Icons.Default.Verified else Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = contentOnBanner,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = if (isPro) "نسخه کامل (PRO) فعال است" else "ارتقا به نسخه کامل (PRO)",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = contentOnBanner
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = if (isPro) "دسترسی دائمی و نامحدود به تمامی امکانات و خروجی‌ها" else "فعال‌سازی خروجی‌های PDF، اکسل، فیش حقوقی و پشتیبان‌گیری",
                            fontSize = 11.5.sp,
                            color = contentOnBanner.copy(alpha = 0.9f)
                        )
                    }
                }

                if (!isPro) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onOpenPurchaseDialog,
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.cardBg,
                            contentColor = colors.primaryAccent
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "ارتقا به PRO",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Professional Purchase & License Upgrade Dialog.
 */
@Composable
fun PurchaseDialog(
    onDismissRequest: () -> Unit,
    onPurchaseSuccess: () -> Unit
) {
    val context = LocalContext.current
    var isRestoring by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val appColors = AppTheme.colors
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = appColors.cardBg,
            border = BorderStroke(0.85.dp, appColors.cardBorder),
            tonalElevation = 2.dp,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "ارتقا به نسخه کامل شیفت‌نگار (PRO)",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "امکانات پایه و تقویم شیفت‌نگار برای همیشه رایگان است. جهت فعال‌سازی خروجی‌های تخصصی و پشتیبان‌گیری، نسخه کامل را تهیه نمایید.",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Feature Checklist Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = AppTheme.colors.cardSubtleBg,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    border = BorderStroke(0.85.dp, AppTheme.colors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FeatureRow("خروجی PDF گزارش کارکرد شیفت‌ها")
                        FeatureRow("خروجی فایل اکسل و CSV گزارش کارکرد")
                        FeatureRow("صدور PDF رسمی فیش حقوق و دستمزد")
                        FeatureRow("خروجی PDF دفترچه ثبت وقایع و شیفت")
                        FeatureRow("پشتیبان‌گیری کامل از اطلاعات (JSON)")
                        FeatureRow("بازیابی کامل اطلاعات از فایل پشتیبان")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Store Purchase Buttons
                Text(
                    text = "انتخاب درگاه پرداخت فروشگاه:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(10.dp))

                StorePurchaseOptions(
                    context = context,
                    onPurchaseSuccess = onPurchaseSuccess,
                    onDismissRequest = onDismissRequest
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Restore Purchase Option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            if (!isRestoring) {
                                isRestoring = true
                                restoreStorePurchase(context) { success, msg ->
                                    isRestoring = false
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    if (success) {
                                        onPurchaseSuccess()
                                        onDismissRequest()
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Restore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRestoring) "در حال بررسی خرید..." else "قبلاً خرید کرده‌اید؟ بازیابی خرید",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                TextButton(
                    onClick = onDismissRequest,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("بستن", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun FeatureRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = AppTheme.colors.success,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
