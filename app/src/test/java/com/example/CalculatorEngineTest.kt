package com.example

import com.example.data.repository.ExchangeRateRepository
import com.example.domain.calc.CalculatorEngine
import com.example.domain.calc.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun `evaluate respects operator precedence`() {
        assertEquals(250.0, CalculatorEngine.evaluate("100+50×3"), 0.001)
        assertEquals(150.0, CalculatorEngine.evaluate("300÷2"), 0.001)
    }

    @Test
    fun `appendDigit replaces preview value`() {
        val result = CalculatorEngine.appendDigit(current = "100", digit = "5", isPreviewValue = true)
        assertEquals("5", result)
    }

    @Test
    fun `parsePastedAmount handles Venezuelan and US formats`() {
        assertEquals(1250.50, CurrencyFormatter.parsePastedAmount("Bs. 1.250,50")!!, 0.001)
        assertEquals(1250.50, CurrencyFormatter.parsePastedAmount("$1,250.50")!!, 0.001)
        assertEquals(1500.0, CurrencyFormatter.parsePastedAmount("1.500")!!, 0.001)
    }

    @Test
    fun `computeBinanceMedian ignores promoted top listing and averages buy and sell medians`() {
        val buy = listOf(68.0, 70.0, 71.0, 72.0)
        val sell = listOf(75.0, 72.0, 73.0, 74.0)
        val median = ExchangeRateRepository.computeBinanceMedian(buy, sell)
        assertNotNull(median)
        assertEquals(72.0, median!!, 0.001)
    }
}
