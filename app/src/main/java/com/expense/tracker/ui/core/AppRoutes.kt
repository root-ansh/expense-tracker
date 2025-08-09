package com.expense.tracker.ui.core

enum class AppRoutes(val route: String) {
    Dashboard("dashboard"),
    AddOrEditExpense("add_new"),
    Preview("preview");


    fun withArgs(keyValStrings: List<String>): String {
        return route//todo: append args
    }

}