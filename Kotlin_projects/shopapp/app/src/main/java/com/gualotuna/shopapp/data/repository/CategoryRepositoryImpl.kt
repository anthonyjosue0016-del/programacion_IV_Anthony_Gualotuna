package com.gualotuna.shopapp.data.repository

import com.gualotuna.shopapp.data.remote.api.CategoryApi
import com.gualotuna.shopapp.data.remote.dto.toDomain
import com.gualotuna.shopapp.data.remote.dto.toRequest
import com.gualotuna.shopapp.data.remote.parseApiError
import com.gualotuna.shopapp.domain.model.Category
import com.gualotuna.shopapp.domain.model.CategoryPayload
import com.gualotuna.shopapp.domain.repository.CategoryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val api: CategoryApi,
) : CategoryRepository {
    override suspend fun getCategories(): Result<List<Category>> = request {
        val categories = mutableMapOf<Int, Category>()
        var page = 1
        while (true) {
            val result = api.getCategories(page++).requireBody()
            val previousSize = categories.size
            result.results.forEach { categories[it.id] = it.toDomain() }
            if (result.next == null || categories.size == previousSize || categories.size >= result.count) break
        }
        categories.values.toList()
    }

    override suspend fun getCategory(id: Int): Result<Category> = request {
        api.getCategory(id).requireBody().toDomain()
    }

    override suspend fun createCategory(payload: CategoryPayload): Result<Category> = request {
        api.createCategory(payload.toRequest()).requireBody().toDomain()
    }

    override suspend fun updateCategory(id: Int, payload: CategoryPayload): Result<Category> = request {
        api.updateCategory(id, payload.toRequest()).requireBody().toDomain()
    }

    override suspend fun deleteCategory(id: Int): Result<Unit> = request {
        val response = api.deleteCategory(id)
        if (!response.isSuccessful) throw parseApiError(response.code(), response.errorBody())
    }
}
