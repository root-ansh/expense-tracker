package com.expense.tracker.commons.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.expense.tracker.commons.components.AppBottomSheets
import com.expense.tracker.ui.core.appColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandleAppBottomSheet(
    sheetType: AppBottomSheets,
    onDismiss: () -> Unit
) {
    @Composable
    fun SheetDragHandle(showDragHandle: Boolean = true) {
        Column(
            modifier = Modifier.Companion
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(top = 8.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.Companion.CenterHorizontally
        ) {
            if (showDragHandle) {
                Box(
                    modifier = Modifier.Companion
                        .width(80.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.appColors.outlineV1)
                )
            }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    ModalBottomSheet(
        modifier = Modifier.Companion,
        onDismissRequest = { onDismiss() },
        dragHandle = { SheetDragHandle() },
        sheetState = sheetState,
        containerColor = MaterialTheme.appColors.surfaceMain,
    ) {
        when (sheetType) {
            is AppBottomSheets.ErrorBottomSheet -> {}
        }
    }
}