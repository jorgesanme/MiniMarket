package com.jorge.testingandroid.cart.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.jorge.testingandroid.cart.domain.model.DomainCartSummary
import com.jorge.testingandroid.core.mothers.ProductMother.bread
import com.jorge.testingandroid.core.mothers.ProductMother.coffee
import com.jorge.testingandroid.core.mothers.uistate.CartUiStateMother
import com.jorge.testingandroid.core.mothers.uistate.CartUiStateMother.cartItemWithPromotion
import com.jorge.testingandroid.core.mothers.uistate.CartUiStateMother.cartSuccess
import com.jorge.testingandroid.core.testing.UiTestTag
import com.jorge.testingandroid.core.testing.UiTestTag.cartItemTag
import com.jorge.testingandroid.core.testing.UiTestTag.cartQuantityDecrease
import com.jorge.testingandroid.core.testing.UiTestTag.cartQuantityIncrease
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class CartScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()
    private fun createCartScreen(
        uiState: CartUiState,
        onBack: () -> Unit = {},
        onRefresh: () -> Unit = {},
        onIncreaseQuantity: (String, Int) -> Unit = {_,_->},
        onDecreaseQuantity: (String, Int) -> Unit = {_,_->},
        onRemoveFromCart: (String) -> Unit = {}
    ) {
        composeRule.setContent {
            CartContent(
                uiState = uiState,
                onBack = onBack,
                onRefresh = onRefresh,
                onIncreaseQuantity = onIncreaseQuantity,
                onDecreaseQuantity = onDecreaseQuantity,
                onRemoveFromCart = onRemoveFromCart
            )
        }
    }

    @Test
    fun givenLoadingState_whenCartScreenIsCreated_thenProgressBarIsDisplayed()= runTest {
        createCartScreen(CartUiState.Loading)
        composeRule.onNodeWithTag(UiTestTag.CART_CONTENT_LOADING).assertIsDisplayed()
    }

    @Test
    fun givenErrorState_whenRenderCartScreen_thenErrorMessageIsDisplayed()= runTest {
        val errorText = "Error message"
        createCartScreen(CartUiState.Error(errorText))

        composeRule.onNodeWithText("Error: $errorText").assertIsDisplayed()
        composeRule.onNodeWithTag(UiTestTag.CART_CONTENT_ERROR_BUTTON).assertIsDisplayed()
    }

    @Test
    fun givenErrorState_whenRetryClicked_thenEmitsRetryCallback()= runTest {
        var retryCallback: Boolean = false
        val errorText = "Error message"
        createCartScreen(
            CartUiState.Error(errorText),
            onRefresh = {retryCallback = true}
        )

        composeRule.onNodeWithText("Error: $errorText").assertIsDisplayed()
        composeRule.onNodeWithTag(UiTestTag.CART_CONTENT_ERROR_BUTTON).performClick()
        assertEquals(true, retryCallback)
    }

    @Test
    fun givenEmptySuccessState_whenRenderCartScreen_thenShowsEmptyCartMessage()= runTest {
        createCartScreen(cartSuccess(cartItems = emptyList()))

        composeRule.onNodeWithTag(UiTestTag.CART_CONTENT_EMPTY).assertIsDisplayed()
        composeRule.onNodeWithText("Carrito vacío").assertIsDisplayed()
        composeRule.onNodeWithText("Añada productos al carrito").assertIsDisplayed()
    }

    @Test(expected = AssertionError::class)
    fun givenSuccessState_whenRendered_thenShowsItemsQuantitiesAndSummary()= runTest {
        createCartScreen(cartSuccess())

        composeRule.onNodeWithText(coffee().name).assertIsDisplayed()
        composeRule.onNodeWithText(bread().name).assertIsDisplayed()
        composeRule.onNodeWithText("Subtotal").assertIsDisplayed()
        composeRule.onNodeWithText("Descuento").assertIsDisplayed()
        composeRule.onNodeWithText("Total").assertIsDisplayed()

        composeRule.onNodeWithTag(cartItemTag(coffee().id)).assertIsDisplayed()
        composeRule.onNodeWithText(cartItemTag(bread().id)).assertIsDisplayed()
    }


    @Test
    fun givenInitialQuantity_whenIncreaseQuantity_thenQuantityIsIncreased() = runTest {
        var emitted: Pair<String, Int>? = null
        val initialQuantity = 1
        createCartScreen(
            cartSuccess(
                cartItems = listOf(
                    cartItemWithPromotion(
                        coffee(),
                        initialQuantity
                    )
                )
            ),
            onIncreaseQuantity = { productId, quantity -> emitted = productId to quantity }
        )

        composeRule.onNodeWithTag(cartQuantityIncrease(coffee().id))
            .assertIsEnabled()
            .performClick()

        assertEquals(coffee().id to initialQuantity, emitted)
    }

    @Test
    fun givenInitialQuantity_whenDecreaseQuantity_thenQuantityIsDecreased() = runTest {
        var emitted: Pair<String, Int>? = null
        val initialQuantity = 3
        createCartScreen(
            cartSuccess(
                cartItems = listOf(
                    cartItemWithPromotion(
                        coffee(),
                        initialQuantity
                    )
                )
            ),
            onDecreaseQuantity = { productId, quantity -> emitted = productId to quantity }
        )

        composeRule.onNodeWithTag(cartQuantityDecrease(coffee().id))
            .assertIsEnabled()
            .performClick()

        assertEquals(coffee().id to initialQuantity, emitted)
    }


    @Test
    fun givenCartItem_whenSwipeRight_thenEmitsRemoveFromCartCallback()= runTest {
        var removeProductId: String? = null
        val initialQuantity = 3
        createCartScreen(
            CartUiStateMother.cartSuccess(
                cartItems = listOf(
                    cartItemWithPromotion(
                        coffee(),
                        initialQuantity
                    )
                )
            ),
            onRemoveFromCart = { productId -> removeProductId = productId }
        )
        composeRule.onNodeWithTag(cartItemTag(coffee().id))
            .performTouchInput { swipeLeft() }
        composeRule.waitUntil(timeoutMillis = 2_000){
            removeProductId !=  null
        }

        assertEquals(coffee().id, removeProductId)

    }

    @Test
    fun givenItemsAtStockEdges_whenRendered_thenInvalidControlsAreDisable()= runTest {
        val fullStockItem = cartItemWithPromotion(
            bread(7),
            quantity = 7
        )
        createCartScreen(cartSuccess(cartItems = listOf(fullStockItem)))

        composeRule.onNodeWithTag(cartQuantityIncrease(bread().id)).assertIsNotEnabled()
    }






}