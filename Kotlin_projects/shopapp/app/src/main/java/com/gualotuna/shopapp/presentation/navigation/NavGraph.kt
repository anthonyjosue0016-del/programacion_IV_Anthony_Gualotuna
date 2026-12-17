package com.gualotuna.shopapp.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.gualotuna.shopapp.presentation.components.LoadingScreen
import com.gualotuna.shopapp.presentation.ui.auth.AuthUiState
import com.gualotuna.shopapp.presentation.ui.auth.LoginScreen
import com.gualotuna.shopapp.presentation.ui.auth.RegisterScreen
import com.gualotuna.shopapp.presentation.ui.uipublic.catalog.CatalogScreen
import com.gualotuna.shopapp.presentation.ui.uipublic.home.HomeScreen
import com.gualotuna.shopapp.presentation.viewmodel.AuthViewModel
import com.gualotuna.shopapp.presentation.viewmodel.CartViewModel
import com.gualotuna.shopapp.presentation.viewmodel.CatalogViewModel
import com.gualotuna.shopapp.theme.Surface

@Composable
fun NavGraph(
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel = hiltViewModel(),
) {
    val checking by authViewModel.isCheckingSession.collectAsState()
    if (checking) {
        LoadingScreen("Iniciando ShopApp...")
        return
    }
    NavGraphContent(authViewModel, cartViewModel)
}

private val tabs = setOf(Screen.Home.route, Screen.Catalog.route, Screen.Orders.route, Screen.Profile.route)
private val privateRoutes = setOf(Screen.Orders.route, Screen.Profile.route)
private val productRoute = Screen.Product()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NavGraphContent(authViewModel: AuthViewModel, cartViewModel: CartViewModel) {
    val navController = rememberNavController()
    val user by authViewModel.currentUser.collectAsState()
    val cartCount by cartViewModel.totalItems.collectAsState()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    var pendingCategory by rememberSaveable { mutableStateOf<Int?>(null) }

    // El destino inicial no cambia al iniciar o cerrar sesión.
    val startDestination = remember {
        when (user?.isStaff) {
            null -> Screen.Login.route
            true -> Screen.AdminDashboard.route
            false -> Screen.Home.route
        }
    }

    fun replaceStack(screen: Screen) {
        if (navController.currentDestination?.route == screen.route) return
        navController.navigate(screen.route) {
            popUpTo(navController.graph.id)
            launchSingleTop = true
        }
    }

    fun onAuthenticated(staff: Boolean) {
        replaceStack(if (staff) Screen.AdminDashboard else Screen.Home)
    }

    fun openProduct(id: Int) {
        navController.navigate(productRoute.createRoute(id)) { launchSingleTop = true }
    }

    var hadSession by remember { mutableStateOf(user != null) }
    LaunchedEffect(user, route) {
        when {
            hadSession && user == null -> {
                cartViewModel.clearCart()
                replaceStack(Screen.Login)
            }
            user == null && route in privateRoutes -> {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Home.route)
                    launchSingleTop = true
                }
            }
            route == Screen.AdminDashboard.route && user?.isStaff != true ->
                replaceStack(if (user == null) Screen.Login else Screen.Home)
        }
        hadSession = user != null
    }

    val title = when (route) {
        productRoute.route -> "Detalle de producto"
        Screen.Cart.route -> "Carrito"
        Screen.Orders.route -> "Mis pedidos"
        Screen.Profile.route -> "Mi perfil"
        Screen.AdminDashboard.route -> "Administración"
        else -> null
    }

    Scaffold(
        containerColor = Surface,
        topBar = {
            if (title != null) {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        if (route == productRoute.route || route == Screen.Cart.route) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (route in tabs) {
                BottomNavBar(
                    navController = navController,
                    cartCount = cartCount,
                    onCartClick = { navController.navigate(Screen.Cart.route) { launchSingleTop = true } },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = ::onAuthenticated,
                    onNavigateToRegister = {
                        authViewModel.clearError()
                        navController.navigate(Screen.Register.route) { launchSingleTop = true }
                    },
                    viewModel = authViewModel,
                    onExploreStore = {
                        authViewModel.clearError()
                        replaceStack(Screen.Home)
                    },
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
                HomeScreen(
                    onProductClick = ::openProduct,
                    onCatalogClick = { navController.openTab(Screen.Catalog) },
                    onCategoryClick = {
                        pendingCategory = it
                        navController.openTab(Screen.Catalog)
                    },
                )
            }
            composable(Screen.Catalog.route) {
                val catalog: CatalogViewModel = hiltViewModel()
                LaunchedEffect(pendingCategory) {
                    pendingCategory?.let {
                        catalog.setCategory(it)
                        pendingCategory = null
                    }
                }
                CatalogScreen(onProductClick = ::openProduct, viewModel = catalog)
            }
            composable(
                route = productRoute.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) {
                LoadingScreen("Detalle de producto — M5")
            }
            composable(Screen.Cart.route) {
                if (user == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Carrito — M5", style = MaterialTheme.typography.titleMedium)
                    }
                } else ScreenWithLogout("Carrito — M5", authViewModel::logout)
            }
            composable(Screen.Orders.route) {
                if (user != null) ScreenWithLogout("Mis pedidos — M6", authViewModel::logout)
            }
            composable(Screen.Profile.route) {
                if (user != null) ScreenWithLogout("Mi perfil — M6", authViewModel::logout)
            }
            composable(Screen.AdminDashboard.route) {
                if (user?.isStaff == true) ScreenWithLogout("Admin Dashboard — M7", authViewModel::logout)
            }
        }
    }
}

@Composable
fun ScreenWithLogout(
    title: String,
    onLogout: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        content()
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onLogout) { Text("Cerrar sesión") }
    }
}
