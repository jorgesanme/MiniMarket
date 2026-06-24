package com.jorge.testingandroid.settings.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.jorge.testingandroid.R.string
import com.jorge.testingandroid.core.domain.model.ThemeMode
import com.jorge.testingandroid.core.testing.UiTestTag
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue


class SettingsScreenTest {

    @get:Rule(0)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun createSettingsScreen(
        uiState: SettingsUiState = SettingsUiState(),
        onBack: () -> Unit = {},
        onInStockOnlyChanged: (Boolean) -> Unit = {},
        onThemeModeChanged: (ThemeMode) -> Unit = {}
    ) {
        composeRule.setContent {
            SettingsContent(
                uiState = uiState,
                onBack = onBack,
                onInStockOnlyChanged = onInStockOnlyChanged,
                onThemeModeChanged = onThemeModeChanged
            )
        }
    }

    private fun getString(resId: Int): String = composeRule.activity.getString(resId)


    @Test
    fun givenDefaultSettingState_whenRendered_theShowsFilterAndAppearanceSections() {
        //Given
        createSettingsScreen(uiState = SettingsUiState())
        //When display
        //Then
        composeRule.onNodeWithText(getString(string.settings_screen_title)).assertIsDisplayed()
        composeRule.onNodeWithText(getString(string.settings_screen_only_stock_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(getString(string.settings_screen_only_stock_subtitle))
            .assertIsDisplayed()
        composeRule.onNodeWithText(getString(string.settings_screen_include_taxes_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(getString(string.settings_screen_include_taxes_subtitle))
            .assertIsDisplayed()

        composeRule.onNodeWithText(getString(string.settings_screen_appearance_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(getString(string.settings_screen_appearance_theme_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(getString(string.settings_screen_appearance_theme_subtitle))
            .assertIsDisplayed()

        composeRule.onNodeWithTag(UiTestTag.SETTING_CONTENT).assertIsDisplayed()
        composeRule.onNodeWithTag(UiTestTag.SETTING_IN_STOCK_SWITCH).assertIsOff()
        composeRule.onNodeWithTag(UiTestTag.SETTING_TAX_SWITCH).assertIsOff()
    }

    @Test
    fun givenInStockOnlyFalse_whenRendered_thenSwitchIsOff() {
        createSettingsScreen(uiState = SettingsUiState(inStockOnly = false))
        composeRule.onNodeWithTag(UiTestTag.SETTING_IN_STOCK_SWITCH).assertIsOff()
    }

    @Test
    fun givenInStockOnlyTrue_whenRendered_thenSwitchIsOn() {
        createSettingsScreen(uiState = SettingsUiState(inStockOnly = true))
        composeRule.onNodeWithTag(UiTestTag.SETTING_IN_STOCK_SWITCH).assertIsOn()
    }

    @Test
    fun givenLightThemeMode_whenRendered_thenLightOptionIsSelected() {
        createSettingsScreen(uiState = SettingsUiState(themeMode = ThemeMode.LIGHT))
        composeRule.onNodeWithTag(UiTestTag.settingsThemeOption("light")).assertIsSelected()
    }

    @Test
    fun givenDarkThemeMode_whenRendered_thenDarkOptionIsSelected() {
        createSettingsScreen(uiState = SettingsUiState(themeMode = ThemeMode.DARK))
        composeRule.onNodeWithTag(UiTestTag.settingsThemeOption("dark")).assertIsSelected()
    }

    @Test
    fun givenSystemThemeMode_whenRendered_thenSystemOptionIsSelected() {
        createSettingsScreen(uiState = SettingsUiState(themeMode = ThemeMode.SYSTEM))
        composeRule.onNodeWithTag(UiTestTag.settingsThemeOption("system")).assertIsSelected()
    }

    @Test
    fun givenSettingRendered_whenBackClicked_thenOnBackIsCalled(){
        var backClicked = false
        createSettingsScreen(onBack = {backClicked = true})
        composeRule.onNodeWithTag(UiTestTag.TOP_APP_BAR_BACK_ICON).performClick()
        assertTrue(backClicked)
    }

    @Test
    fun givenInStockOnlyOff_whenSwitchClicked_thenOnInStockOnlyChangedIsCalled(){
        var emitted: Boolean? = null
        createSettingsScreen(
            uiState = SettingsUiState(inStockOnly = false),
            onInStockOnlyChanged = {newState-> emitted = newState}
        )
        composeRule.onNodeWithTag(UiTestTag.SETTING_IN_STOCK_SWITCH).performClick()
        assertEquals(true,emitted)
    }

    @Test
    fun givenLightThemeMode_whenOptionDarkClicked_thenEmitsDarkTheme(){
        var emitted: ThemeMode? = null
        createSettingsScreen(
            uiState = SettingsUiState(themeMode = ThemeMode.LIGHT),
            onThemeModeChanged = {newValue -> emitted = newValue}
        )
        composeRule.onNodeWithTag(UiTestTag.settingsThemeOption("dark")).performClick()
        assertEquals(ThemeMode.DARK,emitted)
    }
}