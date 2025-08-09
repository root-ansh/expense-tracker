package com.expense.tracker.ui.screens

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.ui.graphics.vector.ImageVector

@Keep
enum class DashboardTab(val tabText:String, val icon: ImageVector) {
    Reports("All Reports", Icons.Outlined.Menu),
    MyExpenses("Expenses", Icons.Outlined.DateRange),
    A("A", Icons.Outlined.DateRange),
    B("B", Icons.Outlined.DateRange),

}