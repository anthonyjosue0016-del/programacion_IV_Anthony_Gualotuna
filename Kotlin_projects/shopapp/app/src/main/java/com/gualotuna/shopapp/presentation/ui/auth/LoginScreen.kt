package com.gualotuna.shopapp.presentation.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.gualotuna.shopapp.theme.Accent
import com.gualotuna.shopapp.theme.Background
import com.gualotuna.shopapp.theme.Error
import com.gualotuna.shopapp.theme.TextSecondary

@Composable
fun LoginScreen(
    onLoginSuccess: (isStaff: Boolean) -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
    onExploreStore: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    var username by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val isLoading = uiState is AuthUiState.Loading

    LaunchedEffect(uiState) {
        (uiState as? AuthUiState.Success)?.let { onLoginSuccess(it.user.isStaff) }
    }

    AuthForm(
        subtitle = "Inicia sesión en tu cuenta",
        topPadding = 80.dp,
        formSpacing = 40.dp,
        errorMessage = (uiState as? AuthUiState.Error)?.message,
        question = "¿No tienes cuenta?",
        link = "Regístrate",
        onNavigate = onNavigateToRegister,
        enabled = !isLoading,
    ) {
        ShopTextField(
            value = username,
            onValueChange = {
                username = it
                viewModel.clearError()
            },
            label = "Usuario",
            placeholder = "tu_usuario",
            enabled = !isLoading,
        )
        Spacer(Modifier.height(16.dp))
        ShopTextField(
            value = password,
            onValueChange = {
                password = it
                viewModel.clearError()
            },
            label = "Contraseña",
            placeholder = "••••••••",
            isPassword = true,
            enabled = !isLoading,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        )
        Spacer(Modifier.height(24.dp))
        ShopButton(
            text = "Iniciar sesión",
            onClick = { viewModel.login(username, password) },
            isLoading = isLoading,
            enabled = username.isNotBlank() && password.isNotBlank(),
        )
        if (onExploreStore != null) {
            TextButton(
                onClick = onExploreStore,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
                Text("Explorar tienda")
            }
        }
    }
}

@Composable
internal fun AuthForm(
    subtitle: String,
    topPadding: Dp,
    formSpacing: Dp,
    errorMessage: String?,
    question: String,
    link: String,
    onNavigate: () -> Unit,
    enabled: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = topPadding, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("ShopApp", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Accent)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(formSpacing))

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(24.dp)) {
                if (errorMessage != null) {
                    Surface(
                        color = Error.copy(alpha = 0.1f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMessage,
                            color = Error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
                content()
            }
        }

        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(question, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onNavigate, enabled = enabled) {
                Text(
                    link,
                    color = Accent,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
