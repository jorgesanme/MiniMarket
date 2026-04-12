package com.jorge.testingandroid.productList.presentation.core.builders

import com.jorge.testingandroid.productList.domain.model.DomainPromotion
import com.jorge.testingandroid.productList.domain.model.PromotionType
import java.time.Instant

class PromotionsBuilder {

    private var id = "promotion-1"
    private var type = PromotionType.PERCENT
    private var productIds = listOf<String>("product-1")
    private var value = 20.0
    private var buyQuantity: Int? = null
    private var starTime = Instant.now().minusSeconds(3600)
    private var endTime = Instant.now().plusNanos(3600)

    fun withId(id: String) = apply { this.id = id }
    fun withType(type: PromotionType) = apply { this.type = type }
    fun withValue(value: Double) = apply { this.value = value }
    fun withProductIds(productIds: List<String>) = apply { this.productIds = productIds }
    fun withBuyQuantity(buyQuantity: Int?) = apply { this.buyQuantity = buyQuantity }
    fun withStarTime(starTime: Instant) = apply { this.starTime = starTime }
    fun withEndTime(endTime: Instant) = apply { this.endTime = endTime }

    fun build() = DomainPromotion(
        id = id,
        type = type,
        productIds = productIds,
        value = value,
        buyQuantity = buyQuantity,
        starTime = starTime,
        endTime = endTime,
    )

}

fun promotion(block: PromotionsBuilder.() -> Unit) = PromotionsBuilder().apply(block).build()
