package com.gualotuna.shopapp.presentation.ui.uipublic.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gualotuna.shopapp.domain.model.Product
import com.gualotuna.shopapp.presentation.components.ErrorScreen
import com.gualotuna.shopapp.presentation.ui.uipublic.home.ProductCard
import com.gualotuna.shopapp.presentation.viewmodel.CatalogViewModel
import com.gualotuna.shopapp.theme.Accent
import com.gualotuna.shopapp.theme.AccentOnDark
import com.gualotuna.shopapp.theme.Background
import com.gualotuna.shopapp.theme.Border
import com.gualotuna.shopapp.theme.Surface2
import com.gualotuna.shopapp.theme.TextPrimary
import com.gualotuna.shopapp.theme.TextSecondary

private val orderOptions = listOf(
    "" to "Relevancia",
    "price" to "Precio ↑",
    "-price" to "Precio ↓",
    "-created_at" to "Recientes",
)

@Composable
fun CatalogScreen(
    onProductClick: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
    viewModel: CatalogViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val gridState = key(state.search, state.selectedCategory, state.ordering) { rememberLazyGridState() }
    val nearEnd by remember(gridState) {
        derivedStateOf {
            val layout = gridState.layoutInfo
            val last = layout.visibleItemsInfo.lastOrNull()?.index
            last != null && last >= layout.totalItemsCount - 3
        }
    }

    LaunchedEffect(nearEnd, state.page, state.hasMore, state.isLoading) {
        if (nearEnd && state.hasMore && !state.isLoading && !state.isLoadingMore && state.error == null) {
            viewModel.loadMore()
        }
    }

    Column(Modifier.fillMaxSize().background(Background)) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Catálogo",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Text(
                        if (state.total == 1) "1 producto" else "${state.total} productos",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.search,
                    onValueChange = viewModel::setSearch,
                    placeholder = { Text("Buscar productos...", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = Border,
                        cursorColor = Accent,
                    ),
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(orderOptions) { (value, label) ->
                        CatalogChip(label, state.ordering == value) {
                            viewModel.setOrdering(value)
                        }
                    }
                }
                if (state.categories.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            CatalogChip("Todas", state.selectedCategory == null) {
                                viewModel.setCategory(null)
                            }
                        }
                        items(state.categories, key = { it.id }) { category ->
                            CatalogChip(category.name, state.selectedCategory == category.id) {
                                viewModel.setCategory(category.id)
                            }
                        }
                    }
                }
            }
        }

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Accent)
            }
            state.error != null -> ErrorScreen(state.error.orEmpty(), viewModel::refresh)
            state.products.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔍", style = MaterialTheme.typography.displayMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Sin resultados", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Intenta con otra búsqueda", color = TextSecondary)
                }
            }
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(state.products, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        onClick = { onProductClick(product.id) },
                        onAddToCart = { onAddToCart(product) },
                    )
                }
                if (state.isLoadingMore) {
                    item(span = { GridItemSpan(2) }) {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Accent, modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Accent,
            selectedLabelColor = AccentOnDark,
            containerColor = Surface2,
            labelColor = TextSecondary,
        ),
    )
}
