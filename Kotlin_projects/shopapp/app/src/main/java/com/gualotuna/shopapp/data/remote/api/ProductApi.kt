package com.gualotuna.shopapp.data.remote.api

import com.gualotuna.shopapp.data.remote.dto.PaginatedDto
import com.gualotuna.shopapp.data.remote.dto.ProductDto
import com.gualotuna.shopapp.data.remote.dto.ProductRequestDto
import com.gualotuna.shopapp.data.remote.dto.ProductStatsDto
import com.gualotuna.shopapp.data.remote.dto.RestockRequestDto
import com.gualotuna.shopapp.data.remote.dto.RestockResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.QueryMap

interface ProductApi {
    @GET("products/")
    suspend fun getProducts(
        @QueryMap filters: Map<String, String>,
    ): Response<PaginatedDto<ProductDto>>

    @GET("products/{id}/")
    suspend fun getProduct(@Path("id") id: Int): Response<ProductDto>

    @GET("products/available/")
    suspend fun getAvailable(): Response<PaginatedDto<ProductDto>>

    @POST("products/")
    suspend fun createProduct(@Body body: ProductRequestDto): Response<ProductDto>

    @PATCH("products/{id}/")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Body body: ProductRequestDto,
    ): Response<ProductDto>

    @DELETE("products/{id}/")
    suspend fun deleteProduct(@Path("id") id: Int): Response<Unit>

    @POST("products/{id}/restock/")
    suspend fun restock(
        @Path("id") id: Int,
        @Body body: RestockRequestDto,
    ): Response<RestockResponseDto>

    @GET("products/stats/")
    suspend fun getStats(): Response<ProductStatsDto>
}
