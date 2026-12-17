package com.gualotuna.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gualotuna.shopapp.domain.model.Product
import com.gualotuna.shopapp.domain.model.OrderStatus
import com.gualotuna.shopapp.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartItem(val product: Product, val quantity: Int)

sealed interface CheckoutState {
    data object Idle : CheckoutState
    data object Loading : CheckoutState
    data class Success(val orderId: Int) : CheckoutState
    data class Error(val message: String) : CheckoutState
}

@HiltViewModel
class CartViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
) : ViewModel() {
    private val _checkoutState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState.asStateFlow()
    private var checkoutJob: Job? = null
    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    val totalItems: StateFlow<Int> = items
        .map { list -> list.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val subtotal: StateFlow<Double> = items
        .map { list -> list.sumOf { it.product.price * it.quantity } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val totalWithTax: StateFlow<Double> = items
        .map { list -> list.sumOf { it.product.priceWithTax * it.quantity } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    fun addItem(product: Product, quantity: Int = 1) {
        if (_checkoutState.value == CheckoutState.Loading) return
        if (quantity <= 0 || !product.inStock || product.stock <= 0) return
        _items.update { list ->
            if (list.none { it.product.id == product.id }) {
                list + CartItem(product, minOf(quantity, product.stock))
            } else {
                list.map {
                    if (it.product.id == product.id) {
                        CartItem(product, minOf(it.quantity.toLong() + quantity, product.stock.toLong()).toInt())
                    } else it
                }
            }
        }
    }

    fun updateQuantity(productId: Int, quantity: Int) {
        if (_checkoutState.value == CheckoutState.Loading) return
        if (quantity <= 0) return removeItem(productId)
        _items.update { list ->
            list.map {
                if (it.product.id == productId) it.copy(quantity = minOf(quantity, it.product.stock)) else it
            }
        }
    }

    fun removeItem(productId: Int) {
        if (_checkoutState.value == CheckoutState.Loading) return
        _items.update { list -> list.filterNot { it.product.id == productId } }
    }

    fun clearCart() {
        checkoutJob?.cancel()
        _items.value = emptyList()
        _checkoutState.value = CheckoutState.Idle
    }

    fun resetCheckout() {
        if (_checkoutState.value != CheckoutState.Loading) _checkoutState.value = CheckoutState.Idle
    }

    fun checkout() {
        if (_checkoutState.value == CheckoutState.Loading) return
        val currentItems = items.value
        if (currentItems.isEmpty()) {
            _checkoutState.value = CheckoutState.Error("El carrito está vacío")
            return
        }
        _checkoutState.value = CheckoutState.Loading
        checkoutJob = viewModelScope.launch {
            val order = orderRepository.createOrder().getOrElse {
                _checkoutState.value = CheckoutState.Error(it.message ?: "Error al crear el pedido")
                return@launch
            }
            for ((product, quantity) in currentItems) {
                orderRepository.addItem(order.id, product.id, quantity).getOrElse {
                    _checkoutState.value = CheckoutState.Error("Error al añadir ${product.name}")
                    return@launch
                }
            }
            val confirmed = orderRepository.confirmOrder(order.id).getOrElse {
                _checkoutState.value = CheckoutState.Error(it.message ?: "Error al confirmar el pedido")
                return@launch
            }
            if (confirmed.status != OrderStatus.CONFIRMED) {
                _checkoutState.value = CheckoutState.Error("ShopAPI no confirmó el pedido #${order.id}")
                return@launch
            }
            _items.value = emptyList()
            _checkoutState.value = CheckoutState.Success(confirmed.id)
        }
    }
}
