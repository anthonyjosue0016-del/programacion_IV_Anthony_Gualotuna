package com.gualotuna.shopapp.data.remote.api

import com.gualotuna.shopapp.data.remote.dto.AuthResponseDto
import com.gualotuna.shopapp.data.remote.dto.LoginRequest
import com.gualotuna.shopapp.data.remote.dto.LogoutRequest
import com.gualotuna.shopapp.data.remote.dto.RegisterRequest
import com.gualotuna.shopapp.data.remote.dto.TokenRefreshRequest
import com.gualotuna.shopapp.data.remote.dto.TokenRefreshResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login/")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponseDto>

    @POST("auth/register/")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponseDto>

    @POST("auth/token/refresh/")
    suspend fun refreshToken(@Body body: TokenRefreshRequest): Response<TokenRefreshResponseDto>

    @POST("auth/logout/")
    suspend fun logout(@Body body: LogoutRequest): Response<Unit>
}
