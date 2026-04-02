package com.jorge.testingandroid.detail.presentation

sealed interface ProductDetailEvent {
    data class ShowEvent(val msg: String): ProductDetailEvent
    data class ShowError(val errorMsg: String): ProductDetailEvent
}