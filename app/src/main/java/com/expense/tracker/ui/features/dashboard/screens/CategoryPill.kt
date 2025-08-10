package com.expense.tracker.ui.features.dashboard.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.expense.tracker.commons.capitaliseEachWord
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography

@Preview
@Composable
fun CategoryPill(category: String = "general") {
    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    Box(
        modifier = Modifier.Companion
            .background(colors.barSurface, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = category.capitaliseEachWord(),
            style = typography.labelSmall,
            color = colors.black
        )
    }
}