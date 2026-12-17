package com.gualotuna.shopapp.presentation.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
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
import com.gualotuna.shopapp.presentation.ui.uipublic.cart.CartBottomSheet
import com.gualotuna.shopapp.presentation.ui.uipublic.product.ProductDetailScreen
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

internal fun sessionDestination(isStaff: Boolean?): Screen = when (isStaff) {
    null -> Screen.Login
    true -> Screen.AdminDashboard
    false -> Screen.Home
}

internal fun redirectFor(route: String?, isStaff: Boolean?): Screen? = when {
    route in privateRoutes && isStaff == null -> Screen.Login
    route == Screen.AdminDashboard.route && isStaff != true -> sessionDestination(isStaff)
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NavGraphContent(authViewModel: AuthViewModel, cartViewModel: CartViewModel) {
    val navController = rememberNavController()
    val user by authViewModel.currentUser.collectAsState()
    val cartCount by cartViewModel.totalItems.collectAsState()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    var pendingCategory by rememberSaveable { mutableStateOf<Int?>(null) }
    var showCart by rememberSaveable { mutableStateOf(false) }
    var confirmedOrderId by rememberSaveable { mutableStateOf<Int?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(confirmedOrderId) {
        confirmedOrderId?.let {
            snackbar.showSnackbar("Pedido #$it confirmado")
            confirmedOrderId = null
        }
    }

    // El destino inicial no cambia al iniciar o cerrar sesión.
    val startDestination = rememberSaveable { sessionDestination(user?.isStaff).route }

    fun replaceStack(screen: Screen) {
        if (navController.currentDestination?.route == screen.route) return
        navController.navigate(screen.route) {
            popUpTo(navController.graph.id)
            launchSingleTop = true
        }
    }

    fun onAuthenticated(staff: Boolean) {
        replaceStack(sessionDestination(staff))
    }

    fun openProduct(id: Int) {
        navController.navigate(productRoute.createRoute(id)) { launchSingleTop = true }
    }

    var hadSession by rememberSaveable { mutableStateOf(user != null) }
    LaunchedEffect(user, route) {
        val redirect = redirectFor(route, user?.isStaff)
        when {
            hadSession && user == null -> {
                pendingCategory = null
                showCart = false
                confirmedOrderId = null
                cartViewModel.clearCart()
                replaceStack(Screen.Login)
            }
            redirect == Screen.Login && route in privateRoutes -> {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Home.route)
                    launchSingleTop = true
                }
            }
            redirect != null -> replaceStack(redirect)
        }
        hadSession = user != null
    }

    val title = when (route) {
        Screen.Orders.route -> "Mis pedidos"
        Screen.Profile.route -> "Mi perfil"
        Screen.AdminDashboard.route -> "Administración"
        else -> null
    }

    Scaffold(
        containerColor = Surface,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (title != null && redirectFor(route, user?.isStaff) == null) {
                TopAppBar(title = { Text(title) })
            }
        },
        bottomBar = {
            if (route in tabs) {
                BottomNavBar(
                    navController = navController,
                    cartCount = cartCount,
                    onCartClick = { showCart = true },
                )
            }
        },
    ) { padding ->
        if (showCart) {
            CartBottomSheet(
                cartViewModel = cartViewModel,
                isAuthenticated = user != null,
                onDismiss = { showCart = false },
                onLoginRequired = {
                    showCart = false
                    navController.navigate(Screen.Login.route) { launchSingleTop = true }
                },
                onOrderSuccess = { orderId ->
                    confirmedOrderId = orderId
                    showCart = false
                },
            )
        }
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
                    onAddToCart = cartViewModel::addItem,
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
                        catalog.setCategory(it, clearSearch = true)
                        pendingCategory = null
                    }
                }
                CatalogScreen(
                    onProductClick = ::openProduct,
                    onAddToCart = cartViewModel::addItem,
                    viewModel = catalog,
                )
            }
            composable(
                route = productRoute.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: return@composable
                ProductDetailScreen(
                    productId = id,
                    onBack = { navController.popBackStack() },
                    cartViewModel = cartViewModel,
                )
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
