package com.expense.tracker.data.remote.dto

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class ExpenseDTO(val data:List<ExpenseItemDTO>){
    @Keep
    data class ExpenseItemDTO(
        val amount: Double = 0.0,
        @SerializedName("bill_imageurl") val billImageUrl: String? = null,
        val category: List<String> = listOf(),
        val currency: String = "",
        val id: String = "",
        val notes: String? = null,
        @SerializedName("payment_method") val paymentMethod: String = "",
        val timestamp: String = ""
    )
}