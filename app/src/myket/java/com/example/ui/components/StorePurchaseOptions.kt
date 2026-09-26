package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
        modifier = modifier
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
}

fun restoreStorePurchase(context: Context, onResult: (Boolean, String) -> Unit) {
    LicenseManager.restorePurchase(context, StoreType.MYKET, onResult)
}
