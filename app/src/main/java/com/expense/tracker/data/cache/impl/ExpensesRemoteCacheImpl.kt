package com.expense.tracker.data.cache.impl

import com.expense.tracker.data.cache.cache_source.ExpensesRemoteCache
import com.expense.tracker.data.cache.dao.ExpenseRemoteCacheDao
import com.expense.tracker.data.cache.entity.ExpenseRemoteCacheEntity
import javax.inject.Inject

class ExpensesRemoteCacheImpl @Inject constructor(private val expensesDao: ExpenseRemoteCacheDao):
    ExpensesRemoteCache {
    override suspend fun getUserExpenses(): ExpenseRemoteCacheEntity? {
        return expensesDao.getData()?.firstOrNull()
    }

    override suspend fun saveExpenses(expenseRemoteCacheEntity: ExpenseRemoteCacheEntity): Long {
        return expensesDao.saveData(expenseRemoteCacheEntity)
    }
}