package com.example.ui.components

import com.example.data.model.CurrencyOption
import com.example.data.model.YearMonthKey
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val spanishLocale = Locale.forLanguageTag("es")

    private val monthNamesFull = arrayOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
    )

    private val monthNamesShort = arrayOf(
        "Ene", "Feb", "Mar", "Abr", "May", "Jun",
        "Jul", "Ago", "Sep", "Oct", "Nov", "Dic",
    )

    fun formatMoney(
        amount: Double,
        currency: CurrencyOption,
        hidden: Boolean = false,
        showSign: Boolean = false,
    ): String {
        if (hidden) return "${currency.symbol} ••••"
        val symbols = DecimalFormatSymbols(spanishLocale).apply {
            groupingSeparator = ','
            decimalSeparator = '.'
        }
        val showDecimals = currency != CurrencyOption.COP && currency != CurrencyOption.CLP
        val pattern = if (showDecimals) "#,##0.00" else "#,##0"
        val formatted = DecimalFormat(pattern, symbols).format(abs(amount))
        val prefix = when {
            amount < -0.004 -> "-"
            showSign && amount > 0.004 -> "+"
            else -> ""
        }
        return "$prefix${currency.symbol}$formatted"
    }

    fun formatCompactMoney(amount: Double, currency: CurrencyOption): String {
        val absVal = abs(amount)
        return when {
            absVal >= 1_000_000 -> String.format(Locale.US, "%s%.1fM", currency.symbol, absVal / 1_000_000.0)
            absVal >= 1_000 -> String.format(Locale.US, "%s%.1fk", currency.symbol, absVal / 1_000.0)
            else -> String.format(Locale.US, "%s%.0f", currency.symbol, absVal)
        }
    }

    fun currentYearMonth(): YearMonthKey {
        val cal = Calendar.getInstance()
        return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun yearMonthOf(epochMillis: Long): YearMonthKey {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun formatMonthYear(yearMonth: YearMonthKey): String {
        val monthIdx = (yearMonth.month - 1).coerceIn(0, 11)
        return "${monthNamesFull[monthIdx]} ${yearMonth.year}"
    }

    fun formatMonthShort(yearMonth: YearMonthKey): String {
        val monthIdx = (yearMonth.month - 1).coerceIn(0, 11)
        return monthNamesShort[monthIdx]
    }

    fun formatDateShort(epochMillis: Long): String {
        val formatter = SimpleDateFormat("d MMM yyyy", spanishLocale)
        return formatter.format(Date(epochMillis))
    }

    fun formatDateDayHeader(epochMillis: Long): String {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return when {
            isSameDay(now, target) -> "Hoy"
            isYesterday(now, target) -> "Ayer"
            else -> {
                val formatter = SimpleDateFormat("d 'de' MMMM yyyy", spanishLocale)
                formatter.format(Date(epochMillis))
            }
        }
    }

    fun dayStartKey(epochMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    private fun isYesterday(today: Calendar, target: Calendar): Boolean {
        val yesterday = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        return isSameDay(yesterday, target)
    }

    fun parseAmount(input: String): Double? {
        val sanitized = input.trim().replace(",", ".").replace(" ", "")
        if (sanitized.isEmpty()) return null
        val value = sanitized.toDoubleOrNull() ?: return null
        return if (value.isFinite() && value > 0.0) value else null
    }
}
