package com.jorge.testingandroid.cart.presentation

import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.cart.domain.usecase.GetCartItemWithPromotionsUseCase
import com.jorge.testingandroid.cart.domain.usecase.GetCartSummaryUseCase
import com.jorge.testingandroid.cart.domain.usecase.UpdateCartItemUseCase
import com.jorge.testingandroid.core.mockwebserver.MarketApiDispatcher
import com.jorge.testingandroid.core.mockwebserver.MockWebServerURLHolder
import com.jorge.testingandroid.core.mockwebserver.rules.MockWebServerRule
import com.jorge.testingandroid.core.rule.MainDispatcherRule
import com.jorge.testingandroid.core.utils.asAsset
import com.jorge.testingandroid.core.utils.awaitStateMatching
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class CartViewModelIntegrationTest {
    private companion object {
        const val PRODUCT_ID = "p1"
        const val UPDATED_QUANTITY = 2
        const val INITIAL_QUANTITY = 1
    }

    @get:Rule(0)
    val mockWebServerRule = MockWebServerRule()

    @get:Rule(1)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(2)
    val mainDispatcherRule = MainDispatcherRule()

    @Inject
    lateinit var cartRepository: CartRepository

    @Inject
    lateinit var productRepository: ProductRepository

    @Inject
    lateinit var promotionRepository: PromotionRepository

    @Inject
    lateinit var getCartSummaryUseCase: GetCartSummaryUseCase

    @Inject
    lateinit var updateCartItemUseCase: UpdateCartItemUseCase

    @Inject
    lateinit var getCartItemWithPromotionsUseCase: GetCartItemWithPromotionsUseCase


    @Before
    fun setUp() = runTest {
        mockWebServerRule.server.dispatcher = MarketApiDispatcher(
            productJson = "product_default_list.json".asAsset()
        )
        hiltRule.inject()
        cartRepository.clearCart()
        productRepository.refreshProducts()
        promotionRepository.refreshPromotions()
    }

    @After
    fun tearDown() {
        MockWebServerURLHolder.baseUrl = "http://localhost:8080"
    }

    @Test
    fun givenCartWithItems_whenViewModelCollectsUiState_thenShowCartSummary() = runTest {
        //Given
        cartRepository.addToCart(PRODUCT_ID, UPDATED_QUANTITY)
        val viewModel = createViewModel()
        //When
        viewModel.uiState.test {
            //Using awaitStateMatching generic
            val success = awaitStateMatching { state->
                state is CartUiState.Success && state.cartItems.isNotEmpty()
            } as CartUiState.Success
        //Then
            assertTrue(success.cartItems.isNotEmpty())
            assertEquals(1, success.cartItems.size)
            assertEquals(2.4, success.summary.subTotal, 0.01)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun givenSingleProduct_whenIncreaseQuantity_thenUpdateCartItem() = runTest {
        //Given
        cartRepository.addToCart(PRODUCT_ID, INITIAL_QUANTITY)
        val viewModel = createViewModel()
        viewModel.uiState.test {
            val success = awaitSuccessMatching { state->
                 state.cartItems.any {
                     it.cartItem.productId == PRODUCT_ID && it.cartItem.quantity == INITIAL_QUANTITY
                }
            }
            assertEquals( INITIAL_QUANTITY,success.cartItems.first().cartItem.quantity)
            assertEquals(1.2, success.summary.subTotal, 0.01)

            //When
            viewModel.increaseQuantity(PRODUCT_ID, INITIAL_QUANTITY)

            //Then
            val updatedState = awaitSuccessMatching { state->
                state.cartItems.any {
                    it.cartItem.productId == PRODUCT_ID &&
                            it.cartItem.quantity == UPDATED_QUANTITY &&
                            state.summary.subTotal == 2.4
                }
            }
            assertEquals(UPDATED_QUANTITY,updatedState.cartItems.first().cartItem.quantity )
            assertEquals(2.4, updatedState.summary.subTotal, 0.01)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun givenSingleProduct_whenDecreaseQuantityToZero_thenCartItemBecomeEmpty() = runTest {
        //Given
        cartRepository.addToCart(PRODUCT_ID, INITIAL_QUANTITY)
        val viewModel = createViewModel()
        viewModel.uiState.test {
            val success = awaitSuccessMatching { state->
                state.cartItems.any {
                    it.cartItem.productId == PRODUCT_ID && it.cartItem.quantity == INITIAL_QUANTITY
                }
            }
            assertEquals(INITIAL_QUANTITY, success.cartItems.first().cartItem.quantity)
            //When
            viewModel.decreaseQuantity(PRODUCT_ID, INITIAL_QUANTITY)
            //Then
            val emptyState = awaitSuccessMatching { state->
                state.cartItems.isEmpty()
                }
            assertTrue(emptyState.cartItems.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun createViewModel(): CartViewModel {
        return CartViewModel(
            cartRepository = cartRepository,
            getCartSummaryUseCase = getCartSummaryUseCase,
            updateCartItemUseCase = updateCartItemUseCase,
            getCartItemWithPromotionsUseCase = getCartItemWithPromotionsUseCase
        )
    }

    private suspend fun ReceiveTurbine<CartUiState>.awaitSuccessMatching(
        predicate: (CartUiState.Success)-> Boolean
    ): CartUiState.Success{
        while (true){
            val item = awaitItem()
            println("Log_Turbine: $item")
            when(item ){
                is CartUiState.Success -> if (predicate(item)) return item
                is CartUiState.Error -> error("Unexpected error state: ${item.message}")
                is CartUiState.Loading -> Unit
            }
        }
    }
}