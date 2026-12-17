package com.example.domain.calc

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurrencyFormatter {

    private val veSymbols = DecimalFormatSymbols(Locale("es", "VE")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val amountFormat = DecimalFormat("#,##0.00", veSymbols)
    private val rateFormat = DecimalFormat("#,##0.00", veSymbols)
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale("es", "VE"))

    fun formatAmount(value: Double, prefix: String): String {
        return "$prefix ${amountFormat.format(value)}"
    }

    fun formatRate(rate: Double): String {
        return rateFormat.format(rate)
    }

    fun formatSyncTime(epochMillis: Long): String {
        return timeFormat.format(Date(epochMillis))
    }

    fun formatInputForDisplay(expression: String): String {
        val operators = setOf('+', '-', '×', '÷')
        val out = StringBuilder()
        val currentNum = StringBuilder()

        fun flushNumber() {
            if (currentNum.isEmpty()) return
            val raw = currentNum.toString()
            currentNum.clear()
            val parts = raw.split('.')
            val intPart = parts[0].toLongOrNull()
            if (intPart != null) {
                val intFormatter = DecimalFormat("#,##0", veSymbols)
                out.append(intFormatter.format(intPart))
            } else {
                out.append(parts[0])
            }
            if (parts.size > 1) {
                out.append(',')
                out.append(parts[1])
            } else if (raw.endsWith('.')) {
                out.append(',')
            }
        }

        for (c in expression) {
            if (c in operators) {
                flushNumber()
                out.append(' ').append(c).append(' ')
            } else {
                currentNum.append(c)
            }
        }
        flushNumber()
        return out.toString()
    }

    fun parsePastedAmount(raw: String): Double? {
        val cleaned = raw.replace(Regex("[^0-9.,]"), "").trim()
        if (cleaned.isEmpty()) return null

        val lastDot = cleaned.lastIndexOf('.')
        val lastComma = cleaned.lastIndexOf(',')

        val normalized = when {
            lastDot > -1 && lastComma > -1 -> {
                if (lastComma > lastDot) {
                    // Format like 1.250,50
                    cleaned.replace(".", "").replace(",", ".")
                } else {
                    // Format like 1,250.50
                    cleaned.replace(",", "")
                }
            }
            lastComma > -1 -> {
                val after = cleaned.substring(lastComma + 1)
                if (after.length <= 2) {
                    cleaned.replace(",", ".")
                } else {
                    cleaned.replace(",", "")
                }
            }
            lastDot > -1 -> {
                val after = cleaned.substring(lastDot + 1)
                val dotCount = cleaned.count { it == '.' }
                if (dotCount > 1 || after.length == 3) {
                    cleaned.replace(".", "")
                } else {
                    cleaned
                }
            }
            else -> cleaned
        }

        return normalized.toDoubleOrNull()?.takeIf { it >= 0.0 && it.isFinite() }
    }
}
