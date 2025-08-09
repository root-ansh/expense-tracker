package com.expense.tracker.commons.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.expense.tracker.R
import com.expense.tracker.commons.FailureInfo
import com.expense.tracker.commons.components.AppBottomSheets
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography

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
            is AppBottomSheets.ErrorBottomSheet -> {
                ErrorBottomSheetComposable(sheetType.failureInfo)
            }
        }
    }
}

@Preview
@Composable
fun ErrorBottomSheetComposable(failureInfo: FailureInfo = FailureInfo.mock()){
    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    val themeColors = MaterialTheme.colorScheme

    Column(Modifier.fillMaxWidth().background(colors.surfaceMain).padding(horizontal = 16.dp, vertical = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = R.drawable.ic_error),
            contentDescription = "error",
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(colors.pastelV5Surface, CircleShape)
                .padding(8.dp),
            colorFilter = ColorFilter.tint(colors.alertError)
        )
        Text(failureInfo.title, style = typography.titleRegular)
        Text(failureInfo.message, style = typography.bodyRegular)
        Text("code: ${failureInfo.code.toString()}", style = typography.bodyRegular, color = colors.textDarkV2)
    }

}