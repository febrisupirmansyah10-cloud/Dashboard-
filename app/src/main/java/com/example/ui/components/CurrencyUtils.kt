package com.example.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object CurrencyUtils {
    private val indonesianSymbols = DecimalFormatSymbols(Locale("id", "ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val rupiahFormatter = DecimalFormat("#,###", indonesianSymbols)

    fun formatRupiah(amount: Long): String {
        return "Rp ${rupiahFormatter.format(amount)}"
    }

    fun formatRupiahPlain(amount: Long): String {
        return rupiahFormatter.format(amount)
    }

    fun parseAmount(input: String): Long {
        val digitsOnly = input.replace(Regex("[^0-9]"), "")
        return digitsOnly.toLongOrNull() ?: 0L
    }

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        return sdf.format(Date(millis))
    }

    fun formatDateWithTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        return sdf.format(Date(millis))
    }

    fun formatMonthYear(millis: Long): String {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
        return sdf.format(Date(millis))
    }

    fun getDueStatus(dueDateMillis: Long?): DueStatusInfo {
        if (dueDateMillis == null) {
            return DueStatusInfo("Tidak ada tempo", DueStatusType.NONE)
        }

        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val dueCalendar = Calendar.getInstance().apply {
            timeInMillis = dueDateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val diffDays = TimeUnit.MILLISECONDS.toDays(dueCalendar - now)

        return when {
            diffDays < 0 -> DueStatusInfo("Terlambat ${-diffDays} hari", DueStatusType.OVERDUE)
            diffDays == 0L -> DueStatusInfo("Jatuh tempo Hari Ini!", DueStatusType.TODAY)
            diffDays <= 7 -> DueStatusInfo("$diffDays hari lagi", DueStatusType.SOON)
            else -> DueStatusInfo("${formatDate(dueDateMillis)} ($diffDays hari)", DueStatusType.NORMAL)
        }
    }
}

enum class DueStatusType {
    OVERDUE,
    TODAY,
    SOON,
    NORMAL,
    NONE
}

data class DueStatusInfo(
    val label: String,
    val type: DueStatusType
)

class CurrencyVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        if (originalText.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val digits = originalText.filter { it.isDigit() }
        if (digits.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val number = digits.toLongOrNull() ?: 0L
        val formatted = CurrencyUtils.formatRupiahPlain(number)

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                val originalSub = originalText.take(offset).filter { it.isDigit() }
                val count = originalSub.length
                var transformedIndex = 0
                var digitCount = 0
                while (transformedIndex < formatted.length && digitCount < count) {
                    if (formatted[transformedIndex].isDigit()) {
                        digitCount++
                    }
                    transformedIndex++
                }
                return transformedIndex.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 0) return 0
                val formattedSub = formatted.take(offset)
                val digitsInFormatted = formattedSub.count { it.isDigit() }
                var originalIndex = 0
                var digitCount = 0
                while (originalIndex < originalText.length && digitCount < digitsInFormatted) {
                    if (originalText[originalIndex].isDigit()) {
                        digitCount++
                    }
                    originalIndex++
                }
                return originalIndex.coerceAtMost(originalText.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
