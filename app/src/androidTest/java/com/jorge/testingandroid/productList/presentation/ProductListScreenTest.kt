package com.jorge.testingandroid.productList.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import com.jorge.testingandroid.core.mothers.ProductMother.bread
import com.jorge.testingandroid.core.mothers.ProductMother.coffee
import com.jorge.testingandroid.core.mothers.ProductMother.milk
import com.jorge.testingandroid.core.mothers.uistate.ProductListUiStateMother
import com.jorge.testingandroid.core.testing.UiTestTag
import com.jorge.testingandroid.core.testing.UiTestTag.PRODUCT_LIST_ITEMS_LIST
import com.jorge.testingandroid.core.testing.UiTestTag.PRODUCT_LIST_LOADING
import com.jorge.testingandroid.core.testing.UiTestTag.productListItem
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
import com.jorge.testingandroid.productList.domain.model.SortOption
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import kotlin.test.Test

class ProductListScreenTest {

    @get:Rule(0)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun createProductListScreen(
        uiState: ProductListUiState = ProductListUiStateMother.success(),
        isFilterVisible: Boolean = true,
        cartItemsCount: Int = 0,
        onFilterSelected: (Boolean) -> Unit= {},
        onSettingsSelected: () -> Unit= {},
        onShoppingCartSelected: () -> Unit= {},
        onNavigateToDetail: (ProductWithPromotions) -> Unit= {},
        onCategorySelected: (String?)->Unit= {},
        onSortOptionSelected: (SortOption) -> Unit= {},
    ){
        composeRule.setContent {
            ProductListContent(
                uiState = uiState,
                isFilterVisible = isFilterVisible,
                cartItemsCount = cartItemsCount,
                onFilterSelected = onFilterSelected,
                onSettingsSelected = onSettingsSelected,
                onShoppingCartSelected = onShoppingCartSelected,
                onNavigateToDetail = onNavigateToDetail,
                onCategorySelected = onCategorySelected,
                onSortOptionSelected = onSortOptionSelected
            )
        }
    }

    @Test
    fun givenLoadingState_whenRendered_thenShowLoading()= runTest {
        createProductListScreen( uiState = ProductListUiStateMother.loading())
        composeRule.onNodeWithTag(PRODUCT_LIST_LOADING).assertIsDisplayed()
    }

    @Test
    fun givenErrorState_whenRendered_thenShowError()= runTest {
        createProductListScreen( uiState = ProductListUiStateMother.error("cascotazo"))
        composeRule.onNodeWithText("Error: cascotazo").assertIsDisplayed()
    }

    @Test
    fun givenSuccessState_whenRendered_thenShowProductsAndCount()= runTest {
        createProductListScreen( uiState = ProductListUiStateMother.success())
        composeRule.onNodeWithText("6 Productos").assertIsDisplayed()
        composeRule.onNodeWithTag(UiTestTag.FILTERS_MENU).assertIsDisplayed()

        composeRule.onNodeWithTag(productListItem(bread().id)).assertIsDisplayed()
        composeRule.onNodeWithTag(productListItem(milk().id)).assertIsDisplayed()
        composeRule.onNodeWithTag(productListItem(coffee().id)).assertIsDisplayed()
        //localize node by index
        composeRule.onNodeWithTag(PRODUCT_LIST_ITEMS_LIST).performScrollToIndex(5)
        composeRule.onNodeWithTag(productListItem("id-6")).assertIsDisplayed()
        //localize node by node
        composeRule.onNodeWithTag(PRODUCT_LIST_ITEMS_LIST).performScrollToNode(hasTestTag(productListItem("id-6")))
        composeRule.onNodeWithTag(productListItem("id-6")).assertIsDisplayed()
    }

    @Test
    fun givenSuccessState_whenRendered_thenShowEmptyState()= runTest {
        createProductListScreen( uiState = ProductListUiStateMother.success(products = emptyList()))
        composeRule.onNodeWithText("No hay productos disponibles").assertIsDisplayed()
    }
}