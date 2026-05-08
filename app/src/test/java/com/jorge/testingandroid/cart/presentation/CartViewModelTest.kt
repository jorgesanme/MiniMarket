package com.jorge.testingandroid.cart.presentation

import app.cash.turbine.test
import com.jorge.testingandroid.cart.domain.repository.CartRepository
import com.jorge.testingandroid.cart.domain.usecase.GetCartItemWithPromotionsUseCase
import com.jorge.testingandroid.cart.domain.usecase.GetCartSummaryUseCase
import com.jorge.testingandroid.cart.domain.usecase.UpdateCartItemUseCase
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.usecase.GetPromotionForProductUseCase
import com.jorge.testingandroid.productList.presentation.core.builders.cartItem
import com.jorge.testingandroid.productList.presentation.core.builders.product
import com.jorge.testingandroid.productList.presentation.core.fake.FakeCartRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakePromotionRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSystemClock
import com.jorge.testingandroid.productList.presentation.core.rules.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CartViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        cartRepository: CartRepository = FakeCartRepository(),
        productRepository: ProductRepository = FakeProductRepository(),
        clock: FakeSystemClock = FakeSystemClock(),
        promotionRepository: FakePromotionRepository = FakePromotionRepository(),
    ): CartViewModel {
        val getCartSummaryUseCase = GetCartSummaryUseCase(
            cartRepository = cartRepository,
            productRepository = productRepository,
            promotionRepository = promotionRepository,
            getPromotionsForProduct = GetPromotionForProductUseCase(),
            clock = clock
        )
        val updateCartItemUseCase = UpdateCartItemUseCase(
            cartRepository = cartRepository,
            productRepository = productRepository
        )
        val getCartItemWithPromotionsUseCase = GetCartItemWithPromotionsUseCase(
            cartRepository = cartRepository,
            productRepository = productRepository,
            promotionRepository = promotionRepository,
            clock = clock,
            getPromotionsForProductUseCase = GetPromotionForProductUseCase()
        )

        return CartViewModel(
            cartRepository = cartRepository,
            getCartSummaryUseCase = getCartSummaryUseCase,
            updateCartItemUseCase = updateCartItemUseCase,
            getCartItemWithPromotionsUseCase = getCartItemWithPromotionsUseCase,
        )
    }

    @Test
    fun `given cart data when initialized then emits success state`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val productId = "p1"
            val product = product { withId(productId); withName("Pan"); withPrice(2.0) }
            val item = cartItem { withProductId(productId); withQuantity(3) }
            val fakeProductRepository = FakeProductRepository().apply {
                setProduct(listOf(product))
            }
            val fakeCartRepository = FakeCartRepository().apply {
                setCartItems(listOf(item))
            }
            //When
            val viewModel = createViewModel(
                cartRepository = fakeCartRepository,
                productRepository = fakeProductRepository
            )

            //Then
            viewModel.uiState.test {
                val state = awaitItem() as CartUiState.Success

                assertEquals(1, state.cartItems.size)
                assertEquals(6.0, state.summary.subTotal, 0.0)
            }
        }

    @Test
    fun `given quantity one when decrease quantity then removes item from cart`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val productId = "p1"
            val product = product { withId(productId); withStock(5); withPrice(2.0) }
            val item = cartItem { withProductId(productId); withQuantity(1) }
            val fakeProductRepository = FakeProductRepository().apply {
                setProduct(listOf(product))
            }
            val fakeCartRepository = FakeCartRepository().apply {
                setCartItems(listOf(item))
            }
            val viewModel = createViewModel(
                cartRepository = fakeCartRepository,
                productRepository = fakeProductRepository
            )

            viewModel.uiState.test {
                //When
                awaitItem()
                viewModel.decreaseQuantity(productId, 1)
                //Then
                val state = awaitItem() as CartUiState.Success
                assertTrue(state.cartItems.isEmpty())
                assertEquals(0.0, state.summary.finalTotal, 0.0)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `given insufficient stock when update quantity then emits error event`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val productId = "p1"
            val product = product { withId(productId); withStock(2) }
            val item = cartItem { withProductId(productId); withQuantity(1) }
            val fakeProductRepository = FakeProductRepository().apply {
                setProduct(listOf(product))
            }
            val fakeCartRepository = FakeCartRepository().apply {
                setCartItems(listOf(item))
            }
            val viewModel = createViewModel(
                cartRepository = fakeCartRepository,
                productRepository = fakeProductRepository
            )

            viewModel.event.test {
                //When
                viewModel.increaseQuantity(productId, 3)
                //Then
                val event = awaitItem()
                assertTrue(event is CartEvent.ShowMessage)
                cancelAndIgnoreRemainingEvents()
            }
        }

}