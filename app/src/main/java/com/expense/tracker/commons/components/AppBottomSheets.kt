package com.expense.tracker.commons.components

import com.expense.tracker.commons.FailureInfo

sealed interface AppBottomSheets{
    data class ErrorBottomSheet(val failureInfo: FailureInfo): AppBottomSheets

}