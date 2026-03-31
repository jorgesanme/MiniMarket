package com.jorge.testingandroid.productList.domain.model

import java.time.Instant


enum class PromotionType{
    PERCENT,
    BUY_X_PAY_Y
}
data class DomainPromotion(
    val id: String,
    val type: PromotionType,
    val productIds: List<String>,
    val value: Double,
    val buyQuantity: Int?= null,
    val starTime: Instant,
    val endTime: Instant
)
