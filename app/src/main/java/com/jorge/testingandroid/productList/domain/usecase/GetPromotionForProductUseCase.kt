package com.jorge.testingandroid.productList.domain.usecase

import com.jorge.testingandroid.productList.domain.model.DomainProduct
import com.jorge.testingandroid.productList.domain.model.DomainPromotion
import com.jorge.testingandroid.productList.domain.model.ProductPromotions
import com.jorge.testingandroid.productList.domain.model.PromotionType
import com.jorge.testingandroid.productList.presentation.utils.roundTo2Decimal
import javax.inject.Inject

class GetPromotionForProductUseCase @Inject constructor() {
    operator fun invoke(
        product: DomainProduct,
        activePromotions: List<DomainPromotion>
    ): ProductPromotions? {
        val productPromo = activePromotions.filter { it.productIds.contains(product.id) }

        val buyPayPromo = productPromo.firstOrNull { it.type == PromotionType.BUY_X_PAY_Y }
        if (buyPayPromo != null) {
            val buy = buyPayPromo.buyQuantity ?: return null
            val pay = buyPayPromo.value.toInt().coerceIn(0, buy)
            return ProductPromotions.BuyXPayY(
                buyQuantity = buy,
                payQuantity = pay,
                label = "${buy}x${pay}"
            )
        }

        val percentPromo = productPromo.filter { it.type == PromotionType.PERCENT }
            .maxByOrNull { it.value }

        if (percentPromo != null) {
            val percent = percentPromo.value.coerceIn(0.0, 100.0)
            val discountedPrice = (product.price * (1 - percent / 100.0)).roundTo2Decimal()
            return ProductPromotions.Percent(
                percent = percent,
                discountedPrice = discountedPrice
            )
        }
        return null
    }
}