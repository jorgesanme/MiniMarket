package com.jorge.testingandroid.productList.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import com.jorge.testingandroid.core.mothers.ProductMother.bread
import com.jorge.testingandroid.core.mothers.ProductMother.coffee
import com.jorge.testingandroid.core.mothers.ProductMother.milk
import com.jorge.testingandroid.core.mothers.uistate.ProductListUiStateMother
import com.jorge.testingandroid.core.testing.UiTestTag
import com.jorge.testingandroid.core.testing.UiTestTag.FILTERS_MENU
import com.jorge.testingandroid.core.testing.UiTestTag.PRODUCT_LIST_ITEMS_LIST
import com.jorge.testingandroid.core.testing.UiTestTag.PRODUCT_LIST_LOADING
import com.jorge.testingandroid.core.testing.UiTestTag.TOP_APP_BAR_CART_ICON
import com.jorge.testingandroid.core.testing.UiTestTag.TOP_APP_BAR_FILTERS_ICON
import com.jorge.testingandroid.core.testing.UiTestTag.TOP_APP_BAR_SETTING_ICON
import com.jorge.testingandroid.core.testing.UiTestTag.productListCategory
import com.jorge.testingandroid.core.testing.UiTestTag.productListItem
import com.jorge.testingandroid.core.testing.UiTestTag.productListSortOption
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
import com.jorge.testingandroid.productList.domain.model.SortOption
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals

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

    @Test
    fun givenNotCategorySelected_whenRendered_thenMarkAllCategories() = runTest {
        createProductListScreen( uiState = ProductListUiStateMother.success(selectedCategory = null))
        composeRule.onNodeWithTag(productListCategory(null)).assertIsSelected()
    }

    @Test
    fun givenCategorySelected_whenRendered_thenMarkThatChipCategory() = runTest {
        createProductListScreen( uiState = ProductListUiStateMother.success(selectedCategory = "drinks"))
        composeRule.onNodeWithTag(productListCategory("drinks")).assertIsSelected()
    }

    @Test
    fun givenNotSortOptionSelected_whenRendered_thenMarkNoneSortOption() = runTest {
        createProductListScreen( uiState = ProductListUiStateMother.success(sortOption = SortOption.NONE))
        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_DESC)).assertIsNotSelected()
        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_ASC)).assertIsNotSelected()
        composeRule.onNodeWithTag(productListSortOption(SortOption.DISCOUNT)).assertIsNotSelected()
    }

    @Test
    fun givenSortOptionDESCSelected_whenRendered_thenMarkChipSortOptionPrice_DESC() = runTest {
        createProductListScreen( uiState = ProductListUiStateMother.success(sortOption = SortOption.PRICE_DESC))
        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_DESC)).assertIsSelected()
        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_ASC)).assertIsNotSelected()
        composeRule.onNodeWithTag(productListSortOption(SortOption.DISCOUNT)).assertIsNotSelected()
    }

    @Test
    fun givenSortOptionASCSelected_whenRendered_thenMarkChipSortOptionPrice_ASC() = runTest {
        createProductListScreen( uiState = ProductListUiStateMother.success(sortOption = SortOption.PRICE_ASC))
        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_ASC)).assertIsSelected()
        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_DESC)).assertIsNotSelected()
        composeRule.onNodeWithTag(productListSortOption(SortOption.DISCOUNT)).assertIsNotSelected()
    }

    @Test
    fun givenSortOptionDISCOUNTSelected_whenRendered_thenMarkChipSortOptionDISCOUNT() = runTest {
        createProductListScreen( uiState = ProductListUiStateMother.success(sortOption = SortOption.DISCOUNT))
        composeRule.onNodeWithTag(productListSortOption(SortOption.DISCOUNT)).assertIsSelected()
        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_DESC)).assertIsNotSelected()
        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_ASC)).assertIsNotSelected()
    }

    @Test
    fun givenSortOptionNONE_whenRenderedAndPerformClickPriceAsc_thenMarkChipSortOptionAndChangeState() = runTest {
        val sortOptionOnClick = SortOption.PRICE_ASC
        var onSortOptionSelected = SortOption.NONE
        createProductListScreen(
            uiState = ProductListUiStateMother.success(sortOption = SortOption.NONE),
            onSortOptionSelected = {newSortOption -> onSortOptionSelected = newSortOption }
        )
        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_ASC)).assertIsNotSelected()

        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_ASC)).performClick()
        assertEquals(onSortOptionSelected, sortOptionOnClick)
        // par poder testear el cambio, es necesario capturar un snapshot del estado antes y despues
