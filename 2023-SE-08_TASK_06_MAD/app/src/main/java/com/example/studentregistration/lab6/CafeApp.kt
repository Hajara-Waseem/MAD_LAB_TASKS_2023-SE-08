package com.example.studentregistration.lab6
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

data class TopLevelTab<T : Any>(
    val label: String,
    val graph: T,
    val startRoute: Any,
    val icon: ImageVector
)

val topLevelTabs = listOf(
    TopLevelTab("Menu", MenuGraph, MenuList, Icons.Default.Menu),
    TopLevelTab("Cart", CartGraph, Cart, Icons.Default.ShoppingCart),
    TopLevelTab("Account", AccountGraph, Account, Icons.Default.Person)
)

@Composable
fun CafeApp(navController: NavHostController = rememberNavController()) {
    // R5: cart lives above the NavHost
    val cart = rememberSaveable(saver = CartState.Saver) { CartState() }
    var nextOrderNumber by rememberSaveable { mutableIntStateOf(1001) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // R6: hide the bar on Checkout and Order Placed
    val showBar = currentDestination?.let {
        !it.hasRoute<Checkout>() && !it.hasRoute<OrderPlaced>()
    } ?: true

    // R7: placing an order empties the cart
    val placeOrder: () -> Unit = {
        val number = nextOrderNumber
        nextOrderNumber = number + 1
        cart.clear()
        navController.navigate(OrderPlaced(number))
    }

    Scaffold(
        bottomBar = {
            if (showBar) {
                CafeBottomBar(
                    currentDestination = currentDestination,
                    cartCount = cart.totalQuantity,
                    onTabClick = { tab, selected ->
                        if (selected) {
                            navController.popBackStack(tab.startRoute, inclusive = false) // R4
                        } else {
                            navController.navigate(tab.graph) {                           // R1, R2
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        CafeNavHost(navController, cart, placeOrder, Modifier.padding(innerPadding))
    }
}

@Composable
private fun CafeBottomBar(
    currentDestination: NavDestination?,
    cartCount: Int,
    onTabClick: (TopLevelTab<*>, Boolean) -> Unit
) {
    NavigationBar {
        topLevelTabs.forEach { tab ->
            val selected = currentDestination?.hierarchy                                   // R3
                ?.any { it.hasRoute(tab.graph::class) } == true
            NavigationBarItem(
                modifier = Modifier.testTag("tab_" + tab.label),
                selected = selected,
                onClick = { onTabClick(tab, selected) },
                icon = {
                    if (tab.graph == CartGraph && cartCount > 0) {                         // R5
                        BadgedBox(badge = { Badge { Text("$cartCount") } }) {
                            Icon(tab.icon, contentDescription = tab.label)
                        }
                    } else {
                        Icon(tab.icon, contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label) }
            )
        }
    }
}

@Composable
private fun CafeNavHost(
    navController: NavHostController,
    cart: CartState,
    onPlaceOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(navController, startDestination = MenuGraph, modifier = modifier) {

        navigation<MenuGraph>(startDestination = MenuList) {
            composable<MenuList> {
                MenuListScreen(
                    items = menuItems,
                    onItemClick = { id -> navController.navigate(ItemDetail(id)) }
                )
            }
            composable<ItemDetail> { entry ->
                val route = entry.toRoute<ItemDetail>()
                ItemDetailScreen(
                    item = findMenuItem(route.id),
                    onAddToCart = { cart.add(route.id) },
                    onBack = { navController.navigateUp() }
                )
            }
        }

        navigation<CartGraph>(startDestination = Cart) {
            composable<Cart> {
                CartScreen(
                    lines = cart.lines,
                    onCheckout = { navController.navigate(Checkout) }
                )
            }
            composable<Checkout> {
                CheckoutScreen(
                    total = cart.totalPrice,
                    onPlaceOrder = onPlaceOrder,
                    onBack = { navController.navigateUp() }
                )
            }
            composable<OrderPlaced> { entry ->
                OrderPlacedScreen(
                    orderNumber = entry.toRoute<OrderPlaced>().orderNumber,
                    onDone = {
                        // R7: back to Cart; Checkout and Order Placed are removed
                        navController.popBackStack(Cart, inclusive = false)
                    }
                )
            }
        }

        navigation<AccountGraph>(startDestination = Account) {
            composable<Account> {
                AccountScreen(onOpenSettings = { navController.navigate(Settings) })
            }
            composable<Settings> {
                SettingsScreen(onBack = { navController.navigateUp() })
            }
        }
    }
}