package com.sepmist.app.domain.calculation

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {

    fun formatInr(amount: BigDecimal?): String {
        if (amount == null) return "₹ 0.00"
        return "₹ " + formatIndianNumber(amount)
    }

    fun formatInr(amount: Double?): String {
        if (amount == null) return "₹ 0.00"
        return formatInr(BigDecimal.valueOf(amount))
    }

    private fun formatIndianNumber(number: BigDecimal): String {
        val rounded = number.setScale(2, java.math.RoundingMode.HALF_UP)
        val s = rounded.toPlainString()
        val parts = s.split(".")
        var intPart = parts[0]
        val decPart = if (parts.size > 1) parts[1] else "00"

        val isNegative = intPart.startsWith("-")
        if (isNegative) {
            intPart = intPart.substring(1)
        }

        if (intPart.length <= 3) {
            val prefix = if (isNegative) "-" else ""
            return "$prefix$intPart.$decPart"
        }

        // Last 3 digits
        val last3 = intPart.substring(intPart.length - 3)
        var rest = intPart.substring(0, intPart.length - 3)

        // Preceding grouped in 2s
        val sb = StringBuilder()
        while (rest.length > 2) {
            sb.insert(0, "," + rest.substring(rest.length - 2))
            rest = rest.substring(0, rest.length - 2)
        }
        sb.insert(0, rest)

        val prefix = if (isNegative) "-" else ""
        return "$prefix$sb,$last3.$decPart"
    }
}
