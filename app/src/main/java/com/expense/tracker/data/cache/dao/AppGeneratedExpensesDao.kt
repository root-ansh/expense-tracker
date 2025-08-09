package com.expense.tracker.data.cache.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.expense.tracker.data.CacheDiModule
import com.expense.tracker.data.cache.entity.AppGeneratedExpenseEntity

@Dao
interface AppGeneratedExpensesDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertOrUpdate(expense: AppGeneratedExpenseEntity): Long

    @Delete
    suspend fun deleteExpense(expense: AppGeneratedExpenseEntity)

    @Query("DELETE FROM ${CacheDiModule.CacheConstants.TABLE_EXPENSE_ITEMS} WHERE id = :id")
    suspend fun deleteExpenseById(id: String)

    @Query("SELECT * FROM ${CacheDiModule.CacheConstants.TABLE_EXPENSE_ITEMS}")
    suspend fun getAllAppGeneratedExpenses(): List<AppGeneratedExpenseEntity>

    @Query("SELECT * FROM ${CacheDiModule.CacheConstants.TABLE_EXPENSE_ITEMS} WHERE id = :id LIMIT 1")
    suspend fun getExpenseById(id: String): AppGeneratedExpenseEntity?
}