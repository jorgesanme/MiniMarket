package com.jorge.testingandroid.productList.domain.repository

import com.jorge.testingandroid.core.domain.model.ThemeMode
import com.jorge.testingandroid.productList.domain.model.SortOption
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val inStock: Flow<Boolean>
    suspend fun setInStockOnly(value: Boolean)

    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(value: ThemeMode)

    val selectedCategory: Flow<String?>
    suspend fun setSelectedCategory(value: String?)

    val isFilterVisible: Flow<Boolean>
    suspend fun setIsFilterVisible(value: Boolean)

    val sortOption: Flow<SortOption>
    suspend fun setSortOption(value: SortOption)
}