package com.jorge.testingandroid.cart.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.cart.domain.usecase.GetCartSummaryUseCase
import com.jorge.testingandroid.cart.domain.usecase.UpdateCartItemUseCase
import com.jorge.testingandroid.cart.presentation.model.CartItemWithPromotions
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository,
    private val getCartSummaryUseCase: GetCartSummaryUseCase,
    private val updateCartItemUseCase: UpdateCartItemUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CartUiState>(CartUiState.Loading)
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<CartEvent>(extraBufferCapacity = 1)
    val event: SharedFlow<CartEvent> = _event

    var CartJob: Job? = null

    init {
        loadCart()
    }

    fun loadCart() {
        _uiState.value = CartUiState.Loading
        CartJob?.cancel()

        CartJob = cartRepository.getCartItems().flatMapLatest { cartItems ->
            val ids = cartItems.mapTo(mutableSetOf()) { it.productId }
            if (ids.isEmpty()) {
                getCartSummaryUseCase().map { summary ->
                    _uiState.value = CartUiState.Success(summary, emptyList(), false)
                }
            } else {
                combine(
                    productRepository.getProductsByIds(ids),
                    getCartSummaryUseCase()
                ) { product, summary ->
                    val productById = product.associateBy { it.id }
                    val cartItemsWithProducts = cartItems.mapNotNull { cartItem ->
                        val finalProduct = productById[cartItem.productId] ?: return@mapNotNull null
                        CartItemWithPromotions(
                            cartItem = cartItem,
                            product = finalProduct
                        )
                    }

                    _uiState.value = CartUiState.Success(
                        isLoading = false,
                        cartItems = cartItemsWithProducts,
                        summary = summary
                    )
                }
            }
        }.catch() { e ->
            _uiState.value = CartUiState.Error(e.message.orEmpty())
        }.launchIn(viewModelScope)
    }

    fun updateCartItem(productId: String, quantity: Int) {
        viewModelScope.launch {
            try {
                updateCartItemUseCase(productId, quantity)
            } catch (e: Exception) {
                _event.emit(CartEvent.ShowMessage(e.message ?: "Unknown error"))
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
}