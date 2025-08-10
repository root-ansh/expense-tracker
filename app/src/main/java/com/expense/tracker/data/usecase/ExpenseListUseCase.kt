package com.expense.tracker.data.usecase

import androidx.annotation.Keep
import com.expense.tracker.commons.DateFormats
import com.expense.tracker.commons.capitaliseEachWord
import com.expense.tracker.commons.toDate
import com.expense.tracker.commons.toDateString
import com.expense.tracker.data.remote.dto.ExpenseDTO
import com.expense.tracker.data.remote.remote.ExpenseRemote
import com.expense.tracker.data.cache.entity.ExpenseRemoteCacheEntity
import com.expense.tracker.data.cache.cache_source.ExpensesRemoteCache
import com.expense.tracker.data.cache.cache_source.AppGeneratedExpenseCache
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

class ExpenseListUseCase @Inject constructor(
    private val remote: ExpenseRemote,
    private val remoteCache: ExpensesRemoteCache,
    private val expenseMapper: ExpenseMapper,
    private val userItemCache: AppGeneratedExpenseCache,
    private val userItemMapper: AppGenExpenseMapper

)  {
    suspend fun getAllGeneratedExpensesCached(): ExpensesModel {
        val cached = userItemCache.getAllAppGeneratedExpenses().map { userItemMapper.entityToModel(it) }
        return ExpensesModel(cached)
    }


    suspend fun getAllExpensesCached(): ExpensesModel?{
        val userGenerated = getAllGeneratedExpensesCached()
        Timber.tag("check").d("user generated = $userGenerated")
        val cache =  remoteCache.getUserExpenses()
        val dto = expenseMapper.entityToDto(cache)
        val model = expenseMapper.dtoToUiModel(dto)
        val allEntries = userGenerated.data + model?.data.orEmpty()
        val finalModel = ExpensesModel(allEntries.sortedByDescending { it.timestamp.toDate() })
        return finalModel

    }

    suspend fun getAllExpenses(): ExpensesModel?{
        val serverResp = remote.getUserExpenses()
        val entity = expenseMapper.dtoToEntity(serverResp)
        if(entity==null) return expenseMapper.dtoToUiModel(serverResp)
        remoteCache.saveExpenses(entity)
        return getAllExpensesCached()
    }
}


class ExpenseMapper @Inject constructor() {
    fun dtoToUiModel(dto: ExpenseDTO?): ExpensesModel?{
        dto?:return null
        return ExpensesModel(
            data = dto.data.map { dtoItem->
                ExpensesModel.ExpenseItemModel(
                    amount = dtoItem.amount,
                    billImageUrl = dtoItem.billImageUrl.orEmpty(),
                    category = dtoItem.category,
                    currency = dtoItem.currency,
                    id = dtoItem.id,
                    notes = dtoItem.notes,
                    paymentMethod = dtoItem.paymentMethod,
                    timestamp = dtoItem.timestamp
                )
            })
    }
    fun dtoToEntity( dto: ExpenseDTO): ExpenseRemoteCacheEntity? {
        return runCatching {
            val json = Gson().toJson(dto).orEmpty()
            ExpenseRemoteCacheEntity(dtoJson = json)
        }.getOrElse {
            it.printStackTrace()
            null
        }
    }
    fun entityToDto(entity: ExpenseRemoteCacheEntity?): ExpenseDTO?{
        return runCatching {
            val type = object : TypeToken<ExpenseDTO>() {}.type
            val dto: ExpenseDTO = Gson().fromJson(entity?.dtoJson,type)
            dto
        }.getOrElse {
            it.printStackTrace()
            null
        }
    }
}
@Keep
data class ExpensesModel(val data: List<ExpenseItemModel>) {
    @Keep
    data class ExpenseItemModel(
        val amount: Double = 0.0,
        val billImageUrl: String = "",
        val category: List<String> = listOf(),
        val currency: String = "",
        val id: String = "",
        val notes: String? = null,
        val paymentMethod: String = "",
        val timestamp: String = "",
        val locallyEntered: Boolean = false
    ){
        fun currencyIcon(): String{
            return if (currency.equals("USD",true)) "$" else "₹"
        }
        fun paymentMethodUi(): String{
            return paymentMethod.split("_").joinToString(" ").capitaliseEachWord()
        }
        fun getTime(): String{
            return timestamp.toDateString(expectedFormat = DateFormats.TIME_12H_AM_PM)
        }

        fun getDate(): String{
            return timestamp.toDateString(expectedFormat = DateFormats.DD_MM_YYYY_SLASH)
        }

        fun amountInINR(): Double {
            return if (currency.equals("USD", true)) amount * 85 else amount
        }
    }

    fun getTodayExpenses(): Double {
        val todayCal = Calendar.getInstance()
        val filtered = data.filter {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val date = runCatching { sdf.parse(it.timestamp) }.getOrNull()
            date?.let {
                val cal = Calendar.getInstance().apply { time = date }
                cal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                        cal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)
            } ?: false
        }
        Timber.d("Today expenses picked: ${filtered.map { it.id to it.amountInINR() }}")
        return filtered.sumOf { it.amountInINR() }
    }

    fun groupByCategory(): List<Pair<String, Double>> {
        return data
            .flatMap { expense -> expense.category.map { cat -> cat to expense.amountInINR() } }
            .groupBy({ it.first }, { it.second })
            .map {
                Timber.d("Category '${it.key}' items: ${it.value}")
                it.key to it.value.sum()
            }
    }

    fun filteredByDate(date: String):List<ExpenseItemModel>{
        if(date.isBlank()) return data
        val dateCal = Calendar.getInstance()
        dateCal.time = date.toDate()?:Date()
        val filtered = data.filter {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val date = runCatching { sdf.parse(it.timestamp) }.getOrNull()
            date?.let {
                val cal = Calendar.getInstance().apply { time = date }
                cal.get(Calendar.YEAR) == dateCal.get(Calendar.YEAR) &&
                        cal.get(Calendar.DAY_OF_YEAR) == dateCal.get(Calendar.DAY_OF_YEAR)
            } ?: false
        }
        Timber.d("Today expenses picked: ${filtered.map { it.notes to it.amountInINR() }}")
        return filtered
    }

    fun groupByPaymentMethod(): List<Pair<String, Double>> {
        return data
            .groupBy({ it.paymentMethodUi() }, { it.amountInINR() })
            .map {
                Timber.d("Payment method '${it.key}' items: ${it.value}")
                it.key to it.value.sum()
            }
    }

    fun top5MostExpensivePurchases() :List<Pair<String, Double>> {

        val sorted = data.map { it.notes.orEmpty() to it.amountInINR() }.sortedByDescending { it.second }.take(5)
        Timber.d("Top 5 expensive purchases: $sorted")
        return sorted
    }

    fun groupByMonth(): List<Pair<String, Double>> {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        val monthFormat = SimpleDateFormat("MMMM-yyyy", Locale.getDefault())

        return data.mapNotNull { expense ->
            val date = runCatching { sdf.parse(expense.timestamp) }.getOrNull()
            date?.let { monthFormat.format(it) to expense.amountInINR() }
        }.groupBy({ it.first }, { it.second })
            .map {
                Timber.d("Month '${it.key}' items: ${it.value}")
                it.key to it.value.sum()
            }
    }
}


