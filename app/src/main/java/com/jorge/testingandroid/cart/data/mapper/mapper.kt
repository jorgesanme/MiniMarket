package com.jorge.testingandroid.cart.data.mapper

import com.jorge.testingandroid.cart.data.local.database.entity.CartItemEntity
import com.jorge.testingandroid.cart.domain.model.DomainCartItem


fun CartItemEntity.toDomain(): DomainCartItem{
    return DomainCartItem(
        productId = this.productId,
        quantity = this.quantity
    )
}


fun DomainCartItem.toDDBBEntity(): CartItemEntity{
    return CartItemEntity(
        productId = this.productId,
        quantity = this.quantity
    )
}