package com.gualotuna.shopapp.data.remote.api

import com.gualotuna.shopapp.data.remote.dto.CategoryDto
import com.gualotuna.shopapp.data.remote.dto.CategoryRequestDto
import com.gualotuna.shopapp.data.remote.dto.CategoryStatsDto
import com.gualotuna.shopapp.data.remote.dto.PaginatedDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CategoryApi {
    @GET("categories/")
    suspend fun getCategories(@Query("page") page: Int = 1): Response<PaginatedDto<CategoryDto>>

    @GET("categories/{id}/")
    suspend fun getCategory(@Path("id") id: Int): Response<CategoryDto>

    @POST("categories/")
    suspend fun createCategory(@Body body: CategoryRequestDto): Response<CategoryDto>

    @PATCH("categories/{id}/")
    suspend fun updateCategory(
        @Path("id") id: Int,
        @Body body: CategoryRequestDto,
    ): Response<CategoryDto>

    @DELETE("categories/{id}/")
    suspend fun deleteCategory(@Path("id") id: Int): Response<Unit>

    @GET("categories/stats/")
    suspend fun getStats(): Response<CategoryStatsDto>
}
