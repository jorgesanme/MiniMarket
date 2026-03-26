package com.jorge.testingandroid.productList.presentation

sealed interface ProductListEvent {
    data class ShowMessage(val message: String): ProductListEvent
}