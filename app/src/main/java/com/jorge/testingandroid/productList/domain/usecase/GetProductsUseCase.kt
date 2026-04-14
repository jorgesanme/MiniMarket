package com.jorge.testingandroid.productList.domain.usecase


import com.jorge.testingandroid.cart.domain.extension.activeAt
import com.jorge.testingandroid.core.domain.util.Clock
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import com.jorge.testingandroid.productList.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Instant
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    private val promotionRepository: PromotionRepository,
    private val getPromotionForProductUseCase: GetPromotionForProductUseCase,
    private val settingsRepository: SettingsRepository,
    private val clock: Clock
) {
    operator fun invoke(): Flow<List<ProductWithPromotions>> {
        return combine(
            productRepository.getProducts(),
            promotionRepository.getActivePromotions(),
            settingsRepository.inStock,
        ) { products, promotions, inStockOnly ->
            val now = clock.now()

            val activePromotions = promotions.activeAt(now)
            val filteredProducts = if (inStockOnly) {
                products.filter { it.stock > 0 }
            } else {
                products
            }

            filteredProducts.map {
                val promotion = getPromotionForProductUseCase(it, activePromotions)
                ProductWithPromotions(product = it, promotions = promotion)
            }
        }
    }
}
