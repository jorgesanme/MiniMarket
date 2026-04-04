package com.jorge.testingandroid.cart.data.repository

import com.jorge.testingandroid.cart.domain.model.DomainCartItem
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.cart.data.mapper.toDDBBEntity
import com.jorge.testingandroid.cart.data.mapper.toDomain
import com.jorge.testingandroid.core.domain.model.ErrorModel
import com.jorge.testingandroid.productList.data.local.LocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val localDataSource: LocalDataSource
) : CartRepository {
    override fun getCartItems(): Flow<List<DomainCartItem>> {
        return localDataSource.getAllCartItems()
            .map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun addToCart(productId: String, quantity: Int) {
        val existingItem = localDataSource.getCartItemById(productId)
        if (existingItem != null) {
            val updatedItem = existingItem.copy(quantity = existingItem.quantity + quantity)
            localDataSource.updateCarItem(updatedItem)
        } else {
            localDataSource.insertCartItem(
                DomainCartItem(productId = productId, quantity = quantity).toDDBBEntity()
            )
        }
    }

    override suspend fun removeFromCart(productId: String) {
        val item = localDataSource.getCartItemById(productId) ?: throw ErrorModel.NotFoundError
        localDataSource.deleteCartItem(item)


    }

    override suspend fun updateQuantity(productId: String, quantity: Int) {
        val item = localDataSource.getCartItemById(productId) ?: throw ErrorModel.NotFoundError
        localDataSource.updateCarItem(item.copy(quantity = quantity))
    }

    override suspend fun clearCart() {
        localDataSource.clearCart()
    }

    override suspend fun getCartItemById(productId: String): DomainCartItem? {
       return localDataSource.getCartItemById(productId)?.toDomain()
    }
}