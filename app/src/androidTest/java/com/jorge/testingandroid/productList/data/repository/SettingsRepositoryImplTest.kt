package com.jorge.testingandroid.productList.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jorge.testingandroid.core.domain.model.ThemeMode
import com.jorge.testingandroid.core.mockwebserver.MockWebServerURLHolder
import com.jorge.testingandroid.core.mockwebserver.rules.MockWebServerRule
import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.domain.repository.SettingsRepository
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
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
class SettingsRepositoryImplTest {

    @get:Rule(0)
    val mockWebServerRule = MockWebServerRule()

    @get:Rule(1)
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @After
    fun tearDown() {
        MockWebServerURLHolder.baseUrl = "http://localhost:8080"
    }

    @Test
    fun givenNoDataSaved_whenInStockOnlyIsRead_thenReturnsDefaultFalse() = runTest {
        //Given no data saved
        //When
        val result = settingsRepository.inStock.first()
        //Then
        assertTrue(!result)
    }

    @Test
    fun givenNoDataSaved_whenFilterVisibleIsRead_thenReturnsDefaultTrue() = runTest {
        //Given no data saved
        //When
        val result = settingsRepository.isFilterVisible.first()
        //Then
        assertTrue(result)
    }

    @Test
    fun givenNoDataSaved_whenSelectCategoryIsRead_thenReturnsDefaultNull() = runTest {
        //Given no data saved
        //When
        val result = settingsRepository.selectedCategory.first()
        //Then
        assertNull(result)
    }

    @Test
    fun givenNoDataSaved_whenThemeModeIsRead_thenReturnsDefaultSystem() = runTest {
        //Given no data saved
        //When
        val result = settingsRepository.themeMode.first()
        //Then
        assertEquals(ThemeMode.SYSTEM, result)
    }

    @Test
    fun givenNoDataSaved_whenSortOptionIsRead_thenReturnsDefaultNone() = runTest {
        //Given no data saved
        //When
        val result = settingsRepository.sortOption.first()
        //Then
        assertEquals(SortOption.NONE,result)
    }

    @Test
    fun givenRepository_whenSetFilterVisibleToFalse_thenPersistValue() = runTest {
        //Given
        settingsRepository.setIsFilterVisible(false)
        //When
        val result = settingsRepository.isFilterVisible.first()
        //Then
        assertFalse(result)
    }

    @Test
    fun givenRepository_whenSetInStockOnlyToTrue_thenPersistValue() = runTest {
        //Given
        settingsRepository.setInStockOnly(true)
        //When
        val result = settingsRepository.isFilterVisible.first()
        //Then
        assertTrue(result)
    }

    @Test
    fun givenRepository_whenSetSortOption_thenPersistValue() = runTest {
        //Given
        settingsRepository.setSortOption(SortOption.DISCOUNT)
        //When
        val result = settingsRepository.sortOption.first()
        //Then
        assertEquals(SortOption.DISCOUNT,result)
    }

    @Test
    fun givenRepository_whenSetThemeModeToLight_thenPersistValue() = runTest {
        //Given
        settingsRepository.setThemeMode(ThemeMode.LIGHT)
        //When
        val result = settingsRepository.themeMode.first()
        //Then
        assertEquals(ThemeMode.LIGHT,result)
    }

    @Test
    fun givenRepository_whenSetSelectedCategory_thenPersistValue() = runTest {
        //Given
        settingsRepository.setSelectedCategory("salchi-papa")
        //When
        val result = settingsRepository.selectedCategory.first()
        //Then
        assertEquals("salchi-papa",result)
    }


    @Test
    fun givenMultipleSettingsChanges_whenReadAll_thenStateIsConsistent() = runTest {
        //Given
        settingsRepository.setIsFilterVisible(false)
        settingsRepository.setInStockOnly(true)
        settingsRepository.setSortOption(SortOption.PRICE_ASC)
        settingsRepository.setThemeMode(ThemeMode.DARK)
        settingsRepository.setSelectedCategory("papas")
        //When && Then
        assertFalse(settingsRepository.isFilterVisible.first())
        assertTrue(settingsRepository.inStock.first())
        assertEquals(SortOption.PRICE_ASC, settingsRepository.sortOption.first())
        assertEquals(ThemeMode.DARK, settingsRepository.themeMode.first())
        assertEquals("papas", settingsRepository.selectedCategory.first())
    }

}