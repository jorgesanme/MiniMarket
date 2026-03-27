package com.jorge.testingandroid.productList.presentation

import com.jorge.testingandroid.productList.domain.model.DomainProduct
import com.jorge.testingandroid.productList.domain.model.SortOption

sealed class ProductListUiState {
    data object Loading: ProductListUiState()
    data class Error(val message: String): ProductListUiState()
    data class Success(
        val products: List<DomainProduct>,
        val categories: List<String>,
        val selectedCategory: String?,
        val sortOption: SortOption?
    ): ProductListUiState()
}