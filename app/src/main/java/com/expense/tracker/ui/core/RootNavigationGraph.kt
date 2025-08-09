package com.expense.tracker.ui.core

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.expense.tracker.commons.popSlideInWithFade
import com.expense.tracker.commons.popSlideOutWithFade
import com.expense.tracker.commons.slideInWithFade
import com.expense.tracker.commons.slideOutWithFade
import com.expense.tracker.ui.features.add.screens.AddOrEditScreen
import com.expense.tracker.ui.features.dashboard.screens.DashboardScreen
import com.expense.tracker.ui.features.preview.PreviewExpenseScreen

@Composable
fun RootNavigationGraph(
    windowPaddings: PaddingValues,
    navController: NavHostController,
    commonViewModel: ExpenseTrackerSharedViewmodel,
    onBackPressedSystem: () -> Unit,
) {

    NavHost(
        navController = navController,
        startDestination = AppRoutes.Dashboard.route,
        enterTransition = { slideInWithFade() },
        exitTransition = { slideOutWithFade() },
        popEnterTransition = { popSlideInWithFade() },
        popExitTransition = { popSlideOutWithFade() },
        builder = {

            composable(route = AppRoutes.Dashboard.route) {
                DashboardScreen(
                    onBackPressed = { navController.popBackStack() },
                    windowPaddings = windowPaddings,
                    navController = navController,
                    commonViewModel = commonViewModel
                )
            }
            composable(route = AppRoutes.AddOrEditExpense.route) {
                AddOrEditScreen(
                    onBackPressed = { navController.popBackStack() },
                    windowPaddings = windowPaddings,
                    navController = navController,
                    commonViewModel = commonViewModel

                )
            }
            composable(route = AppRoutes.Preview.route) {
                PreviewExpenseScreen(
                    onBackPressed = { navController.popBackStack() },
                    windowPaddings = windowPaddings,
                    navController = navController,
                    commonViewModel = commonViewModel

                )
            }
        }
    )

}