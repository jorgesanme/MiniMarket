package com.jorge.testingandroid.cart.domain.repository

import com.jorge.testingandroid.cart.domain.model.DomainCartItem
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun getCartItems(): Flow<List<DomainCartItem>>
    suspend fun addToCart(productId: String, quantity: Int)
    suspend fun removeFromCart(productId: String)
    suspend fun updateQuantity(productId: String, quantity: Int)
    suspend fun clearCart()

    suspend fun getCartItemById(productId: String): DomainCartItem?
}