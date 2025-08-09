package com.expense.tracker.data.cache.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.expense.tracker.data.CacheDiModule

@Entity(tableName = CacheDiModule.CacheConstants.TABLE_EXPENSE_SERVERCACHE)
data class ExpenseRemoteCacheEntity(
    @PrimaryKey(autoGenerate = false) val id: Long = 1,
    val dtoJson: String
)