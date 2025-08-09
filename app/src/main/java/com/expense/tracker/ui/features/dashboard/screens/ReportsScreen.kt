package com.expense.tracker.ui.features.dashboard.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.expense.tracker.commons.formattedAsAmount
import com.expense.tracker.ui.core.appColors
import com.expense.tracker.ui.core.appTypography
import com.expense.tracker.ui.features.dashboard.components.ReportsScreenLoader
import com.expense.tracker.ui.features.dashboard.intents.DashboardUIIntent
import com.expense.tracker.ui.features.dashboard.states.DashboardState


@Preview()
@Composable
fun ReportsScreen(state: DashboardState = DashboardState(), clicks: (DashboardUIIntent) -> Unit = {}) {
    ReportsScreenLoader(isVisible = state.isLoading)
    val colors = MaterialTheme.appColors
    val typography = MaterialTheme.appTypography
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(onClick = {clicks.invoke(DashboardUIIntent.AddNew())}) {
                Text("Add")
            }
        }
        item {
            Text(
                text = "Your Daily Reports",
                style = typography.titleLarge,
                modifier = Modifier.padding(top = 24.dp)
            )
        }

        item {
            Column {
                Text("today")
                Text(state.allExpenses?.getTodayExpenses()?.formattedAsAmount("$").orEmpty())
            }
        }

        item {
            Column {
                Text("category wise usage")
                Text(state.allExpenses?.groupByCategory()
                    ?.map { it.first to it.second.formattedAsAmount("₹") }?.toString().orEmpty()
                )
            }
        }
        item {
            Column {
                Text("Most Used Payment Method")
                Text(state.allExpenses?.groupByPaymentMethod()
                    ?.map { it.first to it.second.formattedAsAmount("₹") }?.toString().orEmpty()
                )
            }
        }
        item {
            Column {
                Text("MonthWise usage")
                Text(state.allExpenses?.groupByMonth()
                    ?.map { it.first to it.second.formattedAsAmount("₹") }?.toString().orEmpty()
                )
            }
        }

        item {
            Column {
                Text("Top 5 Most Expensive purchases")
                Text(state.allExpenses?.top5MostExpensivePurchases()?.map { it.formattedAsAmount() }?.toString().orEmpty())
            }
        }
    }
}


