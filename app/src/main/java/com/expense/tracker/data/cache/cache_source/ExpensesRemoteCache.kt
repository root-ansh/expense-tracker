package com.expense.tracker.data.cache.cache_source

import com.expense.tracker.data.cache.entity.ExpenseRemoteCacheEntity

interface ExpensesRemoteCache{
    suspend fun getUserExpenses(): ExpenseRemoteCacheEntity?
    suspend fun saveExpenses(expenseRemoteCacheEntity: ExpenseRemoteCacheEntity): Long
}