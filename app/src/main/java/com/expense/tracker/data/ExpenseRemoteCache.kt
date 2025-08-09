package com.expense.tracker.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.expense.tracker.data.CacheDiModule.CacheConstants.TABLE_EXPENSE_SERVERCACHE
import javax.inject.Inject


@Entity(tableName = TABLE_EXPENSE_SERVERCACHE)
data class ExpenseRemoteCacheEntity(
    @PrimaryKey(autoGenerate = false) val id: Long = 1,
    val dtoJson: String
)
@Dao
interface ExpenseRemoteCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveData(expenseRemoteCacheEntity: ExpenseRemoteCacheEntity): Long

    @Query("SELECT * FROM $TABLE_EXPENSE_SERVERCACHE LIMIT 1")
    suspend fun getData(): List<ExpenseRemoteCacheEntity>?
}

interface ExpensesRemoteCache{
    suspend fun getUserExpenses(): ExpenseRemoteCacheEntity?
    suspend fun saveExpenses(expenseRemoteCacheEntity: ExpenseRemoteCacheEntity): Long
}

class ExpensesRemoteCacheImpl @Inject constructor(private val expensesDao: ExpenseRemoteCacheDao): ExpensesRemoteCache {
    override suspend fun getUserExpenses(): ExpenseRemoteCacheEntity? {
        return expensesDao.getData()?.firstOrNull()
    }

    override suspend fun saveExpenses(expenseRemoteCacheEntity: ExpenseRemoteCacheEntity): Long {
        return expensesDao.saveData(expenseRemoteCacheEntity)
    }
}

