package com.expense.tracker.data.cache.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.expense.tracker.data.CacheDiModule
import com.expense.tracker.data.cache.entity.ExpenseRemoteCacheEntity

@Dao
interface ExpenseRemoteCacheDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun saveData(expenseRemoteCacheEntity: ExpenseRemoteCacheEntity): Long

    @Query("SELECT * FROM ${CacheDiModule.CacheConstants.TABLE_EXPENSE_SERVERCACHE} LIMIT 1")
    suspend fun getData(): List<ExpenseRemoteCacheEntity>?
}