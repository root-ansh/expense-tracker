package com.expense.tracker.ui

import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expense.tracker.commons.FailureInfo
import com.expense.tracker.commons.extractFailureInfo
import com.expense.tracker.data.ExpenseListUseCase
import com.expense.tracker.data.ExpensesModel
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
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ExpenseTrackerSharedViewmodel @Inject constructor() : ViewModel()

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val expenseListUseCase: ExpenseListUseCase
): ViewModel(){

    private val _uiState = MutableStateFlow(DashboardState())
    val uiState: StateFlow<DashboardState> = _uiState.asStateFlow()

    private val _ownerEvents = MutableSharedFlow<LifecycleOwnerEvents>()
    val ownerEvents: SharedFlow<LifecycleOwnerEvents> = _ownerEvents.asSharedFlow()

    fun handleIntent(intent: DashboardUIIntent) {
        when (intent) {
            is DashboardUIIntent.GetALLExpenses -> {getAllExpensesAndEmit()}
            is DashboardUIIntent.AddNew -> TODO()
            is DashboardUIIntent.DeleteExpense -> TODO()
            is DashboardUIIntent.OpenPreview -> TODO()
        }
    }

    private fun getAllExpensesAndEmit() {
        viewModelScope.launch {
            runCatching<Unit> {
                //show cached first
                val cached = expenseListUseCase.getAllExpensesCached()
                _uiState.update { it.copy(allExpenses = cached, isLoading = false) }
                getAllLiveExpensesAndEmit()
            }.getOrElse {
                _ownerEvents.emit(LifecycleOwnerEvents.ShowError(it.extractFailureInfo()))
            }
        }

    }

    private suspend fun getAllLiveExpensesAndEmit() {
        runCatching {
            val resp = expenseListUseCase.getAllExpenses()
            _uiState.update { it.copy(isLoading = true) }
            delay(300)
            _uiState.update { it.copy(allExpenses = resp, isLoading = false) }
            _ownerEvents.emit(LifecycleOwnerEvents.DoNothing)
        }.getOrElse {
            _ownerEvents.emit(LifecycleOwnerEvents.ShowError(it.extractFailureInfo()))
        }
    }
}

sealed interface DashboardUIIntent {
    class GetALLExpenses : DashboardUIIntent
    class AddNew: DashboardUIIntent
    class DeleteExpense: DashboardUIIntent
    class OpenPreview: DashboardUIIntent
}
sealed interface LifecycleOwnerEvents{
    data class ShowError(val info : FailureInfo): LifecycleOwnerEvents
    data object DoNothing : LifecycleOwnerEvents
    data class NavigateToComposable(val route: String):LifecycleOwnerEvents
    data class ShowToast(val resId: Int, val duration: Int = Toast.LENGTH_SHORT) : LifecycleOwnerEvents

}
data class DashboardState(
    val allExpenses: ExpensesModel? = null,
    val historyScreenSelectedDate: String = "",
    val isLoading: Boolean = false
)

