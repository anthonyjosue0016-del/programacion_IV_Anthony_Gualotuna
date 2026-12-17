package com.gualotuna.shopapp.di

import com.gualotuna.shopapp.data.repository.AuthRepositoryImpl
import com.gualotuna.shopapp.data.repository.CategoryRepositoryImpl
import com.gualotuna.shopapp.data.repository.OrderRepositoryImpl
import com.gualotuna.shopapp.data.repository.ProductRepositoryImpl
import com.gualotuna.shopapp.domain.repository.AuthRepository
import com.gualotuna.shopapp.domain.repository.CategoryRepository
import com.gualotuna.shopapp.domain.repository.OrderRepository
import com.gualotuna.shopapp.domain.repository.ProductRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository
}
