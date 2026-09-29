package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.licensing.LicenseManager
import com.example.core.licensing.PaymentManager
import com.example.core.licensing.PaymentResultStatus
import com.example.core.licensing.StoreType

@Composable
fun StorePurchaseOptions(
    context: Context,
    onPurchaseSuccess: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSelected by remember { mutableStateOf(true) }

    Surface(
        onClick = {
            isSelected = true
            val provider = PaymentManager.getProvider(StoreType.MYKET)
            provider?.launchPurchaseFlow(context) { result ->
                try {
                    when (result.status) {
                        PaymentResultStatus.SUCCESS -> {
                            try {
                                Toast.makeText(context.applicationContext, "خرید نسخه کامل با موفقیت انجام شد.", Toast.LENGTH_LONG).show()
                            } catch (e: Throwable) {
                                android.util.Log.e("StorePurchaseOptions", "Toast error", e)
                            }
                            onPurchaseSuccess()
                            onDismissRequest()
                        }
                        PaymentResultStatus.CANCELLED -> {
                            try {
                                Toast.makeText(context.applicationContext, "خرید توسط کاربر لغو شد.", Toast.LENGTH_SHORT).show()
                            } catch (e: Throwable) {
                                android.util.Log.e("StorePurchaseOptions", "Toast error", e)
                            }
                        }
                        else -> {
                            try {
                                Toast.makeText(context.applicationContext, result.message ?: "خطا در فرآیند خرید مایکت", Toast.LENGTH_LONG).show()
                            } catch (e: Throwable) {
                                android.util.Log.e("StorePurchaseOptions", "Toast error", e)
                            }
                        }
                    }
                } catch (t: Throwable) {
                    android.util.Log.e("StorePurchaseOptions", "Error handling payment result", t)
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 1.8.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary,
                    unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                ),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Default.Store,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "خرید از مایکت (۱۹۹,۰۰۰ تومان)",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

fun restoreStorePurchase(context: Context, onResult: (Boolean, String) -> Unit) {
    LicenseManager.restorePurchase(context, StoreType.MYKET, onResult)
}
