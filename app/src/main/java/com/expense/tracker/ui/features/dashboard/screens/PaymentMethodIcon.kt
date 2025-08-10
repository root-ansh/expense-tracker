package com.expense.tracker.ui.features.dashboard.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.expense.tracker.R
import com.expense.tracker.ui.core.appColors

@Preview
@Composable
fun PaymentMethodIcon(paymentMethod: String= "cash") {
    val colors = MaterialTheme.appColors

    val iconRes = when (paymentMethod.lowercase()) {
        "debit_card" -> R.drawable.ic_card
        "credit_card" -> R.drawable.ic_card
        "upi" -> R.drawable.ic_upi
        "cash" -> R.drawable.ic_cash
        else -> R.drawable.ic_heart_smil
    }

    val bg = when(paymentMethod.lowercase()){
        "debit_card" -> colors.pastelV1Surface
        "credit_card" -> colors.pastelV2Surface
        "upi" -> colors.pastelV3Surface
        "cash" -> colors.pastelV4Surface
        else -> colors.pastelV5Surface
    }

    val tint = when(paymentMethod.lowercase()){
        "debit_card" -> colors.iconBlue
        "credit_card" -> colors.alertError
        "upi" -> colors.orange
        "cash" -> colors.pink
        else -> colors.purple
    }

    Image(
        painter = painterResource(id = iconRes),
        contentDescription = paymentMethod,
        modifier = Modifier.Companion
            .size(40.dp)
            .clip(CircleShape)
            .background(colors.barOutline, CircleShape)
            .padding(8.dp),
        colorFilter = ColorFilter.Companion.tint(colors.textDarkV1)
    )
}