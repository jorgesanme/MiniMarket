package com.jorge.testingandroid.detail.presentation.components

import androidx.compose.runtime.Composable
import com.jorge.testingandroid.productList.domain.model.DomainProduct

@Composable
fun AddToShoppingCartButton(product: DomainProduct?, isLoading: Boolean,addToShoppingCart:()->Unit) {
    product?.let {
        if (it.stock > 0) {
            AddToShoppingCartWithStock(it, isLoading, addToShoppingCart)
        } else {
            AddToShoppingCartNoStock()
        }
    }
}