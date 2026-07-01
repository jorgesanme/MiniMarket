package com.jorge.testingandroid.core.mothers

import com.jorge.testingandroid.core.builders.product

object ProductMother {

    fun bread(stock: Int = 1) = product {
        withId("id-bread")
        withName("Pan")
        withDescription("Redondo calentito")
        withCategory("bread")
        withPrice(2.50)
        withStock(stock)
    }

    fun milk(stock: Int = 3) = product {
        withId("id-milk")
        withName("leche")
        withDescription("Destanada")
        withCategory("lacteo")
        withPrice(1.50)
        withStock(stock)
    }

    fun coffee(stock: Int = 2) = product {
        withId("id-coffee")
        withName("Café")
        withDescription("Italiano")
        withCategory("drinks")
        withPrice(1.70)
        withStock(stock)
    }
}