package com.jorge.testingandroid.settings.presentation

import app.cash.turbine.test
import com.jorge.testingandroid.core.domain.model.ThemeMode
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSettingsRepository
import com.jorge.testingandroid.productList.presentation.core.rules.MainDispatcherRule
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()


    /*@Test
    fun exampleTestCrash() = runTest {
        val viewModel = SettingsViewModel(FakeSettingsRepository())

        viewModel.setInStockOnly(true)

        assertTrue(viewModel.uiState.value.inStockOnly)
    }*/

    /*@Test
    fun exampleTest2() = runTest(mainDispatcherRule.scheduler) {
        val settingsRepository = FakeSettingsRepository().apply {
            setInStockOnly(true)
        }

        val viewModel = SettingsViewModel(settingsRepository)
        val job = launch { viewModel.uiState.collect() }

        viewModel.setInStockOnly(true)

        assertTrue(viewModel.uiState.value.inStockOnly)
    }*/

    @Test
    fun `Given repository with values when viewModel is initialized then uiState is updated`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val settingsRepository = FakeSettingsRepository().apply {
                setInStockOnly(true)
            }
            //When
            val viewModel  = SettingsViewModel(settingsRepository)

            //Then
            viewModel.uiState.test {
                val state = awaitItem()
                assertTrue(state.inStockOnly)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `Given viewModel when theme mode is changed then uiState and repository are updated `() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val settingsRepository = FakeSettingsRepository().apply {
                setThemeMode(ThemeMode.SYSTEM)
            }

            val viewModel  = SettingsViewModel(settingsRepository)

            viewModel.uiState.test {
                awaitItem()
                //When
                viewModel.setThemeMode(ThemeMode.DARK)
                //Then
                val updatedState = awaitItem()
                assertEquals(ThemeMode.DARK, updatedState.themeMode)

                assertEquals(ThemeMode.DARK,settingsRepository.themeMode.first())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `Given viewModel when inStockOnly is changed then uiState and repository are updated `() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val settingsRepository = FakeSettingsRepository().apply {
                setInStockOnly(false)
            }

            val viewModel  = SettingsViewModel(settingsRepository)

            viewModel.uiState.test {
                awaitItem()
                //When
                viewModel.setInStockOnly(true)
                //Then
                val updatedState = awaitItem()
                assertEquals(true, updatedState.inStockOnly)
                assertEquals(true,settingsRepository.inStock.first())
                cancelAndIgnoreRemainingEvents()
            }
        }
    @Test
    fun `Given viewModel when repository change externally when ui state update automatically`()=
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val settingsRepository = FakeSettingsRepository()
            val viewModel = SettingsViewModel(settingsRepository)

            viewModel.uiState.test {
                awaitItem()
                //When
                settingsRepository.setInStockOnly(true)
                //Then
                assertTrue(awaitItem().inStockOnly)
                cancelAndIgnoreRemainingEvents()
            }
        }

}