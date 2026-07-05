package com.jorge.testingandroid.core.testing

import com.jorge.testingandroid.productList.domain.model.SortOption

object UiTestTag {
    //TOP UP BAR
    const val TOP_APP_BAR_BACK_ICON = "settings_top_bar"
    const val TOP_APP_BAR_COUNTER_BADGE = "counter_badge"
    const val TOP_APP_BAR_SETTING_ICON =  "settings_icon"
    const val TOP_APP_BAR_CART_ICON =  "cart_icon"
    const val TOP_APP_BAR_FILTERS_ICON = "filters_categories_all"

    //SETTINGS
    const val SETTING_CONTENT = "settings_content"
    const val SETTING_IN_STOCK_SWITCH = "settings_in_stock_switch"
    const val SETTING_TAX_SWITCH = "settings_tax_switch"

    fun settingsThemeOption(themeModeName: String) = "settings_theme_option_${themeModeName.lowercase()}"

    //ProductListScreen
    const val PRODUCT_LIST_LOADING = "product_list_loading"
    const val PRODUCT_LIST_ITEMS_LIST = "product_list_item_list"
    const val FILTERS_MENU = "filters_menu"

    fun productListItem(productId: String) = "product_list_item_$productId"

    //Filters Screen

    const val FILTERS_CATEGORIES_ALL = "filters_categories_all"

    fun productListCategory(category: String?) = "product_list_category_${category ?: "all"}"
    fun productListSortOption(sortOption: SortOption?) = "product_list_sort_option_${sortOption?.name ?: "NONE"}"
}