package com.expense.tracker.ui.features.dashboard.intents

sealed interface DashboardUIIntent {
    class GetALLExpenses : DashboardUIIntent
    class AddNew: DashboardUIIntent
    class ViewExpense: DashboardUIIntent
    class DeleteExpense: DashboardUIIntent
    class OpenPreview: DashboardUIIntent
    class ShowDateChooser: DashboardUIIntent
}