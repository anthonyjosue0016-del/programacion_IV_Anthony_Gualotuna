package com.gualotuna.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gualotuna.shopapp.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class CartItem(val product: Product, val quantity: Int)

@HiltViewModel
class CartViewModel @Inject constructor() : ViewModel() {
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
        if (quantity <= 0) return removeItem(productId)
        _items.update { list ->
            list.map {
                if (it.product.id == productId) it.copy(quantity = minOf(quantity, it.product.stock)) else it
            }
        }
    }

    fun removeItem(productId: Int) {
        _items.update { list -> list.filterNot { it.product.id == productId } }
    }

    fun clearCart() {
        _items.value = emptyList()
    }
}
