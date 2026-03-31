package com.jorge.testingandroid.productList.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopAppBar(
    isFilterVisible: Boolean = true,
    onFilterSelected: (Boolean) -> Unit= {},
    onSettingsSelected: () -> Unit= {},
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
                onClick = { onFilterSelected(!isFilterVisible) }
            ) {
                Icon(
                    imageVector = if (isFilterVisible) Icons.Default.FilterListOff else Icons.Default.FilterList,
                    contentDescription = if (isFilterVisible) "Ocultar filtros" else "Mostrar filtros",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )

            }
            IconButton(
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