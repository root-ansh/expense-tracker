package com.expense.tracker.ui.features.dashboard.intents

import com.expense.tracker.data.usecase.ExpensesModel

sealed interface DashboardUIIntent {
    class GetALLExpenses : DashboardUIIntent
    class AddNew: DashboardUIIntent
    class ViewExpense(val expenseItemModel: ExpensesModel.ExpenseItemModel): DashboardUIIntent
    class DeleteExpense(val expenseItemModel: ExpensesModel.ExpenseItemModel): DashboardUIIntent
    class OpenPreview(val expenseItemModel: ExpensesModel.ExpenseItemModel): DashboardUIIntent
    class ShowDateChooser: DashboardUIIntent
    class ShareExpenseAsText(val expenseItemModel: ExpensesModel.ExpenseItemModel): DashboardUIIntent
    class ExportExpenseAsPDF(val expenseItemModel: ExpensesModel.ExpenseItemModel): DashboardUIIntent
}