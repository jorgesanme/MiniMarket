package com.jorge.testingandroid.cart.presentation

import com.jorge.testingandroid.cart.domain.model.DomainCartSummary
import com.jorge.testingandroid.cart.presentation.model.CartItemWithPromotions

sealed class CartUiState{
    data class Success(
        val summary: DomainCartSummary,
        val cartItems: List<CartItemWithPromotions>,
        val isLoading: Boolean
    ): CartUiState()
    data class Error(val message: String): CartUiState()
    data object Loading: CartUiState()
}