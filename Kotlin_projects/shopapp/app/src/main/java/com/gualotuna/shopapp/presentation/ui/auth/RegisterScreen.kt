package com.gualotuna.shopapp.presentation.ui.auth

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gualotuna.shopapp.presentation.components.ShopButton
import com.gualotuna.shopapp.presentation.components.ShopTextField
import com.gualotuna.shopapp.presentation.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: (isStaff: Boolean) -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var password2 by remember { mutableStateOf("") }

    LaunchedEffect(uiState) {
        (uiState as? AuthUiState.Success)?.let { onRegisterSuccess(it.user.isStaff) }
    }

    val isLoading = uiState is AuthUiState.Loading
    val error = uiState as? AuthUiState.Error
    val fields = error?.fieldErrors.orEmpty()
    val validUsername = username.trim().length >= 3
    val validEmail = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val validPassword = password.length >= 8 && password.isNotBlank()
    val usernameError = if (username.isNotEmpty() && !validUsername) "Mínimo 3 caracteres"
        else fields["username"]?.firstOrNull()
    val emailError = if (email.isNotEmpty() && !validEmail) "Email inválido"
        else fields["email"]?.firstOrNull()
    val passwordError = if (password.isNotEmpty() && !validPassword) "Mínimo 8 caracteres"
        else fields["password"]?.firstOrNull()
    val confirmationError = if (password2.isNotEmpty() && password != password2) {
        "Las contraseñas no coinciden"
    } else fields["password2"]?.firstOrNull()

    AuthForm(
        subtitle = "Crea tu cuenta gratis",
        topPadding = 60.dp,
        formSpacing = 32.dp,
        errorMessage = error?.message?.takeUnless {
            it == usernameError || it == emailError || it == passwordError || it == confirmationError
        },
        question = "¿Ya tienes cuenta?",
        link = "Inicia sesión",
        onNavigate = onNavigateToLogin,
        enabled = !isLoading,
    ) {
        ShopTextField(
            value = username,
            onValueChange = {
                username = it
                viewModel.clearError()
            },
            label = "Usuario",
            placeholder = "mínimo 3 caracteres",
            enabled = !isLoading,
            isError = usernameError != null,
            errorMessage = usernameError,
        )
        Spacer(Modifier.height(14.dp))
        ShopTextField(
            value = email,
            onValueChange = {
                email = it
                viewModel.clearError()
            },
            label = "Email",
            placeholder = "tu@email.com",
            enabled = !isLoading,
            keyboardType = KeyboardType.Email,
            isError = emailError != null,
            errorMessage = emailError,
        )
        Spacer(Modifier.height(14.dp))
        ShopTextField(
            value = password,
            onValueChange = {
                password = it
                viewModel.clearError()
            },
            label = "Contraseña",
            placeholder = "mínimo 8 caracteres",
            isPassword = true,
            enabled = !isLoading,
            keyboardType = KeyboardType.Password,
            isError = passwordError != null,
            errorMessage = passwordError,
        )
        Spacer(Modifier.height(14.dp))
        ShopTextField(
            value = password2,
            onValueChange = {
                password2 = it
                viewModel.clearError()
            },
            label = "Confirmar contraseña",
            placeholder = "repite la contraseña",
            isPassword = true,
            enabled = !isLoading,
            keyboardType = KeyboardType.Password,
            isError = confirmationError != null,
            errorMessage = confirmationError,
            imeAction = ImeAction.Done,
        )
        Spacer(Modifier.height(24.dp))
        ShopButton(
            text = "Crear mi cuenta",
            onClick = { viewModel.register(username, email, password, password2) },
            isLoading = isLoading,
            enabled = validUsername && validEmail && validPassword && password == password2,
        )
    }
}
