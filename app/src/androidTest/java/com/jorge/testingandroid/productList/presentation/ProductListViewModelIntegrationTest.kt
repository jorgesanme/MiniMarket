package com.jorge.testingandroid.productList.presentation

import androidx.core.util.Predicate
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.jorge.testingandroid.core.mockwebserver.MarketApiDispatcher
import com.jorge.testingandroid.core.mockwebserver.MockWebServerURLHolder
import com.jorge.testingandroid.core.mockwebserver.rules.MockWebServerRule
import com.jorge.testingandroid.core.rule.MainDispatcherRule
import com.jorge.testingandroid.core.utils.asAsset
import com.jorge.testingandroid.productList.data.repository.SettingsRepositoryImpl
import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import com.jorge.testingandroid.productList.domain.repository.SettingsRepository
import com.jorge.testingandroid.productList.domain.usecase.GetProductsUseCase
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ProductListViewModelIntegrationTest {
    private companion object{
        const val EXPECTED_PRODUCTS_SIZE = 3
        const val DAIRY_CATEGORY = "Dairy"
    }

    @get:Rule(0)
    val mockWebServerRule = MockWebServerRule()
    @get:Rule(1)
    val hiltRule = HiltAndroidRule(this)
    @get:Rule(2)
    val mainDispatcherRule = MainDispatcherRule()

    @Inject
    lateinit var getProductsUseCase: GetProductsUseCase
    @Inject
    lateinit var productRepository: ProductRepository
    @Inject
    lateinit var settingsRepository: SettingsRepository
    @Inject
    lateinit var promotionRepository: PromotionRepository


    @Before
    fun setUp() = runTest {
        mockWebServerRule.server.dispatcher = MarketApiDispatcher(
            productJson = "product_default_list.json".asAsset()
        )
        hiltRule.inject()

       ( settingsRepository as? SettingsRepositoryImpl)?.clear()
        productRepository.refreshProducts()
        promotionRepository.refreshPromotions()
    }

    @After
    fun tearDown() {
        MockWebServerURLHolder.baseUrl = "http://localhost:8080"
    }

    @Test
    fun givenSuccessfulApi_whenViewModelLoads_thenShowsProducts() =runTest {
        //Given
        val viewModel = ProductListViewModel(getProductsUseCase, settingsRepository)
        //When
        viewModel.uiState.test {
            val result = awaitSuccessMatching{
                it.products.size == EXPECTED_PRODUCTS_SIZE
            }
            //Then
            assertTrue(result.products.isNotEmpty())
            assertEquals(EXPECTED_PRODUCTS_SIZE, result.products.size)
            assertEquals("p1", result.products.first().product.id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun givenDairyCategorySelected_whenFiltering_thenOnlyDairyProductAreShow() = runTest {
        //Given
        val viewModel = ProductListViewModel(getProductsUseCase, settingsRepository)
        //When
        viewModel.uiState.test {
            awaitSuccessMatching { it.products.size == EXPECTED_PRODUCTS_SIZE }
            viewModel.setCategorySelected(DAIRY_CATEGORY)
            val result = awaitSuccessMatching { state ->
                state.selectedCategory == DAIRY_CATEGORY &&
                        state.products.isNotEmpty() &&
                        state.products.all { it.product.category == DAIRY_CATEGORY }
            }
            //Then
            assertTrue(result.products.size == 2)
            assertTrue(result.products.all { it.product.category == DAIRY_CATEGORY })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun givenProductLoaded_whenSortingByPriceAsc_thenProductsAreSortedByPrice() =runTest {
        //Given
        val viewModel = ProductListViewModel(getProductsUseCase, settingsRepository)
        //When
        viewModel.uiState.test {
            awaitSuccessMatching { it.products.size == EXPECTED_PRODUCTS_SIZE }
            viewModel.setOrdesSelected(SortOption.PRICE_ASC)

            val result = awaitSuccessMatching { state ->
                state.sortOption == SortOption.PRICE_ASC &&
                        state.products.map { it.product.price } == state.products.map { it.product.price }.sorted()
            }
            //Then
            assertEquals(1.20,result.products.first().product.price, 0.0)
            assertEquals(listOf(1.2, 1.8, 3.1), result.products.map { it.product.price })
            cancelAndIgnoreRemainingEvents()
        }
    }

    private suspend fun ReceiveTurbine<ProductListUiState>.awaitSuccessMatching(
        predicate: (ProductListUiState.Success)-> Boolean
    ): ProductListUiState.Success{
        while (true){
            when(val item =awaitItem()){
                is ProductListUiState.Success -> if (predicate(item)) return item
                is ProductListUiState.Error -> error("Unexpected error state: ${item.message}")
                is ProductListUiState.Loading -> Unit
            }
        }
    }
}