package com.expense.tracker.commons

import android.widget.Toast

sealed interface LifecycleOwnerEvents{
    data class ShowError(val info : FailureInfo): LifecycleOwnerEvents
    data object DoNothing : LifecycleOwnerEvents
    data class NavigateToComposable(val route: String):LifecycleOwnerEvents
    data class ShowToast(val resId: Int, val duration: Int = Toast.LENGTH_SHORT) : LifecycleOwnerEvents
    data class GoBack(val refresh: Boolean=false) : LifecycleOwnerEvents

}