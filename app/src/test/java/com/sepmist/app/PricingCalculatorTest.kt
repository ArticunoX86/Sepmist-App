package com.sepmist.app

import com.sepmist.app.data.local.entity.QuotationItemEntity
import com.sepmist.app.domain.calculation.PricingCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class PricingCalculatorTest {

    @Test
    fun testCalculateLineGross() {
        // Normal unit price * integer quantity
        val gross1 = PricingCalculator.calculateLineGross(12500.0, 2.0)
        assertEquals(BigDecimal("25000.00"), gross1)

        // Fractional quantity (e.g. random packing volume in m3 or weight in kg)
        val gross2 = PricingCalculator.calculateLineGross(8500.50, 3.5)
        assertEquals(BigDecimal("29751.75"), gross2)

        // Zero quantity
        val grossZero = PricingCalculator.calculateLineGross(12500.0, 0.0)
        assertEquals(BigDecimal("0.00"), grossZero)
    }

    @Test
    fun testCalculateLineTaxable() {
        val gross = BigDecimal("25000.00")
        val taxableWithDiscount = PricingCalculator.calculateLineTaxable(gross, 1000.0)
        assertEquals(BigDecimal("24000.00"), taxableWithDiscount)

        // Discount exceeding gross amount must cap at 0
        val taxableExceeded = PricingCalculator.calculateLineTaxable(gross, 30000.0)
        assertEquals(BigDecimal("0.00"), taxableExceeded)
    }

    @Test
    fun testCalculateLineTaxAndTotal() {
        val taxable = BigDecimal("24000.00")
        val tax18 = PricingCalculator.calculateLineTax(taxable, 18.0)
        assertEquals(BigDecimal("4320.00"), tax18)

        val total = PricingCalculator.calculateLineTotal(taxable, tax18)
        assertEquals(BigDecimal("28320.00"), total)
    }

    @Test
    fun testSpecificationExampleIntrastateQuotation() {
        // Matches Section 17 example:
        // Product A: Unit Price ₹12,500, Qty 2 -> Line Total ₹25,000
        // Product B: Unit Price ₹8,000, Qty 3 -> Line Total ₹24,000
        // Subtotal: ₹49,000
        // Tax at 18%: ₹8,820 (CGST: ₹4,410, SGST: ₹4,410)
        // Grand Total: ₹57,820
        val itemA = QuotationItemEntity(
            id = 1L,
            quotationId = 101L,
            productId = 1L,
            productCodeSnapshot = "DEM-SS-001",
            productNameSnapshot = "SS Wire Mesh Demister",
            variantDescriptionSnapshot = "SS 316L, 1000x1000mm",
            materialSnapshot = "SS 316L",
            specificationSnapshot = "Pad Thk: 150mm",
            unitSnapshot = "Piece",
            unitPriceSnapshot = 12500.0,
            quantity = 2.0,
            discountAmount = 0.0,
            taxRateSnapshot = 18.0,
            taxAmount = 4500.0,
            lineTotal = 29500.0
        )

        val itemB = QuotationItemEntity(
            id = 2L,
            quotationId = 101L,
            productId = 2L,
            productCodeSnapshot = "DEM-PP-002",
            productNameSnapshot = "PP Chevron Mist Eliminator",
            variantDescriptionSnapshot = "Polypropylene, 4-Pass",
            materialSnapshot = "PP",
            specificationSnapshot = "Profile: 4-Pass Chevron",
            unitSnapshot = "Piece",
            unitPriceSnapshot = 8000.0,
            quantity = 3.0,
            discountAmount = 0.0,
            taxRateSnapshot = 18.0,
            taxAmount = 4320.0,
            lineTotal = 28320.0
        )

        val breakdown = PricingCalculator.calculateQuotation(
            items = listOf(itemA, itemB),
            taxRatePercent = 18.0,
            isInterstate = false
        )

        assertEquals(BigDecimal("49000.00"), breakdown.subtotal)
        assertEquals(BigDecimal("0.00"), breakdown.discountTotal)
        assertEquals(BigDecimal("49000.00"), breakdown.taxableValue)
        assertEquals(BigDecimal("8820.00"), breakdown.taxTotal)
        assertEquals(BigDecimal("4410.00"), breakdown.cgstAmount)
        assertEquals(BigDecimal("4410.00"), breakdown.sgstAmount)
        assertEquals(BigDecimal("0.00"), breakdown.igstAmount)
        assertEquals(BigDecimal("57820.00"), breakdown.grandTotal)
    }

    @Test
    fun testInterstateQuotationAppliesIGST() {
        val item = QuotationItemEntity(
            id = 1L,
            quotationId = 102L,
            productId = 1L,
            productCodeSnapshot = "PR-SS-25",
            productNameSnapshot = "Pall Ring SS 316L 25mm",
            variantDescriptionSnapshot = "SS 316L 25mm",
            materialSnapshot = "SS 316L",
            specificationSnapshot = "Surface: 220 m2/m3",
            unitSnapshot = "m3",
            unitPriceSnapshot = 100000.0,
            quantity = 1.0,
            discountAmount = 5000.0,
            taxRateSnapshot = 18.0,
            taxAmount = 17100.0,
            lineTotal = 112100.0
        )

        val breakdown = PricingCalculator.calculateQuotation(
            items = listOf(item),
            taxRatePercent = 18.0,
            isInterstate = true
        )

        assertEquals(BigDecimal("100000.00"), breakdown.subtotal)
        assertEquals(BigDecimal("5000.00"), breakdown.discountTotal)
        assertEquals(BigDecimal("95000.00"), breakdown.taxableValue)
        assertEquals(BigDecimal("17100.00"), breakdown.taxTotal)
        assertEquals(BigDecimal("0.00"), breakdown.cgstAmount)
        assertEquals(BigDecimal("0.00"), breakdown.sgstAmount)
        assertEquals(BigDecimal("17100.00"), breakdown.igstAmount)
        assertEquals(BigDecimal("112100.00"), breakdown.grandTotal)
    }
}
