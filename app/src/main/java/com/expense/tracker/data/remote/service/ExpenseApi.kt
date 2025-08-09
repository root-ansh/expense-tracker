package com.expense.tracker.data.remote.service

import com.expense.tracker.data.NetworkDIModule
import com.expense.tracker.data.remote.dto.ExpenseDTO
import retrofit2.http.GET

interface ExpenseApi {
    @GET(NetworkDIModule.URL_PATH)
    suspend fun getUserExpenses(): ExpenseDTO
}