package com.jorge.testingandroid.productList.presentation

import androidx.lifecycle.viewmodel.compose.viewModel
import app.cash.turbine.test
import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import com.jorge.testingandroid.productList.domain.repository.SettingsRepository
import com.jorge.testingandroid.productList.domain.usecase.GetProductsUseCase
import com.jorge.testingandroid.productList.domain.usecase.GetPromotionForProductUseCase
import com.jorge.testingandroid.productList.presentation.ProductListUiState.Success
import com.jorge.testingandroid.productList.presentation.core.builders.product
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakePromotionRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSettingsRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSystemClock
import com.jorge.testingandroid.productList.presentation.core.rules.MainDispatcherRule
import com.jorge.testingandroid.productList.presentation.core.stubs.FailingProductRepositoryStub
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProductListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    //Helper
    private fun createViewModel(
        fakeProductRepository: ProductRepository = FakeProductRepository(),
        fakeSettingsRepository: SettingsRepository = FakeSettingsRepository(),
        fakePromotionRepository: PromotionRepository = FakePromotionRepository(),
        fakeClock: FakeSystemClock = FakeSystemClock()
    ): ProductListViewModel {
        val getProductsUseCase = GetProductsUseCase(
            productRepository = fakeProductRepository,
            promotionRepository = fakePromotionRepository,
            getPromotionForProductUseCase = GetPromotionForProductUseCase(),
            settingsRepository = fakeSettingsRepository,
            clock = fakeClock
        )
        return ProductListViewModel(
            getProductsUseCase = getProductsUseCase,
            settingsRepository = fakeSettingsRepository
        )
    }


    @Test
    fun `given products when initialized then emits success state`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val productId = "id1"
            val p1 = product { withId(productId) }
            val fakeProductRepository = FakeProductRepository().apply {
                setProduct(listOf(p1))
            }

            //When
            val viewModel = createViewModel(fakeProductRepository = fakeProductRepository)

            //Then
            viewModel.uiState.test {
                val state = awaitItem()
                assertTrue(state is Success)
                assertEquals(1, (state as Success).products.size)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `given selected category when set category then filters products`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val productId1 = "id1"
            val productId2 = "id2"
            val p1 = product { withId(productId1); withCategory("carne") }
            val p2 = product { withId(productId2); withCategory("pasta") }
            val fakeProductRepository = FakeProductRepository().apply {
                setProduct(listOf(p1, p2))
            }
            //When
            val viewModel = createViewModel(fakeProductRepository = fakeProductRepository)

            //Then
            viewModel.uiState.test {
                awaitItem()
                viewModel.setCategorySelected("pasta")
                val state = awaitItem()
                assertTrue(state is Success)
                assertEquals(1, (state as Success).products.size)
                assertEquals("pasta", (state).selectedCategory)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `given price asc sort option when set sort option then sorts products by price`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val productId1 = "id1"
            val productId2 = "id2"
            val p1 = product { withId(productId1); withPrice(10.0) }
            val p2 = product { withId(productId2); withPrice(9.0) }
            val fakeProductRepository = FakeProductRepository().apply {
                setProduct(listOf(p1, p2))
            }
            //When
            val viewModel = createViewModel(fakeProductRepository = fakeProductRepository)

            //When

            //Then
            viewModel.uiState.test {
                awaitItem()
                viewModel.setOrdesSelected(SortOption.PRICE_ASC)
                val state = awaitItem()
                assertTrue(state is Success)
                assertEquals(2, (state as Success).products.size)
                assertEquals(productId2, (state).products[0].product.id)
                assertEquals(productId1, (state).products[1].product.id)
                assertEquals(SortOption.PRICE_ASC, (state).sortOption)
                cancelAndIgnoreRemainingEvents()
            }

        }

    @Test
    fun `given repository error when loading products then emits error state`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val errorString = "Prueba de test con error"
            val failingProductRepository = FailingProductRepositoryStub(Exception(errorString))
            //When
            val viewModel = createViewModel(fakeProductRepository = failingProductRepository)

            //Then
            viewModel.uiState.test {
                val state = awaitItem()
                assertTrue(state is ProductListUiState.Error)
                assertTrue((state as ProductListUiState.Error).message == (errorString))
                cancelAndIgnoreRemainingEvents()
            }
        }
}