package com.jorge.testingandroid.cart.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.cart.domain.usecase.GetCartItemWithPromotionsUseCase
import com.jorge.testingandroid.cart.domain.usecase.GetCartSummaryUseCase
import com.jorge.testingandroid.cart.domain.usecase.UpdateCartItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    getCartSummaryUseCase: GetCartSummaryUseCase,
    private val updateCartItemUseCase: UpdateCartItemUseCase,
    getCartItemWithPromotionsUseCase: GetCartItemWithPromotionsUseCase
) : ViewModel() {
    private val refreshTrigger = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val _event = MutableSharedFlow<CartEvent>(extraBufferCapacity = 1)
    val event: SharedFlow<CartEvent> = _event

    val uiState: StateFlow<CartUiState> = combine(
        getCartItemWithPromotionsUseCase(),
        getCartSummaryUseCase(),
        refreshTrigger.onStart { emit(Unit) }
    ) { cartItemWithPromotion, summary, refresh ->
        CartUiState.Success(
            isLoading = false,
            cartItems = cartItemWithPromotion,
            summary = summary
        ) as CartUiState

    }.catch { e ->
        _event.emit(CartEvent.ShowMessage(e.message.orEmpty()))
        emit(CartUiState.Error(e.message.orEmpty()))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CartUiState.Loading
    )

    fun updateCartItem(productId: String, quantity: Int) {
        viewModelScope.launch {
            try {
                updateCartItemUseCase(productId, quantity)
            } catch (e: Exception) {
                Log.e("TestRunner", "updating cart item", e)
                _event.emit(CartEvent.ShowMessage(e.message.orEmpty()))
            }
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            try {
                cartRepository.removeFromCart(productId)
            } catch (e: Exception) {
                _event.emit(CartEvent.ShowMessage(e.message ?: "Unknown error"))
            }
        }
    }

    fun increaseQuantity(productId: String, currentQuantity: Int) {
        updateCartItem(productId, currentQuantity + 1)
    }

    fun decreaseQuantity(productId: String, currentQuantity: Int) {
        if (currentQuantity > 1) {
            updateCartItem(productId, currentQuantity - 1)
        } else {
            removeFromCart(productId)
        }
    }

    fun refresh() =
        refreshTrigger.tryEmit(Unit)

}