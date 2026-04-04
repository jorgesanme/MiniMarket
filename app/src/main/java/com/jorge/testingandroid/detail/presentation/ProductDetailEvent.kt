package com.jorge.testingandroid.detail.presentation

sealed interface ProductDetailEvent {
    data object SUCCESS: ProductDetailEvent
    data object UNKNOWN_ERROR: ProductDetailEvent
    data object NETWORK_ERROR: ProductDetailEvent
    data object INSUFFICIENT_STOCK_ERROR: ProductDetailEvent
}