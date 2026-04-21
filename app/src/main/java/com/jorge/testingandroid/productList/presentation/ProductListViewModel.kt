package com.jorge.testingandroid.productList.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jorge.testingandroid.productList.domain.model.ProductPromotions
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.domain.repository.SettingsRepository
import com.jorge.testingandroid.productList.domain.usecase.GetProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ProductListViewModel @Inject constructor(
    getProductsUseCase: GetProductsUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<ProductListUiState> =  combine(
        getProductsUseCase(),
        settingsRepository.selectedCategory,
        settingsRepository.sortOption
    ) { products, category, sortOption ->
        var filteredProducts = products
        if (!category.isNullOrBlank()) {
            filteredProducts = filteredProducts.filter { it.product.category == category }
        }
        val sorted = when (sortOption) {
            SortOption.PRICE_ASC -> filteredProducts.sortedBy { effectivePrice(it) }
            SortOption.PRICE_DESC -> filteredProducts.sortedByDescending { effectivePrice(it) }
            SortOption.NONE -> filteredProducts
            SortOption.DISCOUNT -> filteredProducts.sortedWith(
                compareByDescending<ProductWithPromotions> {
                    effectiveDiscountPercent(it)
                }.thenBy { it.promotions == null }
            )
        }
        val categories = products.map { it.product.category }.distinct().sorted()

        ProductListUiState.Success(
            products = sorted,
            categories = categories,
            selectedCategory = category,
            sortOption = sortOption
        ) as ProductListUiState
    }.catch { error ->
        emit(ProductListUiState.Error(error.message ?: "Error desconocido"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProductListUiState.Loading
    )

    private val _events = MutableSharedFlow<ProductListEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ProductListEvent> = _events
    val filterVisibility: StateFlow<Boolean> = settingsRepository.isFilterVisible.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = true
    )

    fun setCategorySelected(category: String?) {
        viewModelScope.launch {
            settingsRepository.setSelectedCategory(category)
        }
    }

    fun setOrdesSelected(sortOption: SortOption) {
        viewModelScope.launch {
            settingsRepository.setSortOption(sortOption)
        }
    }

    fun setFilterVisible(showFilters: Boolean) {
        viewModelScope.launch {
            settingsRepository.setIsFilterVisible(showFilters)
        }
    }

    private fun effectiveDiscountPercent(item: ProductWithPromotions): Double {
        return when (val promo = item.promotions) {
            is ProductPromotions.Percent -> promo.percent
            else -> 0.0
        }
    }

    private fun effectivePrice(item: ProductWithPromotions): Double {
        return when (val promo = item.promotions) {
            is ProductPromotions.Percent -> promo.discountedPrice
            else -> item.product.price

        }
    }

}