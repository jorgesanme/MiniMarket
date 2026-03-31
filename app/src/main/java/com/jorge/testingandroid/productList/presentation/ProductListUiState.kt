package com.jorge.testingandroid.productList.presentation

import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
import com.jorge.testingandroid.productList.domain.model.SortOption

sealed class ProductListUiState {
    data object Loading : ProductListUiState()
    data class Error(val message: String) : ProductListUiState()
    data class Success(
        val products: List<ProductWithPromotions>,
        val categories: List<String>,
        val selectedCategory: String?,
        val sortOption: SortOption?
    ) : ProductListUiState()
}