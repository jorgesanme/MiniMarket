package com.jorge.testingandroid.cart.presentation.model

import com.jorge.testingandroid.cart.domain.model.DomainCartItem
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions

data class CartItemWithPromotions(
    val cartItem: DomainCartItem,
    val item: ProductWithPromotions,
)