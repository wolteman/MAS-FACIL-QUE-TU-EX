package com.example.domain.calc

import kotlin.math.abs

object CalculatorEngine {

    private val operators = setOf('+', '-', '×', '÷')

    fun appendDigit(current: String, digit: String, isPreviewValue: Boolean): String {
        if (isPreviewValue) {
            return if (digit == "00") "0" else digit
        }
        if (current == "0") {
            return if (digit == "00" || digit == "0") "0" else digit
        }
        // Prevent overly long numbers after last operator
        val lastSegment = current.substringAfterLastAny(operators)
        if (lastSegment.contains('.')) {
            val decimals = lastSegment.substringAfter('.')
            if (decimals.length >= 2) return current
        }
        if (lastSegment == "0" && digit != ".") {
            return current.dropLast(1) + if (digit == "00") "0" else digit
        }
        if (lastSegment.length >= 12) return current
        return current + digit
    }

    fun appendDecimal(current: String, isPreviewValue: Boolean): String {
        if (isPreviewValue) return "0."
        val lastSegment = current.substringAfterLastAny(operators)
        if (lastSegment.isEmpty()) return "${current}0."
        if (lastSegment.contains('.')) return current
        return "$current."
    }

    fun appendOperator(current: String, op: Char): String {
        if (current.isEmpty()) return "0$op"
        val last = current.last()
        return when {
            last in operators -> current.dropLast(1) + op
            last == '.' -> "${current}0$op"
            else -> "$current$op"
        }
    }

    fun backspace(current: String, isPreviewValue: Boolean): String {
        if (isPreviewValue || current.length <= 1) return "0"
        val trimmed = current.dropLast(1)
        return if (trimmed.isEmpty()) "0" else trimmed
    }

    fun hasActiveOperator(expression: String): Boolean {
        return expression.drop(1).any { it in operators }
    }

    fun evaluate(expression: String): Double {
        val cleaned = expression.trimEnd { it in operators || it == '.' }
        if (cleaned.isEmpty()) return 0.0

        val numbers = mutableListOf<Double>()
        val ops = mutableListOf<Char>()
        val token = StringBuilder()

        for (i in cleaned.indices) {
            val c = cleaned[i]
            val isUnaryMinus = c == '-' && i == 0
            if (c in operators && !isUnaryMinus) {
                numbers.add(token.toString().toDoubleOrNull() ?: 0.0)
                token.clear()
                ops.add(c)
            } else {
                token.append(c)
            }
        }
        if (token.isNotEmpty()) {
            numbers.add(token.toString().toDoubleOrNull() ?: 0.0)
        }
        if (numbers.isEmpty()) return 0.0

        // First pass: multiplication and division
        val collapsedNums = mutableListOf(numbers[0])
        val collapsedOps = mutableListOf<Char>()
        for (i in ops.indices) {
            val op = ops[i]
            val nextNum = numbers.getOrElse(i + 1) { 0.0 }
            when (op) {
                '×' -> {
                    val last = collapsedNums.removeAt(collapsedNums.lastIndex)
                    collapsedNums.add(last * nextNum)
                }
                '÷' -> {
                    val last = collapsedNums.removeAt(collapsedNums.lastIndex)
                    collapsedNums.add(if (abs(nextNum) > 1e-9) last / nextNum else 0.0)
                }
                else -> {
                    collapsedOps.add(op)
                    collapsedNums.add(nextNum)
                }
            }
        }

        // Second pass: addition and subtraction
        var result = collapsedNums[0]
        for (i in collapsedOps.indices) {
            val next = collapsedNums[i + 1]
            result = when (collapsedOps[i]) {
                '+' -> result + next
                '-' -> result - next
                else -> result
            }
        }
        return if (result.isFinite() && result >= 0.0) result else 0.0
    }

    fun formatPlainNumber(value: Double): String {
        if (value <= 0.0) return "0"
        val rounded = kotlin.math.round(value * 100.0) / 100.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
        }
    }

    private fun String.substringAfterLastAny(chars: Set<Char>): String {
        val idx = indexOfLast { it in chars }
        return if (idx == -1) this else substring(idx + 1)
    }
}
