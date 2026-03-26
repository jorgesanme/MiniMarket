package com.jorge.testingandroid.productList.data.mappers

import com.jorge.testingandroid.productList.data.local.database.entity.ProductEntity
import com.jorge.testingandroid.productList.data.remote.response.ProductResponse
import com.jorge.testingandroid.productList.domain.model.DomainProduct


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