package com.example.smartexpensetracker.domain.usecase

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.repository.AuthRepository
import com.example.smartexpensetracker.domain.repository.CategoryRepository
import com.example.smartexpensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.first
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

enum class ExportType { DAILY, MONTHLY }

data class DateRangeAndFileName(
    val startDate: Long,
    val endDate: Long,
    val fileName: String,
    val periodLabel: String,
)

class ExportPdfUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val authRepository: AuthRepository
) {

    fun calculateDateRangeAndFileName(
        exportType: ExportType,
        year: Int,
        month: Int, // 0-based
        dayOfMonth: Int
    ): DateRangeAndFileName {
        val calendar = Calendar.getInstance()
        return if (exportType == ExportType.DAILY) {
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startDate = calendar.timeInMillis

            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val endDate = calendar.timeInMillis

            val monthStr = String.format(Locale.US, "%02d", month + 1)
            val dayStr = String.format(Locale.US, "%02d", dayOfMonth)
            val fileName = "expense_$year-$monthStr-$dayStr.pdf"

            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            val periodLabel = dateFormat.format(startDate)

            DateRangeAndFileName(startDate, endDate, fileName, periodLabel)
        } else {
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startDate = calendar.timeInMillis

            val maxDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            calendar.set(Calendar.DAY_OF_MONTH, maxDay)
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val endDate = calendar.timeInMillis

            val monthStr = String.format(Locale.US, "%02d", month + 1)
            val fileName = "expense_$year-$monthStr.pdf"

            val dateFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
            val periodLabel = dateFormat.format(startDate)

            DateRangeAndFileName(startDate, endDate, fileName, periodLabel)
        }
    }

    suspend fun getTransactionCount(userId: Int, startDate: Long, endDate: Long): Int {
        val list = transactionRepository.getTransactionsByDateRange(userId, startDate, endDate).first()
        return list.size
    }

    suspend fun generatePdf(
        startDate: Long,
        endDate: Long,
        periodLabel: String,
        outputStream: OutputStream
    ): Result<Unit> {
        return try {
            val user = authRepository.getLoggedInUser().first()
                ?: return Result.failure(IllegalStateException("User not logged in."))

            val transactions = transactionRepository.getTransactionsByDateRange(user.userId, startDate, endDate).first()
            if (transactions.isEmpty()) {
                return Result.failure(IllegalStateException("No transactions found for the selected period."))
            }

            val categories = categoryRepository.getAllCategories(user.userId).first()
            val categoryMap = categories.associateBy({ it.categoryId }, { it.categoryName })

            val totalIncome = transactions
                .asSequence()
                .filter { it.transactionType == TransactionType.INCOME }
                .sumOf { it.amount } / 100.0
            val totalExpense = transactions
                .asSequence()
                .filter { it.transactionType == TransactionType.EXPENSE }
                .sumOf { it.amount } / 100.0
            val balance = totalIncome - totalExpense

            val pdfDocument = PdfDocument()

            // Page dimensions (A4 standard: 595 x 842 pt)
            val pageWidth = 595
            val pageHeight = 842
            val marginLeft = 36f
            val marginRight = 559f
            val pageBottomLimit = 780f

            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas

            // Paints
            val titlePaint = Paint().apply {
                color = Color.parseColor("#7047EB")
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }

            val subtitlePaint = Paint().apply {
                color = Color.parseColor("#374151")
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }

            val metaPaint = Paint().apply {
                color = Color.parseColor("#4B5563")
                textSize = 10f
                isAntiAlias = true
            }

            val summaryLabelPaint = Paint().apply {
                color = Color.parseColor("#6B7280")
                textSize = 9f
                isAntiAlias = true
            }

            val incomeValuePaint = Paint().apply {
                color = Color.parseColor("#10B981")
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }

            val expenseValuePaint = Paint().apply {
                color = Color.parseColor("#EF4444")
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }

            val tableHeaderPaint = Paint().apply {
                color = Color.parseColor("#1F2937")
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }

            val tableHeaderRightPaint = Paint().apply {
                color = Color.parseColor("#1F2937")
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
                isAntiAlias = true
            }

            val cellTextPaint = Paint().apply {
                color = Color.parseColor("#374151")
                textSize = 9.5f
                isAntiAlias = true
            }

            val cellAmountRightPaint = Paint().apply {
                textSize = 9.5f
                textAlign = Paint.Align.RIGHT
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }

            val linePaint = Paint().apply {
                color = Color.parseColor("#E5E7EB")
                strokeWidth = 1f
            }

            val bgCardPaint = Paint().apply {
                color = Color.parseColor("#F9FAFB")
            }

            val tableHeaderBgPaint = Paint().apply {
                color = Color.parseColor("#F3F4F6")
            }

            val footerPaint = Paint().apply {
                color = Color.parseColor("#9CA3AF")
                textSize = 9f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }

            // Draw Header on Page 1
            canvas.drawText("Smart Expense Tracker", marginLeft, 50f, titlePaint)
            canvas.drawText("Expense Report", marginLeft, 70f, subtitlePaint)

            canvas.drawLine(marginLeft, 80f, marginRight, 80f, linePaint)

            // User & Period Info
            val nowFormatted = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(System.currentTimeMillis())
            canvas.drawText("User Name: ${user.name}", marginLeft, 98f, metaPaint)
            canvas.drawText("Selected Period: $periodLabel", marginLeft, 112f, metaPaint)
            canvas.drawText("Generated Date: $nowFormatted", marginLeft, 126f, metaPaint)

            // Summary Box
            val boxTop = 140f
            val boxBottom = 185f
            canvas.drawRect(marginLeft, boxTop, marginRight, boxBottom, bgCardPaint)
            linePaint.style = Paint.Style.STROKE
            canvas.drawRect(marginLeft, boxTop, marginRight, boxBottom, linePaint)
            linePaint.style = Paint.Style.FILL

            val col1X = marginLeft + 16f
            val col2X = marginLeft + 180f
            val col3X = marginLeft + 350f

            canvas.drawText("TOTAL INCOME", col1X, boxTop + 18f, summaryLabelPaint)
            canvas.drawText(String.format(Locale.US, "$%.2f", totalIncome), col1X, boxTop + 34f, incomeValuePaint)

            canvas.drawText("TOTAL EXPENSE", col2X, boxTop + 18f, summaryLabelPaint)
            canvas.drawText(String.format(Locale.US, "$%.2f", totalExpense), col2X, boxTop + 34f, expenseValuePaint)

            canvas.drawText("NET BALANCE", col3X, boxTop + 18f, summaryLabelPaint)
            val balanceStr = String.format(Locale.US, "$%.2f", balance)
            val balancePaint = if (balance >= 0) incomeValuePaint else expenseValuePaint
            canvas.drawText(balanceStr, col3X, boxTop + 34f, balancePaint)

            fun drawTableHeader(c: android.graphics.Canvas, startY: Float): Float {
                val headerHeight = 24f
                c.drawRect(marginLeft, startY, marginRight, startY + headerHeight, tableHeaderBgPaint)
                linePaint.style = Paint.Style.STROKE
                c.drawRect(marginLeft, startY, marginRight, startY + headerHeight, linePaint)
                linePaint.style = Paint.Style.FILL

                val textY = startY + 16f
                c.drawText("Date", marginLeft + 8f, textY, tableHeaderPaint)
                c.drawText("Type", marginLeft + 85f, textY, tableHeaderPaint)
                c.drawText("Category", marginLeft + 145f, textY, tableHeaderPaint)
                c.drawText("Description", marginLeft + 245f, textY, tableHeaderPaint)
                c.drawText("Amount", marginRight - 8f, textY, tableHeaderRightPaint)

                return startY + headerHeight
            }

            var currentY = drawTableHeader(canvas, 200f)
            val rowHeight = 24f
            val itemDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            for (tx in transactions) {
                if ((currentY + rowHeight) > pageBottomLimit) {
                    canvas.drawText("Page $pageNumber", pageWidth / 2f, 820f, footerPaint)
                    pdfDocument.finishPage(page)

                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas

                    currentY = drawTableHeader(canvas, 40f)
                }

                val rowY = currentY + 16f
                val dateStr = itemDateFormat.format(tx.date)
                val typeStr = tx.transactionType.name
                val categoryStr = categoryMap[tx.categoryId] ?: "Category ${tx.categoryId}"
                val descStr = tx.description.ifBlank { "-" }

                val amountVal = tx.amount / 100.0
                val isIncome = tx.transactionType == TransactionType.INCOME
                val amountStr = String.format(
                    Locale.US,
                    "%s$%.2f",
                    if (isIncome) "+" else "-",
                    amountVal
                )

                val categoryTrunc = truncateText(categoryStr, cellTextPaint, 95f)
                val descTrunc = truncateText(descStr, cellTextPaint, 160f)

                canvas.drawText(dateStr, marginLeft + 8f, rowY, cellTextPaint)
                canvas.drawText(typeStr, marginLeft + 85f, rowY, cellTextPaint)
                canvas.drawText(categoryTrunc, marginLeft + 145f, rowY, cellTextPaint)
                canvas.drawText(descTrunc, marginLeft + 245f, rowY, cellTextPaint)

                cellAmountRightPaint.color = if (isIncome) Color.parseColor("#10B981") else Color.parseColor("#EF4444")
                canvas.drawText(amountStr, marginRight - 8f, rowY, cellAmountRightPaint)

                canvas.drawLine(marginLeft, currentY + rowHeight, marginRight, currentY + rowHeight, linePaint)

                currentY += rowHeight
            }

            canvas.drawText("Page $pageNumber", pageWidth / 2f, 820f, footerPaint)
            pdfDocument.finishPage(page)

            outputStream.use { os ->
                pdfDocument.writeTo(os)
            }
            pdfDocument.close()

            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private fun truncateText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var truncated = text
        while (truncated.isNotEmpty() && paint.measureText("$truncated…") > maxWidth) {
            truncated = truncated.dropLast(1)
        }
        return if (truncated.isEmpty()) "" else "$truncated…"
    }
}
