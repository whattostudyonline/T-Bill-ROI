package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

enum class TBillTenure(
    val days: Int,
    val label: String,
    val shortLabel: String
) {
    DAYS_91(91, "91 Days", "91D"),
    DAYS_182(182, "182 Days", "182D"),
    DAYS_364(364, "364 Days", "364D")
}

data class TBillCalculationResult(
    val principal: Double,
    val tenure: TBillTenure,
    val yieldPercent: Double,
    val interestEarned: Double,
    val totalMaturity: Double,
    val effectivePeriodReturnPercent: Double,
    val impliedDiscountPricePer100: Double,
    val annualizedCompoundYield: Double,
    val dailyInterest: Double
)

object TBillCalculator {

    fun calculate(
        principal: Double,
        tenure: TBillTenure,
        yieldPercent: Double
    ): TBillCalculationResult {
        // Matches t-bill.php exact formula:
        // Interest = Principal * (Yield / 100) * (Days / 365)
        val interest = principal * (yieldPercent / 100.0) * (tenure.days / 365.0)
        val totalMaturity = principal + interest
        val periodReturnPercent = if (principal > 0.0) (interest / principal) * 100.0 else 0.0
        val impliedPricePer100 = 100.0 / (1.0 + (yieldPercent / 100.0) * (tenure.days / 365.0))
        val annualizedCompound = if (principal > 0.0) {
            ((1.0 + (interest / principal)).pow(365.0 / tenure.days) - 1.0) * 100.0
        } else {
            0.0
        }
        val dailyInterest = interest / tenure.days

        return TBillCalculationResult(
            principal = principal,
            tenure = tenure,
            yieldPercent = yieldPercent,
            interestEarned = interest,
            totalMaturity = totalMaturity,
            effectivePeriodReturnPercent = periodReturnPercent,
            impliedDiscountPricePer100 = impliedPricePer100,
            annualizedCompoundYield = annualizedCompound,
            dailyInterest = dailyInterest
        )
    }

    fun calculateAllTenures(
        principal: Double,
        yieldPercent: Double
    ): List<TBillCalculationResult> {
        return TBillTenure.entries.map { tenure ->
            calculate(principal = principal, tenure = tenure, yieldPercent = yieldPercent)
        }
    }

    fun formatInr(amount: Double, includeDecimals: Boolean = false): String {
        if (amount.isNaN() || amount.isInfinite()) return "₹0"
        val isNegative = amount < 0.0
        val scale = if (includeDecimals) 2 else 0
        val rounded = BigDecimal.valueOf(abs(amount)).setScale(scale, RoundingMode.HALF_UP)
        val parts = rounded.toPlainString().split(".")
        val intDigits = parts[0]
        val groupedInt = if (intDigits.length <= 3) {
            intDigits
        } else {
            val lastThree = intDigits.takeLast(3)
            val rest = intDigits.dropLast(3)
            val restGrouped = rest.reversed().chunked(2).joinToString(",").reversed()
            "$restGrouped,$lastThree"
        }
        val decimalSuffix = if (includeDecimals && parts.size > 1) ".${parts[1]}" else ""
        val prefix = if (isNegative) "-₹" else "₹"
        return "$prefix$groupedInt$decimalSuffix"
    }

    fun formatPercent(value: Double): String {
        return String.format(Locale.US, "%.2f%%", value)
    }
}
