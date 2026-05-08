package com.jorge.testingandroid.detail.presentation

import app.cash.turbine.test
import com.jorge.testingandroid.cart.domain.usecase.AddToCartUseCase
import com.jorge.testingandroid.detail.domain.usecase.GetProductDetailWithPromotionUseCase
import com.jorge.testingandroid.productList.domain.usecase.GetPromotionForProductUseCase
import com.jorge.testingandroid.productList.presentation.core.builders.product
import com.jorge.testingandroid.productList.presentation.core.fake.FakeCartRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakePromotionRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSystemClock
import com.jorge.testingandroid.productList.presentation.core.rules.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProductDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()
    private val productRepository = FakeProductRepository()
    private val promotionRepository = FakePromotionRepository()
    private val cartRepository = FakeCartRepository()
    private val clock = FakeSystemClock()

    private fun createViewModel(): ProductDetailViewModel {
        val getProductDetailWithPromotionUseCase = GetProductDetailWithPromotionUseCase(
            productRepository = productRepository,
            promotionRepository = promotionRepository,
            getPromotionsForProduct = GetPromotionForProductUseCase(),
            clock = clock
        )
        val addToCartUseCase = AddToCartUseCase(
            cartRepository = cartRepository,
            productRepository = productRepository
        )
        return ProductDetailViewModel(
            getProductById = getProductDetailWithPromotionUseCase,
            addToCartUseCase = addToCartUseCase
        )
    }

    @Test
    fun `given valid product id when load Product then emits item`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val productId = "1"
            val productName = "Pocholate"
            val product = product { withId(productId); withName(productName) }
            productRepository.setProduct(listOf(product))
            val viewModel = createViewModel()

            viewModel.uiState.test {
                awaitItem()
                //When
                viewModel.loadProduct("1")
                //Then
                val state = awaitItem()
                assertEquals(productId, state.item?.product?.id)
                assertEquals(productName, state.item?.product?.name)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `given missing product id when load Product then emits item null`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            productRepository.setProduct(emptyList())
            val viewModel = createViewModel()

            viewModel.uiState.test {
                awaitItem()
                //When
                viewModel.loadProduct("1")
                //Then
                val state = awaitItem()
                assertEquals(null, state.item)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `given valid product id when add to cart then emits success event`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val productId = "1"
            val productName = "Pocholate"
            val product = product { withId(productId); withName(productName); withStock(10) }
            productRepository.setProduct(listOf(product))
            val viewModel = createViewModel()

            viewModel.loadProduct(productId)
            viewModel.event.test {
                //When
                viewModel.addToCard()
                //Then
                val event = awaitItem()
                assertEquals(ProductDetailEvent.SUCCESS, event)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `Given insufficient stock when add to cart then emits error event`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val productId = "1"
            val productName = "Pocholate"
            val product = product { withId(productId); withName(productName); withStock(0) }
            productRepository.setProduct(listOf(product))
            val viewModel = createViewModel()
            viewModel.loadProduct(productId)

            viewModel.event.test {
                //When
                viewModel.addToCard()
                //Then
                val event = awaitItem()
                assertEquals(ProductDetailEvent.INSUFFICIENT_STOCK_ERROR, event)
                cancelAndIgnoreRemainingEvents()
            }
        }
}