package com.expense.tracker.data.usecase

import com.expense.tracker.commons.toFormattedString
import com.expense.tracker.data.cache.cache_source.AppGeneratedExpenseCache
import com.expense.tracker.data.cache.entity.AppGeneratedExpenseEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date
import java.util.UUID
import javax.inject.Inject

class ManageAppGeneratedExpenseUseCase @Inject constructor(
    private val cache: AppGeneratedExpenseCache,
    private val mapper: AppGenExpenseMapper
) {


    suspend fun addOrUpdateExpense(model: ExpensesModel.ExpenseItemModel) {
        cache.addOrUpdate(mapper.modelToEntity(model))
    }

    suspend fun removeExpenseById(id: String) {
        cache.removeById(id)
    }
}

class AppGenExpenseMapper @Inject constructor() {

    private val gson = Gson()

    fun modelToEntity(model: ExpensesModel.ExpenseItemModel): AppGeneratedExpenseEntity {
        return AppGeneratedExpenseEntity(
            id = model.id.ifBlank { UUID.randomUUID().toString() },
            amount = model.amount,
            billImageUrl = model.billImageUrl,
            category = gson.toJson(model.category),
            currency = model.currency,
            notes = model.notes,
            paymentMethod = model.paymentMethod,
            timestamp = model.timestamp.ifBlank {
                Date().toFormattedString()
            },
            locallyEntered = model.locallyEntered
        )
    }

    fun entityToModel(entity: AppGeneratedExpenseEntity): ExpensesModel.ExpenseItemModel {
        return ExpensesModel.ExpenseItemModel(
            id = entity.id,
            amount = entity.amount,
            billImageUrl = entity.billImageUrl,
            category = gson.fromJson(entity.category, object : TypeToken<List<String>>() {}.type),
            currency = entity.currency,
            notes = entity.notes,
            paymentMethod = entity.paymentMethod,
            timestamp = entity.timestamp,
            locallyEntered = entity.locallyEntered
        )
    }
}
