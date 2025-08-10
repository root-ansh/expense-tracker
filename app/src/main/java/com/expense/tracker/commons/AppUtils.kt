package com.expense.tracker.commons

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.expense.tracker.BuildConfig
import com.expense.tracker.data.usecase.ExpensesModel
import java.io.File

object AppUtils {

    fun isDebug() = BuildConfig.DEBUG
}


fun ExpensesModel.ExpenseItemModel.share(context: Context) {
    val text = """
        Amount : ${this.currencyIcon()} ${this.amount}
        - Transaction Date: ${this.getDate()}, ${this.getTime()}
        - Details : ${notes.orEmpty().ifBlank { "NA" }}
        - Payment mode : ${paymentMethodUi()}
        ${if (!locallyEntered && billImageUrl.isNotBlank()) "- Bill : $billImageUrl" else ""}
       
        Shared Via Expense Tracker by Ansh Sachdeva
    """.trimIndent()

    if (locallyEntered && billImageUrl.isNotBlank()) {
        // Local file in app cache → use FileProvider
        val file = File(billImageUrl) // billImageUrl should be full path in cache
        if (file.exists()) {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, text)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share via"))
        } else {
            Toast.makeText(context, "File not found", Toast.LENGTH_SHORT).show()
        }
    } else {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
    }
}

