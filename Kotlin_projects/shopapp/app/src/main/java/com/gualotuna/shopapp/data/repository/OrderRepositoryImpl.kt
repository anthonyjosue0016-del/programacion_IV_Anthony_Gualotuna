package com.gualotuna.shopapp.data.repository

import com.gualotuna.shopapp.data.remote.api.OrderApi
import com.gualotuna.shopapp.data.remote.dto.AddItemRequestDto
import com.gualotuna.shopapp.data.remote.dto.UpdateStatusRequestDto
import com.gualotuna.shopapp.data.remote.dto.toDomain
import com.gualotuna.shopapp.domain.model.Order
import com.gualotuna.shopapp.domain.model.OrderStatus
import com.gualotuna.shopapp.domain.repository.OrderRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val api: OrderApi,
) : OrderRepository {
    override suspend fun getOrders(page: Int?, status: String?): Result<Pair<List<Order>, Int>> = request {
        val result = api.getOrders(page, status).requireBody()
        result.results.map { it.toDomain() } to result.count
    }

    override suspend fun getOrder(id: Int): Result<Order> = request {
        api.getOrder(id).requireBody().toDomain()
    }

    override suspend fun createOrder(): Result<Order> = request {
        api.createOrder().requireBody().toDomain()
    }

    override suspend fun addItem(orderId: Int, productId: Int, quantity: Int): Result<Order> = request {
        api.addItem(orderId, AddItemRequestDto(productId, quantity)).requireBody().toDomain()
    }

    override suspend fun confirmOrder(orderId: Int): Result<Order> = request {
        api.confirmOrder(orderId).requireBody().toDomain()
    }

    override suspend fun updateStatus(orderId: Int, status: OrderStatus): Result<Order> = request {
        api.updateStatus(orderId, UpdateStatusRequestDto(status.value)).requireBody().toDomain()
    }

    override suspend fun getStats(): Result<Map<String, Any>> = request {
        val stats = api.getStats().requireBody()
        mapOf(
            "total_orders" to stats.totalOrders,
            "total_revenue" to stats.totalRevenue,
            "by_status" to stats.byStatus,
        )
    }
}
