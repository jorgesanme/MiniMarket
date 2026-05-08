package com.jorge.testingandroid

import app.cash.turbine.test
import com.jorge.testingandroid.core.domain.model.ThemeMode
import com.jorge.testingandroid.productList.domain.repository.SettingsRepository
import com.jorge.testingandroid.productList.presentation.core.fake.FakeSettingsRepository
import com.jorge.testingandroid.productList.presentation.core.rules.MainDispatcherRule
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class MainViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        fakeSettingsRepository: SettingsRepository = FakeSettingsRepository()
    ): MainViewModel {
        val mainViewModel = MainViewModel(fakeSettingsRepository)
        return mainViewModel
    }

    @Test
    fun `given repository with dark mode when initialised then emits dark theme mode`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val fakeSettingsRepository = FakeSettingsRepository().apply {
                setThemeMode(ThemeMode.DARK)
            }
            //When
            val viewModel = createViewModel(fakeSettingsRepository)
            viewModel.themeMode.test {
                val themeMode = awaitItem()
                //Then
                assertEquals(ThemeMode.DARK, themeMode)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `given default repository when select mode then emits new theme mode`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val fakeSettingsRepository = FakeSettingsRepository()
            //When
            val viewModel = createViewModel(fakeSettingsRepository)
            viewModel.themeMode.test {
                val themeMode = awaitItem()
                //Then
                assertEquals(ThemeMode.SYSTEM, themeMode)
                fakeSettingsRepository.setThemeMode(ThemeMode.LIGHT)
                val newThemeMode = awaitItem()
                assertEquals(ThemeMode.LIGHT, newThemeMode)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `Given default repository when initialised then emits system theme mode`() =
        runTest(mainDispatcherRule.scheduler) {
            //Given
            val fakeSettingsRepository = FakeSettingsRepository()

            //When
            val viewModel = createViewModel(fakeSettingsRepository)
            viewModel.themeMode.test {
                val themeMode = awaitItem()
                //Then
                assertEquals(ThemeMode.SYSTEM, themeMode)
                cancelAndIgnoreRemainingEvents()
            }
        }
}