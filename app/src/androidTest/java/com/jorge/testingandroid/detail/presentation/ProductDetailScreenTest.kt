package com.jorge.testingandroid.detail.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.jorge.testingandroid.core.mothers.ProductMother.coffee
import com.jorge.testingandroid.core.mothers.ProductMother.milk
import com.jorge.testingandroid.core.mothers.PromotionMother
import com.jorge.testingandroid.core.mothers.PromotionMother.buyXPayY
import com.jorge.testingandroid.core.testing.UiTestTag
import com.jorge.testingandroid.core.testing.UiTestTag.PRODUCT_DETAIL_ADD_TO_CART_BUTTON_NO_STOCK
import com.jorge.testingandroid.core.testing.UiTestTag.PRODUCT_DETAIL_LOADING
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
import com.jorge.testingandroid.productList.presentation.utils.toLocalPriceAndSimbol
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import kotlin.test.Test

class ProductDetailScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()
    private fun createProductDetailScreen(
        uiState: ProductDetailUiState,
        onBack: () -> Unit = {},
        onAddToCard: () -> Unit = {}
    ){
        composeRule.setContent {
            ProductDetailScreenContent(
                context = LocalContext.current.applicationContext,
                uiState = uiState,
                onBack = onBack,
                onAddToCard = onAddToCard
            )
        }
    }

    @Test
    fun givenLoadingState_whenRendered_thenShowLoading() = runTest {
        createProductDetailScreen(uiState = ProductDetailUiState(isLoading = true))
        composeRule.onNodeWithTag(PRODUCT_DETAIL_LOADING).assertIsDisplayed()
    }

    @Test
    fun givenProductWithOutStock_whenRendered_thenShowDisableNoStockAction() = runTest {
        createProductDetailScreen(
            uiState = ProductDetailUiState(
                isLoading = false, item = ProductWithPromotions(coffee(0))
            )
        )
        composeRule.onNodeWithText("Sin Stock").assertIsDisplayed()
        composeRule.onNodeWithTag(PRODUCT_DETAIL_ADD_TO_CART_BUTTON_NO_STOCK).assertIsNotEnabled()
    }

    @Test
    fun givenPromotionsBuyXPay_whenRendered_thenShowPromotionBadgeView() = runTest {
        val promotion = buyXPayY()
        createProductDetailScreen(
            uiState = ProductDetailUiState(
                isLoading = false, item = ProductWithPromotions(milk(),promotion)
            )
        )
        composeRule.onNodeWithText("PROMO: ${promotion.label}").assertIsDisplayed()
    }


    @Test
    fun givenPromotionsPercent_whenRendered_thenShowPriceBadgeView() = runTest {
        val product = coffee()
        val promotion = PromotionMother.percent()
        createProductDetailScreen(
            uiState = ProductDetailUiState(
                isLoading = false, item = ProductWithPromotions(
                    product,
                    promotions = promotion
                )
            )
        )
        composeRule.onNodeWithText(product.price.toLocalPriceAndSimbol()).assertIsDisplayed()
        composeRule.onNodeWithText(promotion.discountedPrice.toLocalPriceAndSimbol()).assertIsDisplayed()
        composeRule.onNodeWithText("${promotion.percent.toInt()}% Dto").assertIsDisplayed()
        composeRule.onNodeWithTag(UiTestTag.AVAILABLE_STOCK).assertIsDisplayed()
        composeRule.onNodeWithTag(UiTestTag.AVAILABLE_STOCK).assertTextEquals(product.stock.toString())
    }
}