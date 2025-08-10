package com.expense.tracker.commons.components

import android.app.DatePickerDialog
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import java.time.ZoneId
import java.util.Calendar
import java.util.Date

@Composable
fun ShowDatePickerDialog(
    context: Context,
    selected: Long = System.currentTimeMillis(),
    minDateMillis: Long? = null,
    maxDateMillis: Long? = null,
    onDateSelected: (Date) -> Unit,
    onDismiss: () -> Unit
) {

    val dialogShown = remember { mutableStateOf(false) }
    val selectedDate = Date(selected).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()

    if (!dialogShown.value) {
        dialogShown.value = true
        val datePickerDialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val pickedDate = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }.time
                onDateSelected(pickedDate)
            },
            selectedDate.year,
            selectedDate.monthValue - 1,
            selectedDate.dayOfMonth
        )
        minDateMillis?.let { datePickerDialog.datePicker.minDate = it }
        maxDateMillis?.let { datePickerDialog.datePicker.maxDate = it }
        datePickerDialog.setOnCancelListener { onDismiss() }
        datePickerDialog.show()
    }
}
