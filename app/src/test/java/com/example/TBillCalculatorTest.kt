package com.example

import com.example.domain.TBillCalculator
import com.example.domain.TBillTenure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TBillCalculatorTest {

    @Test
    fun calculate_91Days_matchesPhpFormula() {
        val result = TBillCalculator.calculate(
            principal = 100_000.0,
            tenure = TBillTenure.DAYS_91,
            yieldPercent = 5.19
        )

        val expectedInterest = 100_000.0 * (5.19 / 100.0) * (91.0 / 365.0)
        assertEquals(expectedInterest, result.interestEarned, 0.0001)
        assertEquals(100_000.0 + expectedInterest, result.totalMaturity, 0.0001)
        assertTrue(result.impliedDiscountPricePer100 in 98.0..99.5)
    }

    @Test
    fun calculateAllTenures_returnsAscendingInterest() {
        val results = TBillCalculator.calculateAllTenures(
            principal = 500_000.0,
            yieldPercent = 6.75
        )
        assertEquals(3, results.size)
        assertTrue(results[0].interestEarned < results[1].interestEarned)
        assertTrue(results[1].interestEarned < results[2].interestEarned)
    }

    @Test
    fun formatInr_usesIndianGrouping() {
        val formatted = TBillCalculator.formatInr(100_000.0)
        assertTrue(formatted.contains("1,00,000"))
    }
}
