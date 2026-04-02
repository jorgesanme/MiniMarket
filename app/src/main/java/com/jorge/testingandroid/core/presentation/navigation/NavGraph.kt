package com.jorge.testingandroid.core.presentation.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.jorge.testingandroid.detail.presentation.ProductDetailScreen
import com.jorge.testingandroid.productList.presentation.ProductListScreen
import com.jorge.testingandroid.settings.presentation.SettingsScreen

@Composable
fun NavGraph() {
    val backStack: NavBackStack<NavKey> = rememberNavBackStack(Screen.ProductList)
    val entries = entryProvider<NavKey> {
        entry<Screen.ProductList> {
            ProductListScreen(
                navigateToSettings = {backStack.add(Screen.Setting)},
                navigateToDetail = {id-> backStack.add(Screen.ProductDetail(id))}
            )
        }
        entry<Screen.Card> { Text(text = "Card", fontSize = 30.sp) }
        entry<Screen.Setting> { SettingsScreen(onBack = {backStack.removeLastOrNull()}) }
        entry<Screen.ProductDetail> {route ->
            ProductDetailScreen(
                productId = route.productId,
                onBack = {backStack.removeLastOrNull()},
            )
        }
    }

    NavDisplay(
        backStack= backStack,
        entryProvider =entries,
        onBack = {backStack.removeLastOrNull()}
    )
}