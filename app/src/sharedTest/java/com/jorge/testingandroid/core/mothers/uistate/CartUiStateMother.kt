package com.jorge.testingandroid.core.mothers.uistate

import com.jorge.testingandroid.cart.domain.model.DomainCartItem
import com.jorge.testingandroid.cart.domain.model.DomainCartSummary
import com.jorge.testingandroid.cart.presentation.CartSummaryCard
import com.jorge.testingandroid.cart.presentation.CartUiState
import com.jorge.testingandroid.cart.presentation.model.CartItemWithPromotions
import com.jorge.testingandroid.core.builders.product
import com.jorge.testingandroid.core.builders.promotion
import com.jorge.testingandroid.core.mothers.ProductMother
import com.jorge.testingandroid.core.mothers.ProductMother.bread
import com.jorge.testingandroid.core.mothers.ProductMother.coffee
import com.jorge.testingandroid.core.mothers.PromotionMother.percent
import com.jorge.testingandroid.productList.domain.model.DomainProduct
import com.jorge.testingandroid.productList.domain.model.DomainPromotion
import com.jorge.testingandroid.productList.domain.model.ProductPromotions
import com.jorge.testingandroid.productList.domain.model.ProductPromotions.Percent
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions

object CartUiStateMother {

    fun loading() = CartUiState.Loading
    fun error(message: String) = CartUiState.Error(message)
    fun cartSuccess(
        summary: DomainCartSummary = DomainCartSummary(
            subTotal = 10.0,
            discountTotal = 10.0,
            finalTotal = 9.0
        ),
        cartItems: List<CartItemWithPromotions> = listOf(
            cartItemWithPromotion(
                product = coffee(),
                quantity = 2,
                promotion = Percent(
                    percent = 0.1,
                    discountedPrice = 10.0)
                ),
            cartItemWithPromotion(
                product = bread(),
                quantity = 3,
                promotion = Percent(
                    percent = 0.1,
                    discountedPrice = 10.0)
            )
        ),
        isLoading: Boolean = false
    )= CartUiState.Success( summary, cartItems, isLoading)


    fun cartItemWithPromotion(
        product: DomainProduct,
        quantity: Int,
        promotion: ProductPromotions? = null,
    ) = CartItemWithPromotions(
        cartItem = DomainCartItem(product.id, quantity),
        item = ProductWithPromotions(product, promotion),
    )
}