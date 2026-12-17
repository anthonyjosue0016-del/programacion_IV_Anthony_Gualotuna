package com.gualotuna.shopapp.domain.repository

import com.gualotuna.shopapp.domain.model.Category

interface CategoryRepository {
    suspend fun getCategories(): Result<List<Category>>
}
