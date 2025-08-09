package com.expense.tracker.ui.features.dashboard.intents

import com.expense.tracker.data.usecase.ExpensesModel

sealed interface DashboardUIIntent {
    class GetALLExpenses : DashboardUIIntent
    class AddNew: DashboardUIIntent
    class ViewExpense(val expenseItemModel: ExpensesModel.ExpenseItemModel): DashboardUIIntent
    class DeleteExpense: DashboardUIIntent
    class OpenPreview: DashboardUIIntent
    class ShowDateChooser: DashboardUIIntent
}