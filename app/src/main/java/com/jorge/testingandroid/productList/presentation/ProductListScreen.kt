package com.jorge.testingandroid.productList.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.presentation.ProductListUiState.Success
import com.jorge.testingandroid.productList.presentation.components.FiltersMenu

@Composable
fun ProductListScreen(
    productListViewModel: ProductListViewModel = hiltViewModel()
) {
    val uiState by productListViewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        productListViewModel.events.collect { event ->
            when (event) {
                is ProductListEvent.ShowMessage -> {
                    snackBarHostState.showSnackbar(event.message)
                }
            }
        }
    }
    Scaffold(
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { paddingValues ->
        when (val state = uiState) {
            is ProductListUiState.Error -> {
                ErrorContainer(paddingValues, state.message)
            }

            ProductListUiState.Loading -> {
                LoadingContainer(paddingValues)
            }

            is Success -> {
                SuccessContainer(
                    paddingValues,
                    state,
                    setCategorySelected = {  productListViewModel.setCategorySelected() },
                    onSortSelected = {  productListViewModel.setOrdesSelected() }
                )
            }
        }
    }
}

@Composable
fun LoadingContainer(paddingValues: PaddingValues) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(paddingValues), contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorContainer(paddingValues: PaddingValues, message: String) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(paddingValues), contentAlignment = Alignment.Center
    ) {
        Text(text = message, fontSize = 30.sp, color = Color.Red)

    }
}

@Composable
fun SuccessContainer(
    paddingValues: PaddingValues,
    state: Success,
    setCategorySelected: (String?) -> Unit,
    onSortSelected: (SortOption?) -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(paddingValues), contentAlignment = Alignment.Center
    ) {

        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            FiltersMenu(
                state = state,
                onCategorySelected = { category -> setCategorySelected(category) },
                onSortSelected = { sortOption -> onSortSelected(sortOption) }
            )

            LazyColumn {
                items(state.products) { product ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(Color.Red),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = product.name, fontSize = 20.sp, color = Color.Black)
                            HorizontalDivider(
                                thickness = 1.dp, modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                color = Color.White

                            )
                        }
                    }
                }
            }
        }
    }
}