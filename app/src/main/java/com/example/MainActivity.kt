package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.FoodViewModel
import com.example.ui.screens.CartScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderTrackerScreen
import com.example.ui.screens.ShopInfoScreen
import com.example.ui.theme.FoodPrimary
import com.example.ui.theme.ZaikaFoodTheme

class MainActivity : ComponentActivity() {

    private val viewModel: FoodViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZaikaFoodTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

enum class FoodAppTab {
    MENU, CART, ORDERS, SHOP_INFO
}

@Composable
fun MainAppScreen(viewModel: FoodViewModel) {
    var selectedTab by remember { mutableStateOf(FoodAppTab.MENU) }
    val cartItems by viewModel.cartItems.collectAsState()
    val totalCartCount = cartItems.sumOf { it.quantity }

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("main_bottom_nav"),
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                // Menu Tab
                NavigationBarItem(
                    selected = selectedTab == FoodAppTab.MENU,
                    onClick = { selectedTab = FoodAppTab.MENU },
                    icon = {
                        Icon(
                            if (selectedTab == FoodAppTab.MENU) Icons.Filled.Restaurant else Icons.Outlined.Restaurant,
                            contentDescription = "Menu"
                        )
                    },
                    label = { Text("Menu", fontWeight = if (selectedTab == FoodAppTab.MENU) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.testTag("nav_item_menu"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = FoodPrimary,
                        selectedTextColor = FoodPrimary,
                        indicatorColor = FoodPrimary.copy(alpha = 0.12f)
                    )
                )

                // Cart Tab
                NavigationBarItem(
                    selected = selectedTab == FoodAppTab.CART,
                    onClick = { selectedTab = FoodAppTab.CART },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (totalCartCount > 0) {
                                    Badge(containerColor = FoodPrimary) {
                                        Text(
                                            text = "$totalCartCount",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                if (selectedTab == FoodAppTab.CART) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart,
                                contentDescription = "Cart"
                            )
                        }
                    },
                    label = { Text("Cart", fontWeight = if (selectedTab == FoodAppTab.CART) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.testTag("nav_item_cart"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = FoodPrimary,
                        selectedTextColor = FoodPrimary,
                        indicatorColor = FoodPrimary.copy(alpha = 0.12f)
                    )
                )

                // Orders Tab
                NavigationBarItem(
                    selected = selectedTab == FoodAppTab.ORDERS,
                    onClick = { selectedTab = FoodAppTab.ORDERS },
                    icon = {
                        Icon(
                            if (selectedTab == FoodAppTab.ORDERS) Icons.Filled.DeliveryDining else Icons.Outlined.DeliveryDining,
                            contentDescription = "Orders"
                        )
                    },
                    label = { Text("Track Order", fontWeight = if (selectedTab == FoodAppTab.ORDERS) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.testTag("nav_item_orders"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = FoodPrimary,
                        selectedTextColor = FoodPrimary,
                        indicatorColor = FoodPrimary.copy(alpha = 0.12f)
                    )
                )

                // Shop Info Tab
                NavigationBarItem(
                    selected = selectedTab == FoodAppTab.SHOP_INFO,
                    onClick = { selectedTab = FoodAppTab.SHOP_INFO },
                    icon = {
                        Icon(
                            if (selectedTab == FoodAppTab.SHOP_INFO) Icons.Filled.Storefront else Icons.Outlined.Storefront,
                            contentDescription = "Shop Info"
                        )
                    },
                    label = { Text("Shop Info", fontWeight = if (selectedTab == FoodAppTab.SHOP_INFO) FontWeight.Bold else FontWeight.Normal) },
                    modifier = Modifier.testTag("nav_item_shop_info"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = FoodPrimary,
                        selectedTextColor = FoodPrimary,
                        indicatorColor = FoodPrimary.copy(alpha = 0.12f)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                FoodAppTab.MENU -> HomeScreen(
                    viewModel = viewModel,
                    onNavigateToCart = { selectedTab = FoodAppTab.CART }
                )
                FoodAppTab.CART -> CartScreen(
                    viewModel = viewModel,
                    onBack = { selectedTab = FoodAppTab.MENU },
                    onOrderPlaced = { _ ->
                        selectedTab = FoodAppTab.ORDERS
                    }
                )
                FoodAppTab.ORDERS -> OrderTrackerScreen(
                    viewModel = viewModel,
                    onNavigateToMenu = { selectedTab = FoodAppTab.MENU }
                )
                FoodAppTab.SHOP_INFO -> ShopInfoScreen()
            }
        }
    }
}
