package com.expense.tracker.data.usecase

import androidx.annotation.Keep
import com.expense.tracker.commons.DateFormats
import com.expense.tracker.commons.toDateString
import com.expense.tracker.data.remote.dto.ExpenseDTO
import com.expense.tracker.data.remote.remote.ExpenseRemote
import com.expense.tracker.data.cache.entity.ExpenseRemoteCacheEntity
import com.expense.tracker.data.cache.cache_source.ExpensesRemoteCache
import com.expense.tracker.data.cache.cache_source.AppGeneratedExpenseCache
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import timber.log.Timber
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
        val finalModel = ExpensesModel(userGenerated.data+model?.data.orEmpty())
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
                    billImageUrl = dtoItem.billImageUrl,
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
data class ExpensesModel(val data:List<ExpenseItemModel>){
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
            return  if(currency.equals("USD",true)) "$" else "₹"
        }
        fun paymentMethodUi(): String{
            return paymentMethod.split("_").joinToString(" ")
        }
        fun getTime(): String{
            return timestamp.toDateString(expectedFormat = DateFormats.TIME_12H_AM_PM)
        }

        fun getDate(): String{
            return timestamp.toDateString(expectedFormat = DateFormats.DD_MM_YYYY_SLASH)
        }
    }
}

