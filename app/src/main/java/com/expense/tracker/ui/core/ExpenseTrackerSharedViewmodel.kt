package com.expense.tracker.ui.core

import androidx.lifecycle.ViewModel
import com.expense.tracker.data.usecase.ExpensesModel
import com.expense.tracker.ui.features.dashboard.states.DashboardState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ExpenseTrackerSharedViewmodel @Inject constructor() : ViewModel(){
    var dashboardResp: DashboardState? = null
    var selectedExpense: ExpensesModel.ExpenseItemModel? = null
    var refreshDashboard: Boolean = false
}

