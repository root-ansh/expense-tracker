package com.expense.tracker.commons

fun String.capitaliseEachWord(forceLowercaseFirst: Boolean = true): String {
    return this.split(" ").joinToString(" ") {
        val part = if (forceLowercaseFirst) it.lowercase() else it
        part.replaceFirstChar { c -> c.uppercase() }
    }
}

