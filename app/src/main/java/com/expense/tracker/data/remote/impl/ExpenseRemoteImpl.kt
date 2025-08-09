package com.expense.tracker.data.remote.impl

import com.expense.tracker.data.remote.dto.ExpenseDTO
import com.expense.tracker.data.remote.remote.ExpenseRemote
import com.expense.tracker.data.remote.service.ExpenseApi
import javax.inject.Inject

class ExpenseRemoteImpl @Inject constructor(private val expenseApi: ExpenseApi): ExpenseRemote {
    override suspend fun getUserExpenses(): ExpenseDTO {
        return expenseApi.getUserExpenses()
    }
}