package com.jorge.testingandroid.cart.domain.usecase

import com.jorge.testingandroid.cart.domain.extension.activeAt
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.cart.presentation.model.CartItemWithPromotions
import com.jorge.testingandroid.core.domain.util.Clock
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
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



@OptIn(ExperimentalCoroutinesApi::class)
class GetCartItemWithPromotionsUseCase @Inject constructor(
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository,
    private val promotionRepository: PromotionRepository,
    private val getPromotionsForProductUseCase: GetPromotionForProductUseCase,
    private val clock: Clock
) {

    operator fun invoke(): Flow<List<CartItemWithPromotions>> {
        return cartRepository.getCartItems().flatMapLatest { cartItems ->
            val ids = cartItems.mapTo(mutableSetOf()) { it.productId }
            if (ids.isEmpty()) {
                flowOf(emptyList<CartItemWithPromotions>())
            } else {
                combine(
                    productRepository.getProductsByIds(ids),
                    promotionRepository.getActivePromotions()
                ) { products, promotions ->
                    val now = clock.now()
                    val activePromotions = promotions.activeAt(now)
                    val productById = products.associateBy { it.id }
                    cartItems.mapNotNull { cartItem ->
                        val product = productById[cartItem.productId] ?: return@mapNotNull null
                        val promotion = getPromotionsForProductUseCase(product, activePromotions)
                        val productWithPromotions = ProductWithPromotions(product, promotion)

                        CartItemWithPromotions(cartItem = cartItem, item = productWithPromotions)
                    }
                }
            }
        }
    }
}