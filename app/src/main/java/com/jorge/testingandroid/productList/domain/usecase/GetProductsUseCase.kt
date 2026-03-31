package com.jorge.testingandroid.productList.domain.usecase


import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Instant
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    private val promotionRepository: PromotionRepository,
    private val getPromotionForProductUseCase: GetPromotionForProductUseCase
) {
    operator fun invoke(): Flow<List<ProductWithPromotions>> {
        return combine(
            productRepository.getProducts(),
            promotionRepository.getActivePromotions()
        ) { products, promotions ->
            val now = Instant.now()
            val activePromotions = promotions.filter {
                it.starTime <= now && it.endTime >= now
            }
            products.map {
                val promotion = getPromotionForProductUseCase(it, activePromotions)
                ProductWithPromotions(product = it, promotions = promotion)
            }
        }
    }
}
