package com.jorge.testingandroid.productList.domain.model

data class ProductWithPromotions(
    val product: DomainProduct,
    val promotions: ProductPromotions? = null
)

sealed interface ProductPromotions {
    data class Percent(
        val percent: Double,
        val discountedPrice: Double
    ) : ProductPromotions
    data class BuyXPayY(
        val buyQuantity: Int,
        val payQuantity: Int,
        val label: String
    ) : ProductPromotions
}
