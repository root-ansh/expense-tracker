package com.expense.tracker.ui.features.preview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.expense.tracker.R
import com.expense.tracker.commons.components.CommonFullScreenLoader
import com.expense.tracker.data.usecase.ExpensesModel
import com.expense.tracker.ui.core.ExpenseTrackerSharedViewmodel
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography
import java.io.File

@Composable
fun PreviewExpenseScreen(
    onBackPressed: () -> Unit,
    windowPaddings: PaddingValues,
    navController: NavHostController,
    commonViewModel: ExpenseTrackerSharedViewmodel

) {
    val customBackPress: ()->Unit = {
        commonViewModel.selectedExpense = null
        onBackPressed.invoke()
    }
    PreviewScreenUI(commonViewModel.selectedExpense,windowPaddings,customBackPress)
}

@Preview
@Composable
fun PreviewScreenUI(
    model : ExpensesModel.ExpenseItemModel? = null,
    windowPaddings: PaddingValues = PaddingValues(),
    back : () -> Unit = {}
) {
    val path : String = model?.billImageUrl.orEmpty()
        val isLocalFile = model?.locallyEntered?:false

    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography

    Column(
        modifier = Modifier
            .padding(windowPaddings)
            .fillMaxSize()
            .background(colors.surfaceMain)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        Row(Modifier.fillMaxWidth().padding(top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Back",
                modifier = Modifier.clickable{back.invoke()}
            )
            Text(
                text = "Preview Your Bill",
                style = typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
        }


        // Image box (16:9 portrait, 60% of height)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(9f / 16f)
                .background(colors.barSurface,RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .border(2.dp, colors.primary, RoundedCornerShape(12.dp))
        ) {
            val imageModifier = Modifier.fillMaxSize()

            val model = if (isLocalFile) {
                File(path)
            } else {
                path
            }

            SubcomposeAsyncImage (
                model = ImageRequest.Builder(LocalContext.current)
                    .data(model)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = imageModifier,
                contentScale = ContentScale.Crop,
                loading = {CommonFullScreenLoader(true)},
                error = {
                    Box(Modifier.background(colors.alertError), contentAlignment = Alignment.Center) {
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
                    }
                }

            )
        }
    }
}
