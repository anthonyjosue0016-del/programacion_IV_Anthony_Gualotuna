package com.ute.techdash.ui.notificaciones

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.ute.techdash.notificaciones.NotificacionesHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaNotificacionesLocales() {
    val context = LocalContext.current
    var permisoNotif by remember { mutableStateOf(
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        else true
    )}
    var progreso by remember { mutableStateOf(0) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permisoNotif = it }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Notificaciones locales",
            fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        LazyColumn(
            modifier        = Modifier.padding(padding).fillMaxSize(),
            contentPadding  = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Permiso
            if (!permisoNotif) {
                item {
                    ElevatedCard(
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text("Permiso de notificaciones requerido",
                                color = MaterialTheme.colorScheme.onErrorContainer)
                            Button(onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                                    launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            }) { Text("Conceder") }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick  = {
                        NotificacionesHelper.simple(
                            context, 1,
                            "¡Hola desde Kotlin!",
                            "Esta es una notificación simple."
                        )
                    },
                    enabled  = permisoNotif,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Notificación simple") }
            }

            item {
                Button(
                    onClick  = {
                        NotificacionesHelper.expandible(
                            context, 2,
                            "Resumen largo",
                            "Toca para expandir...",
                            "Este es el texto completo de la notificación. " +
                            "Puede contener varios párrafos y mucha información detallada " +
                            "que no cabe en una sola línea de la barra de notificaciones."
                        )
                    },
                    enabled  = permisoNotif,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Notificación expandible") }
            }

            item {
                Button(
                    onClick  = {
                        NotificacionesHelper.conBotones(
                            context, 3,
                            "Recordatorio de tarea",
                            "¿Completaste 'Revisar el código'?",
                            tareaId = 42
                        )
                    },
                    enabled  = permisoNotif,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Notificación con botones") }
            }

            item {
                Column {
                    Text("Progreso: $progreso%",
                        style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(8.dp))
                    Slider(
                        value         = progreso.toFloat(),
                        onValueChange = {
                            progreso = it.toInt()
                            NotificacionesHelper.conProgreso(
                                context, 4,
                                "Descargando archivo...",
                                progreso,
                                completa = progreso >= 100
                            )
                        },
                        valueRange = 0f..100f,
                        modifier   = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
