package com.ute.techdash.ui.ajustes

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAjustes() {
    val context = LocalContext.current
    val vm: AjustesViewModel = viewModel(factory = AjustesViewModel.factory(context))
    val modoOscuro    by vm.modoOscuro.collectAsStateWithLifecycle(false)
    val nombre        by vm.nombreUsuario.collectAsStateWithLifecycle("")
    val fuente        by vm.tamanioFuente.collectAsStateWithLifecycle(16)
    var nombreEdit    by remember(nombre) { mutableStateOf(nombre) }
    val snackbarState = remember { SnackbarHostState() }
    val scope         = rememberCoroutineScope()

    Scaffold(
        topBar       = { TopAppBar(title = { Text("Ajustes", fontWeight = FontWeight.Bold) }) },
        snackbarHost = { SnackbarHost(snackbarState) }
    ) { padding ->
        LazyColumn(
            modifier        = Modifier.padding(padding).fillMaxSize(),
            contentPadding  = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Apariencia
            item {
                Text("Apariencia", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp))

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        // Toggle modo oscuro
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (modoOscuro) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Modo oscuro", fontWeight = FontWeight.Medium)
                                    Text("Cambia el tema visual de la app",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked         = modoOscuro,
                                onCheckedChange = { vm.toggleModoOscuro(it) }
                            )
                        }

                        HorizontalDivider(Modifier.padding(vertical = 12.dp))

                        // Tamaño de fuente
                        Text("Tamaño de fuente: ${fuente}sp",
                            fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                        Slider(
                            value         = fuente.toFloat(),
                            onValueChange = { vm.actualizarFuente(it.toInt()) },
                            valueRange    = 12f..24f,
                            steps         = 5,
                            modifier      = Modifier.fillMaxWidth()
                        )
                        Row(Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("12sp", style = MaterialTheme.typography.labelSmall)
                            Text("24sp", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Perfil
            item {
                Text("Perfil", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp))

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value         = nombreEdit,
                            onValueChange = { nombreEdit = it },
                            label         = { Text("Nombre de usuario") },
                            leadingIcon   = { Icon(Icons.Default.Person, null) },
                            singleLine    = true,
                            modifier      = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick  = { vm.actualizarNombre(nombreEdit) },
                            enabled  = nombreEdit.isNotBlank() && nombreEdit != nombre,
                            modifier = Modifier.align(Alignment.End)
                        ) { Text("Guardar") }
                    }
                }
            }

            // Sesión
            item {
                OutlinedButton(
                    onClick  = {
                        vm.cerrarSesion()
                        scope.launch {
                            snackbarState.showSnackbar("Sesión cerrada — nombre y token eliminados")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors   = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Logout, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Cerrar sesión")
                }
            }
        }
    }
}
