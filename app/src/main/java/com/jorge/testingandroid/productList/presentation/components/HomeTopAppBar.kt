package com.jorge.testingandroid.productList.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jorge.testingandroid.core.testing.UiTestTag
import com.jorge.testingandroid.core.testing.UiTestTag.TOP_APP_BAR_COUNTER_BADGE
import com.jorge.testingandroid.core.testing.UiTestTag.TOP_APP_BAR_SETTING_ICON

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopAppBar(
    isFilterVisible: Boolean = true,
    cartItems: Int,
    onFilterSelected: (Boolean) -> Unit,
    onSettingsSelected: () -> Unit,
    onShoppingCartSelected: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = "Market",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        actions = {
            IconButton(
                modifier = Modifier.testTag(UiTestTag.TOP_APP_BAR_FILTERS_ICON),
                onClick = { onFilterSelected(!isFilterVisible) }
            ) {
                Icon(
                    imageVector = if (isFilterVisible) Icons.Default.FilterListOff else Icons.Default.FilterList,
                    contentDescription = if (isFilterVisible) "Ocultar filtros" else "Mostrar filtros",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            BadgedBox(
                modifier = Modifier.padding(end = 4.dp),
                badge = {
                    if(cartItems >0){
                        Badge(modifier = Modifier.testTag(TOP_APP_BAR_COUNTER_BADGE)) {
                            Text(
                                text = if(cartItems>99) "99+" else cartItems.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            ) {
                IconButton(
                    modifier = Modifier.testTag(UiTestTag.TOP_APP_BAR_CART_ICON),
                    onClick = { onShoppingCartSelected() }
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Carrito de compras",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            IconButton(
                modifier = Modifier
                    .padding(end = 4.dp)
                    .testTag(TOP_APP_BAR_SETTING_ICON),
                onClick = { onSettingsSelected() }
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Mostrar Ajustes",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    )
}