package com.jorge.testingandroid.productList.data.local

import com.jorge.testingandroid.cart.data.local.database.dao.CartItemDao
import com.jorge.testingandroid.cart.data.local.database.entity.CartItemEntity
import com.jorge.testingandroid.productList.data.local.database.dao.ProductDao
import com.jorge.testingandroid.productList.data.local.database.dao.PromotionDao
import com.jorge.testingandroid.productList.data.local.database.entity.ProductEntity
import com.jorge.testingandroid.productList.data.local.database.entity.PromotionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class LocalDataSource @Inject constructor(
    private val productDao: ProductDao,
    private val promotionDao: PromotionDao,
    private val cartItemDao: CartItemDao
) {
    fun getAllProducts(): Flow<List<ProductEntity>> = productDao.getAllProducts()
    fun getProductById(productId: String): Flow<ProductEntity?> =
        productDao.getProductById(productId)

    fun getProductsByIds(productIds: Set<String>): Flow<List<ProductEntity>> {
       if(productIds.isEmpty()) return flowOf(emptyList())
        return productDao.getProductsByIds(productIds.toList())
    }
    fun getAllPromotions(): Flow<List<PromotionEntity>> = promotionDao.getAllPromotions()
    suspend fun saveProducts(productEntity: List<ProductEntity>) {
        productDao.replaceAll(productEntity)
    }

    suspend fun savePromotions(promotions: List<PromotionEntity>) {
        promotionDao.replaceAll(promotions)
    }

    //Cart item dao

    fun getAllCartItems(): Flow<List<CartItemEntity>> = cartItemDao.getAllCartItems()
    suspend fun getCartItemById(productId: String): CartItemEntity? =
        cartItemDao.getCartItemById(productId)

    suspend fun updateCarItem(cartItem: CartItemEntity): Result<Unit> {
        return try {
            cartItemDao.updateCarItem(cartItem)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCartItem(cartItem: CartItemEntity): Result<Unit> {
        return try {
            cartItemDao.deleteCartItem(cartItem)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearCart(): Result<Unit> {
        return try {
            cartItemDao.clearCart()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun insertCartItem(cartItem: CartItemEntity): Result<Unit> {
        return try {
            cartItemDao.insertCartItem(cartItem)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}