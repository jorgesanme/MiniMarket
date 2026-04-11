package com.jorge.testingandroid.productList.presentation.core.fake

import com.jorge.testingandroid.productList.domain.model.DomainProduct
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class FakeProductRepository : ProductRepository {

    private val _products = MutableStateFlow<List<DomainProduct>>(emptyList())
    fun setProduct(products: List<DomainProduct>) {
        _products.value = products
    }

    override fun getProducts(): Flow<List<DomainProduct>> = _products.asStateFlow()


    override fun getProductById(productId: String): Flow<DomainProduct?> {
        return _products.asStateFlow().map { products ->
            products.find { it.id == productId }
        }
    }

    override fun getProductsByIds(ids: Set<String>): Flow<List<DomainProduct>> {
        return _products.asStateFlow().map { products ->
            products.filter { it.id in ids }
        }
    }

    override suspend fun refreshProducts() {
        //No needed
    }

}