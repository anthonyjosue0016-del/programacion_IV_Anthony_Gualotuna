package com.gualotuna.shopapp.presentation.ui.uipublic.product

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.gualotuna.shopapp.domain.model.Product
import com.gualotuna.shopapp.domain.repository.ProductRepository
import com.gualotuna.shopapp.presentation.components.ErrorScreen
import com.gualotuna.shopapp.presentation.components.LoadingScreen
import com.gualotuna.shopapp.presentation.viewmodel.CartViewModel
import com.gualotuna.shopapp.theme.*
import com.gualotuna.shopapp.theme.Error
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data class Success(val product: Product) : ProductDetailUiState
    data class Error(val message: String) : ProductDetailUiState
}

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val repository: ProductRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState.Loading)
    val state: StateFlow<ProductDetailUiState> = _state.asStateFlow()

    fun load(id: Int) {
        viewModelScope.launch {
            _state.value = ProductDetailUiState.Loading
            _state.value = repository.getProduct(id).fold(
                onSuccess = { ProductDetailUiState.Success(it) },
                onFailure = { ProductDetailUiState.Error(it.message ?: "No se pudo cargar el producto") },
            )
        }
    }
}

@Composable
fun ProductDetailScreen(
    productId: Int,
    onBack: () -> Unit,
    cartViewModel: CartViewModel,
    viewModel: ProductDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(productId) { viewModel.load(productId) }
    when (val result = state) {
        ProductDetailUiState.Loading -> LoadingScreen("Cargando producto...")
        is ProductDetailUiState.Error -> ErrorScreen(result.message) { viewModel.load(productId) }
        is ProductDetailUiState.Success -> ProductDetailContent(result.product, onBack, cartViewModel)
    }
}

@Composable
private fun ProductDetailContent(product: Product, onBack: () -> Unit, cartViewModel: CartViewModel) {
    val items by cartViewModel.items.collectAsState()
    val inCart = items.find { it.product.id == product.id }?.quantity ?: 0
    val available = (product.stock - inCart).coerceAtLeast(0)
    val inStock = product.inStock && product.stock > 0
    var quantity by rememberSaveable(product.id) { mutableIntStateOf(1) }
    var added by remember { mutableStateOf(false) }
    LaunchedEffect(added) {
        if (added) {
            delay(2_000)
            quantity = 1
            added = false
        }
    }

    Column(Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(320.dp).background(Surface2), contentAlignment = Alignment.Center) {
            if (product.imageUrl != null) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text("📦", fontSize = 72.sp)
            }
            if (!inStock) {
                Box(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .background(Error.copy(alpha = 0.9f)).padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("PRODUCTO AGOTADO", color = MaterialTheme.colorScheme.onError, fontWeight = FontWeight.Bold)
                }
            }
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                    .background(Background.copy(alpha = 0.7f), CircleShape),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = TextPrimary)
            }
        }

        Column(Modifier.padding(24.dp)) {
            product.categoryName?.let {
                Text(it.uppercase(), style = MaterialTheme.typography.labelSmall, color = Accent, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
            }
            Text(product.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text("$%.2f".format(Locale.US, product.price), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Accent)
            Text(
                "$%.2f con IVA (15%%)".format(Locale.US, product.priceWithTax),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(if (inStock) Success else Error, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (inStock) "${product.stock} unidades disponibles" else "Producto agotado",
                    color = if (inStock) TextSecondary else Error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(16.dp))
            if (product.description.isNotBlank()) {
                HorizontalDivider(color = Border)
                Text(product.description, Modifier.padding(vertical = 16.dp), color = TextSecondary)
            }
            if (inStock) {
                HorizontalDivider(color = Border)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Cantidad", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { quantity-- }, enabled = !added && quantity > 1 && available > 0) {
                        Icon(Icons.Default.Remove, "Menos")
                    }
                    Text(
                        if (added) quantity.toString() else minOf(quantity, available).toString(),
                        Modifier.padding(horizontal = 16.dp),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    IconButton(onClick = { quantity++ }, enabled = !added && quantity < available) {
                        Icon(Icons.Default.Add, "Más")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Surface(color = Surface2, shape = MaterialTheme.shapes.medium) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", color = TextSecondary)
                        val units = if (added) quantity else minOf(quantity, available)
                        Text("$%.2f".format(Locale.US, product.price * units), color = Accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    cartViewModel.addItem(product, quantity)
                    added = true
                },
                enabled = inStock && !added && available >= quantity,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = if (added) Success else Surface2,
                    disabledContentColor = if (added) AccentOnDark else TextSecondary,
                ),
            ) {
                Icon(if (added) Icons.Default.Check else Icons.Default.ShoppingCart, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    when {
                        added -> "¡Añadido al carrito!"
                        !inStock -> "Producto agotado"
                        available == 0 -> "Todo el stock está en tu carrito"
                        quantity > 1 -> "Añadir $quantity× al carrito"
                        else -> "Añadir al carrito"
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
