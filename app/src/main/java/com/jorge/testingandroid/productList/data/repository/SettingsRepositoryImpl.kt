package com.jorge.testingandroid.productList.data.repository

import androidx.annotation.VisibleForTesting
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jorge.testingandroid.core.domain.model.ThemeMode
import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map


import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    companion object {
        val IN_STOCK_ONLY_KEY = booleanPreferencesKey("IN_STOCK_ONLY_KEY")
        val IS_FILTER_VISIBLE_KEY = booleanPreferencesKey("IS_FILTER_VISIBLE_KEY")
        val SELECTED_CATEGORY_KEY = stringPreferencesKey("SELECTED_CATEGORY_KEY")
        val THEME_MODE_KEY = intPreferencesKey("THEME_MODE_KEY")
        val SORT_OPTION_KEY = stringPreferencesKey("SORT_OPTION_KEY")
    }

    private val dataStoreFlow: Flow<Preferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    override val inStock: Flow<Boolean> = dataStoreFlow.map { pref ->
        pref[IN_STOCK_ONLY_KEY] ?: false
    }

    override suspend fun setInStockOnly(value: Boolean) {
        dataStore.edit { pref ->
            pref[IN_STOCK_ONLY_KEY] = value
        }
    }

    override val themeMode: Flow<ThemeMode> = dataStoreFlow.map { pref ->
        when(pref[THEME_MODE_KEY]){
            ThemeMode.SYSTEM.id -> ThemeMode.SYSTEM
            ThemeMode.LIGHT.id -> ThemeMode.LIGHT
            ThemeMode.DARK.id -> ThemeMode.DARK
            else-> ThemeMode.SYSTEM
        }
    }

    override suspend fun setThemeMode(value: ThemeMode) {
        dataStore.edit { preferences ->
            when(value){
                ThemeMode.DARK -> preferences[THEME_MODE_KEY] = ThemeMode.DARK.id
                ThemeMode.LIGHT -> preferences[THEME_MODE_KEY] = ThemeMode.LIGHT.id
                ThemeMode.SYSTEM -> preferences[THEME_MODE_KEY] = ThemeMode.SYSTEM.id
            }
        }
    }

    override val selectedCategory: Flow<String?> =
        dataStoreFlow.map { pref -> pref[SELECTED_CATEGORY_KEY] }

    override suspend fun setSelectedCategory(value: String?) {
        dataStore.edit { preferences ->
            if (value == null)
                preferences.remove(SELECTED_CATEGORY_KEY)
            else
                preferences[SELECTED_CATEGORY_KEY] = value
        }
    }

    override val isFilterVisible: Flow<Boolean> = dataStoreFlow.map { pref ->
        pref[IS_FILTER_VISIBLE_KEY] ?: true
    }

    override suspend fun setIsFilterVisible(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_FILTER_VISIBLE_KEY] = value
        }
    }

    override val sortOption: Flow<SortOption> = dataStoreFlow.map { pref ->
        val raw = pref[SORT_OPTION_KEY]
        runCatching { SortOption.valueOf(raw ?: SortOption.NONE.name) }.getOrDefault(SortOption.NONE)
    }

    override suspend fun setSortOption(value: SortOption) {
        dataStore.edit { preferences ->
            preferences[SORT_OPTION_KEY] = value.name
        }
    }

    @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
    suspend fun clear(){
        dataStore.edit { it.clear() }
        dataStore.data.first{ it.asMap().isEmpty()}
    }
}