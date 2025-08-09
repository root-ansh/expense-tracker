package com.expense.tracker.ui.features.dashboard.states

import com.expense.tracker.data.usecase.ExpensesModel

data class DashboardState(
    val allExpenses: ExpensesModel? = null,
    val historyScreenSelectedDate: String = "Today",
    val isLoading: Boolean = false,
    val todayExpenses: Double = 0.0,
    val categoryGrouped:List<Pair<String, Double>> = listOf(),
    val paymentGrouped:List<Pair<String, Double>> = listOf(),
    val monthGrouped:List<Pair<String, Double>> = listOf(),
    val top5MostExpensivePurchases: List<Double> =listOf()

    )