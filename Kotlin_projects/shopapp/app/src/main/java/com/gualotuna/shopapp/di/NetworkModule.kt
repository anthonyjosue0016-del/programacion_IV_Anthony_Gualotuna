package com.gualotuna.shopapp.di

import com.gualotuna.shopapp.BuildConfig
import com.gualotuna.shopapp.data.remote.api.AuthApi
import com.gualotuna.shopapp.data.remote.api.CategoryApi
import com.gualotuna.shopapp.data.remote.api.OrderApi
import com.gualotuna.shopapp.data.remote.api.ProductApi
import com.gualotuna.shopapp.data.remote.api.UserApi
import com.gualotuna.shopapp.data.remote.interceptor.AuthInterceptor
import com.gualotuna.shopapp.data.remote.interceptor.BearerTokenInterceptor
import com.gualotuna.shopapp.data.repository.CategoryRepositoryImpl
import com.gualotuna.shopapp.domain.repository.CategoryRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(
        bearer: BearerTokenInterceptor,
        authenticator: AuthInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(bearer)
        .authenticator(authenticator)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides
    fun provideCategoryApi(retrofit: Retrofit): CategoryApi = retrofit.create(CategoryApi::class.java)

    @Provides
    fun provideProductApi(retrofit: Retrofit): ProductApi = retrofit.create(ProductApi::class.java)

    @Provides
    fun provideOrderApi(retrofit: Retrofit): OrderApi = retrofit.create(OrderApi::class.java)

    @Provides
    fun provideUserApi(retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)

    @Provides
    fun provideCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository = impl
}
