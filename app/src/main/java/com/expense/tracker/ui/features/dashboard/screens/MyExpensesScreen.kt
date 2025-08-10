package com.expense.tracker.ui.features.dashboard.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography
import com.expense.tracker.ui.features.dashboard.components.ExpenseCard
import com.expense.tracker.ui.features.dashboard.components.ExpensesScreenLoader
import com.expense.tracker.ui.features.dashboard.intents.DashboardUIIntent
import com.expense.tracker.ui.features.dashboard.states.DashboardState
import java.util.UUID
import kotlin.collections.orEmpty

@Composable
fun MyExpensesScreen(
    state: DashboardState = DashboardState(), clicks: (DashboardUIIntent) -> Unit = {}
) {
    ExpensesScreenLoader(isVisible = state.isLoading)

    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "My Expenses",
                style = typography.titleLarge,
                modifier = Modifier.padding(top = 24.dp)
            )
        }
        item { TodaySpent(state,clicks) }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val selectedDate = state.historyScreenSelectedDate.orEmpty()
                val pickerText = if(selectedDate.isBlank()) "Show Results for a particular date" else "change"
                val text = buildAnnotatedString {
                    if(selectedDate.isNotBlank()){
                        append("Showing Results for ")
                        withStyle(style = SpanStyle(fontWeight = FontWeight.ExtraBold, textDecoration = TextDecoration.Underline)){
                            append(selectedDate)
                        }
                    }
                    else{
                        append("Showing All Expenses")
                    }

                }
                Text(
                    text = text,
                    style = typography.bodySmall
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Filled.DateRange,
                    contentDescription = null,
                    tint = colors.stateActive,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { clicks.invoke(DashboardUIIntent.ShowDateChooser()) }
                )
                Text(
                    pickerText,
                    style = typography.bodySmallB,
                    color = colors.stateActive,
                    modifier = Modifier.clickable { clicks.invoke(DashboardUIIntent.ShowDateChooser()) }
                )
                if(selectedDate.isNotBlank()){
                    Text(
                        text = " | clear",
                        style = typography.bodySmallB,
                        color = colors.stateActive,
                        modifier = Modifier.clickable { clicks.invoke(DashboardUIIntent.ShowDateChooser()) }
                    )
                }

            }
        }
        itemsIndexed(
            items = state.allExpenses?.data.orEmpty(),
        ) {idx,item ->
            ExpenseCard(item,clicks)
        }
        item { Spacer(Modifier.size(120.dp)) }
    }
}

