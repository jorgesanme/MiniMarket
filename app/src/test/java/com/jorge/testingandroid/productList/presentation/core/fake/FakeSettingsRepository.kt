package com.jorge.testingandroid.productList.presentation.core.fake

import com.jorge.testingandroid.core.domain.model.ThemeMode
import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSettingsRepository: SettingsRepository {

    private val _inStock = MutableStateFlow( false)
    private val _themeMode = MutableStateFlow<ThemeMode>(ThemeMode.SYSTEM)
    private val _selectedCategory = MutableStateFlow<String?>(null)
    private val _isFilterVisible = MutableStateFlow(true)
    private val _sortOption = MutableStateFlow(SortOption.NONE)

    override val inStock: Flow<Boolean> = _inStock.asStateFlow()
    override suspend fun setInStockOnly(value: Boolean) {
       _inStock.value = value
    }

    override val themeMode: Flow<ThemeMode> = _themeMode.asStateFlow()
    override suspend fun setThemeMode(value: ThemeMode) {
        _themeMode.value = value
    }

    override val selectedCategory: Flow<String?> =_selectedCategory.asStateFlow()
    override suspend fun setSelectedCategory(value: String?) {
        _selectedCategory.value = value
    }

    override val isFilterVisible: Flow<Boolean> = _isFilterVisible.asStateFlow()
    override suspend fun setIsFilterVisible(value: Boolean) {
        _isFilterVisible.value = value
    }

    override val sortOption: Flow<SortOption> = _sortOption.asStateFlow()
    override suspend fun setSortOption(value: SortOption) {
        _sortOption.value = value
    }
}