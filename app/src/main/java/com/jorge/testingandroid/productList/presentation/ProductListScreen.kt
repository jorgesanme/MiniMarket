package com.jorge.testingandroid.productList.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jorge.testingandroid.R
import com.jorge.testingandroid.cart.presentation.CartUiState
import com.jorge.testingandroid.cart.presentation.CartViewModel
import com.jorge.testingandroid.core.testing.UiTestTag.PRODUCT_LIST_ITEMS_LIST
import com.jorge.testingandroid.core.testing.UiTestTag.PRODUCT_LIST_LOADING
import com.jorge.testingandroid.productList.domain.model.ProductWithPromotions
import com.jorge.testingandroid.productList.domain.model.SortOption
import com.jorge.testingandroid.productList.presentation.ProductListUiState.Success
import com.jorge.testingandroid.productList.presentation.components.FiltersMenu
import com.jorge.testingandroid.productList.presentation.components.HomeTopAppBar
import com.jorge.testingandroid.productList.presentation.components.ProductItem

@Composable
fun ProductListScreen(
    productListViewModel: ProductListViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel(),
    navigateToSettings: () -> Unit,
    navigateToDetail: (String) -> Unit,
    navigateToShoppingCart: () -> Unit
) {
    val uiState by productListViewModel.uiState.collectAsStateWithLifecycle()
    val cartUiState by cartViewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }
    val isFilterVisible by productListViewModel.filterVisibility.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        productListViewModel.events.collect { event ->
            when (event) {
                is ProductListEvent.ShowMessage -> {
                    snackBarHostState.showSnackbar(event.message)
                }
            }
        }
    }
    val cartItemsCount = remember(cartUiState){
        when(val state =cartUiState){
            is CartUiState.Success -> {
                state.cartItems.sumOf { it.cartItem.quantity }
            }
            else -> 0
        }
    }
    ProductListContent(
        uiState = uiState,
        snackBarHostState = snackBarHostState,
        isFilterVisible = isFilterVisible,
        cartItemsCount = cartItemsCount,
        onFilterSelected = { showFilters -> productListViewModel.setFilterVisible(showFilters)},
        onSettingsSelected = navigateToSettings,
        onShoppingCartSelected = navigateToShoppingCart,
        onNavigateToDetail =  {productWithPromotions ->navigateToDetail(productWithPromotions.product.id)},
        onCategorySelected = { category -> productListViewModel.setCategorySelected(category)},
        onSortOptionSelected = { sortOption -> productListViewModel.setOrdesSelected(sortOption)}
    )
}

@Composable
fun ProductListContent(
    uiState: ProductListUiState,
    snackBarHostState: SnackbarHostState = remember { SnackbarHostState() },
    isFilterVisible: Boolean,
    cartItemsCount: Int,
    onFilterSelected: (Boolean) -> Unit,
    onSettingsSelected: () -> Unit,
    onShoppingCartSelected: () -> Unit,
    onNavigateToDetail: (ProductWithPromotions) -> Unit,
    onCategorySelected: (String?)->Unit,
    onSortOptionSelected: (SortOption) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackBarHostState) },
        topBar = {
            HomeTopAppBar(
                isFilterVisible = isFilterVisible,
                cartItems = cartItemsCount,
                onFilterSelected = onFilterSelected,
                onSettingsSelected = onSettingsSelected,
                onShoppingCartSelected =  onShoppingCartSelected
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is ProductListUiState.Error -> {
                ErrorContainer(paddingValues, uiState.message)
            }

            ProductListUiState.Loading -> {
                LoadingContainer(paddingValues)
            }

            is Success -> {
                SuccessContainer(
                    paddingValues,
                    uiState,
                    setCategorySelected = onCategorySelected,
                    onSortSelected =  onSortOptionSelected,
                    onNavigateToDetail = onNavigateToDetail,
                    isFilterVisible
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
            .padding(), contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(modifier = Modifier.testTag(PRODUCT_LIST_LOADING))
    }
}

@Composable
fun ErrorContainer(paddingValues: PaddingValues, message: String) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.product_list_screen_error, message),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun SuccessContainer(
    paddingValues: PaddingValues,
    state: Success,
    setCategorySelected: (String?) -> Unit,
    onSortSelected: (SortOption) -> Unit,
    onNavigateToDetail: (ProductWithPromotions) -> Unit,
    isFilterVisible: Boolean
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(), contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedVisibility(
                visible = isFilterVisible,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                FiltersMenu(
                    state = state,
                    onCategorySelected = setCategorySelected,
                    onSortSelected = { onSortSelected(it ?: SortOption.NONE)}
                )
            }
            Text(
                text = stringResource(
                    R.string.product_list_screen_product_count,
                    state.products.size
                ),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
            if (state.products.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "🔍", style = MaterialTheme.typography.displayMedium)
                        Text(
                            text = stringResource(R.string.product_list_screen_empty_product),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

            } else {
                LazyColumn(modifier = Modifier.testTag(PRODUCT_LIST_ITEMS_LIST)) {
                    items(state.products) { item ->
                        ProductItem(item = item, onClick = onNavigateToDetail)
                    }
                }
            }
        }
    }
}

