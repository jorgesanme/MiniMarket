package com.jorge.testingandroid.productList.presentation.core.fake

import com.jorge.testingandroid.cart.domain.model.DomainCartItem
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.core.domain.model.ErrorModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeCartRepository : CartRepository {
    private val _cartItems = MutableStateFlow<List<DomainCartItem>>(emptyList())

    fun setCartItems(cartItems: List<DomainCartItem>) {
        _cartItems.value = cartItems
    }

    override fun getCartItems(): Flow<List<DomainCartItem>> {
        return _cartItems.asStateFlow()
    }

    override suspend fun addToCart(productId: String, quantity: Int) {
        val currentItems = _cartItems.value.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.productId == productId }
        if (existingIndex >= 0) {
            val item = currentItems[existingIndex]
            currentItems[existingIndex] = item.copy(quantity = item.quantity + quantity)
        } else {
            currentItems.add(DomainCartItem(productId = productId, quantity = quantity))
        }
        _cartItems.value = currentItems
    }

    override suspend fun removeFromCart(productId: String) {
        val currentItems = _cartItems.value.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.productId == productId }
        if (existingIndex >= 0) {
            val item = currentItems[existingIndex]
            currentItems.removeAt(existingIndex)
            _cartItems.value = currentItems
        } else {
            throw ErrorModel.NotFoundError
        }

    }

    override suspend fun updateQuantity(productId: String, quantity: Int) {
        val currentItems = _cartItems.value.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.productId == productId }
        if (existingIndex >= 0) {
            val item = currentItems[existingIndex]
            currentItems[existingIndex] = item.copy(quantity = quantity)
            _cartItems.value = currentItems
        } else {
            throw ErrorModel.NotFoundError
        }
    }

    override suspend fun clearCart() {
        _cartItems.value = emptyList()
    }

    override suspend fun getCartItemById(productId: String): DomainCartItem? {
        return _cartItems.value.find { it.productId == productId }
    }
}