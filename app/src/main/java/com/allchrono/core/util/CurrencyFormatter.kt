package com.allchrono.core.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object CurrencyFormatter {

    fun format(price: Long, currencyCode: String): String {
        val format = NumberFormat.getCurrencyInstance(Locale.US)
        format.maximumFractionDigits = 0
        runCatching { format.currency = Currency.getInstance(currencyCode) }
        return format.format(price)
    }
}
