package com.jorge.testingandroid.productList.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.domain.usecase.GetProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<ProductListUiState>(ProductListUiState.Loading)
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ProductListEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ProductListEvent> = _events

    private val _isFilterVisible = MutableStateFlow<Boolean>(true)
    val isFilterVisible: StateFlow<Boolean> = _isFilterVisible.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        getProductsUseCase()
            .onStart {
                _uiState.value = ProductListUiState.Loading
            }
            .onEach { productWithPromotions ->
                val categories = productWithPromotions.map { it.product.category }.distinct().sorted()
                _uiState.value = ProductListUiState.Success(
                    products = productWithPromotions,
                    categories = categories,
                    selectedCategory = null,
                    sortOption = SortOption.NONE
                )
            }
            .catch {error->
                _uiState.value = ProductListUiState.Error(error.message ?: "Error desconocido")
            }
            .launchIn(viewModelScope)

    }

    fun setCategorySelected() {
        viewModelScope.launch {
            //llamar al settingRepository & guardar category
        }
    }
    fun setOrdesSelected(){
        // llamar al settingRepository & guardar sortOption

    }
    fun setFilterVisible(showFilters: Boolean) {
        _isFilterVisible.value = showFilters

    }
}