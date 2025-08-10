package com.expense.tracker.ui.features.dashboard.screens

import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.navigation.NavHostController
import com.expense.tracker.commons.LifecycleOwnerEvents
import com.expense.tracker.commons.components.AppBottomSheets
import com.expense.tracker.commons.components.HandleAppBottomSheet
import com.expense.tracker.ui.core.ExpenseTrackerSharedViewmodel
import com.expense.tracker.ui.features.dashboard.components.DashboardTab
import com.expense.tracker.ui.features.dashboard.components.DashboardBottomNavBar
import com.expense.tracker.ui.features.dashboard.intents.DashboardUIIntent
import com.expense.tracker.ui.features.dashboard.states.DashboardState
import com.expense.tracker.ui.features.dashboard.viewmodels.DashboardViewModel
import kotlinx.coroutines.flow.collectLatest
import timber.log.Timber

@Composable
fun DashboardScreen(
    onBackPressed: () -> Boolean,
    windowPaddings: PaddingValues,
    navController: NavHostController,
    commonViewModel: ExpenseTrackerSharedViewmodel,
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
                LifecycleOwnerEvents.DoNothing -> {
                    commonViewModel.dashboardResp = uiState
                }
                is LifecycleOwnerEvents.GoBack -> {
                    onBackPressed.invoke()
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        if(commonViewModel.refreshDashboard){
            dashboardViewModel.handleIntent(DashboardUIIntent.GetALLExpenses())
            commonViewModel.refreshDashboard = false
        }
    }

    val tabs =  listOf(DashboardTab.Reports, DashboardTab.MyExpenses)
    var selectedTab by rememberSaveable { mutableStateOf(tabs.first()) }
    DashboardUI(
        windowPaddings = windowPaddings,
        selectedTab = selectedTab,
        tabs = tabs,
        state = uiState,
        onTabSelected = { selectedTab = it },
        clicks = { it: DashboardUIIntent ->
            commonViewModel.dashboardResp = uiState
            when(it) {
                is DashboardUIIntent.AddNew -> commonViewModel.selectedExpense = null
                is DashboardUIIntent.DeleteExpense -> commonViewModel.selectedExpense = it.expenseItemModel
                is DashboardUIIntent.ExportExpenseAsPDF -> commonViewModel.selectedExpense = it.expenseItemModel
                is DashboardUIIntent.OpenPreview -> commonViewModel.selectedExpense = it.expenseItemModel
                is DashboardUIIntent.ShareExpenseAsText -> commonViewModel.selectedExpense = it.expenseItemModel
                is DashboardUIIntent.ViewExpense -> commonViewModel.selectedExpense = it.expenseItemModel
                else -> {}
            }
            dashboardViewModel.handleIntent(it)
        }
    )
    bottomSheetState.value?.let {
        HandleAppBottomSheet(
            sheetType = it,
            onDismiss = { bottomSheetState.value = null },
        )
    }

}

@Composable
fun DashboardUI(
    windowPaddings: PaddingValues,
    selectedTab: DashboardTab,
    tabs: List<DashboardTab>,
    state: DashboardState,
    onTabSelected: (DashboardTab) -> Unit,
    clicks:(DashboardUIIntent)-> Unit
) {
    Box(modifier = Modifier
        .padding(windowPaddings)
        .fillMaxSize()) {

        Column(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                DashboardTab.Reports -> ReportsScreen(state,clicks)
                DashboardTab.MyExpenses -> MyExpensesScreen(state,clicks)
                else -> ReportsScreen(state,clicks)
            }
        }

        Column(Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .padding(48.dp)) {
            DashboardBottomNavBar(
                modifier = Modifier,
                selectedTab = selectedTab,
                tabs = tabs,
                onTabSelected = { onTabSelected(it)}
            )
        }

    }

}




