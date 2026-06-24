package com.jorge.testingandroid.core.testing

object UiTestTag {
    const val TOP_APP_BAR_BACK_ICON = "settings_top_bar"

    //SETTINGS
    const val SETTING_CONTENT = "settings_content"
    const val SETTING_IN_STOCK_SWITCH = "settings_in_stock_switch"
    const val SETTING_TAX_SWITCH = "settings_tax_switch"

    fun settingsThemeOption(themeModeName: String) = "settings_theme_option_${themeModeName.lowercase()}"
}