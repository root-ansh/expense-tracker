package com.expense.tracker.ui.features.dashboard.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expense.tracker.commons.extractFailureInfo
import com.expense.tracker.data.usecase.ExpenseListUseCase
import com.expense.tracker.data.usecase.ExpensesModel
import com.expense.tracker.data.usecase.ManageAppGeneratedExpenseUseCase
import com.expense.tracker.commons.LifecycleOwnerEvents
import com.expense.tracker.ui.core.AppRoutes
import com.expense.tracker.ui.features.dashboard.intents.DashboardUIIntent
import com.expense.tracker.ui.features.dashboard.states.DashboardState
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
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val expenseListUseCase: ExpenseListUseCase,
    private val manageGeneratedExpenseUseCase: ManageAppGeneratedExpenseUseCase
): ViewModel(){

    private val _uiState = MutableStateFlow(DashboardState())
    val uiState: StateFlow<DashboardState> = _uiState.asStateFlow()

    private val _ownerEvents = MutableSharedFlow<LifecycleOwnerEvents>()
    val ownerEvents: SharedFlow<LifecycleOwnerEvents> = _ownerEvents.asSharedFlow()

    fun handleIntent(intent: DashboardUIIntent) {
        when (intent) {
            is DashboardUIIntent.GetALLExpenses -> {getAllCachedExpensesAndEmit()}
            is DashboardUIIntent.AddNew -> {
                viewModelScope.launch {
                    _ownerEvents.emit(LifecycleOwnerEvents.NavigateToComposable(AppRoutes.AddOrEditExpense.route))
                }
            }
            is DashboardUIIntent.DeleteExpense -> {
                viewModelScope.launch {
                    val model = _uiState.value.allExpenses?.data?.firstOrNull()!!
                    manageGeneratedExpenseUseCase.removeExpenseById(model.id)
                    getAllCachedExpensesAndEmit(true)
                }
            }
            is DashboardUIIntent.OpenPreview -> TODO()
            is DashboardUIIntent.ViewExpense -> {
                viewModelScope.launch {
                    _ownerEvents.emit(LifecycleOwnerEvents.NavigateToComposable(AppRoutes.AddOrEditExpense.route))
                }
            }
            is DashboardUIIntent.ShowDateChooser -> TODO()
        }
    }

    private fun getAllCachedExpensesAndEmit(cacheOnly: Boolean = false) {
        viewModelScope.launch {
            runCatching<Unit> {
                //show cached first
                val cached = expenseListUseCase.getAllExpensesCached()
                _uiState.update { it.copy(allExpenses = cached, isLoading = false) }
                if(!cacheOnly)getAllLiveExpensesAndEmit()
            }.getOrElse {
                _ownerEvents.emit(LifecycleOwnerEvents.ShowError(it.extractFailureInfo()))
            }
        }

    }

    private suspend fun getAllLiveExpensesAndEmit() {
        runCatching {
            val resp = expenseListUseCase.getAllExpenses()
            _uiState.update { it.copy(isLoading = true) }
            delay(200)
            _uiState.update { it.copy(allExpenses = resp, isLoading = false) }
            _ownerEvents.emit(LifecycleOwnerEvents.DoNothing)
        }.getOrElse {
            _ownerEvents.emit(LifecycleOwnerEvents.ShowError(it.extractFailureInfo()))
        }
    }
}
