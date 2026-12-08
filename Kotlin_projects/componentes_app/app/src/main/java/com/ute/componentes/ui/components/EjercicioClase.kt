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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

// Ejercicio: cálculo del descuento de una compra

@Composable
fun Calculadora() {

    var PrecioProducto by remember { mutableStateOf("") }
    var Cantidad by remember { mutableStateOf("") }
    var TipoCLiente by remember { mutableStateOf("") }

    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Calculadora de descuento en una compra",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = PrecioProducto,
            onValueChange = { PrecioProducto = it },
            label = { Text("Precio Producto") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = Cantidad,
            onValueChange = { Cantidad = it },
            label = { Text("Cantidad de Productos") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = TipoCLiente,
            onValueChange = { TipoCLiente = it },
            label = { Text("Tipo Cliente (1, 2 o 3)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {

                val pProducto = PrecioProducto.toDoubleOrNull()
                val cantidad = Cantidad.toIntOrNull()
                val tCliente = TipoCLiente.toIntOrNull()

                if (pProducto != null && cantidad != null &&
                    tCliente != null && pProducto > 0 &&
                    cantidad > 0 && tCliente in 1..3
                ) {

                    val totalCompra = pProducto * cantidad
                    var descuento = 0.00

                    if (tCliente == 1) {
                        descuento = 0.00
                    } else if (tCliente == 2) {
                        descuento = totalCompra * 0.05
                    } else if (tCliente == 3) {
                        descuento = totalCompra * 0.15
                    }

                    var subTotal = totalCompra - descuento

                    if (subTotal > 200) {
                        descuento += totalCompra * 0.05
                    }

                    subTotal = totalCompra - descuento

                    resultado = "Total compra: $${"%.2f".format(totalCompra)}\n" +
                            "Descuento: $${"%.2f".format(descuento)}\n" +
                            "Total a pagar: $${"%.2f".format(subTotal)}"

                } else {
                    resultado = "Ingrese valores válidos y un tipo de cliente entre 1 y 3"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular descuento")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = resultado,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}