package com.expense.tracker.commons

import com.expense.tracker.commons.DateFormats.DD_MM_YYYY_SLASH
import com.expense.tracker.commons.DateFormats.FORMAT_DATE_N_TIME_ISO1
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormats{
    const val DD_MM_YYYY_SLASH = "dd MM yyyy"
    const val TIME_12H_AM_PM = "hh:mm a"
    const val FORMAT_DATE_N_TIME_ISO1 = "yyyy-MM-dd'T'HH:mm:ss'Z'"
    const val IMAGE_TITLE = "yyyyMMdd_HHmmss"

    //2025-07-29T04:39:21Z

}
private fun appLocale() = Locale.getDefault()

fun Date.toFormattedString(pattern:String=FORMAT_DATE_N_TIME_ISO1):String{
    val date =  try {
        val format = SimpleDateFormat(pattern, appLocale())
        format.isLenient
        format.format(this)
    } catch (e: Exception) {
        e.printStackTrace()
        ""
    }
    Timber.Forest.tag("dates").d("toFormattedString inputs: `$pattern` | `$date` || output: `$date`")
    return date
}

fun String.toDate(currentFormat: String = FORMAT_DATE_N_TIME_ISO1): Date? {
    val  date = runCatching { SimpleDateFormat(currentFormat, appLocale()).parse(this) }
        .getOrElse {
            it.printStackTrace()
            null
        }
    Timber.Forest.tag("dates").d("toDate() called with: string=$this , currentFormat = $currentFormat, and returned $date")
    return date
}
fun String.toDateString(currentFormat: String= FORMAT_DATE_N_TIME_ISO1, expectedFormat: String=DD_MM_YYYY_SLASH): String {
    val op = try {
        val date: Date? = SimpleDateFormat(currentFormat, appLocale()).parse(this)
        SimpleDateFormat(expectedFormat, appLocale()).format(date!!)
    } catch (e: Exception) {
        e.printStackTrace()
        this
    }
    Timber.Forest.tag("dates").d("toDateString() called with: string=$this  currentFormat = $currentFormat, expectedFormat = $expectedFormat and gave output = $op")
    return op
}