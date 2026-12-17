package com.gualotuna.shopapp.data.repository

import android.util.Log
import com.gualotuna.shopapp.BuildConfig
import com.gualotuna.shopapp.data.local.TokenDataStore
import com.gualotuna.shopapp.data.remote.api.AuthApi
import com.gualotuna.shopapp.data.remote.dto.AuthResponseDto
import com.gualotuna.shopapp.data.remote.dto.LoginRequest
import com.gualotuna.shopapp.data.remote.dto.LogoutRequest
import com.gualotuna.shopapp.data.remote.dto.RegisterRequest
import com.gualotuna.shopapp.data.remote.parseApiError
import com.gualotuna.shopapp.domain.model.LoggedUser
import com.gualotuna.shopapp.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenDataStore: TokenDataStore,
) : AuthRepository {
    override suspend fun login(username: String, password: String): Result<LoggedUser> =
        authenticate("login") { api.login(LoginRequest(username, password)) }

    override suspend fun register(
        username: String,
        email: String,
        password: String,
        password2: String,
    ): Result<LoggedUser> = authenticate("register") {
        api.register(RegisterRequest(username, email, password, password2))
    }

    private suspend fun authenticate(
        operation: String,
        request: suspend () -> Response<AuthResponseDto>,
    ): Result<LoggedUser> = runCatching {
        val response = request()
        if (BuildConfig.DEBUG) Log.d("AuthRepo", "$operation HTTP ${response.code()}")
        if (!response.isSuccessful) throw parseApiError(response.code(), response.errorBody())

        val body = checkNotNull(response.body()) { "ShopAPI devolvió una respuesta vacía." }
        check(!body.access.isNullOrBlank() && !body.refresh.isNullOrBlank() && !body.username.isNullOrBlank()) {
            "ShopAPI devolvió una sesión incompleta."
        }
        val user = LoggedUser(body.userId, body.username, body.email, body.isStaff)
        tokenDataStore.saveSession(body.access, body.refresh, user)
        user
    }.onFailure {
        if (it is CancellationException) throw it
        if (BuildConfig.DEBUG) Log.d("AuthRepo", "$operation falló (${it.javaClass.simpleName})")
    }

    override suspend fun logout(): Result<Unit> = runCatching {
        try {
            val refresh = tokenDataStore.getRefreshToken()
            if (!refresh.isNullOrBlank()) {
                api.logout(LogoutRequest(refresh)).errorBody()?.close()
            }
        } catch (_: IOException) {
            // Aunque ShopAPI esté sin conexión, la sesión local debe cerrarse.
        } finally {
            tokenDataStore.clearSession()
        }
    }.onFailure { if (it is CancellationException) throw it }

    override suspend fun getStoredUser(): TokenDataStore.UserSnapshot? =
        tokenDataStore.userSnapshot.first()

    override suspend fun isLoggedIn(): Boolean = tokenDataStore.isLoggedIn.first()
}
