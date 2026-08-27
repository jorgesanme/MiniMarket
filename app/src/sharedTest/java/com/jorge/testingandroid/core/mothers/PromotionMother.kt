package com.jorge.testingandroid.core.mothers

import com.jorge.testingandroid.productList.domain.model.ProductPromotions

object PromotionMother {

    fun percent(
        percent: Double = 25.0,
        discountedPrice: Double = 10.0
    ) = ProductPromotions.Percent(percent, discountedPrice)

    fun buyXPayY() = ProductPromotions.BuyXPayY(3, 2, "3X2")
}