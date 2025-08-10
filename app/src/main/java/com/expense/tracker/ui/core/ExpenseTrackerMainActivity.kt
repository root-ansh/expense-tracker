package com.expense.tracker.ui.core

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ExpenseTrackerMainActivity : ComponentActivity() {
    private val expenseTrackerSharedViewmodel by viewModels<ExpenseTrackerSharedViewmodel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        expenseTrackerSharedViewmodel.refreshDashboard = true
        setContent {

            AppTheme(darkTheme = false,dynamicColor = false) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RootNavigationGraph(
                        windowPaddings = innerPadding,
                        navController = rememberNavController(),
                        commonViewModel = expenseTrackerSharedViewmodel,
                        onBackPressedSystem = onBackPressedDispatcher::onBackPressed,
                    )
                }
            }
        }
    }

}