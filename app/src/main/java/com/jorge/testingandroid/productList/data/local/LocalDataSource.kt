package com.jorge.testingandroid.productList.data.local

import com.jorge.testingandroid.productList.data.local.database.dao.ProductDao
import com.jorge.testingandroid.productList.data.local.database.dao.PromotionDao
import com.jorge.testingandroid.productList.data.local.database.entity.ProductEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LocalDataSource @Inject constructor(
    private val productDao: ProductDao,
    private val promotionDao: PromotionDao
) {
    fun getProducts(): Flow<List<ProductEntity>> = productDao.getAllProducts()
    fun getProductById(productId: String): Flow<ProductEntity> = productDao.getProductById(productId)
    suspend fun saveProducts(productEntity: List<ProductEntity>) {
        productDao.replaceAll(productEntity)
    }


}