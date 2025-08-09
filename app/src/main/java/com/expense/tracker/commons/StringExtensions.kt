package com.expense.tracker.commons

import java.text.DecimalFormat

fun String.capitaliseEachWord(forceLowercaseFirst: Boolean = true): String {
    return this.split(" ").joinToString(" ") {
        val part = if (forceLowercaseFirst) it.lowercase() else it
        part.replaceFirstChar { c -> c.uppercase() }
    }
}


fun Number.formattedAsAmount(appendCurr: String = "₹"):String{
    return this.toString().formattedAsAmount(appendCurr)
}
const val INDIAN_COMMA_FORMAT = "#,##,###.##"
fun String.formattedAsAmount(appendCurr: String = "₹"): String {
    if(this.isBlank()) return this
    val amount =  kotlin.runCatching { DecimalFormat(INDIAN_COMMA_FORMAT).format(this.toDoubleOrNull()?:0.0) }.getOrElse {
        it.printStackTrace()
        this
    }

    return "$appendCurr $amount"
}