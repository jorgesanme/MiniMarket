package com.jorge.testingandroid.core.mothers.uistate

import com.jorge.testingandroid.core.builders.product
import com.jorge.testingandroid.core.mothers.ProductMother
import com.jorge.testingandroid.core.mothers.PromotionMother
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.presentation.ProductListUiState

object ProductListUiStateMother {

    fun loading() = ProductListUiState.Loading
    fun error(message: String) = ProductListUiState.Error(message)
    fun success(
        products: List<ProductWithPromotions> = listOf(
            ProductWithPromotions(ProductMother.coffee(), PromotionMother.percent()),
            ProductWithPromotions(ProductMother.bread()),
            ProductWithPromotions(ProductMother.milk()),
            ProductWithPromotions(product { withId("id-4") }),
            ProductWithPromotions(product { withId("id-5") }),
            ProductWithPromotions(product { withId("id-6") }),
        ),
        categories: List<String> = listOf("drinks", "bread", "lacteo"),
        selectedCategory: String? = null,
        sortOption: SortOption = SortOption.NONE
    ) = ProductListUiState.Success(
        products = products,
        categories = categories,
        selectedCategory = selectedCategory,
        sortOption = sortOption,
    )
}