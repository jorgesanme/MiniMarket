package com.jorge.testingandroid.productList.presentation

import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.domain.repository.ProductRepository
import com.jorge.testingandroid.productList.domain.repository.PromotionRepository
import com.jorge.testingandroid.productList.domain.repository.SettingsRepository
import com.jorge.testingandroid.productList.domain.usecase.GetProductsUseCase
import com.jorge.testingandroid.productList.domain.usecase.GetPromotionForProductUseCase
import com.jorge.testingandroid.productList.presentation.core.fake.FakeProductRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakePromotionRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSettingsRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSystemClock
import com.jorge.testingandroid.productList.presentation.core.rules.MainDispatcherRule
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class ProductListViewModelMockTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settingsRepository: SettingsRepository = mockk(relaxed = true){
        every { selectedCategory } returns flowOf(null)
        every { sortOption } returns flowOf(SortOption.NONE)
        every { inStock } returns flowOf(false)
        every { isFilterVisible } returns flowOf(false)
    }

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
            settingsRepository = settingsRepository
        )
    }

    @Test
    fun `given category when set category then delegate to setting repository`()= runTest(mainDispatcherRule.scheduler) {
        //Given
        val viewModel = createViewModel()
        val category = "pasta"
        //When
        viewModel.setCategorySelected(category)
        //Then
        coVerify(exactly = 1) {settingsRepository.setSelectedCategory(category)  }

    }

    @Test
    fun `given sort option when set category then delegate to setting repository`()= runTest(mainDispatcherRule.scheduler) {
        //Given
        val viewModel = createViewModel()
        val sortOption = SortOption.PRICE_ASC
        //When
        viewModel.setOrdesSelected(sortOption)
        //Then
        coVerify(exactly = 1) {settingsRepository.setSortOption(sortOption)  }
    }

    @Test
    fun `given filter visibility when set category then delegate to setting repository`()= runTest(mainDispatcherRule.scheduler) {
        //Given
        val viewModel = createViewModel()
        val isVisible = true
        //When
        viewModel.setFilterVisible(isVisible)
        //Then
        coVerify(exactly = 1) {settingsRepository.setIsFilterVisible(isVisible)  }
    }
}