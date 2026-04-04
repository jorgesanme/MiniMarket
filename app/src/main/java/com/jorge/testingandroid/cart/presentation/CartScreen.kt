package com.jorge.testingandroid.cart.presentation


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.jorge.testingandroid.cart.presentation.model.CartItemWithPromotions
import com.jorge.testingandroid.core.presentation.components.MarketTopAppBar
import com.jorge.testingandroid.core.presentation.components.QuantitySelector
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Currency

@Composable
fun CartScreen(
    onBack: () -> Unit,
    cartViewModel: CartViewModel = hiltViewModel()
) {

    val uiState by cartViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        cartViewModel.event.collect { event ->
            when (event) {
                is CartEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        topBar = { MarketTopAppBar(title = "Carrito", onBackSelected = { onBack() }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        when (uiState) {
            CartUiState.Loading -> {
                CartLoadingStateScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }

            is CartUiState.Error -> {
                CartErrorStateScreen(
                    modifier = Modifier.padding(paddingValues),
                    errorMessage = (uiState as CartUiState.Error).message,
                    onRetrySelected = { cartViewModel.loadCart() }
                )
            }

            is CartUiState.Success -> {
                CartSuccessStateScreen(
                    modifier = Modifier.padding(paddingValues),
                    state = (uiState as CartUiState.Success),
                    onIncreaseQuantity = { productId, quantity ->
                        cartViewModel.increaseQuantity(productId, quantity)
                    },
                    onDecreaseQuantity = { productId, quantity ->
                        cartViewModel.decreaseQuantity(productId, quantity)
                    },
                    onRemoveFromCart = { productId, productName ->
                        cartViewModel.removeFromCart(productId)
                        scope.launch {
                            snackbarHostState.showSnackbar("$productName\nEliminado del carrito")
                        }
                    },
                )
            }
        }
    }
}

@Composable
fun CartSuccessStateScreen(
    modifier: Modifier,
    state: CartUiState.Success,
    onIncreaseQuantity: (String, Int) -> Unit,
    onDecreaseQuantity: (String, Int) -> Unit,
    onRemoveFromCart: (String, String) -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopStart
    ) {
        if (state.cartItems.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🛒",
                    style = MaterialTheme.typography.displayLarge
                )
                Text(
                    text = "Carrito vacío",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Añada productos al carrito",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.cartItems) { itemWithProduct ->
                    CartItemCard(
                        item = itemWithProduct,
                        onIncreaseQuantity = { productId, quantity ->
                            onIncreaseQuantity(productId, quantity)
                        },
                        onDecreaseQuantity = { productId, quantity ->
                            onDecreaseQuantity(productId, quantity)
                        },
                        onRemoveFromCart = { productId, producName ->
                            onRemoveFromCart(
                                productId,
                                producName
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CartItemCard(
    item: CartItemWithPromotions,
    onIncreaseQuantity: (String, Int) -> Unit,
    onDecreaseQuantity: (String, Int) -> Unit,
    onRemoveFromCart: (String, String) -> Unit
) {
    val product = item.product
    val cartItem = item.cartItem

    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance().apply {
            currency = Currency.getInstance("USD")
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerLow
        )
    )
    {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top

        ) {
            AsyncImage(
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 8.dp, end = 4.dp)
                    .clip(RoundedCornerShape(8.dp)),
                model = product.imageUrl,
                contentDescription = "Imagen del producto ${product.name}",
                contentScale = ContentScale.Crop,
                placeholder = rememberVectorPainter(Icons.Default.ImageSearch),
                error = rememberVectorPainter(Icons.Default.ImageNotSupported),
            )
            Spacer(Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(3f),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    modifier = Modifier.padding(top = 8.dp),
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Total: ${currencyFormat.format(cartItem.quantity * product.price)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp, top = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuantitySelector(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        quantity = cartItem.quantity.toString(),
                        canIncrease = cartItem.quantity < product.stock,
                        canDecrease = cartItem.quantity > 1,
                        onIncrease = { onIncreaseQuantity(product.id, cartItem.quantity) },
                        onDecrease = { onDecreaseQuantity(product.id, cartItem.quantity) }
                    )
                }
            }
            IconButton(

                onClick = { onRemoveFromCart(product.id, product.name) }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar del carrito"
                )
            }
        }
    }
}

@Composable
fun CartErrorStateScreen(
    modifier: Modifier,
    errorMessage: String,
    onRetrySelected: () -> Unit
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Error: $errorMessage",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { onRetrySelected() }) {
            Text("Recargar carrito")
        }
    }
}

@Composable
fun CartLoadingStateScreen(modifier: Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}