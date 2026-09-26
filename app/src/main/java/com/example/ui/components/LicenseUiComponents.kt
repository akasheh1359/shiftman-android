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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.licensing.*

/**
 * Professional Trial & Licensing Status Banner Card.
 */
@Composable
fun TrialBannerCard(
    licenseInfo: LicenseInfo,
    onOpenPurchaseDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPro = licenseInfo.state == LicenseState.PRO
    val isExpired = licenseInfo.state == LicenseState.EXPIRED

    val bgGradient = when {
        isPro -> listOf(Color(0xFF059669), Color(0xFF10B981))
        isExpired -> listOf(Color(0xFFDC2626), Color(0xFFEF4444))
        else -> listOf(Color(0xFF0284C7), Color(0xFF0EA5E9))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { if (!isPro) onOpenPurchaseDialog() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(bgGradient))
                .padding(16.dp)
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
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isPro -> Icons.Default.Verified
                                isExpired -> Icons.Default.Lock
                                else -> Icons.Default.HourglassTop
                            },
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column {
                        Text(
                            text = when {
                                isPro -> "نسخه کامل (PRO)"
                                isExpired -> "دوره آزمایشی پایان یافت"
                                else -> "دوره ۳۰ روزه آزمایشی"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = when {
                                isPro -> "تمامی امکانات به صورت دائمی فعال است"
                                isExpired -> "جهت دسترسی به خروجی‌ها و پشتیبان‌گیری، ارتقا دهید"
                                else -> "${licenseInfo.daysRemaining} روز باقی‌مانده از مهلت استفاده آزمایشی"
                            },
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                if (!isPro) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onOpenPurchaseDialog,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = if (isExpired) Color(0xFFDC2626) else Color(0xFF0284C7)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isExpired) "خرید آنلاین" else "ارتقا به PRO",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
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
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(24.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "ارتقا به نسخه کامل شیفت‌نگار",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "دوره ۳۰ روزه آزمایشی شما به پایان رسیده است. جهت دسترسی دائمی و نامحدود به تمامی قابلیت‌ها، نسخه کامل را فعال کنید.",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Feature Checklist Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FeatureRow("خروجی چاپی و فایل‌های گزارش PDF و Excel")
                        FeatureRow("پشتیبان‌گیری و بازیابی محلی داده‌ها")
                        FeatureRow("برنامه‌ریزی هوشمند دائم شیفت‌ها و محاسبات حقوق")
                        FeatureRow("استفاده ۱۰۰٪ دائمی، بدون انقضا و بدون اشتراک ماهیانه")
                        FeatureRow("حفظ کامل تمامی داده‌ها، شیفت‌ها و تنظیمات قبلی")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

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

                // Cafe Bazaar Button
                Button(
                    onClick = {
                        val provider = PaymentManager.getProvider(StoreType.CAFE_BAZAAR)
                        provider?.launchPurchaseFlow(context) { result ->
                            when (result.status) {
                                PaymentResultStatus.SUCCESS -> {
                                    Toast.makeText(context, "خرید نسخه کامل با موفقیت انجام شد.", Toast.LENGTH_LONG).show()
                                    onPurchaseSuccess()
                                    onDismissRequest()
                                }
                                PaymentResultStatus.CANCELLED -> {
                                    Toast.makeText(context, "خرید توسط کاربر لغو شد.", Toast.LENGTH_SHORT).show()
                                }
                                else -> {
                                    Toast.makeText(context, result.message ?: "خطا در فرآیند خرید کافه‌بازار", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0284C7),
                        contentColor = Color.White
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("خرید از کافه‌بازار (۱۹۹,۰۰۰ تومان)", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Myket Button
                OutlinedButton(
                    onClick = {
                        val provider = PaymentManager.getProvider(StoreType.MYKET)
                        provider?.launchPurchaseFlow(context) { result ->
                            when (result.status) {
                                PaymentResultStatus.SUCCESS -> {
                                    Toast.makeText(context, "خرید نسخه کامل با موفقیت انجام شد.", Toast.LENGTH_LONG).show()
                                    onPurchaseSuccess()
                                    onDismissRequest()
                                }
                                PaymentResultStatus.CANCELLED -> {
                                    Toast.makeText(context, "خرید توسط کاربر لغو شد.", Toast.LENGTH_SHORT).show()
                                }
                                else -> {
                                    Toast.makeText(context, result.message ?: "خطا در فرآیند خرید مایکت", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Store, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("خرید از مایکت (۱۹۹,۰۰۰ تومان)", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Restore Purchase Option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (!isRestoring) {
                                isRestoring = true
                                LicenseManager.restorePurchase(context, StoreType.CAFE_BAZAAR) { bazaarSuccess, bazaarMsg ->
                                    if (bazaarSuccess) {
                                        isRestoring = false
                                        Toast.makeText(context, bazaarMsg, Toast.LENGTH_LONG).show()
                                        onPurchaseSuccess()
                                        onDismissRequest()
                                    } else {
                                        LicenseManager.restorePurchase(context, StoreType.MYKET) { myketSuccess, myketMsg ->
                                            isRestoring = false
                                            if (myketSuccess) {
                                                Toast.makeText(context, myketMsg, Toast.LENGTH_LONG).show()
                                                onPurchaseSuccess()
                                                onDismissRequest()
                                            } else {
                                                Toast.makeText(context, bazaarMsg, Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        .padding(vertical = 6.dp),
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

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("بستن", fontSize = 13.sp)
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
            tint = Color(0xFF059669),
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
