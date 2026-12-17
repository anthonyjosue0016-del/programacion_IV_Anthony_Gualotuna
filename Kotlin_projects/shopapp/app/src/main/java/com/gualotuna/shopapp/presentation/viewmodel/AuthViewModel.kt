package com.gualotuna.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gualotuna.shopapp.data.local.TokenDataStore
import com.gualotuna.shopapp.data.remote.ApiError
import com.gualotuna.shopapp.domain.model.LoggedUser
import com.gualotuna.shopapp.domain.repository.AuthRepository
import com.gualotuna.shopapp.presentation.ui.auth.AuthUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenDataStore: TokenDataStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow<LoggedUser?>(null)
    val currentUser: StateFlow<LoggedUser?> = _currentUser.asStateFlow()

    val isAuthenticated: StateFlow<Boolean> = currentUser.map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val isStaff: StateFlow<Boolean> = currentUser.map { it?.isStaff == true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _isCheckingSession = MutableStateFlow(true)
    val isCheckingSession: StateFlow<Boolean> = _isCheckingSession.asStateFlow()

    init {
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            try {
                val user = authRepository.getStoredUser()
                if (user != null && authRepository.isLoggedIn()) {
                    _currentUser.value = LoggedUser(user.id, user.username, user.email, user.isStaff)
                }
            } catch (_: IOException) {
                _uiState.value = AuthUiState.Error("No se pudo recuperar la sesión.")
                return@launch
            } finally {
                _isCheckingSession.value = false
            }

            // El interceptor también puede borrar la sesión si ShopAPI rechaza el refresh.
            tokenDataStore.isLoggedIn.distinctUntilChanged().collect { loggedIn ->
                if (!loggedIn && _currentUser.value != null) resetSession()
            }
        }
    }

    fun login(username: String, password: String) = authenticate {
        authRepository.login(username.trim(), password)
    }

    fun register(username: String, email: String, password: String, password2: String) = authenticate {
        authRepository.register(username.trim(), email.trim(), password, password2)
    }

    private fun authenticate(request: suspend () -> Result<LoggedUser>) {
        if (_uiState.value is AuthUiState.Loading) return
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            request().onSuccess { user ->
                _currentUser.value = user
                _uiState.value = AuthUiState.Success(user)
            }.onFailure { error ->
                _uiState.value = when (error) {
                    is ApiError -> AuthUiState.Error(error.message, error.fieldErrors)
                    is IOException -> AuthUiState.Error("No se pudo conectar con ShopAPI. Inténtalo de nuevo.")
                    else -> AuthUiState.Error("No se pudo completar la autenticación.")
                }
            }
        }
    }

    fun logout() {
        if (_uiState.value is AuthUiState.Loading) return
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            authRepository.logout()
            resetSession()
        }
    }

    private fun resetSession() {
        _uiState.value = AuthUiState.Idle
        _currentUser.value = null
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.Error) _uiState.value = AuthUiState.Idle
    }
}