//        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_ASC)).assertIsSelected()
    }

    @Test
    fun givenSortOptionNONE_whenRenderedAndPerformClickPriceDes_thenMarkChipSortOptionAndChangeState() = runTest {
        val sortOptionOnClick = SortOption.PRICE_DESC
        var onSortOptionSelected = SortOption.NONE
        createProductListScreen(
            uiState = ProductListUiStateMother.success(sortOption = SortOption.NONE),
            onSortOptionSelected = {newSortOption -> onSortOptionSelected = newSortOption }
        )
        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_DESC)).assertIsNotSelected()

        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_DESC)).performClick()
        assertEquals(onSortOptionSelected, sortOptionOnClick)
        // par poder testear el cambio, es necesario capturar un snapshot del estado antes y despues
//        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_ASC)).assertIsSelected()
    }

    @Test
    fun givenSortOptionNONE_whenRenderedAndPerformClickDiscount_thenMarkChipSortOptionAndChangeState() = runTest {
        val sortOptionOnClick = SortOption.DISCOUNT
        var onSortOptionSelected = SortOption.NONE
        createProductListScreen(
            uiState = ProductListUiStateMother.success(sortOption = SortOption.NONE),
            onSortOptionSelected = {newSortOption -> onSortOptionSelected = newSortOption }
        )
        composeRule.onNodeWithTag(productListSortOption(SortOption.DISCOUNT)).assertIsNotSelected()

        composeRule.onNodeWithTag(productListSortOption(SortOption.DISCOUNT)).performClick()
        assertEquals(onSortOptionSelected, sortOptionOnClick)
        // par poder testear el cambio, es necesario capturar un snapshot del estado antes y despues
//        composeRule.onNodeWithTag(productListSortOption(SortOption.PRICE_ASC)).assertIsSelected()
    }

    @Test
    fun givenCartItemCountZero_whenRendered_thenHideCounterBudge() = runTest {
        createProductListScreen (cartItemsCount = 0)
        composeRule.onNodeWithTag(UiTestTag.TOP_APP_BAR_COUNTER_BADGE).assertDoesNotExist()

    }

    @Test
    fun givenCartItemCountPositive_whenRendered_thenShowCounterBudge() = runTest {
        createProductListScreen (cartItemsCount = 3)
        composeRule.onNodeWithTag(UiTestTag.TOP_APP_BAR_COUNTER_BADGE).assertIsDisplayed()
        composeRule.onNodeWithText("3").assertIsDisplayed()
    }

    @Test
    fun givenCartItemCountWithHundred_whenRendered_thenShowCounterBudgeWith99Plus() = runTest {
        createProductListScreen (cartItemsCount = 123)
        composeRule.onNodeWithTag(UiTestTag.TOP_APP_BAR_COUNTER_BADGE).assertIsDisplayed()
        composeRule.onNodeWithText("99+").assertIsDisplayed()
    }

    @Test
    fun givenFilterVisible_whenToggleClicked_thenEmitFalse()= runTest {
        var emitted: Boolean = true
        createProductListScreen(isFilterVisible = true, onFilterSelected = {emitted = it})
        composeRule.onNodeWithTag(TOP_APP_BAR_FILTERS_ICON).performClick()
        assertEquals(emitted, false)
    }

    @Test
    fun givenFilterHidden_whenToggleClicked_thenEmitTrue()= runTest {
        var emitted: Boolean? = null
        createProductListScreen(isFilterVisible = false, onFilterSelected = {emitted = it})
        composeRule.onNodeWithTag(TOP_APP_BAR_FILTERS_ICON).performClick()
        assertEquals(emitted, true)
    }

    @Test
    fun givenFilterHidden_whenToggleClicked_thenEmitTrue2()= runTest {
        var emitted: Boolean? = null
        createProductListScreen(isFilterVisible = false, onFilterSelected = {emitted = it})
        composeRule.onNodeWithTag(TOP_APP_BAR_FILTERS_ICON).performClick()
        assertEquals(emitted, true)
    }

    @Test
    fun givenProductListRendered_whenSettingsIconClicked_thenEmitCallback()= runTest {
        var settingsClicked = false
        createProductListScreen(onSettingsSelected = {settingsClicked = true})
        composeRule.onNodeWithTag(TOP_APP_BAR_SETTING_ICON).performClick()
        assertEquals(true, settingsClicked)
    }

    @Test
    fun givenProductListRendered_whenCartIconClicked_thenEmitCallback()= runTest {
        var cartClicked = false
        createProductListScreen(onShoppingCartSelected = {cartClicked = true})
        composeRule.onNodeWithTag(TOP_APP_BAR_CART_ICON).performClick()
        assertEquals(true, cartClicked)
    }

    @Test
    fun givenErrorState_whenRendered_thenFilterIsNotVisible()= runTest {
        createProductListScreen( uiState = ProductListUiStateMother.error("cascotazo"))
        composeRule.onNodeWithTag(FILTERS_MENU).assertIsNotDisplayed()
    }
}