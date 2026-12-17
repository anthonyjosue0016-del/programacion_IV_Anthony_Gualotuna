package com.gualotuna.shopapp.data.remote.interceptor

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.gualotuna.shopapp.BuildConfig
import com.gualotuna.shopapp.data.local.TokenDataStore
import com.gualotuna.shopapp.data.remote.dto.TokenRefreshRequest
import com.gualotuna.shopapp.data.remote.dto.TokenRefreshResponseDto
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore,
) : Authenticator {
    // Cliente independiente para evitar que el propio refresh dispare otro refresh.
    private val client = OkHttpClient()
    private val gson = Gson()

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        val original = response.request
        if (original.header("X-Retry") != null || "auth" in original.url.pathSegments) return null
        val bearer = original.header("Authorization") ?: return null
        val access = runBlocking { tokenDataStore.getAccessToken() } ?: return null

        // Otra solicitud puede haber renovado el par mientras esta esperaba.
        val newAccess = if (bearer != "Bearer $access") {
            access
        } else {
            val refresh = runBlocking { tokenDataStore.getRefreshToken() }
            if (refresh.isNullOrBlank()) return null
            renewAccess(refresh) ?: return null
        }

        return original.newBuilder()
            .header("Authorization", "Bearer $newAccess")
            .header("X-Retry", "true")
            .build()
    }

    private fun renewAccess(refresh: String): String? {
        val body = gson.toJson(TokenRefreshRequest(refresh))
        val request = Request.Builder()
            .url("${BuildConfig.API_BASE_URL}auth/token/refresh/")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        val tokens = try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    runBlocking {
                        if (tokenDataStore.getRefreshToken() == refresh) tokenDataStore.clearSession()
                    }
                    return null
                }
                val json = response.body?.string() ?: return null
                gson.fromJson(json, TokenRefreshResponseDto::class.java)
            }
        } catch (_: IOException) {
            return null
        } catch (_: JsonParseException) {
            return null
        }

        if (tokens?.access.isNullOrBlank()) return null
        return runBlocking {
            if (tokenDataStore.getRefreshToken() != refresh) return@runBlocking null
            // ShopAPI invalida el refresh anterior al emitir el nuevo par.
            if (tokens.refresh.isNullOrBlank()) {
                tokenDataStore.saveAccessToken(tokens.access)
            } else {
                tokenDataStore.saveTokens(tokens.access, tokens.refresh)
            }
            tokens.access
        }
    }
}

class BearerTokenInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val access = runBlocking { tokenDataStore.getAccessToken() }
        if (access.isNullOrBlank()) return chain.proceed(request)

        return chain.proceed(
            request.newBuilder()
                .header("Authorization", "Bearer $access")
                .build(),
        )
    }
}
