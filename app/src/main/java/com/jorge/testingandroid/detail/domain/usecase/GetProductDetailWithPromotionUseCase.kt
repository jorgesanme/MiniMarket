package com.jorge.testingandroid.detail.domain.usecase

import com.jorge.testingandroid.cart.domain.extension.activeAt
import com.jorge.testingandroid.core.domain.util.Clock
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import com.jorge.testingandroid.productList.domain.usecase.GetPromotionForProductUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Instant
import javax.inject.Inject

class GetProductDetailWithPromotionUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    private val promotionRepository: PromotionRepository,
    private val getPromotionsForProduct: GetPromotionForProductUseCase,
    private val clock: Clock
) {
    operator fun invoke(productId: String): Flow<ProductWithPromotions> {
        return combine(
            productRepository.getProductById(productId),
            promotionRepository.getActivePromotions()
        ) { product, promotions ->
            val now = clock.now()
            val activePromotions = promotions.activeAt(now)

            product?.let {
                val finalPromotion = getPromotionsForProduct(it, activePromotions)
                ProductWithPromotions(product = it, promotions = finalPromotion)
            } as ProductWithPromotions
        }
    }
}