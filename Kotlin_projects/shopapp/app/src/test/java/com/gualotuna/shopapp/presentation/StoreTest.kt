package com.gualotuna.shopapp.presentation

import com.gualotuna.shopapp.domain.model.*
import com.gualotuna.shopapp.domain.repository.CategoryRepository
import com.gualotuna.shopapp.domain.repository.OrderRepository
import com.gualotuna.shopapp.domain.repository.ProductRepository
import com.gualotuna.shopapp.presentation.navigation.Screen
import com.gualotuna.shopapp.presentation.navigation.redirectFor
import com.gualotuna.shopapp.presentation.navigation.sessionDestination
import com.gualotuna.shopapp.presentation.viewmodel.CartViewModel
import com.gualotuna.shopapp.presentation.viewmodel.CheckoutState
import com.gualotuna.shopapp.presentation.viewmodel.CatalogViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StoreTest {
    private val products = Products()
    private val laptop = Product(
        1, "Laptop", "", 100.0, 115.0, 3, true, true, null, 5, "Tecnología", "", "",
    )

    @Before fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun sessionRoutesAndGuards() {
        assertEquals(Screen.Login, sessionDestination(null))
        assertEquals(Screen.Home, sessionDestination(false))
        assertEquals(Screen.AdminDashboard, sessionDestination(true))
        assertNull(redirectFor(Screen.Home.route, null))
        assertNull(redirectFor(Screen.Catalog.route, null))
        assertEquals(Screen.Login, redirectFor(Screen.Orders.route, null))
        assertEquals(Screen.Login, redirectFor(Screen.Profile.route, null))
        assertNull(redirectFor(Screen.Orders.route, false))
        assertEquals(Screen.Login, redirectFor(Screen.AdminDashboard.route, null))
        assertEquals(Screen.Home, redirectFor(Screen.AdminDashboard.route, false))
        assertNull(redirectFor(Screen.AdminDashboard.route, true))
    }

    @Test fun searchWaitsForLastKeystrokeAndCombinesFilters() = runTest {
        val catalog = CatalogViewModel(products, Categories())
        runCurrent()
        assertEquals(listOf(5), catalog.state.value.categories.map { it.id })
        catalog.setCategory(5)
        catalog.setOrdering("-price")
        catalog.setSearch("lap")
        advanceTimeBy(300)
        catalog.setSearch("laptop")
        advanceTimeBy(399)
        runCurrent()
        assertEquals(1, products.requests.size)
        advanceTimeBy(1)
        runCurrent()
        assertEquals(2, products.requests.size)
        assertEquals(
            ProductFilters(search = "laptop", category = 5, isActive = true, ordering = "-price"),
            products.requests.last(),
        )
        catalog.setCategory(6, clearSearch = true)
        runCurrent()
        assertNull(products.requests.last().search)
        assertEquals(6, products.requests.last().category)
    }

    @Test fun paginationSkipsDuplicatesAndResetsOnFilterChange() = runTest {
        products.result = Result.success(listOf(laptop) to 2)
        val catalog = CatalogViewModel(products, Categories())
        runCurrent()
        assertTrue(catalog.state.value.hasMore)
        products.result = Result.success(listOf(laptop, laptop.copy(id = 2)) to 2)
        catalog.loadMore()
        catalog.loadMore()
        runCurrent()
        catalog.loadMore()
        runCurrent()
        assertEquals(listOf(1, 2), products.requests.map { it.page })
        assertEquals(listOf(1, 2), catalog.state.value.products.map { it.id })
        assertFalse(catalog.state.value.hasMore)
        catalog.setOrdering("-price")
        runCurrent()
        assertEquals(1, products.requests.last().page)
    }

    @Test fun retryKeepsFiltersAfterFailure() = runTest {
        val catalog = CatalogViewModel(products, Categories())
        products.result = Result.failure(IllegalStateException("Sin conexión"))
        catalog.setCategory(5)
        runCurrent()
        assertEquals("Sin conexión", catalog.state.value.error)
        products.result = Result.success(listOf(laptop) to 1)
        catalog.refresh()
        runCurrent()
        assertNull(catalog.state.value.error)
        assertEquals(5, products.requests.last().category)
        assertEquals(listOf(laptop), catalog.state.value.products)
    }

    @Test fun cartCountsUnitsAndRespectsStock() = runTest {
        val cart = CartViewModel(Orders())
        cart.addItem(laptop)
        cart.addItem(laptop, 10)
        cart.addItem(laptop.copy(id = 2, stock = 0, inStock = false))
        runCurrent()
        assertEquals(1, cart.items.value.size)
        assertEquals(3, cart.totalItems.value)
        assertEquals(300.0, cart.subtotal.value, 0.001)
        assertEquals(345.0, cart.totalWithTax.value, 0.001)
        cart.updateQuantity(1, 2)
        cart.addItem(laptop.copy(id = 3), 1)
        cart.removeItem(1)
        runCurrent()
        assertEquals(1, cart.totalItems.value)
        cart.clearCart()
        runCurrent()
        assertEquals(0, cart.totalItems.value)
    }

    @Test fun checkoutCreatesOneOrderAddsEveryItemAndConfirms() = runTest {
        val orders = Orders()
        val cart = CartViewModel(orders)
        cart.addItem(laptop, 2)
        cart.addItem(laptop.copy(id = 4))
        cart.checkout()
        cart.checkout()
        assertEquals(CheckoutState.Loading, cart.checkoutState.value)
        runCurrent()
        assertEquals(listOf("create", "add 7 1 2", "add 7 4 1", "confirm 7"), orders.calls)
        assertEquals(CheckoutState.Success(7), cart.checkoutState.value)
        assertTrue(cart.items.value.isEmpty())
        cart.resetCheckout()
        assertEquals(CheckoutState.Idle, cart.checkoutState.value)
    }

    @Test fun emptyOrFailedCheckoutDoesNotLoseItems() = runTest {
        val orders = Orders(failAdd = true)
        val cart = CartViewModel(orders)
        cart.checkout()
        runCurrent()
        assertTrue(orders.calls.isEmpty())
        assertTrue(cart.checkoutState.value is CheckoutState.Error)
        cart.addItem(laptop)
        cart.checkout()
        runCurrent()
        assertEquals(listOf("create", "add 7 1 1"), orders.calls)
        assertTrue(cart.checkoutState.value is CheckoutState.Error)
        assertEquals(laptop, cart.items.value.single().product)
    }

    private class Orders(private val failAdd: Boolean = false) : OrderRepository {
        val calls = mutableListOf<String>()
        private val order = Order(7, "test", OrderStatus.PENDING, 0.0, 0, emptyList(), "", "")

        override suspend fun createOrder(): Result<Order> {
            calls += "create"
            return Result.success(order)
        }

        override suspend fun addItem(orderId: Int, productId: Int, quantity: Int): Result<Order> {
            calls += "add $orderId $productId $quantity"
            return if (failAdd) Result.failure(IllegalStateException("Sin stock")) else Result.success(order)
        }

        override suspend fun confirmOrder(orderId: Int): Result<Order> {
            calls += "confirm $orderId"
            return Result.success(order.copy(status = OrderStatus.CONFIRMED))
        }

        override suspend fun getOrders(page: Int?, status: String?) = error("unused")
        override suspend fun getOrder(id: Int) = error("unused")
        override suspend fun updateStatus(orderId: Int, status: OrderStatus) = error("unused")
        override suspend fun getStats() = error("unused")
    }

    private class Categories : CategoryRepository {
        override suspend fun getCategories() = Result.success(
            listOf(
                Category(5, "Tecnología", "", "", true, 2, ""),
                Category(9, "Oculta", "", "", false, 0, ""),
            ),
        )
        override suspend fun getCategory(id: Int) = error("unused")
        override suspend fun createCategory(payload: CategoryPayload) = error("unused")
        override suspend fun updateCategory(id: Int, payload: CategoryPayload) = error("unused")
        override suspend fun deleteCategory(id: Int) = error("unused")
    }

    private class Products : ProductRepository {
        val requests = mutableListOf<ProductFilters>()
        var result = Result.success(emptyList<Product>() to 0)
        override suspend fun getProducts(filters: ProductFilters): Result<Pair<List<Product>, Int>> {
            requests += filters
            return result
        }
        override suspend fun getProduct(id: Int) = error("unused")
        override suspend fun createProduct(payload: ProductPayload) = error("unused")
        override suspend fun updateProduct(id: Int, payload: ProductPayload) = error("unused")
        override suspend fun deleteProduct(id: Int) = error("unused")
        override suspend fun restock(id: Int, quantity: Int) = error("unused")
        override suspend fun getStats() = error("unused")
    }
}
