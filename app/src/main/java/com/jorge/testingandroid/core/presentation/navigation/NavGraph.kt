package com.jorge.testingandroid.core.presentation.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay

@Composable
fun NavGraph() {
    val backStack: NavBackStack<NavKey> = rememberNavBackStack(Screen.Card)
    val entries = entryProvider<NavKey> {
        entry<Screen.ProductList> {
            Text(text = "ProductList", fontSize = 30.sp)
        }
        entry<Screen.Card> { Text(text = "Card", fontSize = 30.sp) }
        entry<Screen.Setting> { Text(text = "Setting", fontSize = 30.sp) }
        entry<Screen.ProductDetail> { Text(text = "Details", fontSize = 30.sp) }
    }

    NavDisplay(
        backStack= backStack,
        entryProvider =entries,
        onBack = {backStack.removeLastOrNull()}
    )
}