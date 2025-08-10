package com.expense.tracker.commons

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.util.Patterns
import android.widget.Toast
import androidx.core.content.FileProvider
import com.expense.tracker.BuildConfig
import com.expense.tracker.data.usecase.ExpensesModel
import java.io.File
import java.io.FileOutputStream
import androidx.core.graphics.scale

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




fun ExpensesModel.ExpenseItemModel.sharePDF(context: Context) {
    return try {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)

        val canvas = page.canvas
        val paint = Paint().apply {
            textSize = 16f
            color = Color.BLACK
        }

        val margin = 50f
        val maxTextWidth = pageInfo.pageWidth - (margin * 2)
        var yPos = 50f
        val lines = mutableListOf(
            "Amount : ${this.currencyIcon()} ${this.amount}",
            "    - Transaction Date: ${this.getDate()}, ${this.getTime()}",
            "    - Details : ${notes.orEmpty().ifBlank { "NA" }}",
            "    - Payment mode : ${paymentMethodUi()}",
            "Shared Via Expense Tracker by Ansh"
        )
        if (!locallyEntered && billImageUrl.isNotBlank()) {
            lines.add(lines.lastIndex-1,"    - Bill:")
            lines.add(lines.lastIndex-1, billImageUrl)

        }

        for (line in lines) {
            if (Patterns.WEB_URL.matcher(line).matches()) {
                // Just draw it as one line, maybe shrink text size if too long
                paint.textSize = 10f
                canvas.drawText(line, margin, yPos, paint)
                yPos += 16f + 6f
            }else{
                paint.textSize = 16f
                val wrapped = TextUtils.splitTextToLines(line, paint, maxTextWidth)
                for (wrappedLine in wrapped) {
                    canvas.drawText(wrappedLine, margin, yPos, paint)
                    yPos += paint.textSize + 6f
                }
                yPos += 2f // small gap between original lines
            }

        }

        val image = File(billImageUrl)
        val bitmap = if(image.exists()) BitmapFactory.decodeFile(image.path) else null
        bitmap?.let {
            val scaledBitmap = Bitmap.createScaledBitmap(it, 200, 400, false)
            canvas.drawBitmap(scaledBitmap, margin, yPos + 10f, null)
        }


        pdfDocument.finishPage(page)

        // Save file to cache
        val file = File(context.cacheDir, "${image.nameWithoutExtension}.pdf")
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()
        if (file.exists()) {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share via"))
        } else {
            Toast.makeText(context, "File not found", Toast.LENGTH_SHORT).show()
        }

    } catch (e: Exception) {
        e.printStackTrace()

    }
}

// Helper to wrap text
object TextUtils {
    fun splitTextToLines(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""
        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine = testLine
            } else {
                lines.add(currentLine)
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) lines.add(currentLine)
        return lines
    }
}



