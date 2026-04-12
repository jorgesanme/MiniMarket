package com.jorge.testingandroid.productList.presentation.core.builders

import com.jorge.testingandroid.cart.domain.model.DomainCartItem

class CartItemBuilder {

    private var productId: String = "product-1"
    private var quantity: Int = 1

    fun withProductId(productId: String) = apply { this.productId = productId }
    fun withQuantity(quantity: Int) = apply { this.quantity = quantity }

    fun build()= DomainCartItem(
        productId = productId,
        quantity = quantity
    )

}

fun cartItem(block: CartItemBuilder.() -> Unit = {}) = CartItemBuilder().apply(block).build()