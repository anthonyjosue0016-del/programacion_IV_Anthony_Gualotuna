package com.gualotuna.shopapp.data.repository

import com.gualotuna.shopapp.data.remote.api.ProductApi
import com.gualotuna.shopapp.data.remote.dto.RestockRequestDto
import com.gualotuna.shopapp.data.remote.dto.toDomain
import com.gualotuna.shopapp.data.remote.dto.toRequest
import com.gualotuna.shopapp.data.remote.parseApiError
import com.gualotuna.shopapp.domain.model.Product
import com.gualotuna.shopapp.domain.model.ProductFilters
import com.gualotuna.shopapp.domain.model.ProductPayload
import com.gualotuna.shopapp.domain.repository.ProductRepository
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApi,
) : ProductRepository {
    override suspend fun getProducts(filters: ProductFilters): Result<Pair<List<Product>, Int>> = request {
        val params = buildMap {
            filters.search?.let { put("search", it) }
            filters.category?.let { put("category", it.toString()) }
            filters.priceMin?.let { put("price_min", it.toString()) }
            filters.priceMax?.let { put("price_max", it.toString()) }
            filters.stockMin?.let { put("stock_min", it.toString()) }
            filters.isActive?.let { put("is_active", it.toString()) }
            filters.ordering?.let { put("ordering", it) }
            put("page", filters.page.toString())
            put("page_size", filters.pageSize.toString())
        }
        val page = api.getProducts(params).requireBody()
        page.results.map { it.toDomain() } to page.count
    }

    override suspend fun getProduct(id: Int): Result<Product> = request {
        api.getProduct(id).requireBody().toDomain()
    }

    override suspend fun createProduct(payload: ProductPayload): Result<Product> = request {
        api.createProduct(payload.toRequest()).requireBody().toDomain()
    }

    override suspend fun updateProduct(id: Int, payload: ProductPayload): Result<Product> = request {
        api.updateProduct(id, payload.toRequest()).requireBody().toDomain()
    }

    override suspend fun deleteProduct(id: Int): Result<Unit> = request {
        val response = api.deleteProduct(id)
        if (!response.isSuccessful) throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun restock(id: Int, quantity: Int): Result<Int> = request {
        api.restock(id, RestockRequestDto(quantity)).requireBody().newStock
    }

    override suspend fun getStats(): Result<Map<String, Any>> = request {
        val stats = api.getStats().requireBody()
        mapOf(
            "total_active" to stats.totalActive,
            "total_inactive" to stats.totalInactive,
            "avg_price" to (stats.avgPrice ?: 0.0),
            "total_stock" to (stats.totalStock ?: 0),
            "out_of_stock" to stats.outOfStock,
        )
    }

    private fun <T : Any> Response<T>.requireBody(): T {
        if (!isSuccessful) throw parseApiError(code(), errorBody())
        return checkNotNull(body()) { "ShopAPI devolvió una respuesta vacía." }
    }

    private inline fun <T> request(block: () -> T): Result<T> =
        runCatching(block).onFailure { if (it is CancellationException) throw it }
}
