package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.catalogo.model.productosDeMuestra

@Composable
fun DetalleProductoSimple(
    productoId: Int,
    onVolver: () -> Unit
) {
    // En el Paso 4 esto vendrá de un DetalleViewModel
    val producto = productosDeMuestra.find {
        it.id == productoId
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        if (producto == null) {
            Text("Producto #$productoId no encontrado")
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text("Categoría: ${producto.categoria}")

                Text(
                    text = "Precio: $${"%.2f".format(producto.precio)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Text("Stock: ${producto.stock}")

                OutlinedButton(
                    onClick = onVolver,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ArrowBack, null)

                    Spacer(Modifier.width(8.dp))

                    Text("Volver a la lista")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetalleProductoSimple_Preview() {
    MaterialTheme {
        DetalleProductoSimple(
            productoId = 1,
            onVolver = {}
        )
    }
}