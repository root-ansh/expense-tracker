package com.expense.tracker.ui.features.add.states

import com.expense.tracker.data.usecase.ExpensesModel

data class AddExpenseState(
    val title: String = "",
    val currency: String = "₹",
    val amount: String = "",
    val categories: List<String> = emptyList(),
    val paymentMethod: String = "",
    val description: String = "",
    val selectedFileName: String = "",
    val timeStamp: String = "",
    val id: String = "",
    val isLoading: Boolean = false,
){
    fun getModel() =  ExpensesModel.ExpenseItemModel(
        amount = amount.toDoubleOrNull()?:0.0,
        billImageUrl = selectedFileName,
        category = categories.map { it.lowercase() },
        currency = if(currency.equals("$",true)) "USD" else "INR",
        id = id,
        notes = listOf(title,description).joinToString(" • "),
        paymentMethod = paymentMethod.split(" ").joinToString("_").lowercase(),
        timestamp = timeStamp,
        locallyEntered = true
    )
}