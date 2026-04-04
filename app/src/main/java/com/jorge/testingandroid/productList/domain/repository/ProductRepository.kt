package com.jorge.testingandroid.productList.domain.repository

import com.jorge.testingandroid.productList.domain.model.DomainProduct
import kotlinx.coroutines.flow.Flow

interface ProductRepository{
    fun getProducts(): Flow<List<DomainProduct>>
    fun getProductById(productId: String): Flow<DomainProduct?>
    fun getProductsByIds(ids:Set<String>): Flow<List<DomainProduct>>
    suspend fun refreshProducts()
}

