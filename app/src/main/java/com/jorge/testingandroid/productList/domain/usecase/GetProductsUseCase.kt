package com.jorge.testingandroid.productList.domain.usecase

import com.jorge.testingandroid.productList.domain.model.DomainProduct
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val productRepository: ProductRepository
) {
    operator fun invoke(): Flow<List<DomainProduct>> = productRepository.getProducts()
}
