package com.jorge.testingandroid.productList.presentation.utils

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt


/**
 * Obtener el formato de moneda y el simbolo desde el locale actual
 */
fun Double.toLocalPriceAndSimbol(): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
    return formatter.format(this)
}
/**
 * Redondear un double a 2 decimales
 */

fun Double.roundTo2Decimal(): Double {
    return (this * 100).roundToInt() / 100.0
}