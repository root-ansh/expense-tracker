package com.expense.tracker.data

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import javax.inject.Inject



@Keep
data class ExpenseDTO(val data:List<ExpenseItemDTO>){
    @Keep
    data class ExpenseItemDTO(
        val amount: Double = 0.0,
        @SerializedName("bill_imageurl") val billImageUrl: String = "",
        val category: List<String> = listOf(),
        val currency: String = "",
        val id: String = "",
        val notes: String? = null,
        @SerializedName("payment_method") val paymentMethod: String = "",
        val timestamp: String = ""
    )
}



interface ExpenseApi {
    @GET(NetworkDIModule.URL_PATH)
    suspend fun getUserExpenses(): ExpenseDTO
}

interface ExpenseRemote{
    suspend fun getUserExpenses(): ExpenseDTO
}

class ExpenseRemoteImpl @Inject constructor(private val expenseApi: ExpenseApi): ExpenseRemote {
    override suspend fun getUserExpenses(): ExpenseDTO {
        return expenseApi.getUserExpenses()
    }
}


