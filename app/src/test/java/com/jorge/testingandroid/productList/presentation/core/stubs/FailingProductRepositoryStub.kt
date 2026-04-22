package com.jorge.testingandroid.productList.presentation.core.stubs

import com.jorge.testingandroid.productList.domain.model.DomainProduct
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

class FailingProductRepositoryStub(
    private val exception: Throwable
) : ProductRepository {
    override fun getProducts(): Flow<List<DomainProduct>> = flow { throw exception }

    override fun getProductById(productId: String): Flow<DomainProduct?> = flowOf()

    override fun getProductsByIds(ids: Set<String>): Flow<List<DomainProduct>> = flowOf()

    override suspend fun refreshProducts() {}
}