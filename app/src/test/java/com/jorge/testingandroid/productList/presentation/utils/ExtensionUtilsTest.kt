package com.jorge.testingandroid.productList.presentation.utils

import org.junit.Assert.*
import org.junit.Test

class ExtensionUtilsTest {
    @Test
    fun `On execute roundTo2Decimal return a Double with 2 decimals`() {
        val value = 123.456789
        val result = value.roundTo2Decimal()
        val expected = 123.46
        assertEquals(expected, result, 0.0)
        assertEquals(4.66, 4.6589.roundTo2Decimal(), 0.0)
        assertEquals(14.59, 14.589589.roundTo2Decimal(), 0.0)
    }

}