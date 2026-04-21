package com.jorge.testingandroid.cart.domain.usecase

import com.jorge.testingandroid.cart.domain.extension.activeAt
import com.jorge.testingandroid.cart.domain.model.DomainCartItem
import com.jorge.testingandroid.cart.domain.model.DomainCartSummary
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.core.domain.util.Clock
import com.jorge.testingandroid.productList.domain.model.DomainProduct
import com.jorge.testingandroid.productList.domain.model.DomainPromotion
import com.jorge.testingandroid.productList.domain.model.ProductPromotions
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import com.jorge.testingandroid.productList.domain.usecase.GetPromotionForProductUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.time.Instant
import javax.inject.Inject

class GetCartSummaryUseCase @Inject constructor(
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository,
    private val promotionRepository: PromotionRepository,
    private val getPromotionsForProduct: GetPromotionForProductUseCase,
    private val clock: Clock
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<DomainCartSummary> {
        return cartRepository.getCartItems()
            .flatMapLatest { cartItems ->
                val ids = cartItems.mapTo(mutableSetOf()) { it.productId }
                if (ids.isEmpty()) {
                    flowOf(DomainCartSummary(0.0, 0.0, 0.0))
                } else {
                    combine(
                        productRepository.getProductsByIds(ids),
                        promotionRepository.getActivePromotions()

                    ) { products, promotions ->
                        calculateSummary(cartItems, products, promotions, clock)
                    }
                }
            }
    }

    private fun calculateSummary(
        cartItems: List<DomainCartItem>,
        products: List<DomainProduct>,
        promotions: List<DomainPromotion>,
        clock: Clock
    ): DomainCartSummary {
        val now = clock.now()
        val activePromotions = promotions.activeAt(now)

        val productsById = products.associateBy { it.id }
        var subTotal = 0.0
        var discountTotal = 0.0

        for (cartItem in cartItems) {
            val product = productsById[cartItem.productId] ?: continue
            val itemTotal = product.price * cartItem.quantity
            subTotal += itemTotal
            discountTotal += calculateDiscountForProduct(
                product,
                cartItem.quantity,
                activePromotions
            )
        }
        val total = (subTotal - discountTotal).coerceAtLeast(0.0)
        return DomainCartSummary(
            subTotal = subTotal,
            discountTotal = discountTotal,
            finalTotal = total
        )
    }

    private fun calculateDiscountForProduct(
        product: DomainProduct,
        quantity: Int,
        activePromotions: List<DomainPromotion>
    ): Double {
        val selectedPromotion = getPromotionsForProduct(product, activePromotions)

        return when (selectedPromotion) {
            is ProductPromotions.BuyXPayY -> {
                val buy = selectedPromotion.buyQuantity
                val pay = selectedPromotion.payQuantity
                val freePerGroup = (buy - pay).coerceAtLeast(0)
                val groups = quantity / buy
                val freeItems = freePerGroup * groups
                product.price * freeItems
            }

            is ProductPromotions.Percent -> {
                val itemSubtotal = product.price * quantity
                itemSubtotal * (selectedPromotion.percent / 100)

            }

            null -> 0.0
        }
    }
}