package com.expense.tracker.data.cache.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.expense.tracker.data.CacheDiModule

@Entity(tableName = CacheDiModule.CacheConstants.TABLE_EXPENSE_ITEMS)
data class AppGeneratedExpenseEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val billImageUrl: String,
    val category: String,
    val currency: String,
    val notes: String?,
    val paymentMethod: String,
    val timestamp: String,
    val locallyEntered: Boolean
)