package com.gualotuna.shopapp.presentation.ui.auth

import com.gualotuna.shopapp.domain.model.LoggedUser

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val user: LoggedUser) : AuthUiState
    data class Error(
        val message: String,
        val fieldErrors: Map<String, List<String>> = emptyMap(),
    ) : AuthUiState
}
