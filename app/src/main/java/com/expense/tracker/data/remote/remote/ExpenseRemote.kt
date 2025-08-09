package com.expense.tracker.data.remote.remote

import com.expense.tracker.data.remote.dto.ExpenseDTO

interface ExpenseRemote{
    suspend fun getUserExpenses(): ExpenseDTO
}