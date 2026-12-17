package com.gualotuna.shopapp.data.repository

import com.gualotuna.shopapp.data.remote.parseApiError
import kotlinx.coroutines.CancellationException
import retrofit2.Response

internal fun <T : Any> Response<T>.requireBody(): T {
    if (!isSuccessful) throw parseApiError(code(), errorBody())
    return checkNotNull(body()) { "ShopAPI devolvió una respuesta vacía." }
}

internal inline fun <T> request(block: () -> T): Result<T> =
    runCatching(block).onFailure { if (it is CancellationException) throw it }
