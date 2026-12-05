package com.sepmist.app.domain.calculation

import java.math.BigDecimal
import java.math.RoundingMode

object NumberToWordsConverter {

    private val units = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )

    private val tens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    fun convert(amount: BigDecimal): String {
        val rounded = amount.setScale(2, RoundingMode.HALF_UP)
        val rupees = rounded.toBigInteger().toLong()
        val paise = rounded.remainder(BigDecimal.ONE).multiply(BigDecimal(100)).toInt()

        val rupeesWord = if (rupees == 0L) "Zero" else convertNumberToWords(rupees)
        val paiseWord = if (paise > 0) " and ${convertNumberToWords(paise.toLong())} Paise" else ""

        return "INR $rupeesWord$paiseWord Only"
    }

    private fun convertNumberToWords(n: Long): String {
        if (n == 0L) return ""
        if (n < 20) return units[n.toInt()]
        if (n < 100) return tens[(n / 10).toInt()] + if (n % 10 != 0L) " " + units[(n % 10).toInt()] else ""
        if (n < 1000) return units[(n / 100).toInt()] + " Hundred" + if (n % 100 != 0L) " and " + convertNumberToWords(n % 100) else ""
        if (n < 100000) return convertNumberToWords(n / 1000) + " Thousand" + if (n % 1000 != 0L) " " + convertNumberToWords(n % 1000) else ""
        if (n < 10000000) return convertNumberToWords(n / 100000) + " Lakh" + if (n % 100000 != 0L) " " + convertNumberToWords(n % 100000) else ""
        return convertNumberToWords(n / 10000000) + " Crore" + if (n % 10000000 != 0L) " " + convertNumberToWords(n % 10000000) else ""
    }
}
