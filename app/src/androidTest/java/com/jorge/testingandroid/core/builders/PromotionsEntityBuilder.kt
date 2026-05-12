package com.jorge.testingandroid.core.builders

import com.jorge.testingandroid.productList.data.local.database.entity.PromotionEntity

class PromotionsEntityBuilder {

    private var id = "promotion-1"
    private var type = "PERCENT"
    private var productIds: String = """["product-1"]"""
    private var value = 20.0
    private var buyQuantity: Int? = null
    private var startAtEpoch: Long = 1700000000L
    private var endAtEpoch: Long = 1800000000L
    private var buyX: Int? = null
    private var payY: Int? = null
    private var percent: Int? = null

    fun withId(id: String) = apply { this.id = id }
    fun withType(type: String) = apply { this.type = type }
    fun withValue(value: Double) = apply { this.value = value }
    fun withProductIds(productIds: String) = apply { this.productIds = productIds }
    fun withBuyQuantity(buyQuantity: Int?) = apply { this.buyQuantity = buyQuantity }
    fun withStarTime(starTime: Long) = apply { this.startAtEpoch = starTime }
    fun withEndTime(endTime: Long) = apply { this.endAtEpoch = endTime }
    fun withPayY(payY: Int?) = apply { this.payY = payY }
    fun withBuyX(buyX: Int?) = apply { this.buyX = buyX }
    fun withPercent(percent: Int?) = apply { this.percent = percent }

    fun build() = PromotionEntity(
        id = id,
        productId = productIds,
        type = type,
        buyX = buyX,
        payY = payY,
        percent = percent,
        startAtEpoch = startAtEpoch,
        endAtEpoch = endAtEpoch
    )

}

fun promotionEntity(block: PromotionsEntityBuilder.() -> Unit) =
    PromotionsEntityBuilder().apply(block).build()

