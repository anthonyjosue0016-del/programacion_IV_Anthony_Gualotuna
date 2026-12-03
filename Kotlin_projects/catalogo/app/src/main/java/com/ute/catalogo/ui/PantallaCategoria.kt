package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AllInbox
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun PantallaCategoria() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(imageVector = Icons.Default.AllInbox, contentDescription = null,modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text("Categorias", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text("Proximamente estara la lista de categorias",color = MaterialTheme.colorScheme.onSurfaceVariant            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaCategoria_Preview() {
    MaterialTheme {PantallaCategoria()}
}