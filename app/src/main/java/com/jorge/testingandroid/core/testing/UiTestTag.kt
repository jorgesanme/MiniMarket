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


    //CartScreen

    const val CART_CONTENT_LOADING = "cart_progress_bar"
    const val CART_CONTENT_ERROR_BUTTON = "cart_content_error_button"
    const val CART_CONTENT_ERROR_BUTTON_CLICKED = "cart_content_error_button_CLICKED"
    const val CART_CONTENT_EMPTY = "cart_content_empty"

    const val CART_ITEM_CARD_CONTAINER = "cart_item_card_container"

    fun cartItemTag(productId: String) = "cart_item_$productId"
    fun cartQuantityIncrease(productId: String) = "cart_quantity_increase_$productId"
    fun cartQuantityDecrease(productId: String) = "cart_quantity_decrease_$productId"

    //DetailsScreen
    const val PRODUCT_DETAIL_LOADING = "product_detail_loading"
    const val PRODUCT_DETAIL_ADD_TO_CART_BUTTON_NO_STOCK = "product_detail_add_to_cart_button"

    const val AVAILABLE_STOCK = "available_stock"

}