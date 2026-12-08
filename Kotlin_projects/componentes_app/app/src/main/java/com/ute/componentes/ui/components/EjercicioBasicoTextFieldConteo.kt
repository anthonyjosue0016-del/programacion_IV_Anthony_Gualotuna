package com.ute.componentes.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType


@Composable
fun EjercicioBasicoTextFieldConteo() {
    var limiteTexto by remember { mutableStateOf("") }
    val limite = limiteTexto.toIntOrNull() ?: 0

    // El ciclo recorre 1..limite y clasifica cada número con un condicional.
    // Como es un cálculo rápido, se recalcula en cada recomposición sin
    // necesidad de remember.
    var pares = 0
    var impares = 0
    for (numero in 1..limite) {
        if (numero % 2 == 0) pares++ else impares++
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Contar pares e impares", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = limiteTexto,
            onValueChange = { limiteTexto = it },
            label = { Text("Contar desde 1 hasta...") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Condicional: si el usuario no escribió un número válido o positivo,
        // mostramos un mensaje en vez del conteo
        if (limite <= 0) {
            Text(
                text  = "Escribe un número mayor a 0",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            Text("Entre 1 y $limite hay: $pares pares, $impares impares")
        }
    }
}