package com.gualotuna.shopapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gualotuna.shopapp.presentation.components.LoadingScreen
import com.gualotuna.shopapp.presentation.navigation.Screen
import com.gualotuna.shopapp.presentation.ui.auth.AuthUiState
import com.gualotuna.shopapp.presentation.ui.auth.LoginScreen
import com.gualotuna.shopapp.presentation.ui.auth.RegisterScreen
import com.gualotuna.shopapp.presentation.viewmodel.AuthViewModel
import com.gualotuna.shopapp.theme.ShopAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent {
            ShopAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ShopAppRoot()
                }
            }
        }
    }
}

@Composable
fun ShopAppRoot() {
    val authViewModel: AuthViewModel = hiltViewModel()
    val isCheckingSession by authViewModel.isCheckingSession.collectAsState()
    if (isCheckingSession) {
        LoadingScreen(message = "Iniciando ShopApp...")
        return
    }

    val user by authViewModel.currentUser.collectAsState()
    val navController = rememberNavController()
    val startDestination = remember {
        when (user?.isStaff) {
            true -> Screen.AdminDashboard.route
            false -> Screen.Home.route
            null -> Screen.Login.route
        }
    }

    fun replaceStack(destination: String) {
        if (navController.currentDestination?.route == destination) return
        navController.navigate(destination) {
            popUpTo(navController.graph.id) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun onAuthenticated(isStaff: Boolean) {
        replaceStack(if (isStaff) Screen.AdminDashboard.route else Screen.Home.route)
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = ::onAuthenticated,
                onNavigateToRegister = {
                    authViewModel.clearError()
                    navController.navigate(Screen.Register.route) { launchSingleTop = true }
                },
                viewModel = authViewModel,
            )
        }

        composable(Screen.Register.route) {
            val state by authViewModel.uiState.collectAsState()
            val goBack: () -> Unit = {
                if (state !is AuthUiState.Loading) {
                    authViewModel.clearError()
                    navController.popBackStack()
                }
            }
            BackHandler(onBack = goBack)
            RegisterScreen(
                onRegisterSuccess = ::onAuthenticated,
                onNavigateToLogin = goBack,
                viewModel = authViewModel,
            )
        }

        composable(Screen.Home.route) {
            HomeTestScreen(onLogout = authViewModel::logout)
        }

        composable(Screen.AdminDashboard.route) {
            AdminDashboardTestScreen(onLogout = authViewModel::logout)
        }
    }

    // Un cierre de sesión local o un refresh rechazado deben vaciar el historial.
    LaunchedEffect(user) {
        val route = navController.currentDestination?.route
        if (user == null && route != Screen.Login.route && route != Screen.Register.route) {
            replaceStack(Screen.Login.route)
        }
    }
}

@Composable
fun HomeTestScreen(onLogout: () -> Unit) {
    SessionTestScreen("Home — M4", onLogout)
}

@Composable
fun AdminDashboardTestScreen(onLogout: () -> Unit) {
    SessionTestScreen("Admin Dashboard — M7", onLogout)
}

@Composable
private fun SessionTestScreen(title: String, onLogout: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onLogout) { Text("Cerrar sesión") }
    }
}
