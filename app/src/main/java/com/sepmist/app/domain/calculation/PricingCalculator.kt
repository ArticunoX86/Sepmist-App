package com.sepmist.app.domain.calculation

import com.sepmist.app.data.local.entity.QuotationItemEntity
import com.sepmist.app.domain.model.PricingBreakdown
import java.math.BigDecimal
import java.math.RoundingMode

object PricingCalculator {

    val ROUNDING_SCALE = 2
    val ROUNDING_MODE = RoundingMode.HALF_UP

    fun calculateLineGross(unitPrice: Double, quantity: Double): BigDecimal {
        val price = BigDecimal.valueOf(unitPrice).setScale(ROUNDING_SCALE, ROUNDING_MODE)
        val qty = BigDecimal.valueOf(quantity)
        return price.multiply(qty).setScale(ROUNDING_SCALE, ROUNDING_MODE)
    }

    fun calculateLineTaxable(gross: BigDecimal, discount: Double): BigDecimal {
        val disc = BigDecimal.valueOf(discount).setScale(ROUNDING_SCALE, ROUNDING_MODE)
        val taxable = gross.subtract(disc)
        return if (taxable < BigDecimal.ZERO) BigDecimal.ZERO.setScale(ROUNDING_SCALE, ROUNDING_MODE) else taxable
    }

    fun calculateLineTax(taxable: BigDecimal, taxRatePercent: Double): BigDecimal {
        val rate = BigDecimal.valueOf(taxRatePercent).divide(BigDecimal(100), 4, ROUNDING_MODE)
        return taxable.multiply(rate).setScale(ROUNDING_SCALE, ROUNDING_MODE)
    }

    fun calculateLineTotal(taxable: BigDecimal, tax: BigDecimal): BigDecimal {
        return taxable.add(tax).setScale(ROUNDING_SCALE, ROUNDING_MODE)
    }

    fun calculateQuotation(
        items: List<QuotationItemEntity>,
        taxRatePercent: Double = 18.0,
        isInterstate: Boolean = false
    ): PricingBreakdown {
        var subtotal = BigDecimal.ZERO.setScale(ROUNDING_SCALE, ROUNDING_MODE)
        var discountTotal = BigDecimal.ZERO.setScale(ROUNDING_SCALE, ROUNDING_MODE)
        var taxableValue = BigDecimal.ZERO.setScale(ROUNDING_SCALE, ROUNDING_MODE)

        for (item in items) {
            val lineGross = calculateLineGross(item.unitPriceSnapshot, item.quantity)
            val lineDiscount = BigDecimal.valueOf(item.discountAmount).setScale(ROUNDING_SCALE, ROUNDING_MODE)
            val lineTaxable = calculateLineTaxable(lineGross, item.discountAmount)

            subtotal = subtotal.add(lineGross)
            discountTotal = discountTotal.add(lineDiscount)
            taxableValue = taxableValue.add(lineTaxable)
        }

        val taxRate = BigDecimal.valueOf(taxRatePercent).setScale(ROUNDING_SCALE, ROUNDING_MODE)
        val taxMultiplier = taxRate.divide(BigDecimal(100), 4, ROUNDING_MODE)
        val totalTax = taxableValue.multiply(taxMultiplier).setScale(ROUNDING_SCALE, ROUNDING_MODE)

        val cgst: BigDecimal
        val sgst: BigDecimal
        val igst: BigDecimal

        if (isInterstate) {
            cgst = BigDecimal.ZERO.setScale(ROUNDING_SCALE, ROUNDING_MODE)
            sgst = BigDecimal.ZERO.setScale(ROUNDING_SCALE, ROUNDING_MODE)
            igst = totalTax
        } else {
            // Half for CGST, half for SGST
            val halfTax = totalTax.divide(BigDecimal(2), ROUNDING_SCALE, ROUNDING_MODE)
            cgst = halfTax
            sgst = totalTax.subtract(halfTax) // ensures no penny rounding discrepancy
            igst = BigDecimal.ZERO.setScale(ROUNDING_SCALE, ROUNDING_MODE)
        }

        val grandTotal = taxableValue.add(totalTax).setScale(ROUNDING_SCALE, ROUNDING_MODE)
        val words = NumberToWordsConverter.convert(grandTotal)

        return PricingBreakdown(
            subtotal = subtotal,
            discountTotal = discountTotal,
            taxableValue = taxableValue,
            taxRate = taxRate,
            cgstAmount = cgst,
            sgstAmount = sgst,
            igstAmount = igst,
            isInterstate = isInterstate,
            taxTotal = totalTax,
            grandTotal = grandTotal,
            grandTotalInWords = words
        )
    }
}
