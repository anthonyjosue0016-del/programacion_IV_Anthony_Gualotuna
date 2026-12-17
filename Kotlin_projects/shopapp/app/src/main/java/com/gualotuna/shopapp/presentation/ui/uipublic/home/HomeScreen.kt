package com.gualotuna.shopapp.presentation.ui.uipublic.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.gualotuna.shopapp.domain.model.Product
import com.gualotuna.shopapp.presentation.components.ErrorScreen
import com.gualotuna.shopapp.presentation.viewmodel.CatalogViewModel
import com.gualotuna.shopapp.theme.Accent
import com.gualotuna.shopapp.theme.AccentOnDark
import com.gualotuna.shopapp.theme.Background
import com.gualotuna.shopapp.theme.Error
import com.gualotuna.shopapp.theme.Surface2
import com.gualotuna.shopapp.theme.TextPrimary
import com.gualotuna.shopapp.theme.TextSecondary
import java.util.Locale

@Composable
fun HomeScreen(
    onProductClick: (Int) -> Unit,
    onCatalogClick: () -> Unit,
    onAddToCart: (Product) -> Unit,
    viewModel: CatalogViewModel = hiltViewModel(),
    onCategoryClick: (Int) -> Unit = { onCatalogClick() },
) {
    val state by viewModel.state.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Background),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Surface2, Background)))
                    .padding(horizontal = 24.dp, vertical = 48.dp),
            ) {
                Text("Descubre lo", fontSize = 32.sp, fontWeight = FontWeight.Normal, color = TextSecondary)
                Text("extraordinario", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Accent)
                Spacer(Modifier.height(16.dp))
                Text(
                    "Los mejores productos seleccionados para ti.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onCatalogClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = AccentOnDark),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("Ver catálogo", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
                }
            }
        }

        if (state.categories.isNotEmpty()) {
            item { SectionHeader("Categorías", onCatalogClick) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.categories.take(6), key = { it.id }) { category ->
                        CategoryChip(category.name, category.totalProducts) { onCategoryClick(category.id) }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        item { SectionHeader("Novedades", onCatalogClick) }
        when {
            state.isLoading -> item {
                Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Accent)
                }
            }
            state.error != null -> item { ErrorScreen(state.error.orEmpty(), viewModel::refresh) }
            state.products.isEmpty() -> item {
                Text("Sin productos disponibles", Modifier.padding(horizontal = 24.dp), color = TextSecondary)
            }
            else -> items(state.products.take(4).chunked(2)) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { product ->
                        ProductCard(
                            product = product,
                            onClick = { onProductClick(product.id) },
                            onAddToCart = { onAddToCart(product) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
        TextButton(onClick = onSeeAll) {
            Text("Ver todos", color = Accent, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CategoryChip(name: String, count: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = Surface2,
        modifier = Modifier.width(120.dp),
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🏷️", fontSize = 28.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (count == 1) "1 producto" else "$count productos",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = TextSecondary,
            )
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        Column {
            Box(
                modifier = Modifier.fillMaxWidth().height(140.dp).background(Surface2),
                contentAlignment = Alignment.Center,
            ) {
                if (product.imageUrl != null) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text("📦", fontSize = 36.sp)
                }
                if (product.inStock && product.stock > 0) {
                    FilledIconButton(
                        onClick = onAddToCart,
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                    ) {
                        Icon(Icons.Outlined.AddShoppingCart, "Añadir ${product.name} al carrito")
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                            .background(Error.copy(alpha = 0.85f)).padding(4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Sin stock", color = MaterialTheme.colorScheme.onError, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Column(Modifier.padding(12.dp)) {
                Text(
                    product.categoryName ?: "Sin categoría",
                    style = MaterialTheme.typography.labelSmall,
                    color = Accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "$%.2f".format(Locale.US, product.price),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Accent,
                )
                Text(
                    "$%.2f con IVA".format(Locale.US, product.priceWithTax),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}
