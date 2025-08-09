package com.expense.tracker.data.cache.cache_source

import com.expense.tracker.data.cache.entity.AppGeneratedExpenseEntity


interface AppGeneratedExpenseCache {
    suspend fun getAllAppGeneratedExpenses(): List<AppGeneratedExpenseEntity>
    suspend fun getById(id: String): AppGeneratedExpenseEntity?
    suspend fun addOrUpdate(expense: AppGeneratedExpenseEntity)
    suspend fun removeById(id: String)
}



