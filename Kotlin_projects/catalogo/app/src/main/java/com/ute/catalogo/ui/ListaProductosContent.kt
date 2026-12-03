package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.catalogo.model.Producto
import com.ute.catalogo.model.productosDeMuestra
import com.ute.catalogo.viewmodel.UiState

// ── Pantallas internas del Paso 3 ────────────────────────────

@Composable
fun ListaProductosContent(
    uiState: UiState<List<Producto>>,
    busqueda: String,
    onBusqueda: (String) -> Unit,
    onRecargar: () -> Unit,
    onVerDetalle: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {

        OutlinedTextField(
            value = busqueda,
            onValueChange = onBusqueda,
            placeholder = { Text("Buscar...") },
            leadingIcon = {
                Icon(Icons.Default.Search, null)
            },
            trailingIcon = {
                if (busqueda.isNotEmpty()) {
                    IconButton(onClick = { onBusqueda("") }) {
                        Icon(Icons.Default.Clear, "Limpiar")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        when (val estado = uiState) {

            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            estado.message,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(Modifier.height(8.dp))

                        Button(onClick = onRecargar) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is UiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(estado.data, key = { it.id }) { producto ->

                        TarjetaProductoSimpleGualotuna(
                            producto = producto,

                            // Al hacer click, navegamos al detalle con el id
                            onClick = {
                                onVerDetalle(producto.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListaProductosContent_Preview() {
    MaterialTheme {
        ListaProductosContent(
            uiState = UiState.Success(productosDeMuestra),
            busqueda = "",
            onBusqueda = {},
            onRecargar = {},
            onVerDetalle = {}
        )
    }
}