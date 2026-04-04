package com.jorge.testingandroid.detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jorge.testingandroid.cart.domain.usecase.AddToCartUseCase
import com.jorge.testingandroid.core.domain.model.ErrorModel
import com.jorge.testingandroid.core.domain.model.ErrorModel.*
import com.jorge.testingandroid.detail.domain.usecase.GetProductDetailWithPromotionUseCase
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val getProductById: GetProductDetailWithPromotionUseCase,
    private val addToCartUseCase: AddToCartUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()
    private val _event = MutableSharedFlow<ProductDetailEvent>(extraBufferCapacity = 1)
    val event: SharedFlow<ProductDetailEvent> = _event
    private var productJob: Job? = null

    suspend fun loadProduct(productId: String) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        productJob?.cancel()
        productJob = getProductById(productId)
            .onEach { product ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        item = product
                    )
                }
            }
            .catch { e ->
                _uiState.update { state -> state.copy(isLoading = false) }
               if(e is ErrorModel)
                   handleErrorModel(e)
                else
                    handleErrorModel(ErrorModel.UnknownError(e.message))
            }
            .launchIn(viewModelScope)
    }

    fun addToCard() {
        val product = _uiState.value.item?.product ?: return
        viewModelScope.launch {
            try {
                addToCartUseCase(product.id)
                _event.emit(ProductDetailEvent.SUCCESS)
            } catch (e: ErrorModel) {
                handleErrorModel(e)
            } catch (e: Exception) {
                handleErrorModel(ErrorModel.UnknownError(e.message))
            }
        }
    }

    private suspend fun handleErrorModel(e: ErrorModel) {
       val newEvent= when(e){
            NetworkError -> ProductDetailEvent.NETWORK_ERROR
            is Validation.InsufficientStock -> ProductDetailEvent.INSUFFICIENT_STOCK_ERROR
            is UnknownError ,DatabaseError, NotFoundError, Validation.QuantityMustBePositive-> {
                ProductDetailEvent.UNKNOWN_ERROR
            }
        }
        _event.emit(newEvent)
    }
}