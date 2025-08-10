package com.expense.tracker.ui.features.add.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expense.tracker.R
import com.expense.tracker.commons.LifecycleOwnerEvents
import com.expense.tracker.commons.toFormattedString
import com.expense.tracker.data.usecase.ManageAppGeneratedExpenseUseCase
import com.expense.tracker.ui.features.add.intents.AddExpenseUIIntent
import com.expense.tracker.ui.features.add.states.AddExpenseState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val manageGeneratedExpenseUseCase: ManageAppGeneratedExpenseUseCase
): ViewModel() {

    private val _uiState = MutableStateFlow(AddExpenseState())
    val uiState: StateFlow<AddExpenseState> = _uiState.asStateFlow()

    private val _ownerEvents = MutableSharedFlow<LifecycleOwnerEvents>()
    val ownerEvents: SharedFlow<LifecycleOwnerEvents> = _ownerEvents.asSharedFlow()
    fun handleIntent(intent: AddExpenseUIIntent) {
        viewModelScope.launch {
            when(intent){
                is AddExpenseUIIntent.Init -> {
                    _uiState.update {
                        it.copy(
                            title = null,
                            currency = intent.model?.currencyIcon().orEmpty().ifBlank { "₹" },
                            amount = intent.model?.amount?.toString(),
                            categories = intent.model?.category.orEmpty().ifEmpty { listOf("Food") },
                            paymentMethod = intent.model?.paymentMethodUi().orEmpty().ifBlank { "UPI" },
                            description = intent.model?.notes.orEmpty(),
                            selectedFileName = intent.model?.billImageUrl.orEmpty(),
                            id = intent.model?.id.orEmpty().ifBlank { UUID.randomUUID().toString() },
                            timeStamp = intent.model?.timestamp.orEmpty().ifBlank { Date().toFormattedString() }
                        )
                    }
                }
                is AddExpenseUIIntent.AmountChanged -> { _uiState.update { it.copy(amount = intent.amount) } }
                is AddExpenseUIIntent.CategoryToggled -> {
                    val oldCats = _uiState.value.categories.toMutableSet()
                    if(oldCats.contains(intent.category)) oldCats.remove(intent.category) else oldCats.add(intent.category)
                    _uiState.update { it.copy(categories = oldCats.toList()) }
                }
                is AddExpenseUIIntent.CurrencyChanged -> { _uiState.update { it.copy(currency = intent.currency) } }
                is AddExpenseUIIntent.DescriptionChanged -> { _uiState.update { it.copy(description = intent.description) } }
                is AddExpenseUIIntent.PaymentMethodChanged -> { _uiState.update { it.copy(paymentMethod = intent.paymentMethod) } }
                is AddExpenseUIIntent.TitleChanged -> { _uiState.update { it.copy(title = intent.title) } }
                is AddExpenseUIIntent.SelectFileReceived -> { _uiState.update { it.copy(selectedFileName = intent.path) } }
                AddExpenseUIIntent.SubmitClicked -> {
                    _uiState.update { it.copy(forceShowError = it.isValid()) }
                    if(_uiState.value.isValid()){
                        _uiState.update { it.copy(isLoading = true) }
                        manageGeneratedExpenseUseCase.addOrUpdateExpense(_uiState.value.getModel())
                        _uiState.update { it.copy(isLoading = false) }
                        _ownerEvents.emit(LifecycleOwnerEvents.ShowToast(R.string.added_item_successfully))
                        delay(300)
                        _ownerEvents.emit(LifecycleOwnerEvents.GoBack(refresh=true))
                    }else{
                        _ownerEvents.emit(LifecycleOwnerEvents.ShowToast(R.string.added_item_error))

                    }

                }
            }
        }
    }
}