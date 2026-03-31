package com.jorge.testingandroid.productList.data.mappers

import com.jorge.testingandroid.productList.data.local.database.entity.ProductEntity
import com.jorge.testingandroid.productList.data.local.database.entity.PromotionEntity
import com.jorge.testingandroid.productList.data.remote.response.ProductResponse
import com.jorge.testingandroid.productList.data.remote.response.PromotionResponse
import com.jorge.testingandroid.productList.domain.model.DomainProduct
import com.jorge.testingandroid.productList.domain.model.DomainPromotion
import com.jorge.testingandroid.productList.domain.model.PromotionType
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.time.Instant


fun ProductResponse.toEntity(): ProductEntity {
    val finalPrice: Double = this.priceCents?.div(100.0) ?: 0.0
    return ProductEntity(
        id = this.id,
        name = this.name,
        description = this.description,
        price = finalPrice,
        category = this.category,
        stock = this.stock,
        imageUrl = this.imageUrl
    )
}

fun ProductEntity.toDomain(): DomainProduct? {
    if (category.isNullOrEmpty()) return null
    return DomainProduct(
        id = this.id,
        name = this.name,
        description = this.description.orEmpty(),
        price = this.price,
        category = this.category,
        stock = this.stock ?: 0,
        imageUrl = this.imageUrl
    )
}

fun PromotionResponse.toEntity(json: Json): PromotionEntity? {
    if (startAtEpoch == null || endAtEpoch == null) return null
    val productIds = listOf(this.productId)
    val productIdsJson = json.encodeToString(
        ListSerializer(String.serializer()),
        productIds
    )
    return PromotionEntity(
        id = this.id,
        productId = productIdsJson,
        type = this.type,
        percent = this.percent,
        buyX = this.buyX,
        payY = this.payY,
        startAtEpoch = this.startAtEpoch,
        endAtEpoch = this.endAtEpoch,
    )
}

fun PromotionEntity.toDomain(json: Json): DomainPromotion? {
    val decoderProductIds = runCatching {
        json.decodeFromString(
            ListSerializer(String.serializer()),
            this.productId
        )
    }.getOrNull()
    val finalType = runCatching {
        PromotionType.valueOf(
            this.type.trim().uppercase()
        )
    }.getOrNull()
    if (decoderProductIds == null || finalType == null) return null

    val finalOfferValue = when(finalType){
        PromotionType.PERCENT -> percent
        PromotionType.BUY_X_PAY_Y -> payY
    }
    if (finalOfferValue == null) return null

    return DomainPromotion(
        id = this.id,
        type = finalType,
        productIds = decoderProductIds,
        value = finalOfferValue.toDouble(),
        buyQuantity = this.buyX,
        starTime = Instant.ofEpochSecond(startAtEpoch),
        endTime = Instant.ofEpochSecond(endAtEpoch)
    )
}