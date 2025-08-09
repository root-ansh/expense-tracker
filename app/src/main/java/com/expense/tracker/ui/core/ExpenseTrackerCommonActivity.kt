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
import com.expense.tracker.commons.AppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ExpenseTrackerCommonActivity : ComponentActivity() {
    private val allScreensSharedViewModel by viewModels<AllScreensSharedViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            AppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RootNavigationGraph(
                        windowPaddings = innerPadding,
                        navController = rememberNavController(),
                        commonViewModel = allScreensSharedViewModel,
                        onBackPressedSystem = onBackPressedDispatcher::onBackPressed,
                    )
                }
            }
        }
    }

}