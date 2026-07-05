package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.ShopViewModel
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppLayout()
            }
        }
    }
}

// Bottom bar navigation items
sealed class BottomNavItem(
    val route: String,
    val title: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val testTag: String
) {
    object Catalog : BottomNavItem("catalog", "Shop", Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_shop")
    object Cart : BottomNavItem("cart", "Cart", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, "nav_cart")
    object Orders : BottomNavItem("orders", "Orders", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_orders")
    object Profile : BottomNavItem("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

@Composable
fun MainAppLayout() {
    val navController = rememberNavController()
    val viewModel: ShopViewModel = viewModel()
    
    // Track current route for bottom bar visibility
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val cartItems by viewModel.cartUiState.collectAsState()
    val cartItemsCount = cartItems.sumOf { it.second.quantity }

    val bottomNavItems = listOf(
        BottomNavItem.Catalog,
        BottomNavItem.Cart,
        BottomNavItem.Orders,
        BottomNavItem.Profile
    )

    // Hide bottom bar on detail & checkout screens for immersive view
    val showBottomBar = currentRoute in listOf("catalog", "cart", "orders", "profile")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SpaceDark,
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                NavigationBar(
                    containerColor = SlateCard,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars,
                    modifier = Modifier.testTag("bottom_nav_bar")
                ) {
                    bottomNavItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        // Pop up to the start destination of the graph to
                                        // avoid building up a large stack of destinations
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        // Avoid multiple copies of the same destination when
                                        // reselecting the same item
                                        launchSingleTop = true
                                        // Restore state when reselecting a previously selected item
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                if (item == BottomNavItem.Cart && cartItemsCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = HotPink,
                                                contentColor = Color.White
                                            ) {
                                                Text(
                                                    text = cartItemsCount.toString(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) item.activeIcon else item.inactiveIcon,
                                            contentDescription = item.title
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (isSelected) item.activeIcon else item.inactiveIcon,
                                        contentDescription = item.title
                                    )
                                }
                            },
                            label = { 
                                Text(
                                    text = item.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ) 
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SpaceDark,
                                selectedTextColor = BrightCyan,
                                indicatorColor = BrightCyan,
                                unselectedIconColor = PaleSilver,
                                unselectedTextColor = PaleSilver
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Catalog.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Catalog.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onProductClick = { productId ->
                        navController.navigate("detail/$productId")
                    }
                )
            }

            composable(
                route = "detail/{productId}",
                arguments = listOf(navArgument("productId") { type = NavType.IntType })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getInt("productId") ?: 0
                ProductDetailScreen(
                    productId = productId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(BottomNavItem.Cart.route) {
                CartScreen(
                    viewModel = viewModel,
                    onCheckoutClick = {
                        navController.navigate("checkout")
                    }
                )
            }

            composable("checkout") {
                CheckoutScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOrderPlaced = {
                        navController.navigate(BottomNavItem.Orders.route) {
                            popUpTo(BottomNavItem.Catalog.route) { inclusive = false }
                        }
                    }
                )
            }

            composable(BottomNavItem.Orders.route) {
                OrdersScreen(viewModel = viewModel)
            }

            composable(BottomNavItem.Profile.route) {
                ProfileScreen(viewModel = viewModel)
            }
        }
    }
}
