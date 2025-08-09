package com.expense.tracker.ui.features.dashboard.states

import com.expense.tracker.data.usecase.ExpensesModel

data class DashboardState(
    val allExpenses: ExpensesModel? = null,
    val historyScreenSelectedDate: String = "",
    val isLoading: Boolean = false
)