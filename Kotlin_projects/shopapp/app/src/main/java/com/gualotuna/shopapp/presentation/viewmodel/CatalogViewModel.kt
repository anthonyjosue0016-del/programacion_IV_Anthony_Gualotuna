package com.gualotuna.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gualotuna.shopapp.domain.model.Category
import com.gualotuna.shopapp.domain.model.Product
import com.gualotuna.shopapp.domain.model.ProductFilters
import com.gualotuna.shopapp.domain.repository.CategoryRepository
import com.gualotuna.shopapp.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CatalogUiState(
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val total: Int = 0,
    val hasMore: Boolean = false,
    val search: String = "",
    val selectedCategory: Int? = null,
    val ordering: String = "",
    val page: Int = 1,
)

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()
    private var productsJob: Job? = null

    init {
        loadCategories()
        load()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories().onSuccess { categories ->
                _state.update { it.copy(categories = categories.filter { cat -> cat.isActive }) }
            }
        }
    }

    fun load(reset: Boolean = true) = fetchProducts(reset, debounce = false)

    private fun fetchProducts(reset: Boolean, debounce: Boolean) {
        val current = state.value
        if (!reset && (current.isLoading || current.isLoadingMore || !current.hasMore)) return

        // Un cambio de filtro invalida tanto la búsqueda pendiente como la página en curso.
        productsJob?.cancel()
        val page = if (reset) 1 else current.page
        _state.update {
            it.copy(
                products = if (reset) emptyList() else it.products,
                total = if (reset) 0 else it.total,
                hasMore = !reset && it.hasMore,
                isLoading = reset,
                isLoadingMore = !reset,
                error = null,
                page = page,
            )
        }
        productsJob = viewModelScope.launch {
            if (debounce) delay(400)
            val filters = ProductFilters(
                search = current.search.trim().ifBlank { null },
                category = current.selectedCategory,
                ordering = current.ordering.ifBlank { null },
                isActive = true,
                page = page,
                pageSize = 12,
            )
            productRepository.getProducts(filters)
                .onSuccess { (products, total) ->
                    val list = if (reset) products else (current.products + products).distinctBy { it.id }
                    _state.update {
                        it.copy(
                            products = list,
                            total = total,
                            hasMore = list.size < total && products.isNotEmpty() &&
                                (reset || list.size > current.products.size),
                            isLoading = false,
                            isLoadingMore = false,
                            page = page + 1,
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = error.message ?: "No se pudieron cargar los productos.",
                        )
                    }
                }
        }
    }

    fun setSearch(query: String) {
        _state.update { it.copy(search = query) }
        fetchProducts(reset = true, debounce = true)
    }

    fun setCategory(id: Int?, clearSearch: Boolean = false) {
        _state.update { it.copy(selectedCategory = id, search = if (clearSearch) "" else it.search) }
        load()
    }

    fun setOrdering(ordering: String) {
        _state.update { it.copy(ordering = ordering) }
        load()
    }

    fun loadMore() = load(reset = false)

    fun refresh() {
        loadCategories()
        load()
    }
}
