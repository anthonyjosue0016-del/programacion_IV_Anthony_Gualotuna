package com.gualotuna.shopapp.data.repository

import com.gualotuna.shopapp.data.remote.api.CategoryApi
import com.gualotuna.shopapp.data.remote.dto.toDomain
import com.gualotuna.shopapp.data.remote.parseApiError
import com.gualotuna.shopapp.domain.model.Category
import com.gualotuna.shopapp.domain.repository.CategoryRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val api: CategoryApi,
) : CategoryRepository {
    override suspend fun getCategories(): Result<List<Category>> = try {
        val response = api.getCategories()
        if (!response.isSuccessful) throw parseApiError(response.code(), response.errorBody())
        val page = checkNotNull(response.body()) { "ShopAPI devolvió una respuesta vacía." }
        Result.success(page.results.map { it.toDomain() })
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
