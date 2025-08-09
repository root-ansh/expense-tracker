package com.expense.tracker.data.cache.impl

import com.expense.tracker.data.cache.cache_source.AppGeneratedExpenseCache
import com.expense.tracker.data.cache.dao.AppGeneratedExpensesDao
import com.expense.tracker.data.cache.entity.AppGeneratedExpenseEntity
import javax.inject.Inject

class AppGeneratedExpenseCacheImpl @Inject constructor(
    private val dao: AppGeneratedExpensesDao
) : AppGeneratedExpenseCache {

    override suspend fun getAllAppGeneratedExpenses(): List<AppGeneratedExpenseEntity> = dao.getAllAppGeneratedExpenses()

    override suspend fun getById(id: String): AppGeneratedExpenseEntity? = dao.getExpenseById(id)

    override suspend fun addOrUpdate(expense: AppGeneratedExpenseEntity) {
        dao.insertOrUpdate(expense)
    }

    override suspend fun removeById(id: String) {
        dao.deleteExpenseById(id)
    }
}