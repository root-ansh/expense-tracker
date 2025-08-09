package com.expense.tracker.ui.features.dashboard.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.expense.tracker.data.usecase.ExpensesModel
import com.expense.tracker.ui.features.dashboard.intents.DashboardUIIntent

@Composable
fun ExpenseCard(item: ExpensesModel.ExpenseItemModel, clicks: (DashboardUIIntent) -> Unit) {
    Text(item.toString())
}