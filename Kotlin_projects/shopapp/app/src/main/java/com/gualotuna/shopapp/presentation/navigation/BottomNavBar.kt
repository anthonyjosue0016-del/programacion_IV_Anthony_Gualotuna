package com.gualotuna.shopapp.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.gualotuna.shopapp.theme.Accent
import com.gualotuna.shopapp.theme.Error
import com.gualotuna.shopapp.theme.Surface
import com.gualotuna.shopapp.theme.TextSecondary

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
    val iconSelected: ImageVector,
    val badgeCount: Int = 0,
)

internal fun NavController.openTab(screen: Screen) {
    navigate(screen.route) {
        popUpTo(Screen.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun BottomNavBar(
    navController: NavController,
    cartCount: Int,
    onCartClick: () -> Unit,
) {
    val items = listOf(
        BottomNavItem(Screen.Home, "Inicio", Icons.Outlined.Home, Icons.Filled.Home),
        BottomNavItem(Screen.Catalog, "Catálogo", Icons.Outlined.GridView, Icons.Filled.GridView),
        BottomNavItem(Screen.Cart, "Carrito", Icons.Outlined.ShoppingCart, Icons.Filled.ShoppingCart, cartCount),
        BottomNavItem(Screen.Orders, "Pedidos", Icons.AutoMirrored.Outlined.ReceiptLong, Icons.AutoMirrored.Filled.ReceiptLong),
        BottomNavItem(Screen.Profile, "Perfil", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle),
    )
    val entry by navController.currentBackStackEntryAsState()

    NavigationBar(containerColor = Surface, tonalElevation = 0.dp) {
        items.forEach { item ->
            val selected = entry?.destination?.route == item.screen.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (item.screen == Screen.Cart) onCartClick()
                    else if (!selected) navController.openTab(item.screen)
                },
                icon = {
                    BadgedBox(
                        badge = {
                            if (item.badgeCount > 0) {
                                Badge(containerColor = Error) {
                                    Text(
                                        text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                        },
                    ) {
                        Icon(if (selected) item.iconSelected else item.icon, contentDescription = item.label)
                    }
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Accent,
                    selectedTextColor = Accent,
                    indicatorColor = Accent.copy(alpha = 0.12f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                ),
            )
        }
    }
}
