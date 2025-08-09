package com.expense.tracker.data


import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.expense.tracker.data.CacheDiModule.CacheConstants.TABLE_EXPENSE_ITEMS
import javax.inject.Inject

@Entity(tableName = TABLE_EXPENSE_ITEMS)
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

@Dao
interface AppGeneratedExpensesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(expense: AppGeneratedExpenseEntity): Long

    @Delete
    suspend fun deleteExpense(expense: AppGeneratedExpenseEntity)

    @Query("DELETE FROM $TABLE_EXPENSE_ITEMS WHERE id = :id")
    suspend fun deleteExpenseById(id: String)

    @Query("SELECT * FROM $TABLE_EXPENSE_ITEMS")
    suspend fun getAllAppGeneratedExpenses(): List<AppGeneratedExpenseEntity>

    @Query("SELECT * FROM $TABLE_EXPENSE_ITEMS WHERE id = :id LIMIT 1")
    suspend fun getExpenseById(id: String): AppGeneratedExpenseEntity?
}

interface AppGeneratedExpenseCache {
    suspend fun getAllAppGeneratedExpenses(): List<AppGeneratedExpenseEntity>
    suspend fun getById(id: String): AppGeneratedExpenseEntity?
    suspend fun addOrUpdate(expense: AppGeneratedExpenseEntity)
    suspend fun removeById(id: String)
}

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



