package com.sepmist.app

import com.sepmist.app.domain.calculation.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class CurrencyFormatterTest {

    @Test
    fun testFormatInrBasic() {
        assertEquals("₹ 0.00", CurrencyFormatter.formatInr(0.0))
        assertEquals("₹ 500.00", CurrencyFormatter.formatInr(500.0))
        assertEquals("₹ 1,000.00", CurrencyFormatter.formatInr(1000.0))
    }

    @Test
    fun testFormatInrIndianGrouping() {
        // Hundreds & Thousands
        assertEquals("₹ 12,500.00", CurrencyFormatter.formatInr(12500.0))
        assertEquals("₹ 57,820.00", CurrencyFormatter.formatInr(57820.0))

        // Lakhs (1,00,000)
        assertEquals("₹ 1,00,000.00", CurrencyFormatter.formatInr(100000.0))
        assertEquals("₹ 12,50,000.00", CurrencyFormatter.formatInr(1250000.0))

        // Crores (1,00,00,000)
        assertEquals("₹ 1,00,00,000.00", CurrencyFormatter.formatInr(10000000.0))
        assertEquals("₹ 2,34,56,789.50", CurrencyFormatter.formatInr(BigDecimal("23456789.50")))
    }

    @Test
    fun testFormatInrNullAndNegative() {
        val nullBd: BigDecimal? = null
        val nullDouble: Double? = null
        assertEquals("₹ 0.00", CurrencyFormatter.formatInr(nullBd))
        assertEquals("₹ 0.00", CurrencyFormatter.formatInr(nullDouble))

        assertEquals("₹ -1,500.00", CurrencyFormatter.formatInr(-1500.0))
    }
}
