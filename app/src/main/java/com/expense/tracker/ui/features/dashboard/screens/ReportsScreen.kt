package com.expense.tracker.ui.features.dashboard.screens

import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.navigation.NavHostController
import com.expense.tracker.commons.components.AppBottomSheets
import com.expense.tracker.ui.core.ExpenseTrackerSharedViewmodel
import com.expense.tracker.commons.components.HandleAppBottomSheet
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.features.dashboard.states.DashboardState
import com.expense.tracker.ui.features.dashboard.intents.DashboardUIIntent
import com.expense.tracker.ui.features.dashboard.viewmodels.DashboardViewModel
import com.expense.tracker.commons.LifecycleOwnerEvents
import com.expense.tracker.ui.features.dashboard.components.ExpenseCard
import com.expense.tracker.ui.features.dashboard.components.ReportsScreenLoader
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
            ExpenseCard(item, clicks)
            Spacer(Modifier.size(16.dp))
        }

    }
}


