package com.expense.tracker.ui.features.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.expense.tracker.commons.components.ShimmerBox

@Composable
fun ReportsScreenLoader(
    isVisible: Boolean = true,
){
    if(isVisible){
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(15) {
                ShimmerBox(
                    modifier = Modifier.Companion
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
        }
    }

}