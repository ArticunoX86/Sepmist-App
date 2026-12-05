package com.sepmist.app

import com.sepmist.app.domain.calculation.NumberToWordsConverter
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class NumberToWordsConverterTest {

    @Test
    fun testConvertZero() {
        val result = NumberToWordsConverter.convert(BigDecimal.ZERO)
        assertTrue(result.contains("INR Zero"))
    }

    @Test
    fun testConvertThousands() {
        val result = NumberToWordsConverter.convert(BigDecimal("57820.00"))
        // Expect: "INR Fifty Seven Thousand Eight Hundred and Twenty Rupees Only"
        assertTrue(result.contains("Fifty Seven Thousand"))
        assertTrue(result.contains("Eight Hundred"))
        assertTrue(result.contains("Twenty"))
        assertTrue(result.endsWith("Only"))
    }

    @Test
    fun testConvertLakhs() {
        val result = NumberToWordsConverter.convert(BigDecimal("1250000.00"))
        assertTrue(result.contains("Twelve Lakh"))
        assertTrue(result.contains("Fifty Thousand"))
    }

    @Test
    fun testConvertCrores() {
        val result = NumberToWordsConverter.convert(BigDecimal("10500000.00"))
        assertTrue(result.contains("One Crore"))
        assertTrue(result.contains("Five Lakh"))
    }

    @Test
    fun testConvertWithPaise() {
        val result = NumberToWordsConverter.convert(BigDecimal("1250.50"))
        assertTrue(result.contains("One Thousand Two Hundred and Fifty"))
        assertTrue(result.contains("Fifty Paise"))
    }
}
