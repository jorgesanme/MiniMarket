package com.jorge.testingandroid.detail.presentation

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.jorge.testingandroid.R
import com.jorge.testingandroid.core.presentation.components.MarketTopAppBar
import com.jorge.testingandroid.core.testing.UiTestTag
import com.jorge.testingandroid.core.testing.UiTestTag.PRODUCT_DETAIL_LOADING
import com.jorge.testingandroid.detail.presentation.components.AddToShoppingCartButton
import com.jorge.testingandroid.productList.domain.model.ProductPromotions
import com.jorge.testingandroid.productList.presentation.utils.toLocalPriceAndSimbol
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(
    productId: String,
    onBack: () -> Unit,
    productDetailViewModel: ProductDetailViewModel = hiltViewModel()
) {
    val uiState by productDetailViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current.applicationContext

    LaunchedEffect(productId) {
        productDetailViewModel.loadProduct(productId)
    }

    LaunchedEffect(productId) {
        productDetailViewModel.event.collect { event ->
            when (event) {
                ProductDetailEvent.INSUFFICIENT_STOCK_ERROR -> {
                    snackbarHostState.showSnackbar(context.getString(R.string.snack_bar_text_not_enough_stock))
                }

                ProductDetailEvent.NETWORK_ERROR -> {
                    snackbarHostState.showSnackbar(context.getString(R.string.snack_bar_text_no_internet_connection_try_again))
                }

                ProductDetailEvent.UNKNOWN_ERROR -> {
                    snackbarHostState.showSnackbar(context.getString(R.string.snack_bar_text_unknown_error))
                }

                ProductDetailEvent.SUCCESS -> {
                    snackbarHostState.showSnackbar(context.getString(R.string.snackbar_text_item_added))
                }
            }
        }
    }

    ProductDetailScreenContent(context, uiState, snackbarHostState, onBack, {productDetailViewModel.addToCard()})

}

@Composable
fun ProductDetailScreenContent(
    context: Context = LocalContext.current.applicationContext,
    uiState: ProductDetailUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onBack: () -> Unit,
    onAddToCard: () -> Unit,
    scope: CoroutineScope = rememberCoroutineScope()
) {
    Scaffold(
        topBar = {
            MarketTopAppBar(
                title = uiState.item?.product?.name.orEmpty(),
                onBackSelected = { onBack() }
            )
        },
        bottomBar = {
            AddToShoppingCartButton(
                product = uiState.item?.product,
                isLoading = uiState.isLoading,
                addToShoppingCart = {
                    onAddToCard()
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            context.getString(
                                R.string.snack_bar_text_item_added_to_cart,
                                uiState.item?.product?.name
                            )
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 8.dp),
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column {
                        CircularProgressIndicator(modifier = Modifier.testTag(PRODUCT_DETAIL_LOADING))
                        Text(stringResource(R.string.progress_indicator_text_loading))
                    }
                }
            } else {
                uiState.item?.let {
                    val product = it.product
                    val promotion = it.promotions
                    val discountedPrice = when (promotion) {
                        is ProductPromotions.BuyXPayY -> null
                        is ProductPromotions.Percent -> promotion.discountedPrice
                        null -> null
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 8.dp, horizontal = 16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            elevation = CardDefaults.cardElevation(8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                AsyncImage(
                                    modifier = Modifier.fillMaxWidth(),
                                    model = product.imageUrl,
                                    contentDescription = stringResource(
                                        R.string.content_description_product_name_text,
                                        product.name
                                    ),
                                    contentScale = ContentScale.Crop,
                                    placeholder = rememberVectorPainter(Icons.Default.ImageSearch),
                                    error = rememberVectorPainter(Icons.Default.ImageNotSupported),
                                )
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Text(
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 6.dp
                                        ),
                                        text = product.category,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                                if (product.description.isNotBlank()) {
                                    Text(
                                        text = product.description,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                HorizontalDivider()
                                if (discountedPrice != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = product.price.toLocalPriceAndSimbol(),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                        Text(
                                            text = discountedPrice.toLocalPriceAndSimbol(),
                                            style = MaterialTheme.typography.displaySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.errorContainer
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.promotion_type_text,
                                                (promotion as ProductPromotions.Percent).percent.toInt()
                                            ),
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            ),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                } else {
                                    Text(
                                        text = product.price.toLocalPriceAndSimbol(),
                                        style = MaterialTheme.typography.displaySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (promotion is ProductPromotions.BuyXPayY) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.errorContainer
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.promo_type_label,
                                                promotion.label
                                            ),
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            ),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                }
                                HorizontalDivider()
                                val hasStock = product.stock > 0
                                val stockContainerColor = if (hasStock)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.errorContainer

                                val stockContentColor = if (hasStock)
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                else
                                    MaterialTheme.colorScheme.onErrorContainer
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.details_stock_available_text),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = stockContainerColor,
                                    ) {
                                        Text(
                                            text = if (hasStock)
                                                "${product.stock}"
                                            else
                                                stringResource(R.string.no_stock_available_text),
                                            modifier = Modifier.padding(
                                                horizontal = 24.dp,
                                                vertical = 6.dp
                                            ).testTag(UiTestTag.AVAILABLE_STOCK),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = stockContentColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}