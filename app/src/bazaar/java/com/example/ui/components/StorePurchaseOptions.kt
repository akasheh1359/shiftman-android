package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingBag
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
import androidx.compose.ui.graphics.Color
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
    val bazaarColor = Color(0xFF0284C7)

    Surface(
        onClick = {
            isSelected = true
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
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) {
            bazaarColor.copy(alpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 1.8.dp else 1.dp,
            color = if (isSelected) bazaarColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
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
                    selectedColor = bazaarColor,
                    unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                ),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Default.ShoppingBag,
                contentDescription = null,
                tint = if (isSelected) bazaarColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "خرید از کافه‌بازار (۱۹۹,۰۰۰ تومان)",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) bazaarColor else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

fun restoreStorePurchase(context: Context, onResult: (Boolean, String) -> Unit) {
    LicenseManager.restorePurchase(context, StoreType.CAFE_BAZAAR, onResult)
}
