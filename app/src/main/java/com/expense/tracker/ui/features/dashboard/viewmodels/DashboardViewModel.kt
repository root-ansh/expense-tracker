package com.expense.tracker.ui.features.dashboard.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expense.tracker.commons.extractFailureInfo
import com.expense.tracker.data.usecase.ExpenseListUseCase
import com.expense.tracker.data.usecase.ExpensesModel
import com.expense.tracker.data.usecase.ManageAppGeneratedExpenseUseCase
import com.expense.tracker.commons.LifecycleOwnerEvents
import com.expense.tracker.commons.LifecycleOwnerEvents.*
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
import kotlin.collections.orEmpty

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
                    _ownerEvents.emit(NavigateToComposable(AppRoutes.AddOrEditExpense.route))
                }
            }
            is DashboardUIIntent.DeleteExpense -> {
                viewModelScope.launch {
                    val model = _uiState.value.allExpenses?.data?.firstOrNull()!!
                    manageGeneratedExpenseUseCase.removeExpenseById(model.id)
                    getAllCachedExpensesAndEmit(true)
                }
            }
            is DashboardUIIntent.OpenPreview -> {
                viewModelScope.launch {
                    _ownerEvents.emit(NavigateToComposable(AppRoutes.Preview.route))
                }
            }
            is DashboardUIIntent.ViewExpense -> {
                viewModelScope.launch {
                    _ownerEvents.emit(NavigateToComposable(AppRoutes.AddOrEditExpense.route))
                }
            }
            is DashboardUIIntent.OnFilterDateSelected -> {
                _uiState.update { it.copy(historyScreenSelectedDate = intent.date) }
                getAllCachedExpensesAndEmit(true)
            }
            is DashboardUIIntent.ShowDateChooser -> {}
            is DashboardUIIntent.ExportExpenseAsPDF -> {}

        }
    }

    private fun getAllCachedExpensesAndEmit(cacheOnly: Boolean = false) {
        viewModelScope.launch {
            runCatching<Unit> {
                //show cached first
                _uiState.update { it.copy(isLoading = true) }
                val cached = expenseListUseCase.getAllExpensesCached()
                val filter = cached?.filteredByDate(_uiState.value.historyScreenSelectedDate).orEmpty()
                val today = cached?.getTodayExpenses()?:0.0
                val cat = cached?.groupByCategory().orEmpty()
                val pay = cached?.groupByPaymentMethod().orEmpty()
                val mon = cached?.groupByMonth().orEmpty()
                val top = cached?.top5MostExpensivePurchases().orEmpty()

                _uiState.update { it.copy(allExpenses = cached, allExpensesFiltered = filter, todayExpenses = today, categoryGrouped = cat, paymentGrouped = pay, monthGrouped = mon, top5MostExpensivePurchases = top, isLoading = false) }
                if(!cacheOnly)getAllLiveExpensesAndEmit()
            }.getOrElse {
                _ownerEvents.emit(ShowError(it.extractFailureInfo()))
            }
        }

    }

    private suspend fun getAllLiveExpensesAndEmit() {
        runCatching {
            val resp = expenseListUseCase.getAllExpenses()
            _uiState.update { it.copy(isLoading = true) }
            val today = resp?.getTodayExpenses()?:0.0
            val filter = resp?.filteredByDate(_uiState.value.historyScreenSelectedDate).orEmpty()
            val cat = resp?.groupByCategory().orEmpty()
            val pay = resp?.groupByPaymentMethod().orEmpty()
            val mon = resp?.groupByMonth().orEmpty()
            val top = resp?.top5MostExpensivePurchases().orEmpty()
            _uiState.update { it.copy(allExpenses = resp, allExpensesFiltered = filter, todayExpenses = today, categoryGrouped = cat, paymentGrouped = pay, monthGrouped = mon, top5MostExpensivePurchases = top, isLoading = false) }
            _ownerEvents.emit(DoNothing)
        }.getOrElse {
            _ownerEvents.emit(ShowError(it.extractFailureInfo()))
        }
    }
}
