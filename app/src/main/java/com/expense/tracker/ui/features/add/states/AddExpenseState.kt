package com.expense.tracker.ui.features.add.states

import com.expense.tracker.commons.formattedAsAmount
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



    fun todayAmount(old: Double?): String{
        val amtDouble = amount.toDoubleOrNull()?:0.0
        val amountINR = if (currency.equals("$", true)) amtDouble * 85 else amtDouble
        val total = amountINR+(old?:0.0)
        return if(total<1) "" else total.formattedAsAmount()
    }
}