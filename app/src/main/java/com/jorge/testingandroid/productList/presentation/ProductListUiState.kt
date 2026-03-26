package com.jorge.testingandroid.productList.presentation

import com.jorge.testingandroid.productList.domain.model.DomainProduct

sealed class ProductListUiState {
    data object Loading: ProductListUiState()
    data class Error(val message: String): ProductListUiState()
    data class Success(
        val products: List<DomainProduct>,
//        val category: List<>,
//        val selectedCategory: String,
        //val sortOption: String
    ): ProductListUiState()
}