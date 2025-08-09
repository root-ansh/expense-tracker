package com.expense.tracker.ui.screens

import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.navigation.NavHostController
import com.expense.tracker.commons.FailureInfo
import com.expense.tracker.data.ExpensesModel
import com.expense.tracker.ui.DashboardState
import com.expense.tracker.ui.DashboardUIIntent
import com.expense.tracker.ui.DashboardViewModel
import com.expense.tracker.ui.ExpenseTrackerSharedViewmodel
import com.expense.tracker.ui.LifecycleOwnerEvents
import com.expense.tracker.ui.core.appColors
import kotlinx.coroutines.flow.collectLatest
import timber.log.Timber


@Composable
fun ReportsScreen(
    navController: NavHostController,
    sharedViewmodel: ExpenseTrackerSharedViewmodel,
    dashboardViewModel: DashboardViewModel = hiltViewModel<DashboardViewModel>()
) {
    val lifeCycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val activity = LocalActivity.current
    val bottomSheetState = remember { mutableStateOf<AppBottomSheets?>(null) }
    val uiState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        dashboardViewModel.ownerEvents.flowWithLifecycle(lifeCycleOwner.lifecycle).collectLatest{
            Timber.tag("check").d(message = "event = $it")
            bottomSheetState.value = null
            when(it){
                is LifecycleOwnerEvents.NavigateToComposable -> navController.navigate(it.route)
                is LifecycleOwnerEvents.ShowToast -> Toast.makeText(context,context.getString(it.resId),it.duration).show()
                is LifecycleOwnerEvents.ShowError -> bottomSheetState.value = AppBottomSheets.ErrorBottomSheet(it.info)
                LifecycleOwnerEvents.DoNothing -> {}
            }
        }
    }
    LaunchedEffect(Unit) {
        dashboardViewModel.handleIntent(DashboardUIIntent.GetALLExpenses())
    }

    ReportsScreenUI(state = uiState,clicks = {it: DashboardUIIntent -> dashboardViewModel.handleIntent(it)})
    bottomSheetState.value?.let {
        HandleAppBottomSheet(
            sheetType = it,
            onDismiss = { bottomSheetState.value = null },
        )
    }

}

@Preview(showSystemUi = true)
@Composable
fun ReportsScreenUI(state: DashboardState = DashboardState(), clicks: (DashboardUIIntent) -> Unit = {}) {
    val colors = MaterialTheme.appColors
    Box(Modifier.fillMaxWidth()){
        Card(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(horizontal = 12.dp, vertical = 24.dp)
                .clip(CircleShape)
                .size(48.dp).clickable{clicks.invoke(DashboardUIIntent.AddNew())},
            shape = CircleShape,

            colors = CardDefaults.cardColors(containerColor = colors.iconBlue)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    modifier = Modifier.size(32.dp),
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = colors.white
                )
            }
        }
        Card(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 12.dp, vertical = 24.dp)
                .clip(CircleShape)
                .size(48.dp).clickable{clicks.invoke(DashboardUIIntent.DeleteExpense())},
            shape = CircleShape,

            colors = CardDefaults.cardColors(containerColor = colors.iconBlue)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    modifier = Modifier.size(24.dp),
                    imageVector = Icons.Filled.Delete,
                    contentDescription = null,
                    tint = colors.white
                )
            }
        }
    }
    ReportsScreenLoader(isVisible = state.isLoading)
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        itemsIndexed(
            items = state.allExpenses?.data.orEmpty(),
            key = {idx,item -> item.id},
        ) {idx,item ->
            ExpenseCard(item,clicks)
            Spacer(Modifier.size(16.dp))
        }

    }
}

@Composable
fun ExpenseCard( item: ExpensesModel.ExpenseItemModel, clicks: (DashboardUIIntent) -> Unit) {
    Text(item.toString())
}

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    widthOfShadowBrush: Int = 500,
    angleOfAxisY: Float = 270f,
    durationMillis: Int = 1000,
) {

    val shimmerColors = listOf(
        MaterialTheme.appColors.shimmerColor.copy(alpha = 0.3f),
        MaterialTheme.appColors.shimmerColor.copy(alpha = 0.5f),
        MaterialTheme.appColors.shimmerColor.copy(alpha = 1.0f),
        MaterialTheme.appColors.shimmerColor.copy(alpha = 0.5f),
        MaterialTheme.appColors.shimmerColor.copy(alpha = 0.3f),
    )

    val transition = rememberInfiniteTransition(label = "")

    val translateAnimation = transition.animateFloat(
        initialValue = 0f,
        targetValue = (durationMillis + widthOfShadowBrush).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = durationMillis,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "Shimmer loading animation",
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(x = translateAnimation.value - widthOfShadowBrush, y = 0.0f),
        end = Offset(x = translateAnimation.value, y = angleOfAxisY),
    )

    Box(
        modifier = modifier
    ) {
        Spacer(modifier = Modifier
            .matchParentSize()
            .background(brush))
    }


}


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




@Composable
fun CommonFullScreenLoader(
    isVisible: Boolean = true,
    gradientColors: List<Color> = MaterialTheme.appColors.gradientPriority3,
    message: String = "Please Wait...",
) {
    @Composable
    fun GradientCircularProgressIndicator(
        size: Dp,
        gradientColors: List<Color>,
        strokeWidth: Dp
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "")
        val angle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing)
            ), label = ""
        )

        Canvas(modifier = Modifier
            .size(size)
            .rotate(angle)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            drawArc(
                brush = Brush.sweepGradient(gradientColors),
                startAngle = 0f,
                sweepAngle = 270f,
                useCenter = false,
                style = stroke
            )
        }
    }

    if (isVisible) {
        Box(
            modifier = Modifier.Companion
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Companion.Center
        ) {
            Column(horizontalAlignment = Alignment.Companion.CenterHorizontally) {
                GradientCircularProgressIndicator(size = 72.dp, gradientColors = gradientColors, strokeWidth = 16.dp)
                if (message.isNotEmpty()) {
                    Spacer(modifier = Modifier.Companion.height(16.dp))
                    Text(text = message,)
                }

            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandleAppBottomSheet(
    sheetType: AppBottomSheets,
    onDismiss: () -> Unit
) {
    @Composable
    fun SheetDragHandle(showDragHandle: Boolean = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(top = 8.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showDragHandle) {
                Box(modifier = Modifier
                    .width(80.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.appColors.outlineV1))
            }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    ModalBottomSheet(
        modifier = Modifier,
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

sealed interface AppBottomSheets{
    data class ErrorBottomSheet(val failureInfo: FailureInfo): AppBottomSheets

}