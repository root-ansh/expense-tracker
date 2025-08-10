package com.expense.tracker.ui.features.add.intents

import com.expense.tracker.data.usecase.ExpensesModel

sealed interface AddExpenseUIIntent {
    data class Init(val model: ExpensesModel.ExpenseItemModel?): AddExpenseUIIntent
    data class TitleChanged(val title: String) : AddExpenseUIIntent
    data class CurrencyChanged(val currency: String) : AddExpenseUIIntent
    data class AmountChanged(val amount: String) : AddExpenseUIIntent
    data class CategoryToggled(val category: String) : AddExpenseUIIntent
    data class PaymentMethodChanged(val paymentMethod: String) : AddExpenseUIIntent
    data class DescriptionChanged(val description: String) : AddExpenseUIIntent
    data class SelectFileReceived(val path: String) : AddExpenseUIIntent
    object SubmitClicked : AddExpenseUIIntent
}