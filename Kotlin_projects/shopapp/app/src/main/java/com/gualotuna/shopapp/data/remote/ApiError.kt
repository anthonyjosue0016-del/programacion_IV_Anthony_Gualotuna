package com.gualotuna.shopapp.data.remote

import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import okhttp3.ResponseBody
import java.io.IOException

data class ApiError(
    val status: Int,
    override val message: String,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
) : Exception(message)

fun parseApiError(status: Int, body: ResponseBody?): ApiError {
    val raw = try {
        body?.string()
    } catch (_: IOException) {
        null
    }
    if (raw.isNullOrBlank()) return ApiError(status, mensajeGenerico(status))

    val json = try {
        JsonParser.parseString(raw).takeIf { it.isJsonObject }?.asJsonObject
    } catch (_: JsonParseException) {
        null
    } ?: return ApiError(status, mensajeGenerico(status))

    for (key in listOf("detail", "error")) {
        val message = json.get(key)?.takeIf { it.isJsonPrimitive }?.asString
        if (!message.isNullOrBlank()) return ApiError(status, message)
    }

    val fieldErrors = mutableMapOf<String, List<String>>()
    for ((field, value) in json.entrySet()) {
        if (!value.isJsonArray) continue
        val messages = value.asJsonArray.mapNotNull {
            it.takeIf { element -> element.isJsonPrimitive }?.asString?.takeIf(String::isNotBlank)
        }
        if (messages.isNotEmpty()) fieldErrors[field] = messages
    }

    val message = fieldErrors.values.firstOrNull()?.first() ?: mensajeGenerico(status)
    return ApiError(status, message, fieldErrors)
}

private fun mensajeGenerico(status: Int) = when (status) {
    401 -> "Tu sesión expiró. Inicia sesión de nuevo."
    403 -> "No tienes permiso para realizar esta acción."
    404 -> "No se encontró lo que buscabas."
    in 500..599 -> "El servidor tuvo un problema. Intenta más tarde."
    else -> "Ocurrió un error inesperado ($status)."
}
