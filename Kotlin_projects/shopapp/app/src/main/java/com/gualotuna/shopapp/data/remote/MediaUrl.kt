package com.gualotuna.shopapp.data.remote

import com.gualotuna.shopapp.BuildConfig

// ShopAPI sirve /media desde el origen, fuera de /api/.
fun resolveMediaUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null
    if (path.startsWith("http://", true) || path.startsWith("https://", true)) return path

    val origin = BuildConfig.API_BASE_URL.trimEnd('/').removeSuffix("/api")
    return origin + "/" + path.trimStart('/')
}
