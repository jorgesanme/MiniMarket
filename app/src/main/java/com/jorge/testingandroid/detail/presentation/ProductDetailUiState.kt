package com.jorge.testingandroid.detail.presentation

import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions

data class ProductDetailUiState(
    val item: ProductWithPromotions? = null,
    val isLoading: Boolean = true
)
